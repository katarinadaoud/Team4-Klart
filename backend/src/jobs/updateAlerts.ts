import { CONFIG } from "@/config";
import { Env } from "@/index";
import { getAllAlerts } from "@/services/alerts";
import { getAlertsFileName } from "@/utils";
import { UTCDate } from "@date-fns/utc";
import { addDays, isAfter, isBefore, startOfDay } from "date-fns";

// To avoid running out of memory, make getAllAlerts take in a
// feed parameter. It then returns the raw CapAlerts which get
// mapped here and streamed into R2.
export async function updateAlerts(env: Env["Bindings"]) {
  const alerts = await getAllAlerts({ env: env });
  console.log(`Alerts: ${alerts.length}`);

  const today = startOfDay(new UTCDate());
  for (let i = 0; i < CONFIG.DAY_SPAN; i++) {
    const day = addDays(today, i);

    const alertsOnDay = alerts.filter((alert) => {
      const hasStarted = !isAfter(new UTCDate(alert.valid.from), day);
      const hasEnded = alert.valid.to
        ? isBefore(new UTCDate(alert.valid.to), day)
        : false;

      return hasStarted && !hasEnded;
    });

    const file = getAlertsFileName(day);
    await env.KLART_BUCKET.put(file, JSON.stringify(alertsOnDay));
    console.log(`Stored ${alertsOnDay.length} alerts in ${file}`);
  }
}
