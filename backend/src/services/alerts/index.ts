import { Alert, GetAlertsOptions } from "./types";
import { providers } from "./providers";
import { ProviderContext } from "./providers/types";
import { UTCDate } from "@date-fns/utc";
import { cacheResponse } from "@/utils";
import { CONFIG } from "@/config";
import invariant from "tiny-invariant";

export async function getAllAlerts(ctx: ProviderContext): Promise<Alert[]> {
  const results = await Promise.all(
    providers.map((provider) => provider.getAllAlerts(ctx)),
  );

  return results.flatMap((r) => r);
}

export async function getAlertsForDate(options: GetAlertsOptions) {
  return cacheResponse({
    key: "123",
    ttlSeconds: CONFIG.ALERT_FILE_TTL,
    executionCtx: options.ctx.executionCtx,
    fetchFn: async () => {
      const file =
        await options.ctx.bindings.KLART_BUCKET.get("2026-04-15.json");
      invariant(file, "Should not request a file for an invalid");

      return new Response(file.body, {
        headers: { "Content-Type": "application/json" },
      });
    },
  });
}
