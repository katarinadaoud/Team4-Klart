import { Env } from "@/index";
import {
  serverError,
  successResponse,
  validationError,
} from "@/utils/response";
import { validator } from "@/utils/validation";
import { Hono } from "hono";
import { describeRoute } from "hono-openapi";
import invariant from "tiny-invariant";
import { z } from "zod";

const app = new Hono<Env>();

const LayerParams = z.object({
  id: z.literal(["precipitation"]),
});

app.get(
  "/layer/:id",
  describeRoute({
    tags: ["Bakery"],
    summary: "Layer",
    description: "",
    responses: {
      ...successResponse(z.object({})),
      ...serverError,
      ...validationError,
    },
  }),
  validator("param", LayerParams),
  async (c) => {
    const layer = c.req.valid("param").id;
    const metadata = await c.env.KLART_STATIC_BUCKET.get(
      `bakery/${layer}/metadata.json`,
    );
    invariant(metadata, "Metadata is missing");

    return c.json(await metadata.json());
  },
);

export default app;
