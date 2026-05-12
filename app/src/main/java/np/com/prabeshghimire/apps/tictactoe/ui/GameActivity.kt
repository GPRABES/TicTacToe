package np.com.prabeshghimire.apps.tictactoe.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import np.com.prabeshghimire.apps.tictactoe.R
import np.com.prabeshghimire.apps.tictactoe.TicTacToeApp
import np.com.prabeshghimire.apps.tictactoe.model.TicPlayer
import np.com.prabeshghimire.apps.tictactoe.ui.theme.TicTacToeTheme
import np.com.prabeshghimire.apps.tictactoe.viewmodel.TicTacToeViewModel
import np.com.prabeshghimire.apps.tictactoe.viewmodel.factory.TicTacToeViewModelFactory

class GameActivity : ComponentActivity() {
    companion object {
        const val EXTRA_GAME_MODE = "extra_game_mode"
        const val MODE_COMPUTER = "mode_computer"
        const val MODE_FRIEND = "mode_friend"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val gameMode = intent.getStringExtra(EXTRA_GAME_MODE) ?: MODE_COMPUTER
        val isVsComputer = gameMode == MODE_COMPUTER

        setContent {
            TicTacToeTheme {
                val viewModel: TicTacToeViewModel = viewModel(factory = TicTacToeViewModelFactory())
                val state by viewModel.state.collectAsState()
                val currentUser = TicTacToeApp.instance.authManager.currentUser
                LaunchedEffect(Unit) {
                    val player1 = TicPlayer(
                        name = currentUser?.displayName?.ifBlank { "You" } ?: "You",
                        avatarRes = R.drawable.ic_boy_3
                    )
                    val player2 = if (isVsComputer)
                        TicPlayer.COMPUTER
                    else
                        TicPlayer("Friend", R.drawable.ic_girl_2)
                    viewModel.configure(vsComputer = isVsComputer, player1 = player1, player2 = player2)
                }
                TicTacToeScreen(
                    title = if (isVsComputer) "Versus AI" else "Local 2-Player",
                    state = state,
                    onBoxClick = { viewModel.onBoxClick(it, isVsComputer) },
                    onReset = { viewModel.resetGame() },
                    onBack = { finish() },
                    winningLine = viewModel.currentWinningLine
                )
            }
        }
    }
}
