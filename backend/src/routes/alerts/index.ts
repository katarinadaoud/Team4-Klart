import { Hono } from "hono";
import { Env } from "@/index";
import { getAlertsForDate } from "@/services/alerts";

const app = new Hono<Env>();

app.get("/aggregated", async (c) => {
  return await getAlertsForDate({
    ctx: {
      bindings: c.env,
      executionCtx: c.executionCtx,
    },
  });
});

export default app;
