import { Alert, GetAlertsOptions } from "./types";
import { providers } from "./providers";
import { ProviderContext } from "./providers/types";
import { UTCDate } from "@date-fns/utc";
import { cacheResponse, getAlertsFileName } from "@/utils";
import { CONFIG } from "@/config";
import invariant from "tiny-invariant";
import { addDays, formatISO, isAfter, isBefore, startOfDay } from "date-fns";
import { endOfDay } from "node_modules/date-fns/fp/endOfDay.cjs";

export async function getAllAlerts(ctx: ProviderContext): Promise<Alert[]> {
  const results = await Promise.all(
    providers.map((provider) => provider.getAllAlerts(ctx)),
  );

  return results.flatMap((r) => r);
}

export async function getAlertsForDate(options: GetAlertsOptions) {
  const minDate = startOfDay(new UTCDate());
  const maxDate = endOfDay(addDays(new UTCDate(), CONFIG.DAY_SPAN - 1));

  if (isBefore(options.date, minDate) || isAfter(options.date, maxDate)) {
    throw new Error(`${options.date} is outside of the supported range`);
  }

  const file = getAlertsFileName(options.date);

  return cacheResponse({
    key: `alerts/${file}`,
    ttlSeconds: CONFIG.ALERT_FILE_TTL,
    executionCtx: options.ctx.executionCtx,
    fetchFn: async () => {
      const alertFile = await options.ctx.bindings.KLART_BUCKET.get(file);
      invariant(alertFile, "Should not request a file for an invalid date");

      return new Response(alertFile.body, {
        headers: { "Content-Type": "application/json" },
      });
    },
  });
}
