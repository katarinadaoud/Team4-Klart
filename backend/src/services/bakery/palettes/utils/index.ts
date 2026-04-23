import { PNG } from "pngjs";
import { toHex, toPacked } from "../../utils/color";
import { setPixel, toRgbArray } from "../../utils/image";

export function applyLUT(png: PNG, palette: Record<number, number>) {
  const colors = toRgbArray(png);
  const data = colors.map((pixel) => {
    const color = toPacked(pixel);

    if (color in palette) {
      return palette[color];
    }

    throw new Error(`Unknown color: ${toHex(pixel)}`);
  });

  const intensity = new PNG({
    colorType: 0,
    width: png.width,
    height: png.height,
  });

  const VALUE_COUNT = 255 / Object.values(palette).length;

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

  return intensity;
}
