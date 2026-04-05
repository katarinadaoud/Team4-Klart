export function logError(
  message: string,
  err: unknown,
  context?: Record<string, unknown>,
) {
  console.error(
    JSON.stringify({
      message,
      error: serializeError(err),
      ...context,
      timestamp: new Date().toISOString(),
    }),
  );
}

function serializeError(err: unknown, depth = 0): unknown {
  if (depth > 10) return "[Max Depth Reached]";
  if (!(err instanceof Error)) return err;

  return {
    name: err.name,
    message: err.message,
    stack: err.stack,
    ...(err.cause !== undefined && {
      cause: serializeError(err.cause, depth + 1),
    }),
  };
}
