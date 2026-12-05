package tv.yahirtv.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val Backdrop = Color(0xFF08090D)
private val SurfaceDark = Color(0xFF171922)
private val RokuPurple = Color(0xFF6F2DA8)
private val MutedText = Color(0xFFB8BBC7)

private data class CatalogMovie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterUrl: String?,
    val backdropUrl: String?,
    val rating: Double,
    val releaseDate: String,
    val mediaType: String
)
private data class CatalogSection(val key: String, val title: String)

private val catalogSections = listOf(
    CatalogSection("popular_movies", "Películas populares"),
    CatalogSection("top_movies", "Las mejor valoradas"),
    CatalogSection("trending_movies", "Tendencias de la semana"),
    CatalogSection("popular_series", "Series populares")
)

@Composable
fun YahirHome() {
    var selectedSection by remember { mutableStateOf(catalogSections.first()) }
    var itemsBySection by remember { mutableStateOf<Map<String, List<CatalogMovie>>>(emptyMap()) }
    var selectedMovie by remember { mutableStateOf<CatalogMovie?>(null) }
    var playerUrl by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        loading = true
        error = null
        try {
            itemsBySection = withContext(Dispatchers.IO) {
                catalogSections.associate { it.key to fetchCatalog(it.key) }
            }
        } catch (_: Exception) {
            error = "No se pudo cargar el catálogo. Revisa tu conexión e inténtalo de nuevo."
        } finally { loading = false }
    }

    if (playerUrl != null) {
        HlsPlayerScreen(streamUrl = playerUrl!!, onBack = { playerUrl = null })
        return
    }
    if (selectedMovie != null) {
        DetailScreen(
            movie = selectedMovie!!,
            onBack = { selectedMovie = null },
            onPlay = { url -> playerUrl = url }
        )
        return
    }

    val featured = itemsBySection[selectedSection.key]?.firstOrNull()
    Row(Modifier.fillMaxSize().background(Backdrop)) {
        SideNavigation(selectedSection, { selectedSection = it }, Modifier.width(220.dp).fillMaxHeight())
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            contentPadding = PaddingValues(start = 32.dp, end = 48.dp, top = 28.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(30.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("YAHIR", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("TV", color = RokuPurple, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Spacer(Modifier.weight(1f))
                    Text("PELÍCULAS  ·  SERIES  ·  EN VIVO", color = MutedText, fontSize = 12.sp, letterSpacing = 1.sp)
                }
            }
            item { if (featured != null) FeaturedBanner(featured) { selectedMovie = it } else WelcomeBanner(loading, error) }
            items(catalogSections) { section ->
                CatalogRow(section.title, itemsBySection[section.key].orEmpty(), loading) { selectedMovie = it }
            }
            item { Text("Información de películas y series proporcionada por TMDB.", color = Color(0xFF777B88), fontSize = 12.sp) }
        }
    }
}

