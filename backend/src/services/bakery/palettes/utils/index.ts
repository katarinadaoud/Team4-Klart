import { toHex, toPacked, type RGB } from "../../utils/color";

export function applyLUT(palette: Record<number, number>, image: RGB[]) {
  return image.map((pixel) => {
    const color = toPacked(pixel);

    if (color in palette) {
      return palette[color];
    }

    throw new Error(`Unknown color: ${toHex(pixel)}`);
  });
}
