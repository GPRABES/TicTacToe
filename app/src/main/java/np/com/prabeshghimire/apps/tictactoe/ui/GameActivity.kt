package np.com.prabeshghimire.apps.tictactoe.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import np.com.prabeshghimire.apps.tictactoe.R
import np.com.prabeshghimire.apps.tictactoe.data.AppDatabase
import np.com.prabeshghimire.apps.tictactoe.data.HistoryRepository
import np.com.prabeshghimire.apps.tictactoe.viewmodel.TicTacToeViewModel
import np.com.prabeshghimire.apps.tictactoe.viewmodel.factory.TicTacToeViewModelFactory

class GameActivity : ComponentActivity() {
    companion object {
        const val EXTRA_GAME_MODE = "extra_game_mode"
        const val MODE_COMPUTER = "mode_computer"
        const val MODE_FRIEND = "mode_friend"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.White.hashCode(),
                Color.White.hashCode()
            )
        )

        super.onCreate(savedInstanceState)

        val gameMode = intent.getStringExtra(EXTRA_GAME_MODE) ?: MODE_COMPUTER
        val isVsComputer = gameMode == MODE_COMPUTER

        val player1Img = R.drawable.ic_boy_3
        val player2Img = if (isVsComputer) R.drawable.ic_computer else R.drawable.ic_girl_2

        val database = AppDatabase.getDatabase(this)
        val repository = HistoryRepository(database.historyDao())
        val factory = TicTacToeViewModelFactory(repository)

        setContent {
            val viewModel: TicTacToeViewModel = viewModel(factory = factory)
            val state by viewModel.state.collectAsState()

            TicTacToeScreen(
                title = if (isVsComputer) "Vs Computer" else "Vs Friend",
                onBack = { finish() },
                state = state,
                onBoxClick = { viewModel.onBoxClick(it, isVsComputer) },
                onReset = { viewModel.resetGame() },
                player1Img = player1Img,
                player2Img = player2Img
            )
        }
    }
}
