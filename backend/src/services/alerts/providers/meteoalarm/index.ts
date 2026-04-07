import pLimit from "p-limit";
import invariant from "tiny-invariant";
import {
  fetchAs,
  formatISOInterval,
  logError,
  past24HoursInterval,
  settleAll,
} from "@/utils";
import {
  AwarenessLevels,
  AwarenessTypes,
  NamedProperty,
  type Alert,
  type GetAlertsOptions,
} from "../../types";
import {
  formatISO,
  interval,
  subDays,
  addDays,
  addHours,
  endOfDay,
} from "date-fns";

import type { CapResponse, CapValue } from "./types";
import type { FeatureCollection, Feature, Polygon } from "geojson";

type MeteoalarmResponse = FeatureCollection<
  Polygon,
  {
    countryCode: string;
    supersededAt: string | null;
  }
> & {
  metadata: {
    page: number;
    total_pages: number;
  };
};

type WithLinks = {
  links: {
    type: string;
    rel: string;
    href: string;
  }[];
};

// Senders that set eventAwarenessName in their parameters
const AWARENESS_NAME_SENDERS = ["meteorologi@met.no"];

async function getAlertsPaginated(
  options: GetAlertsOptions,
  page: number,
): Promise<MeteoalarmResponse> {
  const params = new URLSearchParams({
    datetime: formatISOInterval(interval(subDays(new Date(), 1), new Date())),
    active: formatISOInterval(interval(new Date(), endOfDay(new Date()))),
    awareness_level: "2; yellow; Moderate|3; orange; Severe|4; red; Extreme",
    page: page.toString(),
  });

  const response = await fetch(
    `https://api.meteogate.eu/warnings/collections/warnings/locations/ALL?${params}`,
  );

  if (response.status === 204) {
    return {
      type: "FeatureCollection",
      features: [],
      metadata: {
        page: 0,
        total_pages: 0,
      },
    };
  }

  if (response.status !== 200) {
    throw new Error(
      `Failed to fetch alerts from MeteoAlarm (${response.status}): ${response.url}`,
    );
  }

  return (await response.json()) as MeteoalarmResponse;
}

async function getAlertsOld(options: GetAlertsOptions): Promise<Alert[]> {
  const alerts: MeteoalarmResponse["features"] = [];
  const pages = {
    current: 1,
    total: 2,
  };

  while (pages.current <= pages.total) {
    const response = await getAlertsPaginated(options, pages.current);
    alerts.push(...response.features);

    pages.current = response.metadata.page + 1;
    pages.total = response.metadata.total_pages;
    console.log(pages);
  }

  console.log(`Got ${alerts.length} alerts`);

  const nonSupersededAlerts = alerts.filter(
    (alert) => alert.properties.supersededAt === null,
  );
  console.log(
    `Filtered down to ${nonSupersededAlerts.length} non-superseded alerts`,
  );

  const limit = pLimit(10);
  const { fulfilled, rejected } = await settleAll(
    nonSupersededAlerts.map(async (alert) =>
      limit(async () => {
        try {
          const links = (alert as typeof alert & WithLinks).links;
          invariant(links, "GeoJSON must always contain links");

          const capLink = links.find(
            (link) => link.type === "application/json",
          );
          invariant(capLink, "Link to JSON CAP file should always be present");

          const geojsonLink = links.find(
            (link) => link.type === "application/geo+json",
          );
          invariant(
            geojsonLink,
            "Link to GeoJSON file should always be present",
          );

          const [cap, geojson] = await Promise.all([
            fetchAs<CapResponse>(capLink.href),
            fetchAs<Feature>(geojsonLink.href),
          ]);

          return toAlert(cap, geojson, {
            countryCode: alert.properties.countryCode,
          });
        } catch (e) {
          throw new Error(`Error for alert "${alert.id}"`, {
            cause: e,
          });
        }
      }),
    ),
  );

  rejected.forEach((rejection) =>
    logError("Failed to load alert", rejection, {
      service: "alerts",
      provider: "meteoalarm",
    }),
  );

  // const duplicatesRemoved = [
  //   ...new Map(
  //     fulfilled
  //       .sort((a, b) => b.sent.localeCompare(a.sent))
  //       .map((a) => [a.id, a]),
  //   ).values(),
  // ];
  // console.log(
  //   `After removing duplicate IDs we ended up with ${duplicatesRemoved.length} alerts`,
  // );

  return fulfilled;
}

