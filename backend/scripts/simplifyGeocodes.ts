import {
  Feature,
  FeatureCollection,
  MultiPolygon,
  Point,
  Polygon,
  Position,
} from "geojson";

type GeocodeProperties = {
  code: string;
  country: string;
  name: string;
  type: string;
};

const file = await Bun.file("data/MeteoAlarm_Geocodes_2026_02_20.json").text();
const geocodeCollection = JSON.parse(file) as FeatureCollection<
  Polygon | MultiPolygon,
  GeocodeProperties
>;

const roundedCollection = geocodeCollection.features.map((feature) => {
  if (feature.geometry.type === "Polygon") {
    return {
      ...feature,
      geometry: {
        type: "Polygon",
        coordinates: roundPolygon(feature.geometry.coordinates),
      },
    } as Feature<Polygon, GeocodeProperties>;
  }

  if (feature.geometry.type === "MultiPolygon") {
    return {
      ...feature,
      geometry: {
        type: "MultiPolygon",
        coordinates: feature.geometry.coordinates.map((polygon) =>
          roundPolygon(polygon),
        ),
      },
    } as Feature<MultiPolygon, GeocodeProperties>;
  }

  return feature;
});

// TODO: Store as a lookup optimized data structure with an additional
//       lookup object for alias -> EMMA
const aliasesCsv = await Bun.file("data/geocodes-aliases.csv").text();
const aliases = aliasesCsv
  .split("\n")
  .map((line) => line.split(","))
  .slice(1);

const aliasLookup: Record<string, Record<string, string>> = {};
for (const alias of aliases) {
  const [code, aliasCode, aliasType] = alias;

  if (!(aliasType in aliasLookup)) {
    aliasLookup[aliasType] = {};
  }

  aliasLookup[aliasType][aliasCode] = code;
}

const geocodeLookup: Record<
  string,
  Record<string, Feature<Polygon | MultiPolygon, GeocodeProperties>>
> = {};

for (const feature of roundedCollection) {
  if (!(feature.properties.type in geocodeLookup)) {
    geocodeLookup[feature.properties.type] = {};
  }

  geocodeLookup[feature.properties.type][feature.properties.code] = feature;
}

await Bun.file("data/geocodes.json").write(
  JSON.stringify({
    aliases: aliasLookup,
    geocodes: geocodeLookup,
  }),
);

function roundToDigits(number: number, digits: number) {
  const factor = Math.pow(10, digits);
  return Math.round(number * factor) / factor;
}

function roundPolygon(polygon: Position[][]) {
  return polygon.map((ring) =>
    ring.map((position) =>
      position.map((coordinate) => roundToDigits(coordinate, 6)),
    ),
  );
}
