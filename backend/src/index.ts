import { Hono } from "hono";
import alerts from "@/routes/alerts";

export type Env = {
  Bindings: {
    KLART_BUCKET: R2Bucket;
  };
};

const app = new Hono();

app.get("/", (c) => {
  return c.text("Hello Hono!");
});

app.route("/v1", new Hono().route("/alerts", alerts));

export default app;
// have Hono handle errors at top level
// AND "WARNING: Weather Alerts are unvailable at the moment. Please consult your national agency!
//
// Plan:
// 1) Use country feeds to get all unique CAP urls
// 2) Convert CAP file to our format (also look into coordinate rounding)
// 3) ???
// 4) Profit
