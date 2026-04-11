import { Hono } from "hono";
import alerts from "@/routes/alerts";
import { updateAlerts } from "./jobs/updateAlerts";

export type Env = {
  Bindings: {
    KLART_BUCKET: R2Bucket;
  };
};

const app = new Hono();

app.get("/", (c) => {
  return c.text("Hello Hono!");
});

app.route("/v1", new Hono().route("/alerts", alerts));

export default {
  fetch: app.fetch,
  async scheduled(
    _controller: ScheduledController,
    env: Env["Bindings"],
    ctx: ExecutionContext,
  ) {
    ctx.waitUntil(updateAlerts(env));
  },
};
// have Hono handle errors at top level
// AND "WARNING: Weather Alerts are unvailable at the moment. Please consult your national agency!
//
// TODO: Alert title can be based off of
//       - The one field MET sets
//       - OET code (if present)
//       - Awareness Type
