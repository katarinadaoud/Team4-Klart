import { Env } from "@/index";
import { UTCDate } from "@date-fns/utc";
import { ExecutionContext } from "hono";
import { z } from "zod";

export const TEXTURE_CONFIGS = {
  precipitation: {
    layer: "precipitation_amount_1h_meps_det_vdiv_2_5km_calculations",
    style: "Precipitation_1h",
  },
};

export type TextureConfig = keyof typeof TEXTURE_CONFIGS;

export const TEXTURE_CONFIG_NAMES = Object.keys(
  TEXTURE_CONFIGS,
) as TextureConfig[];

export type GetTextureOptions = {
  type: TextureConfig;
  time: UTCDate;
};

export type GetLayerMetadataOptions = {
  type: TextureConfig;
  ctx: {
    bindings: Env["Bindings"];
    executionCtx: ExecutionContext;
  };
};

const BoundsSchema = z.object({
  northEast: z.object({ lng: z.number(), lat: z.number() }),
  southWest: z.object({ lng: z.number(), lat: z.number() }),
});

const FrameSchema = z.object({
  time: z.iso.datetime(),
  url: z.string(),
});

export const LayerMetadataSchema = z
  .object({
    layer: z.literal(Object.keys(TEXTURE_CONFIGS)),
    bounds: BoundsSchema,
    frames: z.array(FrameSchema),
  })
  .describe("Geographic bounds and time-indexed frame URLs for a shader layer.")
  .meta({
    ref: "LayerMetadata",
  });

export type LayerMetadata = z.infer<typeof LayerMetadataSchema>;
