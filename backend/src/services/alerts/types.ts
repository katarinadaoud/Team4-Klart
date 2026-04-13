import { z } from "zod";
import { Env } from "@/index";
import { UTCDate } from "@date-fns/utc";
import { Feature, MultiPolygon, Polygon } from "geojson";

export type GetAlertsOptions = {
  date: UTCDate;
  ctx: {
    bindings: Env["Bindings"];
    executionCtx: ExecutionContext;
  };
};

export type UniqueAreasMap = Map<string, UniqueArea>;

type UniqueArea = {
  key: string;
  feature: Feature<Polygon | MultiPolygon>;
};

export type NamedProperty = {
  name: string;
  displayName: string;
};

export const AwarenessLevelSchema = z.enum([
  "Minor",
  "Moderate",
  "Severe",
  "Extreme",
]);

export const AwarenessTypeSchema = z.enum([
  "Wind",
  "SnowIce",
  "Thunderstorm",
  "Fog",
  "HighTemperature",
  "LowTemperature",
  "CoastalEvent",
  "ForestFire",
  "Avalanches",
  "Rain",
  "Flooding",
  "RainFlood",
  "MarineHazard",
  "Drought",
]);

const CategorySchema = z.enum([
  "Geo",
  "Met",
  "Safety",
  "Security",
  "Rescue",
  "Fire",
  "Health",
  "Env",
  "Transport",
  "Infra",
  "CBRNE",
  "Other",
]);

const UrgencySchema = z.enum([
  "Immediate",
  "Expected",
  "Future",
  "Past",
  "Unknown",
]);

const SeveritySchema = z.enum([
  "Extreme",
  "Severe",
  "Moderate",
  "Minor",
  "Unknown",
]);

const CertaintySchema = z.enum([
  "Observed",
  "Likely",
  "Possible",
  "Unlikely",
  "Unknown",
]);

const ResponseTypeSchema = z.enum([
  "Shelter",
  "Evacuate",
  "Prepare",
  "Execute",
  "Avoid",
  "Monitor",
  "Assess",
  "AllClear",
  "None",
]);

const AlertAreaSchema = z
  .object({
    name: z.string(),
    ids: z.array(z.string()),
  })
  .describe("An alert area with a human friendly name and a list of IDs")
  .meta({
    ref: "AlertArea",
  });

const AlertSchema = z
  .object({
    code: z.array(z.string()),
    identifier: z.string(),
    category: z.array(CategorySchema),
    sender: z.string(),
    sent: z.string(),
    references: z.string().nullable(),

    valid: z.object({
      from: z.string(),
      to: z.string().nullable(),
    }),

    title: z.object({
      short: z.string(),
      long: z.string().nullable(),
    }),

    urgency: UrgencySchema,
    severity: SeveritySchema,
    certainty: CertaintySchema,
    responseType: z.array(ResponseTypeSchema),

    countryCode: z.string(),
    type: AwarenessTypeSchema,
    level: AwarenessLevelSchema,
    impacts: z.array(z.string()),

    senderName: z.string(),
    description: z.string().nullable(),
    instruction: z.string().nullable(),
    web: z.string().nullable(),
    contact: z.string().nullable(),

    areas: z.array(AlertAreaSchema),
  })
  .meta({
    ref: "Alert",
  });

export const AlertsSchema = z
  .object({
    alerts: z.array(AlertSchema).describe("A list of weather alerts"),
    areas: z
      .object({
        "<id>": z.literal("Feature<Polygon | MultiPolygon>"),
      })
      .describe(
        "An object containing the GeoJSON features for the IDs. The key is the `id` used in an `AlertArea` and the value is a GeoJSON feature that is either a `Polygon` or a `MultiPolygon`.",
      ),
  })
  .describe("A list of alerts and their geometries")
  .meta({
    ref: "Alerts",
  });

export type Alert = z.infer<typeof AlertSchema>;
export type AlertArea = z.infer<typeof AlertAreaSchema>;

// Since we have a fake dummy object for `areas` we need to fix the type
export type Alerts = Omit<z.infer<typeof AlertsSchema>, "areas"> & {
  areas: Record<string, Feature<Polygon | MultiPolygon>>;
};

export type AwarenessLevel = z.infer<typeof AwarenessLevelSchema>;
export type AwarenessType = z.infer<typeof AwarenessTypeSchema>;
export type Category = z.infer<typeof CategorySchema>;
export type Urgency = z.infer<typeof UrgencySchema>;
export type Severity = z.infer<typeof SeveritySchema>;
export type Certainty = z.infer<typeof CertaintySchema>;
export type ResponseType = z.infer<typeof ResponseTypeSchema>;

export const AwarenessLevels = AwarenessLevelSchema.options;
export const AwarenessTypes = AwarenessTypeSchema.options;

export const translatedAwarenessTypes: Record<
  string,
  Record<AwarenessType, string>
> = {
  en: {
    Wind: "Wind",
    SnowIce: "Snow or Ice",
    Thunderstorm: "Thunderstorm",
    Fog: "Fog",
    HighTemperature: "High Temperature",
    LowTemperature: "Low Temperature",
    CoastalEvent: "Coastal Event",
    ForestFire: "Forest Fire",
    Avalanches: "Avalanches",
    Rain: "Rain",
    Flooding: "Flooding",
    RainFlood: "Rain Flood",
    MarineHazard: "Marine Hazard",
    Drought: "Drought",
  },
  no: {
    Wind: "Vind",
    SnowIce: "Snø eller is",
    Thunderstorm: "Tordenvær",
    Fog: "Tåke",
    HighTemperature: "Høy temperatur",
    LowTemperature: "Lav temperatur",
    CoastalEvent: "Kysthendelse",
    ForestFire: "Skogbrann",
    Avalanches: "Snøskred",
    Rain: "Regn",
    Flooding: "Flom",
    RainFlood: "Regnflom",
    MarineHazard: "Maritim fare",
    Drought: "Tørke",
  },
};
