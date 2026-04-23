import { CONFIG } from "@/config";
import { wmsImage } from "./utils/wms";
import { addHours, startOfHour } from "date-fns";
import { parsePng, setPixel, toBuffer, toRgbArray } from "./utils/image";
import { applyLUT } from "./palettes/utils";
import { palette } from "./palettes/precipitationIntensity";
import { PNG } from "pngjs";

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

  const colors = toRgbArray(png);
  const data = applyLUT(palette.lookup, colors);

  const intensity = new PNG({
    colorType: 0,
    width: png.width,
    height: png.height,
  });

  const VALUE_COUNT = 255 / Object.values(palette.lookup).length;

  for (let y = 0; y < png.height; y++) {
    for (let x = 0; x < png.width; x++) {
      const normalized = Math.round(data[y * png.width + x]!! * VALUE_COUNT);
      setPixel(
        intensity,
        {
          r: normalized,
          g: normalized,
          b: normalized,
        },
        { x, y },
      );
    }
  }

  return toBuffer(intensity);
}
