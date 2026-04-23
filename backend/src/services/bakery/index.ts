import { CONFIG } from "@/config";
import { UTCDate } from "@date-fns/utc";
import { palette } from "./palettes/precipitationIntensity";
import { applyLUT } from "./palettes/utils";
import { parsePng, toBuffer } from "./utils/image";
import { wmsImage } from "./utils/wms";

type GetTextureOptions = {
  type: TextureConfig;
  time: UTCDate;
};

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

const TEXTURE_CONFIGS = {
  precipitation: {
    layer: "precipitation_amount_1h_meps_det_vdiv_2_5km_calculations",
    style: "Precipitation_1h",
  },
};

type TextureConfig = keyof typeof TEXTURE_CONFIGS;
