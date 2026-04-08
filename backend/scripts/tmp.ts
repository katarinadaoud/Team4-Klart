import { Feature, MultiPolygon, Polygon } from "geojson";
import type { Alert } from "../src/services/alerts/providers/meteoalarm/types";
import invariant from "tiny-invariant";

type GeocodeProperties = {
  code: string;
  country: string;
  name: string;
  type: string;
};

type GeocodeLookup = {
  aliases: Record<string, Record<string, string>>;
  geocodes: Record<
    string,
    Record<string, Feature<Polygon | MultiPolygon, GeocodeProperties>>
  >;
};

const alertsText = await Bun.file("data/current.json").text();
const alerts = JSON.parse(alertsText) as Alert[];

const geocodeLookupText = await Bun.file("data/geocodes.json").text();
const geocodeLookup = JSON.parse(geocodeLookupText) as GeocodeLookup;

const areaTypes = {
  polygon: 0,
  geocode: 0,
  circle: 0,
};

const alertKeyFrequencies: Record<string, number> = {};

for (const alert of alerts) {
  for (const key of Object.keys(alert)) {
    alertKeyFrequencies[key] = (alertKeyFrequencies[key] ?? 0) + 1;
  }

  const info = alert.info[0];

  if (!info.area) {
    console.warn(`Skipping ${alert.identifier} due to missing area`);
    continue;
  }

  for (const area of info.area) {
    if (area.polygon) areaTypes.polygon++;
    if (area.geocode) {
      areaTypes.geocode++;

      for (const geocode of area.geocode) {
        const codeType = geocode.valueName;
        const code = geocode.value;

        const feature =
          geocodeLookup.geocodes["EMMA_ID"][
            codeType === "EMMA_ID"
              ? code
              : geocodeLookup.aliases[codeType][code]
          ];

        if (!feature) {
          console.log(`Lookup failed`, { codeType, code });
        }
      }
    }

    if (area.circle) {
      areaTypes.circle++;
      console.log(alert.identifier);
    }
  }
}

console.log();
console.log(`Total Alerts: ${alerts.length}`);
console.log("Area Types", areaTypes);
console.log("Alert Keys", alertKeyFrequencies);
