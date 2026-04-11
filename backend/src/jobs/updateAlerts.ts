import { CONFIG } from "@/config";
import { Env } from "@/index";
import { getAllAlerts } from "@/services/alerts";
import { UTCDate } from "@date-fns/utc";
import {
  addDays,
  formatISO,
  isAfter,
  isBefore,
  parseISO,
  startOfDay,
} from "date-fns";

export async function updateAlerts(env: Env["Bindings"]) {
  const alerts = await getAllAlerts({ env: env });
  console.log(`Alerts: ${alerts.length}`);

  const today = startOfDay(new UTCDate());
  for (let i = 0; i < CONFIG.DAYS_AHEAD; i++) {
    const day = addDays(today, i);

    const alertsOnDay = alerts.filter((alert) => {
      const hasStarted = !isAfter(parseISO(alert.valid.from), day);
      const hasEnded = alert.valid.to
        ? isBefore(parseISO(alert.valid.to), day)
        : false;

      return hasStarted && !hasEnded;
    });

    const date = formatISO(day, { representation: "date" });
    await env.KLART_BUCKET.put(`${date}.json`, JSON.stringify(alertsOnDay));
    console.log(`Stored ${alertsOnDay.length} alerts for ${date}`);
  }
}
