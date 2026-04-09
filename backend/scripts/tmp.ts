import { Feature, MultiPolygon, Polygon, Position } from "geojson";
import type {
  CapAlert,
  CapValue,
  Info,
} from "../src/services/alerts/providers/meteoalarm/types";
import invariant from "tiny-invariant";
import {
  Alert,
  AlertArea,
  AwarenessLevels,
  AwarenessType,
  AwarenessTypes,
  translatedAwarenessTypes,
} from "@/services/alerts/types";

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
const alerts = JSON.parse(alertsText) as CapAlert[];

const geocodeLookupText = await Bun.file("data/geocodes.json").text();
const geocodeLookup = JSON.parse(geocodeLookupText) as GeocodeLookup;

const stats = {
  success: 0,
  fail: 0,
};
for (const alert of alerts) {
  try {
    const x = toAlert(alert);
    stats.success++;
  } catch (e) {
    console.error(e);
    stats.fail++;
  }
}

console.log();
console.log(`Total Alerts: ${alerts.length}`);
console.log("Stats", stats);

// For now API callers cannot select the language. We deliver all alerts in english except Norwegian ones.
// Such is life.
function toAlert(alert: CapAlert): Omit<Alert, "countryCode"> {
  const info = getInfoByLanguage("no", alert) ?? getInfoByLanguage("en", alert);
  invariant(info, "At minimum information must be provided in english");

  const awarenessType = fromIndexed(
    getFirstOfParamOrThrow("awareness_type", info),
    AwarenessTypes,
  );

  return {
    code: alert.code ?? [],
    identifier: alert.identifier,
    category: info.category,
    sender: alert.sender,
    senderName: info.senderName,
    sent: alert.sender,
    references: alert.references ?? null,

    valid: {
      from: info.onset,
      to: info.expires ?? null,
    },

    title: {
      short: getShortTitle({ type: awarenessType, info: info }),
      long: info.headline ?? null,
    },

    urgency: info.urgency,
    severity: info.severity,
    certainty: info.certainty,
    responseType: info.responseType ?? [],

    type: awarenessType,
    level: fromIndexed(
      getFirstOfParamOrThrow("awareness_level", info),
      AwarenessLevels,
    ),
    impacts: getParameter("impacts", info),

    description: info.description ?? null,
    instruction: info.instruction ?? null,
    web: info.web ?? null,
    contact: info.contact ?? null,

    areas: getAreas(info),
  };
}

function getParameter(name: string, info: Info): string[] {
  return info.parameter
    .filter((param) => param.valueName === name)
    .map((param) => param.value);
}

function getFirstOfParamOrThrow(name: string, info: Info): string {
  const param = getParameter(name, info)[0];
  invariant(param, `Parameter ${name} not present`);

  return param;
}

function fromIndexed<const T extends readonly string[]>(
  input: string,
  values: T,
): T[number] {
  const index = Number.parseInt(input.split(";")[0]);

  if (Number.isNaN(index)) {
    throw new Error(`Failed to extract index from input: ${input}`);
  }

  const value = values[index - 1];

  if (!value) {
    throw new Error(`Invalid index ${index} for values: ${values}`);
  }

  return value;
}

function getShortTitle({ type, info }: { type: AwarenessType; info: Info }) {
  const eventAwarenessName = getParameter("eventAwarenessName", info);
  if (eventAwarenessName.length > 0) {
    return eventAwarenessName[0];
  }

  const langKey = info.language.startsWith("no-") ? "no" : "en";
  return translatedAwarenessTypes[langKey][type];
}

function getInfoByLanguage(language: string, alert: CapAlert): Info | null {
  const info = alert.info.find((info) => info.language.startsWith(language));
  return info ?? null;
}

function getAreas(info: Info): AlertArea[] {
  invariant(info.area, "Alerts with no area are not considered valid");

  return info.area.map((area) => {
    invariant(
      (area.circle ?? []).length === 0,
      "We do not support circle based areas",
    );

    const polygons = area.polygon ? polygonsToFeatures(area.polygon) : [];
    const geocodes = area.geocode ? geocodesToFeatures(area.geocode) : [];

    return {
      name: area.areaDesc,
      featureCollection: {
        type: "FeatureCollection",
        features: [...polygons, ...geocodes],
      },
    };
  });
}

function polygonsToFeatures(polygonStrings: string[]): Feature<Polygon>[] {
  const polygonCoordinates: Position[][] = [];

  invariant(
    polygonStrings.length > 0,
    "Has area of type polygon, but doesn't specify any polygons",
  );
  for (const polygon of polygonStrings) {
    const coordinates = polygon.split(" ").map(
      (pair) =>
        pair.split(",").map((number) => {
          const num = Number.parseFloat(number);

          invariant(
            !Number.isNaN(num),
            "Expecting valid numbers as coordinates",
          );

          return num;
        }) as Position,
    );

    polygonCoordinates.push(coordinates);
  }

  return polygonCoordinates.map(
    (polygon) =>
      ({
        type: "Feature",
        geometry: {
          type: "Polygon",
          coordinates: [polygon],
        },
      }) as Feature<Polygon>,
  );
}

// TODO: Make sure that for alerts where geocodes are specified in multiple formats
//       the geocodes actually refer to seperate areas, otherwise only parse one type.
function geocodesToFeatures(
  geocodes: CapValue[],
): Feature<Polygon | MultiPolygon>[] {
  return geocodes.map((geocode) => {
    const codeType = geocode.valueName;
    const code = geocode.value;

    const feature =
      geocodeLookup.geocodes["EMMA_ID"][
        codeType === "EMMA_ID" ? code : geocodeLookup.aliases[codeType][code]
      ];

    invariant(feature, `Failed to look up geocode: ${geocode}`);

    return {
      type: "Feature",
      geometry: {
        type: feature.geometry.type,
        coordinates: feature.geometry.coordinates,
      },
    };
  }) as Feature<Polygon | MultiPolygon>[];
}
