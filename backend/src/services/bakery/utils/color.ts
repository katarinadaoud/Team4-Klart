export type RGB = { r: number; g: number; b: number };

export function closestMatch(color: RGB, options: RGB[]): RGB {
  let minDist: number = 765;
  let match = options[0]!!;

  for (const option of options) {
    const dist =
      Math.abs(color.r - option.r) +
      Math.abs(color.g - option.g) +
      Math.abs(color.b - option.b);

    if (dist < minDist) {
      minDist = dist;
      match = option;
    }
  }

  return match;
}

export function toPacked(color: RGB) {
  return (
    ((color.r & 0x0ff) << 16) | ((color.g & 0x0ff) << 8) | (color.b & 0x0ff)
  );
}

export function fromPacked(color: number): RGB {
  return {
    r: (color >> 16) & 0x0ff,
    g: (color >> 8) & 0x0ff,
    b: color & 0x0ff,
  };
}

export function toHex(color: RGB) {
  return "#" + toPacked(color).toString(16).padStart(6, "0");
}
