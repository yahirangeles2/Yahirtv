# YahirTV API proxy

Este Worker mantiene la API key de TMDB fuera de Android y de GitHub.

## Requisitos

```bash
npm install -g wrangler
wrangler login
```

## Configurar el secreto

```bash
cd worker
wrangler secret put TMDB_API_KEY
```

## Desarrollo local

```bash
wrangler dev
```

El endpoint local será:

```text
http://localhost:8787/v1/catalog?section=popular_movies&page=1
```

## Desplegar

```bash
wrangler deploy
```

Secciones disponibles:

- `popular_movies`
- `top_movies`
- `trending_movies`
- `popular_series`
