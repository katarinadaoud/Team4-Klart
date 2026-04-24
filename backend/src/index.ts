import { Hono } from "hono";
import { openAPIRouteHandler } from "hono-openapi";
import { HTTPException } from "hono/http-exception";
import { OPENAPI_SPEC_OPTIONS, ScalarDocs } from "./docs";
import { logError } from "./utils";

import alerts from "@/routes/alerts";
import bakery from "@/routes/bakery";
import { updateAlerts } from "./jobs/updateAlerts";
import { updateTextures } from "./jobs/updateTextures";

export type Env = {
  Bindings: {
    KLART_BUCKET: R2Bucket;
    KLART_STATIC_BUCKET: R2Bucket;
  };
};

const app = new Hono<Env>();

app.route("/v1/alerts", alerts);
app.route("/v1/bakery", bakery);

app.onError((err, c) => {
  if (err instanceof HTTPException) {
    return c.json(
      {
        error: {
          message: err.message,
        },
      },
      err.status,
    );
  }

  logError("Unexpected Error", err);
  return c.json(
    {
      error: { message: "Internal Server Error" },
    },
    500,
  );
});

app.get("/openapi.json", openAPIRouteHandler(app, OPENAPI_SPEC_OPTIONS));
app.get("/docs", ScalarDocs);

export default {
  fetch: app.fetch,
  async scheduled(
    _controller: ScheduledController,
    env: Env["Bindings"],
    ctx: ExecutionContext,
  ) {
    ctx.waitUntil(Promise.allSettled([updateAlerts(env), updateTextures(env)]));
  },
};
