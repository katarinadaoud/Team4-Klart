import { Hono } from "hono";
import { Env } from "@/index";
import { getAlertsForDate, getAllAlerts } from "@/services/alerts";
import { UTCDate } from "@date-fns/utc";
import { addDays } from "date-fns";
import { updateAlerts } from "@/jobs/updateAlerts";

const app = new Hono<Env>();

// TODO: Error handling and zod based validation + OpenAPI
//       Tweak logging (no function invocation logs) and review all invariant messages
//       Midnight job that archives full alerts for the previous day and cleans up the rolling folder
app.get("/aggregated", async (c) => {
  const offset = parseInt(c.req.query("offset") ?? "0");
  const date = addDays(new UTCDate(), offset);

  return await getAlertsForDate({
    date: date,
    ctx: {
      bindings: c.env,
      executionCtx: c.executionCtx,
    },
  });
});

export default app;
