type FeedResponse = {
  warnings: {
    uuid: string;
    alert: Alert;
  }[];
};

export type Alert = {
  identifier: string;
  sender: string;
  sent: string; // ISO Time with offset of local tz or zero (UTC)
  status: Status;
  msgType: MsgType;
  source?: string;
  scope: Scope;
  code?: string[];
  references?: string;
  incidents?: string;
  info: Info[];
};

type Info = {
  language?: string;
  category: Category[];
  event: string;
  responseType?: ResponseType[];
  urgency: Urgency;
  severity: Severity;
  certainty: Certainty;
  audience?: string;
  eventCode?: CapValue[];
  effective?: string; // ISO Time with offset of local tz or zero (UTC)
  onset?: string; // ISO Time with offset of local tz or zero (UTC)
  expires?: string; // ISO Time with offset of local tz or zero (UTC)
  senderName?: string;
  headline?: string;
  description?: string;
  instruction?: string;
  web?: string;
  contact?: string;
  parameter?: CapValue[];
  area?: Area[];
};

type CapValue = {
  valueName: string;
  value: string;
};

type Area = {
  areaDesc: string;
  polygon?: string[];
  circle?: string[];
  geocode?: CapValue[];
  altitude?: number;
  ceiling?: number;
};

type Status = "Actual" | "Exercise" | "System" | "Test" | "Draft";
type MsgType = "Alert" | "Update" | "Cancel" | "Ack" | "Error";
type Scope = "Public" | "Restricted" | "Private";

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

type ResponseType =
  | "Shelter"
  | "Evacuate"
  | "Prepare"
  | "Execute"
  | "Avoid"
  | "Monitor"
  | "Assess"
  | "AllClear"
  | "None";

type Urgency = "Immediate" | "Expected" | "Future" | "Past" | "Unknown";
type Severity = "Extreme" | "Severe" | "Moderate" | "Minor" | "Unknown";
type Certainty = "Observed" | "Likely" | "Possible" | "Unlikely" | "Unknown";
