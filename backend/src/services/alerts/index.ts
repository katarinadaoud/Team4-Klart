import { Alert, Alerts, GetAlertsOptions, UniqueAreasMap } from "./types";
import { providers } from "./providers";
import { GetAlertsContext } from "./providers/types";
import { UTCDate } from "@date-fns/utc";
import { cacheResponse, getAlertsFileName } from "@/utils";
import { CONFIG } from "@/config";
import invariant from "tiny-invariant";

export async function getAllAlerts(ctx: GetAlertsContext): Promise<Alerts> {
  const areas: UniqueAreasMap = new Map();

  const results = await Promise.all(
    providers.map((provider) =>
      provider.getAllAlerts({
        ...ctx,
        areas: areas,
      }),
    ),
  );

  return {
    alerts: results.flatMap((r) => r),
    areas: Object.fromEntries(
      areas.values().map((value) => [value.key, value.feature]),
    ),
  };
}

export async function getAlertsForDate(options: GetAlertsOptions) {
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
