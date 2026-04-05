import { formatISO, interval, subDays, type Interval } from "date-fns";
import { addMinutes } from "date-fns/fp";

export function past24HoursInterval(): Interval {
  return interval(subDays(Date.now(), 1), Date.now());
}

export function rightNowInterval(): Interval {
  return interval(Date.now(), addMinutes(1, Date.now()));
}

export function formatISOInterval(interval: Interval) {
  return `${formatISO(interval.start)}/${formatISO(interval.end)}`;
}
