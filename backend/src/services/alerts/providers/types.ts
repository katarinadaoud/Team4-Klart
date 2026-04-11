import { Interval } from "date-fns";
import { Alert } from "../types";
import { Env } from "@/index";
import { Context } from "hono";

export type ProviderContext = {
  env: Env["Bindings"];
};

export type AlertProvider = {
  getAllAlerts(ctx: ProviderContext): Promise<Alert[]>;
};
