import { Hono } from "hono";
import { getCurrentAlerts } from "@/services/alerts";
import { Env } from "@/index";

const app = new Hono<Env>();

async function cached(
  cacheKey: string,
  ttlSeconds: number,
  fetchFn: () => Promise<Response>,
  ctx: ExecutionContext,
): Promise<Response> {
  const cache = caches.default;
  const key = new Request(`https://klrt.no/_cache/${cacheKey}`);

  let response = await cache.match(key);
  if (response) {
    response = new Response(response.body, response);
    response.headers.set("X-Klrt-Cache", "HIT");
    return response;
  }

  response = await fetchFn();

  response = new Response(response.body, {
    headers: {
      ...Object.fromEntries(response.headers),
      "Cache-Control": `s-maxage=${ttlSeconds}, max-age=${ttlSeconds}`,
    },
  });

  ctx.waitUntil(cache.put(key, response.clone()));
  response.headers.set("X-Klrt-Cache", "MISS");

  return response;
}

app.get("/aggregated/current/tmp", async (c) => {
  const alerts = await getCurrentAlerts({
    env: c.env,
  });
  return c.json(alerts);
});

app.get("/aggregated/current", async (c) => {
  const object = await c.env.KLART_BUCKET.get("current.json");

  if (!object) {
    return c.json(
      {
        error: "Alerts Outage",
      },
      500,
    );
  }

  return new Response(object.body, {
    headers: { "Content-Type": "application/json" },
  });
});

app.get("/aggregated/current/api", async (c) => {
  try {
    const response = await cached(
      "cap/current",
      60,
      async () => {
        const object = await c.env.KLART_BUCKET.get("current.json");

        if (!object) throw new Error("ALERTS_OUTAGE");

        return new Response(object.body, {
          headers: { "Content-Type": "application/json" },
        });
      },
      c.executionCtx,
    );

    return response;
  } catch (e) {
    if (e instanceof Error && e.message === "ALERTS_OUTAGE") {
      return c.json({ error: "Alerts Outage" }, 500);
    }

    throw e;
  }
});

export default app;
