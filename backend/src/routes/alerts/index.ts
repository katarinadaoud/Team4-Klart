import { Hono } from "hono";
import { Env } from "@/index";
import { getAlertsForDate } from "@/services/alerts";
import { UTCDate } from "@date-fns/utc";
import { addDays } from "date-fns";
import { z } from "zod";
import { CONFIG } from "@/config";
import { describeRoute, resolver } from "hono-openapi";
import { AlertsSchema } from "@/services/alerts/types";
import { validator } from "@/utils/validation";

const app = new Hono<Env>();

const AggregatedQueryParams = z.object({
  offset: z.coerce
    .number()
    .min(0)
    .max(CONFIG.DAY_SPAN - 1)
    .optional()
    .describe("Get alerts for `offset` days from now"),
});

app.get(
  "/aggregated",
  describeRoute({
    tags: ["Alerts"],
    summary: "Aggregated Alerts",
    description:
      "Get active weather alerts from multiple sources. If a day offset is set, returns alerts for that future date instead of today.\n\nProviders:\n- [MeteoAlarm](https://meteoalarm.org)\n- [Norges vassdrags- og energidirektorat (NVE)](https://nve.no)",
    responses: {
      200: {
        description: "Success",
        content: {
          "application/json": { schema: resolver(AlertsSchema) },
        },
      },
    },
  }),
  validator("query", AggregatedQueryParams),
  async (c) => {
    const offset = c.req.valid("query").offset ?? 0;
    const date = addDays(new UTCDate(), offset);

    return await getAlertsForDate({
      date: date,
      ctx: {
        bindings: c.env,
        executionCtx: c.executionCtx,
      },
    });
  },
);

export default app;
