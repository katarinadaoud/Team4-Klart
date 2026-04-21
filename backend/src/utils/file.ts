import { UTCDate } from "@date-fns/utc";
import { formatISO } from "date-fns";

export function getAlertsFileName(date: UTCDate) {
  const formattedDate = formatISO(date, { representation: "date" });
  return `${formattedDate}.json`;
}
