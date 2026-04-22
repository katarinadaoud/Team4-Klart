import { CONFIG } from "@/config";
import { wmsImage } from "./utils/wms";
import { startOfHour } from "date-fns";

export async function getTexture() {
  return wmsImage({
    layer: "precipitation_amount_1h_meps_det_vdiv_2_5km_calculations",
    style: "Precipitation_1h",

    time: startOfHour(new Date()),
    boundingBox: {
      topLeft: CONFIG.BAKERY.SUPPORTED_AREA.TOP_LEFT,
      bottomRight: CONFIG.BAKERY.SUPPORTED_AREA.BOTTOM_RIGHT,
    },
  });
}
