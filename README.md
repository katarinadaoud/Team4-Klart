# Team 4

> [!NOTE]  
> Commit messages should roughly follow the [conventional commits](https://www.conventionalcommits.org/en/v1.0.0/#summary) specification.
> 
> `(fix|feat|docs|chore|nit): <message>`

---

> [!TIP]
> There are example requests for all the APIs listed below in the team **Yaak Workspace** `docs/yaak`, which you can open using [Yaak](https://yaak.app).

### WMS ([Web Map Service](https://en.wikipedia.org/wiki/Web_Map_Service))
- [Victoria WMS](https://in2000.met.no/kart/victoria.html)

The easiest way to get a feel for the available data is to use a GIS application like [QGIS](https://qgis.org) *(I could not get it to run on windows, but ymmw)*. 
These are the steps you should follow to get the data from Victoria in QGIS:
1. Create a new project in QGIS
2. In the sidebar, scroll down and click on `XYZ Tiles`, then `OpenStreetMap` to add a base layer.
3. Open the [`Open Source Data Manager`](https://docs.qgis.org/3.40/en/docs/user_manual/managing_data_source/opening_data.html#the-browser-panel)
4. Select `WMS/WMTS` and click `New`
5. Set the name to `Victoria` and the URL to `https://public-victoria.met.no/wms?service=WMS`
6. Now you can browse the layers and add them to the map.<br/>*If you have issues viewing the data make sure the `Coordinate Reference System` is set to `EPSG:3857 - WGS 84 / Pseudo-Mercator`*

If you return to the file after a day and a layer is missing the data, right click it and make sure that in the `Temporal` tab `Fixed Time Range` is selected and that it is a current time (not in the past).

### Weather Alerts
- [Meteoalarm API](https://api.meteoalarm.org/edr/v1?f=html)
- [Interaktiv Kart](https://www.meteoalarm.org/en/live/)
- [Oasis CAP 1.2 Spec](https://docs.oasis-open.org/emergency/cap/v1.2/CAP-v1.2-os.html)

Both MetAlerts og Meteoalarm use [Oasis CAP 1.2](https://docs.oasis-open.org/emergency/cap/v1.2/CAP-v1.2-os.html) for their alert format and return the alert zones as GeoJSON.

MetAlerts includes the most important information about an alert directly in the response, while for Meteoalarm it has to be fetched separately from the CAP file.
<br/>

The following request can be used to get all active warnings for Norway from Meteoalarm:
- `datetime` is a filter for when an alert was posted **(required)**
- `active` is a filter for when an alert is active

```sh
curl -X GET 'https://api.meteogate.eu/warnings/collections/warnings/locations/NO?datetime=2026-03-09T00%3A00%3A00%2B02%3A00%2F2026-03-10T00%3A00%3A00%2B02%3A00&active=2026-03-09T00%3A00%3A00%2B02%3A00%2F2026-03-10T00%3A00%3A00%2B02%3A00&language=en-GB'
```

Norges vassdrags- og energiadvokat (NVE) also provides various warnings via their APIs *(with seperate endpoints for CAP/JSON response formats)*, so these could also be included when displaying the alert layer, however they do not provide a syndicated endpoint to fetch from all APIs at once.
- [Flomvarsling API](https://api.nve.no/doc/flomvarsling/)
- [Jordskredvarsling API](https://api.nve.no/doc/jordskredvarsling/)
- [Snøskredvarsling API](https://api.nve.no/doc/snoeskredvarsel/)

### Air Quality / UV Radiation
- [Miljødirektoratets API for luftmålinger](https://api-luftmalinger.miljodirektoratet.no/swagger/index.html)
- [NILO UVI Kart](https://uv.nilu.no/world)

NILU has APIs both for AQI and UVI *(shoutout @anderfm for finding them)*. Data from these APIs can be used both for locations forecasts and as a map layer (mainly UVI).


- UVI forecast for a list of locations
```sh
curl -X POST 'https://uv.nilu.no/api/forecast' \
  --header 'Content-Type: application/json' \
  --data '{
  "locations": [
    {
      "area": "Oslo",
      "latitude": 59.91694,
      "longitude": 10.77569
    }
  ]
}'
```

- Global UVI forecast *(Unsure about the format used, should follow up on it)*
```sh
curl -X GET 'https://uv.nilu.no/api/grid?forecasttype=1'
```

---

## Setting up API keys (secrets)

The project uses [secrets-gradle-plugin](https://github.com/google/secrets-gradle-plugin) to keep API keys out of Git.

### Step by step

1. **Open `local.properties`** in the project root directory.
   This file already exists (Android Studio creates it automatically with `sdk.dir`), and it is **gitignored** so it will never be pushed.

2. **Add your keys** at the bottom of the file:
   ```properties
   PROTOMAPS_API_KEY=your_key_here
   ```

3. **Sync the project** in Android Studio (`File → Sync Project with Gradle Files`, or click the elephant icon in the toolbar).

4. **Done!** The keys are now available in code via `BuildConfig`:
   ```kotlin
   BuildConfig.PROTOMAPS_API_KEY
   ```

### Adding a new secret

When you need to introduce a new API key to the project:

1. **Add a placeholder** to `local.defaults.properties` (this file is committed):
   ```properties
   NEW_API_KEY=YOUR_NEW_API_KEY_HERE
   ```
2. **Add the real value** to your own `local.properties`:
   ```properties
   NEW_API_KEY=actual_key_value
   ```
3. **Access it in code** via `BuildConfig.NEW_API_KEY`.
4. **Share the real key** with teammates so they can add it to their own `local.properties`.

> [!WARNING]
> Never commit real API keys to Git. If you accidentally do, notify the team immediately so the key can be rotated.
