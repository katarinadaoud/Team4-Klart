import { CONFIG } from "@/config";
import { getTexture } from "@/services/bakery";
import { UTCDate } from "@date-fns/utc";
import { addHours, formatISO, startOfHour } from "date-fns";
import { Env } from "..";

const SUPPORTED_TYPES = ["precipitation"] as const;

export async function updateTextures(env: Env["Bindings"]) {
  const now = startOfHour(new UTCDate());

  for (const type of SUPPORTED_TYPES) {
    console.log(`Starting update of textures for ${type}`);

    const frames: any[] = [];
    for (let offset = 0; offset < 12; offset++) {
      const time = addHours(now, offset);
      console.log(`Getting ${type} at ${time}`);

      const image = await getTexture({
        type: "precipitation",
        time: time,
      });

      const fileName = `bakery/${type}/images/${formatISO(time)}.png`;
      await env.KLART_STATIC_BUCKET.put(
        `bakery/${type}/images/${formatISO(time)}.png`,
        image,
        {
          httpMetadata: {
            contentType: "image/png",
          },
        },
      );

      frames.push({
        time: formatISO(time),
        url: `https://static.klrt.no/${fileName}`,
      });
    }

    const metadata = {
      layer: type,
      bounds: {
        southWest: {
          lng: CONFIG.BAKERY.SUPPORTED_AREA.TOP_LEFT[0],
          lat: CONFIG.BAKERY.SUPPORTED_AREA.BOTTOM_RIGHT[1],
        },
        northEast: {
          lng: CONFIG.BAKERY.SUPPORTED_AREA.BOTTOM_RIGHT[0],
          lat: CONFIG.BAKERY.SUPPORTED_AREA.TOP_LEFT[1],
        },
      },
      frames: frames,
    };

    await env.KLART_STATIC_BUCKET.put(
      `bakery/${type}/metadata.json`,
      JSON.stringify(metadata),
      {
        httpMetadata: {
          contentType: "application/json",
        },
      },
    );

    console.log(`Finished updating ${frames.length} textures for ${type}`);
  }
}
