package np.com.prabeshghimire.apps.tictactoe.ui

import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.privacysandbox.ads.adservices.java.R

class InfoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val info = intent.getStringExtra("info") ?: ""
        val toolbarTitle = when (info) {
            "privacy.html" -> "Privacy Policy"
            "terms.html" -> "Terms of Service"
            "credits.html" -> "Credits"
            else -> "TicTacToe"
        }

        setContent {
            InfoScreen(title = toolbarTitle, url = "file:///android_asset/$info") {
                finish()
                overridePendingTransition(0, 0)
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun InfoScreen(title: String, url: String, onBack: () -> Unit) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(title) },
                    navigationIcon = {
//                        IconButton(onClick = onBack) {
//                            Icon(painterResource(), contentDescription = "Back")))
//                        }
                    }
                )
            }
        ) { padding ->
            AndroidView(
                modifier = Modifier.padding(padding),
                factory = { context ->
                    WebView(context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        webViewClient = WebViewClient()
                        loadUrl(url)
                    }
                },
                update = { webView ->
                    webView.loadUrl(url)
                }
            )
        }
    }
}
