import { id } from "@/utils";
import { Feature, Polygon, Position } from "geojson";
import invariant from "tiny-invariant";
import {
  Alert,
  AlertArea,
  AwarenessLevels,
  AwarenessType,
  AwarenessTypes,
  translatedAwarenessTypes,
  UniqueAreasMap,
} from "../../types";
import { CapAlert, CapValue, GeocodeLookup, Info } from "./types";

export function toAlert(
  alert: CapAlert,
  uniqueAreas: UniqueAreasMap,
  geocodeLookup: GeocodeLookup,
): Omit<Alert, "countryCode"> {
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
    sent: alert.sent,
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

    areas: getAreas(info, uniqueAreas, geocodeLookup),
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

// To resolve areas in an efficient manner we identify the unique
// areas used per alert by giving each geometry an ID. For geocodes
// it's the EMMA ID and polygons it's the poly-string. This way can
// store areas separately from alerts.
function getAreas(
  info: Info,
  uniqueAreas: UniqueAreasMap,
  geocodeLookup: GeocodeLookup,
): AlertArea[] {
  invariant(info.area, "Alerts with no area are not considered valid");

  return info.area.map((area) => {
    invariant(
      (area.circle ?? []).length === 0,
      "We do not support circle based areas",
    );

    const polygonIds = area.polygon
      ? polygonsToFeatures(area.polygon, uniqueAreas)
      : [];
    const emmaIds = area.geocode
      ? geocodesToEmma(area.geocode, uniqueAreas, geocodeLookup)
      : [];

    return {
      name: area.areaDesc,
      ids: [...emmaIds, ...polygonIds],
    };
  });
}

function polygonsToFeatures(
  polygonStrings: string[],
  uniqueAreas: UniqueAreasMap,
): string[] {
  const ids = [];

  invariant(
    polygonStrings.length > 0,
    "Has area of type polygon, but doesn't specify any polygons",
  );
  for (const polygon of polygonStrings) {
    const coordinates = polygon.split(" ").map(
      (pair) =>
        pair
          .split(",")
          .map((number) => {
            const num = Number.parseFloat(number);

            invariant(
              !Number.isNaN(num),
              "Expecting valid numbers as coordinates",
            );

            return num;
          })
          .toReversed() as Position,
    );

    if (!uniqueAreas.has(polygon)) {
      uniqueAreas.set(polygon, {
        key: id("poly"),
        feature: {
          type: "Feature",
          geometry: {
            type: "Polygon",
            coordinates: [coordinates],
          },
        } as Feature<Polygon>,
      });
    }

    ids.push(uniqueAreas.get(polygon)!.key);
  }

  return ids;
}

// Get the EMMA ID of all geocodes used
function geocodesToEmma(
  geocodes: CapValue[],
  uniqueAreas: UniqueAreasMap,
  geocodeLookup: GeocodeLookup,
): string[] {
  const ids = new Set<string>();

  for (const geocode of geocodes) {
    const codeType = geocode.valueName;
    const code = geocode.value;

    const alias = geocodeLookup.aliases[codeType]?.[code];
    const feature =
      geocodeLookup.geocodes["EMMA_ID"][codeType === "EMMA_ID" ? code : alias];

    invariant(
      feature,
      `Unknown geocode type or alias: ${JSON.stringify(geocode)}`,
    );
    const id = feature.properties.code;

    if (!uniqueAreas.has(id)) {
      uniqueAreas.set(id, {
        key: id,
        feature: feature,
      });
    }

    ids.add(id);
  }

  return Array.from(ids);
}

export async function loadGeocodeLookup(bucket: R2Bucket) {
  const object = await bucket.get("geocodes.json");
  invariant(object, "Failed to load geocode lookup");

  return object.json() as Promise<GeocodeLookup>;
}
