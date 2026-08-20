# Team 4
Team project developed by **Aron Laszlo Buzinkay**, **Anders Fjeld Meyer**, **Christian Brandsnes**, **Liang Lia**, and **Katarina Briså Daoud** as part of IN2000 at the University of Oslo.

*Note: This repo was migrated from a private UiO instance — GitHub's automatic "Contributors" list doesn't reflect everyone who worked on this project.*

> [!NOTE]  
> Commit messages should roughly follow the [conventional commits](https://www.conventionalcommits.org/en/v1.0.0/#summary) specification.
>
> `(fix|feat|docs|chore|nit): <message>`

---

## Running the app

### Prerequisites
- `JDK 17` or newer
- Android `SDK 36` installed (project `compileSdk`)

### Setup

1. Clone the repository:
   ```sh
   git clone git@github.uio.no:IN2000-V26/team-4.git
   ```
2. Open the project in Android Studio
3. Add API keys to `local.properties` in the project root (see [Setting up API keys](#setting-up-api-keys) below).
4. Sync Gradle (`File → Sync Project with Gradle Files`).
6. Run the `app` configuration.

### Running the backend

By default the app talks to our hosted Klart API at [`https://api.klrt.no/`](https://api.klrt.no/docs). The backend service does not need to be run locally to use the app. To run the backend yourself, see [`backend/README.md`](backend/README.md).

## Setting up API keys

The project uses [secrets-gradle-plugin](https://github.com/google/secrets-gradle-plugin) to keep API keys out of Git.

1. Open `local.properties` in the project root.
2. Add your keys at the bottom of the file:
   ```properties
   PROTOMAPS_API_KEY=your_key_here
   ```
3. Sync the project in Android Studio.
4. The keys are now available in code via `BuildConfig`:
   ```kotlin
   BuildConfig.PROTOMAPS_API_KEY
   ```

To add a new secret, declare a placeholder in `local.defaults.properties` (committed), add the real value to `local.properties` (not committed), and reference it via `BuildConfig.NEW_API_KEY` in code.

> [!TIP]
> There are example requests for all the APIs listed below in the team **Yaak Workspace** `docs/yaak`, which you can open using [Yaak](https://yaak.app).

## Project structure

```
app/             Android application module
backend/         TypeScript backend (Cloudflare Workers)
docs/yaak/       API request examples (Yaak workspace)
gradle/          Gradle wrapper and version catalog
```

For developer-facing architecture documentation, see [ARCHITECTURE.md](ARCHITECTURE.md). For models and diagrams, see [MODELING.md](MODELING.md).
