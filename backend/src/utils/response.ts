import { resolver } from "hono-openapi";
import { z } from "zod";

const GenericErrorSchema = z
  .object({
    error: z.object({
      message: z.string(),
    }),
  })
  .meta({
    ref: "Error",
  });

export const serverError = {
  500: {
    description: "Internal Server Error",
    content: {
      "application/json": {
        schema: resolver(GenericErrorSchema),
      },
    },
  },
};

export const validationError = {
  400: {
    description: "Invalid Request",
    content: {
      "application/json": {
        schema: resolver(GenericErrorSchema),
      },
    },
  },
};

export function successResponse(schema: z.ZodSchema) {
  return {
    200: {
      description: "Success",
      content: {
        "application/json": {
          schema: resolver(schema),
        },
      },
    },
  };
}
