import { Env } from "@/index";
import { Alert, UniqueAreasMap } from "../types";

export type GetAlertsContext = Pick<ProviderContext, "env">;

export type ProviderContext = {
  env: Env["Bindings"];
  areas: UniqueAreasMap;
};

export type AlertProvider = {
  getAllAlerts(ctx: ProviderContext): Promise<Alert[]>;
};
