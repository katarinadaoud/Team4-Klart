import { fetchAs } from "@/utils";
import { Alert, GetAlertsOptions } from "@/services/alerts/types";
import { ALERT_FEEDS } from "./utils";
import {
  addHours,
  endOfDay,
  isFuture,
  isPast,
  isToday,
  parseISO,
  subHours,
} from "date-fns";
import invariant from "tiny-invariant";

async function getAlerts(options: GetAlertsOptions): Promise<Alert[]> {
  const allAlerts = await Promise.all(
    ALERT_FEEDS.map(async (feedUrl) => {
      const feed = await fetchAs<FeedResponse>(feedUrl);
      const alerts = feed.warnings.map((warning) => warning.alert);

      console.log(`Loaded: ${feedUrl}`);

      return alerts.filter((alert) => {
        const { onset, expires } = alert.info[0];

        invariant(onset, "Every alert must have an onset");
        invariant(expires, "Every alert must have an expiry");

        // TODO: respect requested timeframe
        const started = isPast(subHours(parseISO(onset), 3));
        const notExpired = isFuture(parseISO(expires));

        return started && notExpired;
      });
    }),
  );

  // An optimization would be to filter out the unnecessary info elements (non english, with exception of Norway)
  return allAlerts.flatMap((country) => country) as any as Alert[];
}

export default { getAlerts };
