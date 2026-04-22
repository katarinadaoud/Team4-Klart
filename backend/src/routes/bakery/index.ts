import { Hono } from "hono";
import { Env } from "@/index";
import { getTexture } from "@/services/bakery";

const app = new Hono<Env>();

app.get("/tmp", async (c) => {
  return await getTexture();
});

export default app;
