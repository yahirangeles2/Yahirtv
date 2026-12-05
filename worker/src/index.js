export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method === "OPTIONS") return new Response(null, { headers: corsHeaders() });
    if (request.method !== "GET") return json({ error: "Method not allowed" }, 405);

    if (url.pathname === "/v1/playback" || url.pathname.startsWith("/v1/playback/")) {
      return playbackResponse(url, env);
    }
    if (url.pathname !== "/v1/catalog") return json({ error: "Not found" }, 404);
    if (!env.TMDB_API_KEY) return json({ error: "TMDB API is not configured" }, 503);

    const allowedSections = new Set(["popular_movies", "top_movies", "trending_movies", "popular_series"]);
    const section = url.searchParams.get("section") || "popular_movies";
    if (!allowedSections.has(section)) return json({ error: "Invalid catalog section" }, 400);
    const pageValue = Number(url.searchParams.get("page") || 1);
    const page = Number.isFinite(pageValue) ? Math.max(1, Math.min(20, Math.floor(pageValue))) : 1;
    const tmdbUrl = new URL(sectionEndpoint(section));
    tmdbUrl.searchParams.set("api_key", env.TMDB_API_KEY);
    tmdbUrl.searchParams.set("language", "es-MX");
    if (section !== "trending_movies") tmdbUrl.searchParams.set("page", String(page));

    const cache = caches.default;
    const cached = await cache.match(request);
    if (cached) return cached;
    const upstream = await fetch(tmdbUrl.toString(), { headers: { accept: "application/json" } });
    if (!upstream.ok) return json({ error: "Catalog provider unavailable" }, upstream.status);
    const payload = await upstream.json();
    const mediaType = section === "popular_series" ? "tv" : "movie";
    const items = (payload.results || []).map((item) => ({
      id: item.id,
      title: item.title || item.name,
      overview: item.overview || "",
      posterUrl: item.poster_path ? `${env.TMDB_IMAGE_BASE || "https://image.tmdb.org/t/p/w780"}${item.poster_path}` : null,
      backdropUrl: item.backdrop_path ? `${env.TMDB_IMAGE_BASE || "https://image.tmdb.org/t/p/w780"}${item.backdrop_path}` : null,
      rating: item.vote_average || 0,
      releaseDate: item.release_date || item.first_air_date || "",
      mediaType
    }));
    const response = json({ section, page, items }, 200);
    response.headers.set("Cache-Control", "public, max-age=300, s-maxage=3600");
    await cache.put(request, response.clone());
    return response;
  }
};

async function playbackResponse(url, env) {
  const match = url.pathname.match(/^\/v1\/playback\/(movie|tv)\/(\d+)$/);
  if (!match) return json({ error: "Invalid playback request" }, 400);
  if (!env.MEDIA_CATALOG_JSON || !env.MEDIA_ALLOWED_HOSTS) return json({ error: "Licensed playback is not configured" }, 503);

  let catalog;
  let allowedHosts;
  try {
    catalog = JSON.parse(env.MEDIA_CATALOG_JSON);
    allowedHosts = new Set(env.MEDIA_ALLOWED_HOSTS.split(",").map((host) => host.trim().toLowerCase()).filter(Boolean));
  } catch {
    return json({ error: "Playback configuration is invalid" }, 503);
  }
  const mediaType = match[1];
  const mediaId = Number(match[2]);
  const entry = catalog[`${mediaType}:${mediaId}`];
  if (!entry || entry.authorized !== true || entry.type !== "hls" || typeof entry.url !== "string") {
    return json({ error: "No authorized stream for this title" }, 404);
  }

  let streamUrl;
  try { streamUrl = new URL(entry.url); } catch { return json({ error: "Invalid stream URL" }, 503); }
  if (streamUrl.protocol !== "https:" || !allowedHosts.has(streamUrl.hostname.toLowerCase()) || !streamUrl.pathname.toLowerCase().endsWith(".m3u8")) {
    return json({ error: "Stream URL is not allowed" }, 403);
  }
  return json({ mediaType, id: mediaId, type: "hls", url: streamUrl.toString() }, 200, {
    "Cache-Control": "no-store, private",
    "Referrer-Policy": "no-referrer"
  });
}

function sectionEndpoint(section) {
  switch (section) {
    case "top_movies": return "https://api.themoviedb.org/3/movie/top_rated";
    case "trending_movies": return "https://api.themoviedb.org/3/trending/movie/week";
    case "popular_series": return "https://api.themoviedb.org/3/tv/popular";
    default: return "https://api.themoviedb.org/3/movie/popular";
  }
}

function corsHeaders() {
  return {
    "Access-Control-Allow-Origin": "*",
    "Access-Control-Allow-Methods": "GET, OPTIONS",
    "Access-Control-Allow-Headers": "Content-Type"
  };
}

function json(value, status = 200, extraHeaders = {}) {
  return new Response(JSON.stringify(value), {
    status,
    headers: { "Content-Type": "application/json", ...corsHeaders(), ...extraHeaders }
  });
}
