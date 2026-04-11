package np.com.prabeshghimire.apps.tictactoe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel

class FriendActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sharedPreferences = getSharedPreferences("settings", MODE_PRIVATE)
        
        val player1Img = sharedPreferences.getInt("player_1_img_with_friend", R.drawable.ic_boy)
        val player2Img = sharedPreferences.getInt("player_2_img_with_friend", R.drawable.ic_girl)
        val player1Flag = sharedPreferences.getInt("player_1_flag", R.drawable.ic_circle)
        val player2Flag = sharedPreferences.getInt("player_2_flag", R.drawable.ic_cross)
        
        val color1 = Color(ContextCompat.getColor(this, sharedPreferences.getInt("player_1_score_background", R.color.blue)))
        val color2 = Color(ContextCompat.getColor(this, sharedPreferences.getInt("player_2_score_background", R.color.lightgreen)))

        setContent {
            val viewModel: TicTacToeViewModel = viewModel()
            val state = viewModel.state.collectAsState().value
            
            TicTacToeScreen(
                title = getString(R.string.app_name),
                onBack = { finish(); overridePendingTransition(0, 0) },
                state = state,
                onBoxClick = { viewModel.onBoxClick(it, false) },
                onReset = { viewModel.resetGame() },
                player1Img = player1Img,
                player2Img = player2Img,
                player1Flag = player1Flag,
                player2Flag = player2Flag,
                player1Color = color1,
                player2Color = color2
            )
        }
    }
}
