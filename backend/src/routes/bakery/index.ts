import { Env } from "@/index";
import { getTexture } from "@/services/bakery";
import { Hono } from "hono";

const app = new Hono<Env>();

app.get("/tmp", async (c) => {
  c.header("Content-Type", "image/png");
  return c.body(await getTexture());
});

export default app;
