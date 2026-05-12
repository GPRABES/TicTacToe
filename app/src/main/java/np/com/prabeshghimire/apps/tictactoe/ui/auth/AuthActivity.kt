package np.com.prabeshghimire.apps.tictactoe.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import np.com.prabeshghimire.apps.tictactoe.auth.AuthState
import np.com.prabeshghimire.apps.tictactoe.auth.AuthViewModel
import np.com.prabeshghimire.apps.tictactoe.ui.MainActivity
import np.com.prabeshghimire.apps.tictactoe.ui.theme.TicTacToeTheme

class AuthActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            TicTacToeTheme {
                val viewModel: AuthViewModel = viewModel()
                val auth by viewModel.authState.collectAsState()
                LaunchedEffect(auth) {
                    if (auth is AuthState.SignedIn) {
                        startActivity(Intent(this@AuthActivity, MainActivity::class.java))
                        finish()
                    }
                }
                LoginScreen(viewModel = viewModel)
            }
        }
    }
}
