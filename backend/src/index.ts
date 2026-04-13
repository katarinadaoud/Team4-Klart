import { Hono } from "hono";
import alerts from "@/routes/alerts";
import { updateAlerts } from "./jobs/updateAlerts";
import { HTTPException } from "hono/http-exception";
import { logError } from "./utils";
import { openAPIRouteHandler } from "hono-openapi";
import { Scalar } from "@scalar/hono-api-reference";

export type Env = {
  Bindings: {
    KLART_BUCKET: R2Bucket;
  };
};

const app = new Hono();

app.route("/v1", new Hono().route("/alerts", alerts));

app.get(
  "/openapi.json",
  openAPIRouteHandler(app, {
    documentation: {
      info: {
        title: "Klart API",
        version: "0.0.1",
        description: "Documentation for the Klart API.",
      },
      tags: [
        {
          name: "Alerts",
          description: "Access information about weather alerts",
        },
      ],
      servers: [{ url: "https://api.klrt.no", description: "Production" }],
    },
  }),
);

app.get(
  "/docs",
  Scalar({
    url: "/openapi.json",
    theme: "kepler",
    agent: { disabled: true },
    mcp: { disabled: true },
    hideClientButton: true,
    customCss:
      ".scalar-app .markdown > p:has(+ ul) { --markdown-spacing-md: 0px; }",
  }),
);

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

// TODO: Alert title can be based off of
//       - The one field MET sets
//       - OET code (if present)
//       - Awareness Type

// TODO: Add better descriptions for schemas in API
