export async function fetchAs<T>(url: string): Promise<T> {
  try {
    const response = await fetch(url);
    if (!response.ok) {
      throw Error(`Non 200 status: ${response.status}`);
    }

    return (await response.json()) as T;
  } catch (e) {
    throw new Error(`fetchAs: ${url}`, { cause: e });
  }
}
