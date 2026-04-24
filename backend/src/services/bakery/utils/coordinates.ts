import proj4 from "proj4";
import { BoundingBox } from "./types";

proj4.defs(
  "EPSG:25833",
  "+proj=utm +zone=33 +ellps=GRS80 +towgs84=0,0,0,0,0,0,0 +units=m +no_defs",
);

const METERS_PER_PIXEL = 2500;
const toWebMercator = proj4("EPSG:4326", "EPSG:3857");
const toUTM = proj4("EPSG:4326", "EPSG:25833");

export function toBoundingBox(box: BoundingBox) {
  const dimensions = getDimensions(box);

  const [tlX, tlY] = toWebMercator.forward(box.topLeft);
  const [brX, brY] = toWebMercator.forward(box.bottomRight);

  return {
    bbox: [tlX, brY, brX, tlY].join(","),
    dimensions: {
      width: Math.round(dimensions.width / METERS_PER_PIXEL),
      height: Math.round(dimensions.height / METERS_PER_PIXEL),
    },
  };
}

// If we support global we need to rethink this a bit.
// For the MEPS area we get an almost pixel perfect result.
function getDimensions(box: BoundingBox) {
  const tl = toUTM.forward(box.topLeft);
  const br = toUTM.forward(box.bottomRight);

  return {
    width: Math.abs(br[0]! - tl[0]!),
    height: Math.abs(tl[1]! - br[1]!),
  };
}
