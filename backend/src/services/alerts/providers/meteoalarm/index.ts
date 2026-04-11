import { fetchAs, logError } from "@/utils";
import { Alert } from "@/services/alerts/types";
import { ALERT_FEEDS } from "./feeds";
import { isAfter, parseISO } from "date-fns";
import { FeedResponse } from "./types";
import { ProviderContext } from "../types";
import { loadGeocodeLookup, toAlert } from "./utils";
import { UTCDate } from "@date-fns/utc";

async function getAllAlerts(ctx: ProviderContext): Promise<Alert[]> {
  const geocodeLookup = await loadGeocodeLookup(ctx.env.KLART_BUCKET);

  const allAlerts = await Promise.all(
    ALERT_FEEDS.map(async (feed) => {
      const feedResponse = await fetchAs<FeedResponse>(feed.url);
      const capAlerts = feedResponse.warnings.map((warning) => warning.alert);

      const alerts: Alert[] = [];

      for (const capAlert of capAlerts) {
        try {
          const partialAlert = toAlert(capAlert, geocodeLookup);
          const hasExpired = partialAlert.valid.to
            ? isAfter(new UTCDate(), parseISO(partialAlert.valid.to))
            : false;

          if (!hasExpired) {
            alerts.push({
              countryCode: feed.countryCode,
              ...partialAlert,
            });
          }
        } catch (error) {
          logError("Failed to process alert", error, {
            alert: {
              identifier: capAlert.identifier,
            },
          });
        }
      }

      return alerts;
    }),
  );

  return allAlerts.flatMap((country) => country);
}

export default { getAllAlerts };
