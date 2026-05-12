package np.com.prabeshghimire.apps.tictactoe.ui.online

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import np.com.prabeshghimire.apps.tictactoe.model.RoomStatus
import np.com.prabeshghimire.apps.tictactoe.ui.theme.TicTacToeTheme
import np.com.prabeshghimire.apps.tictactoe.viewmodel.OnlineGameViewModel

class OnlineLobbyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            TicTacToeTheme {
                val viewModel: OnlineGameViewModel = viewModel()
                LaunchedEffect(Unit) { viewModel.connectAndIdentify() }
                val state by viewModel.state.collectAsState()
                val showGame = state.status == RoomStatus.Playing ||
                    state.status == RoomStatus.Finished ||
                    state.status == RoomStatus.OpponentLeft

                BackHandler(enabled = showGame) {
                    viewModel.leaveRoom()
                }

                AnimatedContent(
                    targetState = showGame,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "online-content"
                ) { game ->
                    if (game) {
                        OnlineGameScreen(viewModel = viewModel, onBack = { viewModel.leaveRoom() })
                    } else {
                        OnlineLobbyScreen(viewModel = viewModel, onBack = { finish() })
                    }
                }
            }
        }
    }
}
