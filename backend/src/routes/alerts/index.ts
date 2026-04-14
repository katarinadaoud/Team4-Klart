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
import {
  serverError,
  successResponse,
  validationError,
} from "@/utils/response";
import invariant from "tiny-invariant";
import { getAlertsFileName } from "@/utils";

const app = new Hono<Env>();

const AggregatedQueryParams = z.object({
  offset: z.coerce
    .number()
    .min(0)
    .max(CONFIG.DAY_SPAN - 1)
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

app.get("/nocache", validator("query", AggregatedQueryParams), async (c) => {
  const offset = c.req.valid("query").offset ?? 0;
  const date = addDays(new UTCDate(), offset);

  const file = getAlertsFileName(date);
  const alertFile = await c.env.KLART_BUCKET.get(file);
  invariant(alertFile, "Should not request a file for an invalid date");

  return new Response(alertFile.body, {
    headers: { "Content-Type": "application/json" },
  });
});

export default app;
