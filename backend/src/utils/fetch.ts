export async function fetchAs<T>(url: string): Promise<T> {
  try {
    const response = await fetch(url);
    return (await response.json()) as Promise<T>;
  } catch (e) {
    throw new Error(`fetchAs: ${url}`, { cause: e });
  }
}
