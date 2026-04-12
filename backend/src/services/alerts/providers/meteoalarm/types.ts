import { Feature, MultiPolygon, Polygon } from "geojson";
import {
  Alert,
  Category,
  Certainty,
  ResponseType,
  Severity,
  Urgency,
} from "../../types";

export type FeedResponse = {
  warnings: {
    uuid: string;
    alert: CapAlert;
  }[];
};

export type CapAlert = {
  code?: string[];
  identifier: string;
  sender: string;
  sent: string; // ISO Time with offset of local tz or zero (UTC)

  status: Status;
  msgType: MsgType;
  scope: Scope;
  references?: string;

  info: Info[];
};

export type Info = {
  language: string;
  category: Category[];
  event: string;

  onset: string; // ISO Time with offset of local tz or zero (UTC)
  expires?: string; // ISO Time with offset of local tz or zero (UTC)
  effective?: string; // ISO Time with offset of local tz or zero (UTC)

  urgency: Urgency;
  severity: Severity;
  certainty: Certainty;
  responseType?: ResponseType[];

  // https://docs.oasis-open.org/emergency/etl/v1.0/etl-v1.0.html
  eventCode?: CapValue[];
  parameter: CapValue[];

  senderName: string;
  headline?: string;
  description?: string;
  instruction?: string;
  web?: string;
  contact?: string;

  area?: Area[];
};

export type CapValue = {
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

type GeocodeProperties = {
  code: string;
  country: string;
  name: string;
  type: string;
};

export type GeocodeLookup = {
  aliases: Record<string, Record<string, string>>;
  geocodes: Record<
    string,
    Record<string, Feature<Polygon | MultiPolygon, GeocodeProperties>>
  >;
};
