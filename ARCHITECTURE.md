# Architecture

This document describes Klart's architecture for developers who will maintain or extend the codebase. It assumes familiarity with Kotlin, Jetpack Compose, and basic Android development.

## Architectural diagram
The diagram below shows how data flows from external services up through datasources, repositories, and ViewModels to the screens that compose Klart's UI. 
It is intentionally coarse-grained and does not aim to capture every class or implementation detail.

```mermaid
graph BT
    %% ── Style: nodes ──
    classDef view fill:#4A90D9,stroke:#2C5F8A,color:#fff,rx:8
    classDef vm fill:#2C5F8A,stroke:#1A3A5C,color:#fff,rx:8
    classDef repo fill:#7ED321,stroke:#4A8A0E,color:#fff,rx:8
    classDef ds fill:#9B59B6,stroke:#6C3483,color:#fff,rx:8
    classDef api fill:#E74C3C,stroke:#A93226,color:#fff,rx:32

    %% ── UI Layer ──
    subgraph ui[UI Layer]
        HSVM[HomeScreenViewModel]:::vm
        MSVM[MapScreenViewModel]:::vm
        PSVM[ProfileScreenViewModel]:::vm
        
        HomeScreen:::view
        MapScreen:::view
        ProfileScreen:::view

    %% ── Float: ViewModel → UI  ──
        HSVM --- HomeScreen
        MSVM --- MapScreen
        PSVM --- ProfileScreen
    end


    %% ── Repository Layer ──
    subgraph repo[Repository Layer]
        R0[UvRepo]:::repo
        R1[ForecastRepo]:::repo
        R2[LocationRepo]:::repo
        R3[GeocodingRepo]:::repo
        R4[MapRepo]:::repo
        R5[AlertsRepo]:::repo
        R6[UserPrefRepo]:::repo
    end

    %% ── Datasource Layer ──
    subgraph datasource[Datasource Layer]
        NILU[NiluDatasource]:::ds
        WEATHER[WeatherDatasource]:::ds
        LOCATION[LocationDataStore]:::ds
        PHOTONDS[PhotonDatasource]:::ds
        MAP[MapDatasource]:::ds
        KLARTDS[KlartDatasource]:::ds
        USER[UserPrefDataStore]:::ds
    end

    %% ── Internal Layer ──
    subgraph internal[Internal APIs]
        KLART[Klart API]:::api
    end

    %% ── External Layer ──
    subgraph external[External APIs]
        MET[MET API]:::api
        PHOTON[Photon API]:::api
        VICTORIA["Victoria WMS"]:::api
        METEOALARM["MeteoAlarm API"]:::api

    end

%% ── Float: Repository → ViewModel  ──
    R0 --- HSVM
    R1 --- HSVM
    R1 --- MSVM
    R2 --- HSVM
    R2 --- MSVM
    R3 --- HSVM
    R3 --- MSVM
    R4 --- MSVM
    R5 --- MSVM
    R6 --- PSVM

%% ── Float: Datsource → Repository ──
    WEATHER --- R1
    PHOTONDS --- R3
    MAP --- R4
    KLARTDS --- R5
    NILU --- R0


%% ── Float: Internal Api → Repository/Datasource ──
    USER --- R6
    KLART --- KLARTDS
    KLART --- MAP
    LOCATION --- R2

%% ── Float: External Api → Internal Api/Datasource ──
    METEOALARM --- KLART
    VICTORIA --- KLART
    MET --- WEATHER
    PHOTON --- PHOTONDS
    
    %% ── Style: arrows ──
    linkStyle 0,1,2 stroke:#2C5F8A,stroke-width:2px
```

## Goals and constraints

Klart is built around three architectural goals:

1. **Modularity at the UI level.** The home screen is composed of independent widgets that can be added, removed, or duplicated without coordination between them. Adding a new widget should not require changes to existing widgets.
2. **Single source of truth per data domain.** Each domain (weather, location, alerts) has exactly one repository. UI layers never speak to data sources directly.
3. **Testability via dependency inversion.** All cross-layer dependencies are injected so fakes can be substituted in tests.

The architecture follows MVVM with unidirectional data flow (UDF) and a layered structure inspired by Clean Architecture.

## Technology stack

- **Language:** Kotlin 2.3.21
- **UI:** Jetpack Compose with Material3
- **DI:** Hilt (Dagger) with KSP
- **Per-widget ViewModel scoping:** Resaca (`hiltViewModelScoped`)
- **Async:** Kotlin coroutines with `StateFlow` for reactive state
- **Networking:** Ktor (OkHttp engine)
- **Persistence:** Jetpack DataStore for user preferences
- **Maps:** MapLibre Native (OpenGL) with a custom C++ shader layer
- **Native build:** CMake, NDK

