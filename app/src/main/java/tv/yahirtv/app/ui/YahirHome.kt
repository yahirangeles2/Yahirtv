package tv.yahirtv.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private data class Channel(val name: String, val category: String)

private val demoChannels = listOf(
    Channel("Canal autorizado 1", "En vivo"),
    Channel("Canal autorizado 2", "Noticias"),
    Channel("Canal autorizado 3", "Películas"),
    Channel("Canal autorizado 4", "Infantil"),
    Channel("Canal autorizado 5", "Deportes")
)

@Composable
fun YahirHome() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Text("YahirTV", style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Text("Televisión gratis y legal", color = Color(0xFFBFC7D5))
        }
        item {
            Text("Inicio", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(demoChannels) { channel -> ChannelCard(channel) }
            }
        }
        item {
            Text("Todos los canales", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(demoChannels) { channel -> ChannelCard(channel) }
            }
        }
    }
}

@Composable
private fun ChannelCard(channel: Channel) {
    Card(
        onClick = { /* Selección de canal: se conectará al catálogo autorizado */ },
        modifier = Modifier.width(280.dp).height(158.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomStart) {
            Text(channel.name, Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
        }
    }
}
