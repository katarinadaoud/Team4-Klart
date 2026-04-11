import { Env } from "@/index";
import { getAllAlerts } from "@/services/alerts";

export async function updateAlerts(env: Env["Bindings"]) {
  const alerts = await getAllAlerts({ env: env });
  console.log(`Alerts: ${alerts.length}`);

  const today = new Date();
  for (let i = 0; i < 5; i++) {
    console.log();
  }
}
