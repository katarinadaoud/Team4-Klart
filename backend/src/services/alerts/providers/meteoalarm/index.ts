import { fetchAs, logError } from "@/utils";
import { Alert } from "@/services/alerts/types";
import { ALERT_FEEDS } from "./feeds";
import {
  endOfDay,
  isAfter,
  isBefore,
  isPast,
  parseISO,
  subHours,
} from "date-fns";
import invariant from "tiny-invariant";
import { FeedResponse, GeocodeLookup } from "./types";
import { ProviderContext } from "../types";
import { toAlert } from "./utils";

const stats = {
  expired: 0,
  notExpired: 0,
};

// TODO: Reduce file size of alerts either by
//       - Only storing geocodes in S3 and enriching on request
//       - Store alerts in a more efficient format like Arrow
async function getAllAlerts(ctx: ProviderContext): Promise<Alert[]> {
  const object = await ctx.env.KLART_BUCKET.get("geocodes.json");
  invariant(object, "Failed to load geocode lookup");

  const geocodeLookup = (await object.json()) as GeocodeLookup;

  const allAlerts = await Promise.all(
    ALERT_FEEDS.map(async (feed) => {
      const feedResponse = await fetchAs<FeedResponse>(feed.url);
      const capAlerts = feedResponse.warnings.map((warning) => warning.alert);

      const alerts: Alert[] = [];

      console.log(feed.url);

      // return capAlerts as any as Alert[];

      for (const capAlert of capAlerts) {
        try {
          const partialAlert = toAlert(capAlert, geocodeLookup);
          const referenceTime = parseISO("2026-04-08T13:00:00+00:00");

          const hasStarted = isAfter(
            referenceTime,
            parseISO(partialAlert.valid.from),
          );

          const hasExpired = partialAlert.valid.to
            ? isAfter(referenceTime, parseISO(partialAlert.valid.to))
            : false;

          if (hasStarted && !hasExpired) {
            alerts.push({
              countryCode: feed.countryCode,
              ...partialAlert,
            });
            stats.notExpired++;
          } else {
            stats.expired++;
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

  console.log(stats);
  return allAlerts.flatMap((country) => country);
}

export default { getAllAlerts };
