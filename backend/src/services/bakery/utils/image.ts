import { gaussian_blur, PhotonImage } from "@cf-wasm/photon/workerd";
import { PNG } from "pngjs";
import { type RGB } from "./color";

export async function parsePng(buffer: ArrayBuffer): Promise<PNG> {
  return new Promise((resolve, reject) => {
    new PNG({ filterType: 0 }).parse(Buffer.from(buffer), (error, data) => {
      if (error) {
        reject(error);
        return;
      }

      resolve(data);
    });
  });
}

export function getPixel(image: PNG, point: { x: number; y: number }): RGB {
  const index = (image.width * point.y + point.x) << 2;

  if (index < 0 || index + 3 > image.data.length) {
    throw new Error("Out of Bounds");
  }

  return {
    r: image.data[index]!,
    g: image.data[index + 1]!,
    b: image.data[index + 2]!,
  };
}

export function setPixel(
  image: PNG,
  color: RGB,
  point: { x: number; y: number },
) {
  const index = (image.width * point.y + point.x) << 2;

  if (index < 0 || index + 3 > image.data.length) {
    throw new Error("Out of Bounds");
  }

  image.data[index] = color.r;
  image.data[index + 1] = color.g;
  image.data[index + 2] = color.b;
  image.data[index + 3] = 255;
}

export function toRgbArray(image: PNG) {
  const rgbImage: RGB[] = [];

  for (let y = 0; y < image.height; y++) {
    for (let x = 0; x < image.width; x++) {
      rgbImage.push(getPixel(image, { x, y }));
    }
  }

  return rgbImage;
}

export async function blur(image: PNG, radius: number) {
  const photonImage = new PhotonImage(image.data, image.width, image.height);

  try {
    gaussian_blur(photonImage, radius);
    const bytes = photonImage.get_bytes();

    return Buffer.from(bytes);
  } finally {
    photonImage.free();
  }
}
