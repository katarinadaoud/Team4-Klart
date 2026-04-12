import { Feature, MultiPolygon, Polygon } from "geojson";
import { Alert, UniqueAreasMap } from "../types";
import { Env } from "@/index";

export type GetAlertsContext = Pick<ProviderContext, "env">;

export type ProviderContext = {
  env: Env["Bindings"];
  areas: UniqueAreasMap;
};

export type AlertProvider = {
  getAllAlerts(ctx: ProviderContext): Promise<Alert[]>;
};
