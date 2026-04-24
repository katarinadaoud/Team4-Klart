import { Env } from "@/index";
import { getLayerMetadata } from "@/services/bakery";
import {
  LayerMetadataSchema,
  TEXTURE_CONFIG_NAMES,
} from "@/services/bakery/types";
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
  id: z.literal(TEXTURE_CONFIG_NAMES),
});

app.get(
  "/layer/:id",
  describeRoute({
    tags: ["Bakery"],
    summary: "Get Layer",
    description:
      "Get a time series of intensity PNGs for the requested layer along with anchor points for the image.",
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
