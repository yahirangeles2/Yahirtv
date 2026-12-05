package tv.yahirtv.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tv.yahirtv.app.ui.LiveTvScreen
import tv.yahirtv.app.ui.YahirHome

@Composable
fun YahirApp() {
    var showLiveTv by remember { mutableStateOf(false) }
    BackHandler(enabled = showLiveTv) { showLiveTv = false }
    if (showLiveTv) {
        LiveTvScreen(onBack = { showLiveTv = false })
    } else {
        Box(Modifier.fillMaxSize()) {
            YahirHome()
            Button(
                onClick = { showLiveTv = true },
                modifier = Modifier.align(Alignment.TopEnd).padding(18.dp)
            ) { Text("TV en vivo") }
        }
    }
}
