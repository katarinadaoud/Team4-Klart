import { PNG } from "pngjs";
import { toHex, toPacked } from "../../utils/color";
import { getPixel, setPixel } from "../../utils/image";

export function applyLUT(png: PNG, palette: Record<number, number>) {
  const VALUE_COUNT = 255 / Object.values(palette).length - 1;

  for (let y = 0; y < png.height; y++) {
    for (let x = 0; x < png.width; x++) {
      const pixel = getPixel(png, { x, y });
      const packed = toPacked(pixel);

      if (!(packed in palette)) {
        throw new Error(`Unknown color: ${toHex(pixel)}`);
      }

      const normalized = Math.round(palette[packed]! * VALUE_COUNT);
      setPixel(png, { r: normalized, g: normalized, b: normalized }, { x, y });
    }
  }
}
