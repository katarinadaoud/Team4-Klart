import { rightNowInterval } from "../../utils/interval";
import { Alert } from "./types";
import { providers } from "./providers";

export async function getCurrentAlerts(): Promise<Alert[]> {
  const results = await Promise.all(
    providers.map((provider) =>
      provider.getAlerts({
        active: rightNowInterval(),
      }),
    ),
  );

  return results.flatMap((r) => r);
}
