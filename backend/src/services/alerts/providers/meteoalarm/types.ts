// Based on the Meteoalarm CAP Profile
// https://gitlab.com/meteoalarm-pm-group/documents/-/raw/master/MeteoAlarm_CAP_Profile_v2.0.pdf

export type CapResponse = {
  identifier: string;
  sender: string; // Globally unique identifier for sender
  sent: string;
  status: CapStatus;
  msgType: CapMessageType;
  scope: CapScope;
  info: CapInfo[];
};

export type CapStatus = "Actual" | "Exercise" | "System" | "Test" | "Draft";

export type CapMessageType = "Alert" | "Update" | "Cancel" | "Ack" | "Error";

export type CapScope = "Public" | "Restricted" | "Private";

export type CapInfo = {
  language: string; // default "en-US"
  category: CapCategory[];
  event: string;
  urgency: CapUrgency;
  severity: CapSeverity;
  certainty: CapCertainty;
  responseType: CapResponseType[];
  eventCode: CapValue[];
  parameter: CapValue[];
  effective?: string;
  onset: string;
  expires: string;
  senderName: string;
  headline?: string;
  description?: string;
  instruction?: string;
  web?: string;
  contact?: string;
  area: CapArea[];
};

export type CapCategory =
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

export type CapUrgency =
  | "Immediate"
  | "Expected"
  | "Future"
  | "Past"
  | "Unknown";

export type CapSeverity =
  | "Extreme"
  | "Severe"
  | "Moderate"
  | "Minor"
  | "Unknown";

export type CapCertainty =
  | "Observed"
  | "Likely"
  | "Possible"
  | "Unlikely"
  | "Unknown";

export type CapResponseType =
  | "Shelter"
  | "Evacuate"
  | "Prepare"
  | "Execute"
  | "Avoid"
  | "Monitor"
  | "Assess"
  | "AllClear"
  | "None";

export interface CapValue {
  valueName: string;
  value: string;
}

export interface CapArea {
  areaDesc: string;
  altitude?: number;
  ceiling?: number;
  polygon: string[];
  circle: string[];
  geocode: CapValue[];
}
