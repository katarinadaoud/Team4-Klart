import { Env } from "@/index";
import { UTCDate } from "@date-fns/utc";
import { ExecutionContext } from "hono";

export const TEXTURE_CONFIGS = {
  precipitation: {
    layer: "precipitation_amount_1h_meps_det_vdiv_2_5km_calculations",
    style: "Precipitation_1h",
  },
};

export type TextureConfig = keyof typeof TEXTURE_CONFIGS;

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