@Composable
private fun SideNavigation(selected: CatalogSection, onSelect: (CatalogSection) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.background(Color(0xFF101117)).padding(start = 24.dp, end = 16.dp, top = 38.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("YahirTV", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        Text("EXPLORAR", color = Color(0xFF777B88), fontSize = 11.sp, letterSpacing = 1.5.sp)
        catalogSections.forEach { section ->
            var focused by remember { mutableStateOf(false) }
            val scale by animateFloatAsState(if (focused) 1.04f else 1f, label = "nav-focus")
            Surface(
                onClick = { onSelect(section) },
                modifier = Modifier.fillMaxWidth().scale(scale).onFocusChanged { focused = it.isFocused }.focusable(),
                shape = RoundedCornerShape(8.dp),
                color = when { focused -> Color.White; selected == section -> RokuPurple.copy(alpha = 0.30f); else -> Color.Transparent }
            ) {
                Text(section.title, Modifier.padding(horizontal = 12.dp, vertical = 13.dp), color = if (focused) Backdrop else Color.White, fontSize = 13.sp, fontWeight = if (selected == section) FontWeight.Bold else FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.weight(1f))
        Text("Gratis · Catálogo", color = MutedText, fontSize = 12.sp)
    }
}

@Composable
private fun WelcomeBanner(loading: Boolean, error: String?) {
    Box(Modifier.fillMaxWidth().height(270.dp).background(Brush.horizontalGradient(listOf(Color(0xFF28103E), Color(0xFF11131D), Backdrop)), RoundedCornerShape(14.dp)).padding(30.dp), contentAlignment = Alignment.CenterStart) {
        Column(Modifier.widthIn(max = 500.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (loading) "CARGANDO TU CATÁLOGO" else "BIENVENIDO A YAHIRTV", color = Color(0xFFD8B8F4), fontSize = 12.sp, letterSpacing = 2.sp)
            Text("Historias para descubrir", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text(error ?: "Explora películas y series populares.", color = MutedText, fontSize = 16.sp)
            if (loading) LinearProgressIndicator(color = RokuPurple, trackColor = Color(0xFF38313F))
        }
    }
}

@Composable
private fun FeaturedBanner(movie: CatalogMovie, onOpen: (CatalogMovie) -> Unit) {
    Surface(onClick = { onOpen(movie) }, modifier = Modifier.fillMaxWidth().height(300.dp).focusable(), shape = RoundedCornerShape(12.dp), color = Backdrop) {
        Box {
            movie.backdropUrl?.let { AsyncImage(it, null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
            Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Backdrop, Backdrop.copy(alpha = 0.82f), Color.Transparent))))
            Column(Modifier.align(Alignment.CenterStart).padding(start = 28.dp, end = 24.dp).widthIn(max = 520.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("DESTACADO", color = Color(0xFFD8B8F4), fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                Text(movie.title, color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("★ ${"%.1f".format(movie.rating)}   ${movie.releaseDate.take(4)}", color = Color.White, fontSize = 15.sp)
                if (movie.overview.isNotBlank()) Text(movie.overview, color = MutedText, fontSize = 14.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun CatalogRow(title: String, movies: List<CatalogMovie>, loading: Boolean, onMovieClick: (CatalogMovie) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        when {
            movies.isNotEmpty() -> LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(movies, key = { "${it.mediaType}:${it.id}" }) { movie -> PosterCard(movie) { onMovieClick(movie) } }
            }
            loading -> Text("Cargando títulos…", color = MutedText, fontSize = 14.sp)
            else -> Text("No hay títulos disponibles.", color = MutedText, fontSize = 14.sp)
        }
    }
}

@Composable
private fun PosterCard(movie: CatalogMovie, onClick: (CatalogMovie) -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.08f else 1f, label = "poster-focus")
    Surface(onClick = { onClick(movie) }, modifier = Modifier.width(150.dp).height(250.dp).scale(scale).onFocusChanged { focused = it.isFocused }.focusable(), shape = RoundedCornerShape(10.dp), color = SurfaceDark, border = if (focused) BorderStroke(3.dp, Color.White) else null, shadowElevation = if (focused) 12.dp else 2.dp) {
        Box {
            movie.posterUrl?.let { AsyncImage(it, movie.title, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop) } ?: Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(RokuPurple, SurfaceDark))), contentAlignment = Alignment.Center) { Text(movie.title, Modifier.padding(12.dp), color = Color.White, fontWeight = FontWeight.Bold) }
            Box(Modifier.fillMaxWidth().height(76.dp).align(Alignment.BottomCenter).background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.92f)))))
            Column(Modifier.align(Alignment.BottomStart).padding(10.dp)) {
                Text(movie.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("★ ${"%.1f".format(movie.rating)}", color = Color(0xFFFFD166), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun DetailScreen(movie: CatalogMovie, onBack: () -> Unit, onPlay: (String) -> Unit) {
    var loading by remember(movie.id, movie.mediaType) { mutableStateOf(false) }
    var playbackError by remember(movie.id, movie.mediaType) { mutableStateOf<String?>(null) }
    Box(Modifier.fillMaxSize().background(Backdrop)) {
        movie.backdropUrl?.let { AsyncImage(it, null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Backdrop, Backdrop.copy(alpha = 0.88f), Color.Transparent))))
        Column(Modifier.fillMaxSize().padding(48.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedButton(onClick = onBack) { Text("← Volver") }
            Spacer(Modifier.height(90.dp))
            Text(movie.title, color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold, maxLines = 2)
            Text("★ ${"%.1f".format(movie.rating)}   ${movie.releaseDate.take(4)}", color = Color(0xFFFFD166), fontSize = 16.sp)
            Text(movie.overview.ifBlank { "No hay descripción disponible." }, color = MutedText, fontSize = 16.sp, modifier = Modifier.widthIn(max = 620.dp), maxLines = 5)
            Button(onClick = { loading = true; playbackError = null }, enabled = !loading, colors = ButtonDefaults.buttonColors(containerColor = RokuPurple)) {
                Text(if (loading) "Conectando…" else "Reproducir")
            }
            playbackError?.let { Text(it, color = Color(0xFFFF9A9A), fontSize = 14.sp) }
        }
    }
    LaunchedEffect(loading) {
        if (loading) {
            try {
                val stream = withContext(Dispatchers.IO) { fetchLicensedHls(movie.mediaType, movie.id) }
                onPlay(stream)
            } catch (_: Exception) {
                playbackError = "No hay una transmisión HLS autorizada disponible para este título."
            } finally { loading = false }
        }
    }
}

private fun fetchCatalog(section: String): List<CatalogMovie> {
    val connection = (URL("${BuildConfig.YAHIRTV_API_BASE}v1/catalog?section=$section&page=1").openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"; connectTimeout = 10_000; readTimeout = 15_000
    }
    try {
        if (connection.responseCode !in 200..299) error("Catalog request failed")
        val results = JSONObject(connection.inputStream.bufferedReader().use { it.readText() }).getJSONArray("items")
        return List(results.length()) { index ->
            val item = results.getJSONObject(index)
            CatalogMovie(item.getInt("id"), item.optString("title", "Sin título"), item.optString("overview", ""), item.optString("posterUrl").takeIf(String::isNotBlank), item.optString("backdropUrl").takeIf(String::isNotBlank), item.optDouble("rating", 0.0), item.optString("releaseDate", ""), item.optString("mediaType", "movie"))
        }
    } finally { connection.disconnect() }
}

private fun fetchLicensedHls(mediaType: String, id: Int): String {
    require(mediaType == "movie" || mediaType == "tv") { "Unsupported media type" }
    val connection = (URL("${BuildConfig.YAHIRTV_API_BASE}v1/playback/$mediaType/$id").openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"; connectTimeout = 10_000; readTimeout = 15_000
    }
    try {
        if (connection.responseCode !in 200..299) error("No authorized stream")
        val payload = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        val type = payload.optString("type")
        val stream = payload.optString("url")
        val uri = java.net.URI(stream)
        require(type == "hls" && uri.scheme.equals("https", true) && uri.path.endsWith(".m3u8", true)) { "Invalid HLS response" }
        return stream
    } finally { connection.disconnect() }
}