## Android SDK level

```kotlin
compileSdk = 36
targetSdk = 36
minSdk = 24      // Android 7.0
```

**`minSdk = 24` (Android 7.0).** Chosen to maximise device compatibility while still supporting modern Java APIs via `desugar_jdk_libs`. Most APIs introduced after API 24 we rely on (notably Compose, coroutines) work via support libraries.

**`compileSdk = 36` and `targetSdk = 36`.** API level 36 was the most recent stable SDK at the time of release. API level 37 was in beta during development and was avoided to keep the build reproducible and to avoid behaviour changes mid-project.

## Layered structure

```
┌─────────────────────────────────────────────┐
│  UI Layer (Compose)                         │
│  - Screens (Home, Map, Alerts, Profile)     │
│  - Widgets (independent, self-contained)    │
│  - ViewModels (per screen + per widget)     │
└────────────────────┬────────────────────────┘
                     │ StateFlow<UiState>
                     │ events (function refs)
┌────────────────────-────────────────────────┐
│  Domain / Repository Layer                  │
│  - WeatherRepository                        │
│  - LocationRepository                       │
│  - AlertsRepository                         │
│  - Query<T> abstraction                     │
└────────────────────┬────────────────────────┘
                     │
┌────────────────────-────────────────────────┐
│  Data Source Layer                          │
│  - WeatherDatasource (MET API)              │
│  - KlartDatasource (own backend)            │
│  - GeocodingDatasource (Photon)             │
└────────────────────┬────────────────────────┘
                     │ Ktor HTTP
                     |
              External services
```

### UI layer

Built entirely in Jetpack Compose. Screens are stateless containers; ViewModels own state and expose it as `StateFlow<UiState>`. Composables observe state with `collectAsStateWithLifecycle()` and dispatch events back via function references.

### Domain / Repository layer

Repositories are the **single source of truth** for their domain. They:

- Coordinate between multiple data sources where needed (e.g. combining cached and live data)
- Apply domain-level transformations (mapping DTOs to domain models)
- Expose data as `Flow` or `StateFlow` so UI updates reactively

Repositories are injected via Hilt and are typically `@Singleton`-scoped.

### Data source layer

Each datasource wraps one external service and exposes typed suspendable functions. Datasources know nothing about domain models — they return DTOs that the repository (or a mapper) translates.

## Folder structure

```
app/src/main/java/no/uio/ifi/in2000/team4/
├── core/                          Shared utilities and base models
│   ├── model/                     Cross-cutting domain types (Coordinates, etc.)
│   └── utils/
├── data/                          Data layer
│   ├── alerts/                    Hazard alerts domain
│   │   ├── AlertsRepository.kt
│   │   ├── KlartDatasource.kt
│   │   ├── dtos/                  Wire-format types
│   │   └── models/                Domain types
│   ├── weather/
│   │   ├── repository/            ForecastRepository, SunpositionRepository, ...
│   │   ├── datasource/            WeatherDatasource (MET)
│   │   ├── dto/                   DTOs from MET
│   │   ├── model/                 Domain models
│   │   ├── mapper/                DTO → model conversions
│   │   ├── useCase/               Domain operations spanning repos
│   │   └── di/                    Hilt modules for the weather domain
│   ├── geocoding/                 Photon integration (place search)
│   ├── geojson/                   GeoJSON parsing (alerts polygons)
│   ├── location/                  Device location (GPS)
│   ├── map/                       Map-specific data
│   ├── network/                   Ktor client configuration
│   ├── preferences/               DataStore-backed user preferences
│   ├── uv/                        Uv forecast from NILU
│   └── query/                     Query<T> abstraction (see below)
├── ui/                            UI layer
│   ├── components/                Reusable components (navbar, place search, ...)
│   ├── screens/                   One folder per screen
│   │   ├── home/
│   │   ├── map/                   Includes cpp/ for shader, MapScreenViewModel
│   │   ├── alerts/
│   │   └── profile/
│   ├── widgets/                   The widget framework
│   │   ├── Widget.kt              Widget enum (registry)
│   │   ├── WidgetCategory.kt
│   │   ├── WidgetFrame.kt         Visual chrome wrapper
│   │   ├── WidgetSize.kt
│   │   ├── WidgetNavigation.kt
│   │   └── weather/               Concrete widget implementations
│   │       ├── hourlyForecast/
│   │       ├── tenDayForecast/
│   │       ├── alerts/
│   │       ├── windMap/
│   │       ├── precipitationMap/
│   │       └── precipitationNowcast/
│   ├── theme/                     Material3 theming + WeatherTheme
│   └── utils/
└── src/main/cpp/                  Native C++ shader layer
    ├── CMakeLists.txt
    ├── weather_shader_layer.cpp
    └── maplibre-headers/          MapLibre Native C++ headers
```

