import { Env } from "@/index";
import { getLayerMetadata } from "@/services/bakery";
import { LayerMetadataSchema } from "@/services/bakery/types";
import {
  serverError,
  successResponse,
  validationError,
} from "@/utils/response";
import { validator } from "@/utils/validation";
import { Hono } from "hono";
import { describeRoute } from "hono-openapi";
import { z } from "zod";

const app = new Hono<Env>();

const LayerParams = z.object({
  id: z.literal(["precipitation"]),
});

app.get(
  "/layer/:id",
  describeRoute({
    tags: ["Bakery"],
    summary: "Get Layer",
    description:
      "Returns shader-ready, intensity-only PNGs baked from Victoria WMS data, time-indexed with geographic bounds for the MEPS area. Enables richer visualizations than standard WMS images allow.",
    responses: {
      ...successResponse(LayerMetadataSchema),
      ...serverError,
      ...validationError,
    },
  }),
  validator("param", LayerParams),
  async (c) => {
    const layer = c.req.valid("param").id;

    return getLayerMetadata({
      type: layer,
      ctx: {
        bindings: c.env,
        executionCtx: c.executionCtx,
      },
    });
  },
);

export default app;
