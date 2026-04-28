import { CONFIG } from "@/config";
import { Env } from "@/index";
import { getAllAlerts } from "@/services/alerts";
import { Alerts } from "@/services/alerts/types";
import { getAlertsFileName } from "@/utils";
import { UTCDate } from "@date-fns/utc";
import { addDays, isAfter, isBefore, startOfDay } from "date-fns";

export async function updateAlerts(env: Env["Bindings"]) {
  console.log("Starting alerts update");

  const allAlerts = await getAllAlerts({ env: env });
  console.log(`Alerts: ${allAlerts.alerts.length}`);

  const today = startOfDay(new UTCDate());
  for (let offset = 0; offset < CONFIG.ALERTS.DAY_SPAN; offset++) {
    const day = offset === 0 ? new UTCDate() : addDays(today, offset);

    const areaIds = new Set<string>();
    const alertsOnDay = allAlerts.alerts.filter((alert) => {
      const hasStarted = !isAfter(new UTCDate(alert.valid.from), day);
      const hasEnded = alert.valid.to
        ? isBefore(new UTCDate(alert.valid.to), day)
        : false;

      return hasStarted && !hasEnded && alert.level !== "Minor";
    });

    alertsOnDay.forEach((alert) =>
      alert.areas.forEach((area) => area.ids.forEach((id) => areaIds.add(id))),
    );

    const file = getAlertsFileName(day);
    await env.KLART_BUCKET.put(
      file,
      JSON.stringify({
        alerts: alertsOnDay,
        areas: Object.fromEntries(
          Array.from(areaIds).map((areaId) => [
            areaId,
            allAlerts.areas[areaId],
          ]),
        ),
      } as Alerts),
      {
        httpMetadata: {
          contentType: "application/json",
        },
      },
    );
    console.log(`Stored ${alertsOnDay.length} alerts in ${file}`);
  }
}