## Design patterns

### MVVM

Each screen and each widget has its own ViewModel. ViewModels:

- Inject dependencies through Hilt constructors
- Expose state as `StateFlow<UiState>`
- Receive events as function calls from the UI
- Never reference Android UI types

Example:

```kotlin
@HiltViewModel
class HourlyForecastViewModel @Inject constructor(
    private val forecastRepository: ForecastRepository,
    private val locationRepository: LocationRepository,
) : ViewModel() {

    val uiState: StateFlow<HourlyForecastUiState> = /* combined flows */
        .stateIn(viewModelScope, SharingStarted.Lazily, HourlyForecastUiState.Loading)
}
```

### Unidirectional data flow (UDF)

Data flows one way:

```
Repository → ViewModel state → Composable
                  ▲                  │
                  └──── events ──────┘
```

UI never mutates state directly. All mutations go through the ViewModel, which produces a new state instance. For map state, `MapUiState` is an immutable `data class` exposed through `StateFlow`. Each user action triggers `.copy()` to produce a new snapshot. This guarantees atomic transitions and makes recomposition predictable — Compose recomposes based on reference equality, so a new instance is the signal to re-render.

### Single Source of Truth

The repository is the only place that decides what "the current weather forecast" is. ViewModels never bypass the repository to call a datasource directly. This means:

- Cache invalidation logic lives in one place
- Retries and error handling are consistent
- Tests can fake the repository without faking the network

### Low coupling, high cohesion

**Low coupling** is enforced by dependency injection. ViewModels depend on repository interfaces, not concrete classes. Repositories depend on datasource interfaces. Hilt wires the implementations at runtime. Tests substitute fakes by overriding the relevant Hilt module.

**High cohesion** is enforced by the package structure. Each data domain (weather, alerts, location) is self-contained — its DTOs, models, mappers, datasource, and repository live in one package tree. Each widget is similarly self-contained — its stateful composable, stateless `*Content` composable, ViewModel, and any helpers live in one folder.

A new developer adding a "humidity widget" touches one folder under `ui/widgets/weather/humidity/` and adds one entry to `Widget.kt`. They don't touch any existing widget.

## The widget framework

The home screen is composed of widgets — independent UI fragments that own their state and render themselves. The architecture has three pieces:

### `Widget` enum (registry)

`ui/widgets/Widget.kt` is an enum where each variant represents one widget type. Each entry carries display metadata and a content composable. Adding a new widget means:

1. Create a package under `ui/widgets/weather/<widgetName>/` containing the stateful entry composable, a stateless `*Content` composable for previewing/testing, and a `@HiltViewModel`.
2. Register a new entry in `Widget.kt`.

That's the entire integration surface. Screens iterate the registry without knowing widget internals.

### `key`-based ViewModel scoping (Resaca)

A central challenge in Compose is that `hiltViewModel()` ties a ViewModel to the nearest `ViewModelStoreOwner` (typically the whole screen). This makes it impossible to show two instances of the same widget on one screen with independent state.

We use **Resaca's `hiltViewModelScoped(key)`** to bind a ViewModel to the widget's position in the composition. Each widget receives a stable `String` key from its host. Two widgets with the same key share a ViewModel; with different keys they get independent instances. Pick keys that are stable across recomposition:

```kotlin
HourlyForecastWidget(modifier = Modifier, key = "home-hourly")
```

Not `Instant.now().toString()` — that would create a new ViewModel on every recomposition.

### `WidgetFrame`

All widgets wrap their visible content in `WidgetFrame`, which provides the rounded card chrome (background, padding, corner radius) and optional click behaviour with proper ripple + accessibility semantics. This guarantees visual consistency across widgets without each widget reimplementing it.

Widgets with no data render a zero-size placeholder (`Box(Modifier.size(0.dp))`) instead of empty card chrome, so screen iteration stays uniform without leaking empty cards.

## The `Query<T>` abstraction

