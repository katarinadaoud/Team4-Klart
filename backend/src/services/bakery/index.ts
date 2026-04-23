import { CONFIG } from "@/config";
import { addHours, startOfHour } from "date-fns";
import { palette } from "./palettes/precipitationIntensity";
import { applyLUT } from "./palettes/utils";
import { parsePng, toBuffer } from "./utils/image";
import { wmsImage } from "./utils/wms";

export async function getTexture() {
  const image = await wmsImage({
    layer: "precipitation_amount_1h_meps_det_vdiv_2_5km_calculations",
    style: "Precipitation_1h",

    time: startOfHour(addHours(new Date(), 1)),
    boundingBox: {
      topLeft: CONFIG.BAKERY.SUPPORTED_AREA.TOP_LEFT,
      bottomRight: CONFIG.BAKERY.SUPPORTED_AREA.BOTTOM_RIGHT,
    },
  });

  const png = await parsePng(Buffer.from(image));
  const intensity = applyLUT(png, palette);

  return toBuffer(intensity);
}
