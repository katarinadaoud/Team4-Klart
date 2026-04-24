import {
  closestMatch,
  fromPacked,
  toPacked,
  type RGB,
} from "@/services/bakery/utils/color";
import { parsePng, toRgbArray } from "@/services/bakery/utils/image";
import type { PNG } from "pngjs";

const RADAR_IMAGE_PATH = "/Users/aronbuzinkay/Downloads/radar-full.png";
const LEGEND_IMAGE_PATH = "/Users/aronbuzinkay/Downloads/legend.png";

function getImagePalette(image: PNG): RGB[] {
  const palette = new Set<number>();

  for (const pixel of toRgbArray(image)) {
    palette.add(toPacked(pixel));
  }

  return Array.from(palette).map((color) => fromPacked(color));
}

const radar = await parsePng(await Bun.file(RADAR_IMAGE_PATH).arrayBuffer());

const legend = await parsePng(await Bun.file(LEGEND_IMAGE_PATH).arrayBuffer());

const radarColors = getImagePalette(radar);
const legendColors = getImagePalette(legend);

console.log("Radar       Legend");
console.log("------------------");

for (const radarColor of radarColors) {
  const match = closestMatch(radarColor, legendColors);

  const radarHex = toPacked(radarColor).toString(16).padStart(6, "0");
  const matchHex = toPacked(match).toString(16).padStart(6, "0");

  console.log(`#${radarHex} -> #${matchHex}`);
}
