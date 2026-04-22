import { formatISO } from "date-fns";
import { BoundingBox } from "./types";
import { toBoundingBox } from "./coordinates";

type WmsImageOptions = {
  layer: string;
  style: string;

  time: Date;
  boundingBox: BoundingBox;
};

export async function wmsImage(options: WmsImageOptions) {
  const boundingBox = toBoundingBox(options.boundingBox);

  const params = new URLSearchParams({
    service: "WMS",
    version: "1.3.0",
    request: "GetMap",

    layers: options.layer,
    styles: options.style,

    crs: "EPSG:3857",
    bbox: boundingBox.bbox,
    time: formatISO(options.time),

    format: "image/png",
    transparent: "false",
    width: boundingBox.dimensions.width.toString(),
    height: boundingBox.dimensions.height.toString(),
  });

  const response = await fetch(`https://public-victoria.met.no/wms?${params}`);
  return response;
}
