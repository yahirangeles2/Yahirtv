package tv.yahirtv.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import tv.yahirtv.app.ui.YahirTvTheme
import tv.yahirtv.app.ui.YahirHome

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { YahirTvTheme { YahirHome() } }
    }
}
