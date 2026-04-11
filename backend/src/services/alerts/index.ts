import { Alert } from "./types";
import { providers } from "./providers";
import { ProviderContext } from "./providers/types";

export async function getAllAlerts(ctx: ProviderContext): Promise<Alert[]> {
  const results = await Promise.all(
    providers.map((provider) => provider.getAllAlerts(ctx)),
  );

  return results.flatMap((r) => r);
}
