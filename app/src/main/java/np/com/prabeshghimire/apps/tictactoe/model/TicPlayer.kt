package np.com.prabeshghimire.apps.tictactoe.model

import androidx.annotation.DrawableRes
import np.com.prabeshghimire.apps.tictactoe.R

data class TicPlayer(
    val name: String,
    @DrawableRes val avatarRes: Int,
    val isUser: Boolean = true
) {
    companion object {
        val X = TicPlayer("Player X", R.drawable.ic_boy_1)
        val O = TicPlayer("Player O", R.drawable.ic_girl_1)
        val COMPUTER = TicPlayer("Computer", R.drawable.ic_computer, isUser = false)
    }
}
