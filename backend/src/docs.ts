import { Scalar } from "@scalar/hono-api-reference";
import { GenerateSpecOptions } from "hono-openapi";

export const OPENAPI_SPEC_OPTIONS: Partial<GenerateSpecOptions> = {
  documentation: {
    info: {
      title: "Klart API",
      version: "0.0.1",
      description: "Documentation for the Klart API.",
    },
    tags: [
      {
        name: "Alerts",
        description:
          "Access aggregated weather alerts from multiple providers.\n\nProviders:\n- [MeteoAlarm](https://meteoalarm.org)\n- [Norges vassdrags- og energidirektorat (NVE)](https://nve.no) (coming soon)",
      },
      {
        name: "Bakery",
        description:
          "Returns shader ready, intensity only PNGs baked from [Victoria WMS](https://public-victoria.met.no/docs) data. These textures allow for more flexible visualization of the data than whats possible with stock WMS images.",
      },
    ],
    servers: [{ url: "https://api.klrt.no", description: "Production" }],
  },
};

export const ScalarDocs = Scalar({
  url: "/openapi.json",
  theme: "kepler",
  pageTitle: "API Reference | Klart",
  agent: { disabled: true },
  mcp: { disabled: true },
  hideClientButton: true,
  customCss:
    ".scalar-app .markdown > p:has(+ ul) { --markdown-spacing-md: 0px; }",
});
