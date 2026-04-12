import { Env } from "@/index";
import { UTCDate } from "@date-fns/utc";
import { Feature, FeatureCollection, MultiPolygon, Polygon } from "geojson";

export type GetAlertsOptions = {
  date: UTCDate;
  ctx: {
    bindings: Env["Bindings"];
    executionCtx: ExecutionContext;
  };
};

export type Alerts = {
  alerts: Alert[];
  areas: Record<string, Feature<Polygon | MultiPolygon>>;
};

export type UniqueAreasMap = Map<string, UniqueArea>;

type UniqueArea = {
  key: string;
  feature: Feature<Polygon | MultiPolygon>;
};

export type Alert = {
  code: string[];
  identifier: string;
  category: Category[];
  sender: string;
  sent: string;
  references: string | null;

  valid: {
    from: string;
    to: string | null;
  };

  title: {
    short: string;
    long: string | null;
  };

  urgency: Urgency;
  severity: Severity;
  certainty: Certainty;
  responseType: ResponseType[];

  countryCode: string;
  type: AwarenessType;
  level: AwarenessLevel;
  impacts: string[];

  senderName: string;
  description: string | null;
  instruction: string | null;
  web: string | null;
  contact: string | null;

  areas: AlertArea[];
};

export type AlertArea = {
  name: string;
  ids: string[];
};

export type NamedProperty = {
  name: string;
  displayName: string;
};

export const AwarenessLevels = [
  "Minor",
  "Moderate",
  "Severe",
  "Extreme",
] as const;

export type AwarenessLevel = (typeof AwarenessLevels)[number];

export const AwarenessTypes = [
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
] as const;

export type AwarenessType = (typeof AwarenessTypes)[number];

export type Category =
  | "Geo"
  | "Met"
  | "Safety"
  | "Security"
  | "Rescue"
  | "Fire"
  | "Health"
  | "Env"
  | "Transport"
  | "Infra"
  | "CBRNE"
  | "Other";
export type Urgency = "Immediate" | "Expected" | "Future" | "Past" | "Unknown";
export type Severity = "Extreme" | "Severe" | "Moderate" | "Minor" | "Unknown";
export type Certainty =
  | "Observed"
  | "Likely"
  | "Possible"
  | "Unlikely"
  | "Unknown";
export type ResponseType =
  | "Shelter"
  | "Evacuate"
  | "Prepare"
  | "Execute"
  | "Avoid"
  | "Monitor"
  | "Assess"
  | "AllClear"
  | "None";

export const translatedAwarenessTypes = {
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
