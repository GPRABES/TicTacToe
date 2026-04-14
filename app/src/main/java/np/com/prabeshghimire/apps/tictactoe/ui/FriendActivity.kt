package np.com.prabeshghimire.apps.tictactoe.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import np.com.prabeshghimire.apps.tictactoe.R
import np.com.prabeshghimire.apps.tictactoe.data.AppDatabase
import np.com.prabeshghimire.apps.tictactoe.data.HistoryRepository
import np.com.prabeshghimire.apps.tictactoe.viewmodel.TicTacToeViewModel
import np.com.prabeshghimire.apps.tictactoe.viewmodel.factory.TicTacToeViewModelFactory

class FriendActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        super.onCreate(savedInstanceState)
        
        val player1Img = R.drawable.ic_boy_3
        val player2Img = R.drawable.ic_girl_2
        
        val database = AppDatabase.getDatabase(this)
        val repository = HistoryRepository(database.historyDao())
        val factory = TicTacToeViewModelFactory(repository)

        setContent {
            val viewModel: TicTacToeViewModel = viewModel(factory = factory)
            val state = viewModel.state.collectAsState().value
            
            TicTacToeScreen(
                title = getString(R.string.app_name),
                onBack = { finish(); overridePendingTransition(0, 0) },
                state = state,
                onBoxClick = { viewModel.onBoxClick(it, false) },
                onReset = { viewModel.resetGame() },
                player1Img = player1Img,
                player2Img = player2Img
            )
        }
    }
}
