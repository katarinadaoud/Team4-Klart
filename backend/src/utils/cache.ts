type CacheOptions = {
  key: string;
  ttlSeconds: number;
  fetchFn: () => Promise<Response>;
  executionCtx: ExecutionContext;
};

export async function cacheResponse(options: CacheOptions): Promise<Response> {
  const cache = caches.default;
  const key = new Request(`https://api.klrt.no/_cache/${options.key}`);

  let response = await cache.match(key);
  if (response) {
    response = new Response(response.body, response);
    response.headers.set("X-Klrt-Cache", "HIT");

    return response;
  }

  response = await options.fetchFn();
  response = new Response(response.body, {
    headers: {
      ...Object.fromEntries(response.headers),
      "Cache-Control": `s-maxage=${options.ttlSeconds}, max-age=${options.ttlSeconds}`,
    },
  });

  response.headers.set("X-Klrt-Cache", "MISS");
  options.executionCtx.waitUntil(cache.put(key, response.clone()));

  return response;
}
