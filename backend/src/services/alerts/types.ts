import { type Interval } from "date-fns";
import { Feature, Polygon } from "geojson";

// TODO: Unify this file as much as possible with MeteoAlarm types.ts
export type Alert = {
  id: string;
  countryCode: string;
  sender: string;
  sent: string;
  effective: Timespan;

  type: AwarenessType;
  level: AwarenessLevel;
  categories: Category[];

  title: string;
  description: string | null;
  instructions: string | null;
  impacts: string[];
  link: string | null;

  area: Feature;
  areaNames: string[];
};

export type NamedProperty = {
  name: string;
  displayName: string;
};

type Category =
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

export const AwarenessLevels = {
  1: { name: "minor", displayName: "Minor" },
  2: { name: "moderate", displayName: "Moderate" },
  3: { name: "severe", displayName: "Severe" },
  4: { name: "extreme", displayName: "Extreme" },
} as const satisfies Record<number, NamedProperty>;

export type AwarenessLevel =
  (typeof AwarenessLevels)[keyof typeof AwarenessLevels]["name"];

export const AwarenessTypes = {
  1: { name: "Wind", displayName: "Wind" },
  2: { name: "SnowIce", displayName: "Snow or Ice" },
  3: { name: "Thunderstorm", displayName: "Thunderstorm" },
  4: { name: "Fog", displayName: "Fog" },
  5: { name: "HighTemperature", displayName: "High Temperature" },
  6: { name: "LowTemperature", displayName: "Low Temperature" },
  7: { name: "CoastalEvent", displayName: "Coastal Event" },
  8: { name: "ForestFire", displayName: "Forest Fire" },
  9: { name: "Avalanches", displayName: "Avalanches" },
  10: { name: "Rain", displayName: "Rain" },
  11: { name: "Flooding", displayName: "Flooding" },
  12: { name: "RainFlood", displayName: "Rain Flood" },
  13: { name: "MarineHazard", displayName: "Marine Hazard" },
  14: { name: "Drought", displayName: "Drought" },
} as const satisfies Record<number, NamedProperty>;

export type AwarenessType =
  (typeof AwarenessTypes)[keyof typeof AwarenessTypes]["name"];

export type Timespan = {
  from: string;
  to: string;
};

export type GetAlertsOptions = {
  active: Interval;
};

export type AlertProvider = {
  getAlerts(options: GetAlertsOptions): Promise<Alert[]>;
};
