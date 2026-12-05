package tv.yahirtv.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

private data class LiveChannel(val id: String, val name: String, val category: String, val source: String)

@Composable
fun LiveTvScreen(onBack: () -> Unit) {
    var channels by remember { mutableStateOf<List<LiveChannel>>(emptyList()) }
    var selected by remember { mutableStateOf<Pair<LiveChannel, String>?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var openingId by remember { mutableStateOf<String?>(null) }

    BackHandler(onBack = { if (selected != null) selected = null else onBack() })

    LaunchedEffect(Unit) {
        try {
            channels = withContext(Dispatchers.IO) { fetchLiveChannels() }
        } catch (_: Exception) {
            error = "No se pudo cargar la guía de TV en vivo. Inténtalo de nuevo."
        } finally { loading = false }
    }

    val current = selected
    if (current != null) {
        HlsPlayerScreen(streamUrl = current.second, onBack = { selected = null })
        return
    }

    MaterialTheme {
        Column(Modifier.fillMaxSize().background(Color(0xFF08090D)).padding(horizontal = 32.dp, vertical = 24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onBack) { Text("← Inicio") }
                Text("  TV en vivo", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
            Text("Canales disponibles", color = Color(0xFFB8BBC7), modifier = Modifier.padding(top = 8.dp, bottom = 16.dp))
            when {
                loading -> CircularProgressIndicator(color = Color(0xFF6F2DA8))
                error != null -> Text(error!!, color = Color(0xFFFF9A9A))
                channels.isEmpty() -> Text("No hay canales disponibles.", color = Color(0xFFB8BBC7))
                else -> LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(channels, key = { it.id }) { channel ->
                        Card(
                            onClick = { openingId = channel.id; error = null },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF171922))
                        ) {
                            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                                Text(channel.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                                Text("${channel.category} · ${channel.source}", color = Color(0xFFB8BBC7), fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(openingId) {
        val id = openingId ?: return@LaunchedEffect
        try {
            val streamUrl = withContext(Dispatchers.IO) { fetchLiveStream(id) }
            selected = channels.first { it.id == id } to streamUrl
        } catch (_: Exception) {
            error = "No se pudo abrir el canal. Puede estar temporalmente fuera de servicio."
        } finally { openingId = null }
    }
}

private fun fetchLiveChannels(): List<LiveChannel> {
    val connection = (URL("${BuildConfig.YAHIRTV_API_BASE}v1/live/channels").openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"; connectTimeout = 10_000; readTimeout = 15_000
    }
    try {
        if (connection.responseCode !in 200..299) error("Live channel catalog unavailable")
        val array = JSONObject(connection.inputStream.bufferedReader().use { it.readText() }).getJSONArray("channels")
        return List(array.length()) { index ->
            val item = array.getJSONObject(index)
            LiveChannel(item.getString("id"), item.getString("name"), item.getString("category"), item.getString("source"))
        }
    } finally { connection.disconnect() }
}

private fun fetchLiveStream(id: String): String {
    require(id.matches(Regex("[a-z0-9-]+"))) { "Invalid channel id" }
    val connection = (URL("${BuildConfig.YAHIRTV_API_BASE}v1/live/$id").openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"; connectTimeout = 10_000; readTimeout = 15_000
    }
    try {
        if (connection.responseCode !in 200..299) error("Live stream unavailable")
        val payload = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        val stream = payload.getString("url")
        val uri = URI(stream)
        require(uri.scheme.equals("https", true) && uri.path.lowercase().endsWith(".m3u8")) { "Invalid HLS URL" }
        return stream
    } finally { connection.disconnect() }
}