`data/query/Query.kt` provides a small async-state container modelled on TanStack Query (and inspired by Now in Android's `Result` sealed interface). It wraps a suspending function with:

- Automatic retry with exponential backoff (3 attempts, 1s → 2s → 4s → ... up to 30s)
- A `state: StateFlow<QueryState<T>>` exposing `Loading | Success(data) | Error(exception)`
- An `isFetching: StateFlow<Boolean>` flag for UI loading indicators
- A `refetch()` method that cancels any in-flight job before starting a new one

```kotlin
sealed interface QueryState<out T> {
    data class Success<T>(val data: T) : QueryState<T>
    data class Error(val exception: Throwable) : QueryState<Nothing>
    data object Loading : QueryState<Nothing>
}
```

Repositories use this for any operation that can fail and benefits from retry semantics. UI layers `collectAsState()` the query state and branch on the sealed interface, making error handling exhaustive at compile time.

## Reactive theming

`AppTheme` is a `CompositionLocal`-backed theme system. The active `WeatherTheme` (sun, rain, snow, cloudy, etc.) and the dark/light mode preference are exposed through `CompositionLocalProvider`. Any composable can read theme colours via `AppTheme.weather.cardBackground` without prop drilling.

The active theme is driven by current weather conditions for the selected location, with user override available from the profile screen. When the underlying location changes, the theme transitions automatically.

## Localisation

The app is translated into nine languages: Norwegian bokmål, nynorsk, nordsamisk, English, German, French, Hungarian, Simplified Chinese, and Arabic.

Each language has its own `values-<lang>/` directory under `app/src/main/res/`. Arabic (`values-ar/`) demonstrates right-to-left support — layouts that use `start`/`end` rather than `left`/`right` automatically mirror under RTL, which is the project's RTL contract.

## Accessibility

WCAG 2.1 AA is the minimum bar; most colour pairs hit AAA. Beyond compliance:

- **Reading grouping.** Each forecast row (one hour in the 24-hour view, one day in the 10-day view) is grouped via `Modifier.semantics { mergeDescendants = true }` and given a single human-readable `contentDescription` so TalkBack reads "6 grader, lett skyet, 3 m/s vind fra nordvest" as one unit rather than four separate nodes.
- **Selective hiding.** Decorative icons and elements that duplicate textual information are hidden from the accessibility tree via `Modifier.semantics { invisibleToUser() }` or `Modifier.clearAndSetSemantics { }`.
- **Hit targets.** Tappable rows extend to the full screen width where possible. The 24-hour widget allows horizontal scrolling within an expanded touch target.
- **Spoken-prose strings.** Strings for content descriptions are written to be read aloud (`"6 grader, lett skyet"`), not as visual labels (`"6°C / Skyet"`).

## Native shader layer (C++)

The precipitation map uses a custom OpenGL shader implemented in C++. MapLibre Native exposes `CustomLayerHost` as a C++ interface for injecting arbitrary GL rendering into the map's pipeline. Our implementation:

- Receives 12 grayscale precipitation textures (one per hour) from the Klart API's Bakery service
- Interpolates linearly between two adjacent timesteps based on `currentTimeIndex` from `MapScreenViewModel`
- Renders the result as semi-transparent "clouds" over the basemap
- Performs colour lookup in the shader, so the palette can change without regenerating textures

State is shared with Kotlin via JNI through `ShaderLayerBridge`. Coordinate conversion between MapLibre's Mercator projection and the shader's UV space is tested in `MercatorCoordinateTest`.

The native build is configured via `app/src/main/cpp/CMakeLists.txt`.

## Testing strategy

Tests live in two source sets:

- `app/src/test/` — JVM unit tests (no Android dependencies)
- `app/src/androidTest/` — Instrumented tests (require emulator/device)

### Unit tests

- `ForecastRepositoryTest` — repository logic against a `FakeWeatherDataSource`
- `SunriseWeatherDatasourceTest` — datasource against a stubbed Ktor mock engine
- `NowcastWeatherDatasourceTest` — datasource against a stubbed Ktor mock engine
- `KlartDatasourceTest` — backend integration against mock responses
- `LocationRepositoryTest` — geocoding repository
- `CoordinatesToDisplayStringTest` — pure formatting logic
- `MercatorCoordinateTest`, `ShaderLayerBridgeTest` — shader coordinate maths

`TestDataSourceModule` provides a Hilt module override that swaps in fakes for the data layer.

### Instrumented tests

Compose UI tests for the place search feature exercise the full Compose tree against the real navigation host.

### What we deliberately don't test

End-to-end network calls to MET and MeteoAlarm aren't covered by automated tests — they were validated manually via Yaak during development and during user testing in weeks 18–19. Adding contract tests would be the next step if the project continued.

## Extension points

For future maintainers, the most common extension paths are:

| Goal | What to change |
|---|---|
| Add a new weather widget | New package under `ui/widgets/weather/<name>/`, new entry in `Widget.kt` |
| Add a new data source (e.g. UV index) | New package under `data/<domain>/` following the existing repository + datasource + DTO pattern; new Hilt module |
| Add a new screen | New package under `ui/screens/<name>/`, register in `WidgetNavigation.kt` |
| Add a new language | New `values-<lang>/` directory with translated `strings.xml` |
| Change the colour palette | `ui/theme/` — `Color.kt` and the `WeatherTheme` variants |
| Add a new map layer | Extend `WmsLayer` enum in `data/map/`; the `buildUrlTemplate(time)` method centralises URL construction so the rest of the codebase doesn't need to know WMS details |