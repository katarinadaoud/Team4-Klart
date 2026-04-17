import { validator as v } from "hono-openapi";
import { ValidationTargets } from "hono";
import { HTTPException } from "hono/http-exception";
import { z } from "zod";

export const validator = <
  T extends z.ZodSchema,
  Target extends keyof ValidationTargets,
>(
  target: Target,
  schema: T,
) =>
  v(target, schema, (result) => {
    if (!result.success) {
      throw new HTTPException(400, {
        message: "Invalid Request",
        cause: result.error,
      });
    }
  });
