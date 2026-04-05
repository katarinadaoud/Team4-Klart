export async function settleAll<T>(promises: Promise<T>[]) {
  const results = await Promise.allSettled(promises);

  const groups = {
    fulfilled: [] as T[],
    rejected: [] as unknown[],
  };

  for (const result of results) {
    if (result.status === "fulfilled") {
      groups.fulfilled.push(result.value);
      continue;
    }

    groups.rejected.push(result.reason);
  }

  return groups;
}