function getParameter(name: string, params: CapValue[]) {
  return params
    .filter((param) => param.valueName === name)
    .map((param) => param.value);
}

type AlertContext = {
  countryCode: string;
};

function toAlert(
  cap: CapResponse,
  feature: Feature,
  context: AlertContext,
): Alert {
  const info =
    cap.info.find((info) => info.language.startsWith("no")) ??
    cap.info.find((info) => info.language.startsWith("en"));

  invariant(info, `At minimum info with language "en" must be provided`);

  const awarenessType = toProperty(
    "AwarenessType",
    AwarenessTypes,
    getParameter("awareness_type", info.parameter),
  );

  const title =
    (AWARENESS_NAME_SENDERS.includes(cap.sender)
      ? getParameter("eventAwarenessName", info.parameter).at(0)
      : null) ?? awarenessType.displayName;

  return {
    id: cap.identifier,
    countryCode: context.countryCode,
    sender: cap.sender,
    sent: cap.sent,
    effective: { from: info.onset, to: info.expires },

    level: toProperty(
      "AwarenessLevel",
      AwarenessLevels,
      getParameter("awareness_level", info.parameter),
    ).name,
    type: awarenessType.name,
    categories: info.category,

    title: title,
    description: info.description ?? null,
    instructions: info.instruction ?? null,
    impacts: getParameter("impacts", info.parameter),
    link: info.web ?? null,

    area: feature,
    areaNames: info.area.map((area) => area.areaDesc),
  };
}

function toProperty<T extends Record<number, NamedProperty>>(
  name: string,
  lookup: T,
  values: string[],
) {
  if (values.length === 0) {
    throw new Error(`No values provided for ${name}`);
  }

  const index = parseInt(values[0]?.split(";")[0]);
  const entry = lookup[index as keyof T];

  if (!entry) {
    throw new Error(`Cannot interpret as ${name}: ${values}`);
  }
  return entry;
}

import { XMLParser } from "fast-xml-parser";
import { ATOM_FEEDS } from "./utils";

// When parsing the Atom feed we only really care about the links
const ALWAYS_ARRAY = ["feed.entry", "feed.entry.link"];

type AlertsFeed = {
  feed: {
    entry?: {
      link: {
        "@_type"?: string;
        "@_href": string;
      }[];
    }[];
  };
};

async function getActiveAlerts() {
  const activeAlerts = new Set<string>();

  const parser = new XMLParser({
    ignoreAttributes: false,
    ignoreDeclaration: true,
    isArray: (_, jpath) => {
      return ALWAYS_ARRAY.includes(jpath.toString());
    },
  });

  await Promise.all(
    ATOM_FEEDS.map(async (feed) => {
      const response = await fetch(feed);
      const xml = await response.text();

      const atom = parser.parse(xml) as AlertsFeed;

      for (const entry of atom.feed.entry ?? []) {
        const capLink = entry.link.find(
          (link) => link["@_type"] === "application/cap+xml",
        );
        invariant(capLink, "Each feed entry must contain a CAP link");

        activeAlerts.add(capLink["@_href"]);
      }
    }),
  );

  return [...activeAlerts];
}

function parseCAP(xml: string) {
  const parser = new XMLParser({
    ignoreAttributes: false,
    ignoreDeclaration: true,
  });

  return parser.parse(xml);
}

async function getAlerts(): Promise<Alert[]> {
  // const activeAlerts = await getActiveAlerts();
  const response = await fetch(
    "https://feeds.meteoalarm.org/api/v1/warnings/feeds-germany/6d03bd63-e635-48d7-b146-2ebb33af86c2",
  );
  const xml = await response.text();

  const cap = parseCAP(xml);
  return [cap];
}

export default {
  getAlerts,
};
