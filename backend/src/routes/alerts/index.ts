import { CONFIG } from "@/config";
import { Env } from "@/index";
import { getAlertsForDate } from "@/services/alerts";
import { AlertsSchema } from "@/services/alerts/types";
import {
  serverError,
  successResponse,
  validationError,
} from "@/utils/response";
import { validator } from "@/utils/validation";
import { UTCDate } from "@date-fns/utc";
import { addDays } from "date-fns";
import { Hono } from "hono";
import { describeRoute } from "hono-openapi";
import { z } from "zod";

const app = new Hono<Env>();

const AggregatedQueryParams = z.object({
  offset: z.coerce
    .number()
    .min(0)
    .max(CONFIG.ALERTS.DAY_SPAN - 1)
    .optional()
    .describe("Number of days from today"),
});

app.get(
  "/aggregated",
  describeRoute({
    tags: ["Alerts"],
    summary: "Aggregated Alerts",
    description:
      "Get active weather alerts from multiple sources. If a day offset is set, returns alerts for that future date instead of today.",
    responses: {
      ...successResponse(AlertsSchema),
      ...serverError,
      ...validationError,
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
