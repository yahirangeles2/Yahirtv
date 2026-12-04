export default {
  async fetch(request, env) {
    const url = new URL(request.url);

    if (request.method === "OPTIONS") {
      return new Response(null, { headers: corsHeaders() });
    }

    if (url.pathname !== "/v1/catalog") {
      return json({ error: "Not found" }, 404);
    }

    if (!env.TMDB_API_KEY) {
      return json({ error: "TMDB API is not configured" }, 503);
    }

    const allowedSections = new Set([
      "popular_movies",
      "top_movies",
      "trending_movies",
      "popular_series"
    ]);
    const section = url.searchParams.get("section") || "popular_movies";
    if (!allowedSections.has(section)) {
      return json({ error: "Invalid catalog section" }, 400);
    }

    const page = Math.max(1, Math.min(20, Number(url.searchParams.get("page") || 1)));
    const tmdbUrl = new URL(sectionEndpoint(section));
    tmdbUrl.searchParams.set("api_key", env.TMDB_API_KEY);
    tmdbUrl.searchParams.set("language", "es-MX");
    if (section !== "trending_movies") tmdbUrl.searchParams.set("page", String(page));

    const cache = caches.default;
    const cached = await cache.match(request);
    if (cached) return cached;

    const upstream = await fetch(tmdbUrl.toString(), {
      headers: { accept: "application/json" }
    });

    if (!upstream.ok) {
      return json({ error: "Catalog provider unavailable" }, upstream.status);
    }

    const payload = await upstream.json();
    const items = (payload.results || []).map((item) => ({
      id: item.id,
      title: item.title || item.name,
      overview: item.overview || "",
      posterUrl: item.poster_path
        ? `${env.TMDB_IMAGE_BASE || "https://image.tmdb.org/t/p/w780"}${item.poster_path}`
        : null,
      backdropUrl: item.backdrop_path
        ? `${env.TMDB_IMAGE_BASE || "https://image.tmdb.org/t/p/w780"}${item.backdrop_path}`
        : null,
      rating: item.vote_average || 0,
      releaseDate: item.release_date || item.first_air_date || ""
    }));

    const response = json({ section, page, items }, 200);
    response.headers.set("Cache-Control", "public, max-age=300, s-maxage=3600");
    await cache.put(request, response.clone());
    return response;
  }
};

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

function json(value, status = 200) {
  return new Response(JSON.stringify(value), {
    status,
    headers: { "Content-Type": "application/json", ...corsHeaders() }
  });
}
