import { CONFIG } from "@/config";
import { cacheResponse } from "@/utils";
import invariant from "tiny-invariant";
import { palette } from "./palettes/precipitationIntensity";
import { applyLUT } from "./palettes/utils";
import {
  GetLayerMetadataOptions,
  GetTextureOptions,
  TEXTURE_CONFIGS,
} from "./types";
import { parsePng, toBuffer } from "./utils/image";
import { wmsImage } from "./utils/wms";

export async function getTexture(options: GetTextureOptions) {
  const image = await wmsImage({
    ...TEXTURE_CONFIGS[options.type],

    time: options.time,
    boundingBox: {
      topLeft: CONFIG.BAKERY.SUPPORTED_AREA.TOP_LEFT,
      bottomRight: CONFIG.BAKERY.SUPPORTED_AREA.BOTTOM_RIGHT,
    },
  });

  const png = await parsePng(Buffer.from(image));
  const intensity = applyLUT(png, palette.lookup);

  return toBuffer(intensity);
}

export async function getLayerMetadata(options: GetLayerMetadataOptions) {
  return cacheResponse({
    key: `bakery/layer/${options.type}`,
    ttlSeconds: CONFIG.BAKERY.METADATA_TTL,
    executionCtx: options.ctx.executionCtx,
    fetchFn: async () => {
      const metadataFile = await options.ctx.bindings.KLART_STATIC_BUCKET.get(
        `bakery/${options.type}/metadata.json`,
      );

      invariant(
        metadataFile,
        "Should not request metadata for an unsupported layer",
      );

      return new Response(metadataFile.body, {
        headers: { "Content-Type": "application/json" },
      });
    },
  });
}
