import { Hono } from "hono";
import { Env } from "@/index";
import { getTexture } from "@/services/bakery";

const app = new Hono<Env>();

app.get("/tmp", async (c) => {
  c.header("Content-Type", "image/png");
  return c.body(await getTexture());
});

export default app;
