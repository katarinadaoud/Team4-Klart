import { Interval } from "date-fns";
import { Alert } from "../types";

export type GetAlertsOptions = {
  active: Interval;
};

export type AlertProvider = {
  getAlerts(options: GetAlertsOptions): Promise<Alert[]>;
};
