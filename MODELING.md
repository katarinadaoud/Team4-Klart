# Modeling

This document presents the system models for Klart: use case diagram, sequence diagrams, class diagrams, and a state diagram. All diagrams are written in [Mermaid](https://mermaid-js.github.io/) so they render directly on GitHub and remain version-controllable.

For each diagram, this document states why the diagram is included and what it is intended to communicate.

---

## 1. Use case diagram

**Why this diagram:** The use case diagram captures *what* a user can do with Klart at the highest level, independent of how it is implemented. It serves as the entry point for understanding the application's scope and as the anchor for the functional requirements documented in Oblig 3.

**What it shows:** The primary actor (the User) and the four core use cases derived from the chosen case (Case 4 — Kart til allmennheten), plus the actor representing each external weather data provider.

```mermaid
graph LR
    User((User))

    subgraph Klart
        UC1[View weather forecast<br/>for selected location]
        UC2[Search for a place]
        UC3[View hazard alerts<br/>on map and as widget]
        UC4[Animate weather data<br/>on the map over time]
        UC5[Customise theme,<br/>language, and units]
    end

    MET[(MET Norway<br/>Locationforecast,<br/>Nowcast, Victoria WMS)]
    MA[(MeteoAlarm)]
    PHOTON[(Photon / Komoot)]

    User --> UC1
    User --> UC2
    User --> UC3
    User --> UC4
    User --> UC5

    UC1 --> MET
    UC2 --> PHOTON
    UC3 --> MA
    UC4 --> MET
```

### Textual descriptions of the use cases

**UC1 — View weather forecast for selected location**
The user opens the app and is shown current conditions, an hour-by-hour forecast for the next 24 hours, and a 10-day forecast for the active location. The active location defaults to the device's GPS location if permission is granted, or to a manually selected place otherwise. Data is fetched from MET's Locationforecast and Nowcast APIs.

**UC2 — Search for a place**
The user opens the place search component (available from any screen) and types a place name. Suggestions are returned by Photon (Komoot's open-source geocoder built on OpenStreetMap data). Selecting a result updates the active location across the app — home screen, map, and alerts all reflect the new selection.

**UC3 — View hazard alerts**
The user sees active hazard alerts for the current location (as a home screen widget) and across Europe (on the alerts map). Alerts are aggregated from MeteoAlarm's JSON Feeds API by the Klart API backend, simplified, and cached. The user can tap an alert to see its full description.

**UC4 — Animate weather data on the map over time**
The user opens the map and selects a layer (temperature, precipitation, or wind). They use a timeline slider to scrub through the next 12 hours of forecast data. Precipitation is rendered via a custom OpenGL shader using pre-baked grayscale textures from the Klart API.

**UC5 — Customise theme, language, and units**
The user opens the profile screen and changes between light/dark mode, picks a weather theme override, switches language between the nine supported locales, or toggles temperature units (Celsius/Fahrenheit). Preferences are persisted via Jetpack DataStore.

---

## 2. Sequence diagrams

### 2.1 Sequence diagram — fetching the hourly forecast

**Why this diagram:** This is the most common path through the application — the user opens the app and immediately wants to see weather data. The diagram makes visible how the layered architecture (UI → Repository → Datasource) and the `Query<T>` retry abstraction collaborate.

**What it shows:** The asynchronous fetch initiated by the `HourlyForecastWidget`, the role of `ForecastRepository` as single source of truth, and the `Query<T>` retry behaviour on transient failures.

```mermaid
sequenceDiagram
    actor User
    participant HS as HomeScreen
    participant HFW as HourlyForecastWidget
    participant VM as HourlyForecastViewModel
    participant Repo as ForecastRepository
    participant Q as Query<T>
    participant DS as WeatherDatasource
    participant MET as MET API<br/>(IFI proxy)

    User->>HS: Opens app
    HS->>HFW: Compose with key "home-hourly"
    HFW->>VM: hiltViewModelScoped("home-hourly")
    VM->>Repo: getHourlyForecast(coordinates)
    Repo->>Q: new Query { datasource.fetch(...) }

    Q->>DS: suspend fetch(coordinates)
    DS->>MET: GET /locationforecast/2.0/complete
    MET-->>DS: 200 OK + JSON

    alt success
        DS-->>Q: ForecastResponseDto
        Q->>Q: state = Success(data)
    else transient failure
        DS-->>Q: IOException
        Q->>Q: state = Loading, backoff 1s
        Q->>DS: retry fetch(coordinates)
        DS->>MET: GET /locationforecast/2.0/complete
        MET-->>DS: 200 OK + JSON
        DS-->>Q: ForecastResponseDto
        Q->>Q: state = Success(data)
    end

    Q-->>Repo: StateFlow<QueryState<...>>
    Repo-->>VM: Mapped Flow<HourlyForecastUiState>
    VM-->>HFW: collectAsStateWithLifecycle
    HFW-->>User: Renders 24-hour timeline
```

### 2.2 Sequence diagram — loading hazard alerts via the Klart API

**Why this diagram:** Hazard alerts have the most complex external integration in the project — direct calls to MeteoAlarm's APIs were impractical (see report section 4.5), so we built a backend. This diagram shows where the boundary between app and backend sits and what each side is responsible for.

**What it shows:** The simplification that the Klart API provides: the app makes a single request and receives pre-processed, deduplicated alerts with their geographic polygons inlined.

```mermaid
sequenceDiagram
    actor User
    participant AS as AlertsScreen
    participant VM as AlertsViewModel
    participant Repo as AlertsRepository
    participant KD as KlartDatasource
    participant Klart as Klart API<br/>(Cloudflare Worker)
    participant R2 as R2 Object Store
    participant Cron as Background job<br/>(every 5 min)
    participant MA as MeteoAlarm<br/>JSON Feeds

    Note over Cron,MA: Background — runs independently of user
    Cron->>MA: GET feed per country (~37)
    MA-->>Cron: CAP-formatted alerts
    Cron->>Cron: Normalise, deduplicate polygons,<br/>resolve EMMA IDs
    Cron->>R2: Upload aggregated JSON

    Note over User,Klart: User flow
    User->>AS: Opens alerts screen
    AS->>VM: composition
    VM->>Repo: getAggregatedAlerts()
    Repo->>KD: fetchAlerts()
    KD->>Klart: GET /v1/alerts/aggregated
    Klart->>R2: read aggregated.json (cached)
    R2-->>Klart: alerts payload
    Klart-->>KD: 200 OK + JSON
    KD-->>Repo: AlertsDto
    Repo-->>VM: List<Alert> (domain model)
    VM-->>AS: AlertsUiState.Loaded(alerts)
    AS-->>User: Map with alert polygons rendered
```

---

## 3. Class diagrams

### 3.1 Class diagram — the widget framework

**Why this diagram:** The widget framework is the most distinctive architectural choice in the project and the one with the highest impact on maintainability. This diagram makes explicit how new widgets plug in without touching existing code.

**What it shows:** The `Widget` enum as the registry, the contract every concrete widget composable follows, and the relationship between a widget, its ViewModel (scoped per key), and its visual chrome (`WidgetFrame`).

```mermaid
classDiagram
    class Widget {
        <<enumeration>>
        +HOURLY_FORECAST
        +TEN_DAY_FORECAST
        +ALERTS
        +WIND_MAP
        +PRECIPITATION_MAP
        +PRECIPITATION_NOWCAST
        +displayNameRes: Int
        +size: WidgetSize
        +category: WidgetCategory
        +content: (Modifier, String) -> Unit
    }

    class WidgetSize {
        <<enumeration>>
        +SMALL
        +WIDE
        +LARGE
    }

    class WidgetCategory {
        <<enumeration>>
        +WEATHER
    }

    class WidgetFrame {
        +content: Composable
        +onClick: (() -> Unit)?
    }

    class HourlyForecastWidget {
        +modifier: Modifier
        +key: String
    }

    class HourlyForecastViewModel {
        -forecastRepository: ForecastRepository
        -locationRepository: LocationRepository
        +uiState: StateFlow~UiState~
    }

    class TenDayForecastWidget {
        +modifier: Modifier
        +key: String
    }

    class TenDayForecastViewModel {
        +uiState: StateFlow~UiState~
    }

    class AlertsWidget {
        +modifier: Modifier
        +key: String
    }

    class AlertsWidgetViewModel {
        +uiState: StateFlow~UiState~
    }

    Widget --> WidgetSize
    Widget --> WidgetCategory
    Widget ..> HourlyForecastWidget : registers
    Widget ..> TenDayForecastWidget : registers
    Widget ..> AlertsWidget : registers

    HourlyForecastWidget --> WidgetFrame : wraps content in
    HourlyForecastWidget --> HourlyForecastViewModel : hiltViewModelScoped(key)
    TenDayForecastWidget --> WidgetFrame
    TenDayForecastWidget --> TenDayForecastViewModel
    AlertsWidget --> WidgetFrame
    AlertsWidget --> AlertsWidgetViewModel
```

### 3.2 Class diagram — the weather data layer

**Why this diagram:** The data layer demonstrates how single source of truth, dependency injection, and DTO/model separation play out concretely. It is the template every other data domain (alerts, location) follows.

**What it shows:** The flow from raw wire data (DTOs) through the datasource and repository into UI-facing domain models, and the `Query<T>` wrapper that makes async state explicit.

```mermaid
classDiagram
    class ForecastRepository {
        -datasource: WeatherDatasource
        -scope: CoroutineScope
        +getHourlyForecast(coords) Flow~QueryState~
        +getTenDayForecast(coords) Flow~QueryState~
    }

    class WeatherDatasource {
        -client: HttpClient
        +fetchForecast(coords) ForecastResponseDto
        +fetchNowcast(coords) NowcastResponseDto
        +fetchSunrise(coords, date) SunriseResponseDto
    }

    class ForecastResponseDto {
        +properties: PropertiesDto
        +geometry: GeometryDto
    }

    class HourlyForecast {
        +entries: List~HourlyEntry~
    }

    class HourlyEntry {
        +time: Instant
        +temperature: Double
        +windSpeed: Double
        +windDirection: Double
        +precipitation: Double
        +symbolCode: String
    }

    class ForecastMapper {
        +toDomain(dto) HourlyForecast
    }

    class Query~T~ {
        -function: suspend () -> T
        -scope: CoroutineScope
        +state: StateFlow~QueryState~
        +isFetching: StateFlow~Boolean~
        +refetch()
    }

    class QueryState~T~ {
        <<sealed>>
    }

    class Success~T~ {
        +data: T
    }

    class Error {
        +exception: Throwable
    }

    class Loading

    ForecastRepository --> WeatherDatasource : injected
    ForecastRepository ..> Query : creates
    ForecastRepository --> ForecastMapper : uses
    WeatherDatasource ..> ForecastResponseDto : returns
    ForecastMapper ..> ForecastResponseDto : reads
    ForecastMapper ..> HourlyForecast : produces
    HourlyForecast --> HourlyEntry : contains
    Query --> QueryState
    QueryState <|-- Success
    QueryState <|-- Error
    QueryState <|-- Loading
```

---

## 4. State diagram — the map timeline scrubber

**Why this diagram:** The map's timeline scrubber is the most interactive part of the UI and the part where state transitions are easy to get wrong. Explicit state modelling helped during implementation and serves as documentation for anyone modifying the playback behaviour.

**What it shows:** The four states the scrubber can be in and the events that move between them. `MapScreenViewModel` owns this state machine; the `TimelineScrubber` composable is stateless and dispatches events.

```mermaid
stateDiagram-v2
    [*] --> Idle

    Idle --> Playing : togglePlayback()
    Playing --> Paused : togglePlayback()
    Paused --> Playing : togglePlayback()

    Playing --> Seeking : seekTo(index)
    Paused --> Seeking : seekTo(index)
    Idle --> Seeking : seekTo(index)

    Seeking --> Paused : seek complete<br/>(scrubber released)

    Playing --> Playing : tick<br/>(increment timeIndex)

    state Playing {
        [*] --> AdvancingFrame
        AdvancingFrame --> AdvancingFrame : timer fires
    }

    note right of Playing
        Timer advances currentTimeIndex
        once per playback interval.
        When timeIndex hits final hour (11),
        it wraps to 0.
    end note

    note right of Seeking
        User is dragging the slider.
        Shader interpolates to the
        seek target each frame.
        Auto-pauses playback on release.
    end note
```

---

## Summary of modeling choices

| Diagram | Captures | Audience |
|---|---|---|
| Use case | What the user can do | Anyone — entry point to understand scope |
| Sequence (forecast) | Happy-path + retry through the layered architecture | Developers learning the codebase |
| Sequence (alerts) | App/backend boundary and responsibility split | Backend maintainers |
| Class (widgets) | Extension contract for new widgets | Anyone adding a widget |
| Class (data layer) | Template for adding a new data domain | Anyone adding an API integration |
| State (scrubber) | Playback state machine | Anyone modifying the map timeline |

We have deliberately not included an activity diagram in addition to the state diagram — for this codebase, state transitions tell the story that activity flows would, and adding a parallel activity diagram would duplicate content without adding clarity. The state diagram is the diagram that earned its keep during development.