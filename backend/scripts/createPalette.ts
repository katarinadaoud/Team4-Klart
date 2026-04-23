import type { PNG } from "pngjs";
import {
  closestMatch,
  fromPacked,
  toPacked,
  type RGB,
} from "@/services/bakery/utils/color";
import { parsePng, toRgbArray } from "@/services/bakery/utils/image";

function getImagePalette(image: PNG): RGB[] {
  const palette = new Set<number>();

  for (const pixel of toRgbArray(image)) {
    palette.add(toPacked(pixel));
  }

  return Array.from(palette).map((color) => fromPacked(color));
}

const radar = await parsePng(
  Buffer.from(
    await Bun.file("/Users/aronbuzinkay/Downloads/radar-full.png").bytes(),
  ),
);

const legend = await parsePng(
  Buffer.from(
    await Bun.file("/Users/aronbuzinkay/Downloads/legend.png").bytes(),
  ),
);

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
