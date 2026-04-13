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
  .describe(
    "Active areas for the alert. The IDs inside `ids` can be looked up in `areas` to get the GeoJSON features.",
  )
  .meta({
    ref: "AlertArea",
  });

const AlertSchema = z
  .object({
    code: z
      .array(z.string())
      .describe(
        "MeteoAlarm CAP profile version. Empty means `v1.2`, if present it has the following format: `MCP:vN.N`",
      ),
    identifier: z.string(),
    category: z.array(CategorySchema),
    sender: z.string(),
    sent: z.iso.datetime(),
    references: z
      .string()
      .nullable()
      .describe(
        "The group listing identifying earlier message(s) referenced by the alert message.",
      ),

    valid: z.object({
      from: z.iso.datetime(),
      to: z.iso
        .datetime()
        .nullable()
        .describe(
          "Until `v2.0` becomes the minimum CAP profile version for MeteoAlarm, an alert doesn't necessarily have to have a clearly defined end time.",
        ),
    }),

    title: z.object({
      short: z
        .string()
        .describe(
          "A shorter version of the alert title, usually the weather phenomenon that caused the alert.",
        ),
      long: z
        .string()
        .nullable()
        .describe(
          "The alert title as set by the issuing authority. Usually quite long.",
        ),
    }),

    urgency: UrgencySchema,
    severity: SeveritySchema,
    certainty: CertaintySchema,
    responseType: z.array(ResponseTypeSchema),

    countryCode: z.string().describe("ISO 3166-1 alpha-2 code"),
    type: AwarenessTypeSchema,
    level: AwarenessLevelSchema,
    impacts: z
      .array(z.string())
      .describe(
        "A list of the expected impacts of the subject event of the alert message",
      ),

    senderName: z.string(),
    description: z.string().nullable(),
    instruction: z.string().nullable(),
    web: z
      .string()
      .nullable()
      .describe(
        "Absolute URI with additional information about this alert from the issuing authority.",
      ),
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
      .record(z.string(), z.any())
      .describe(
        "A Record<string, Feature<Polygon | MultiPolygon>> containing all areas",
      ),
  })
  .describe("A list of alerts and their geometries")
  .meta({
    ref: "Alerts",
  });

export type Alert = z.infer<typeof AlertSchema>;
export type AlertArea = z.infer<typeof AlertAreaSchema>;

// Provide a stricter type for areas as the schema is only Record<string, any>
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
