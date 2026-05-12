package np.com.prabeshghimire.apps.tictactoe.model

data class TicGameState(
    val player1: TicPlayer = TicPlayer.X,
    val player2: TicPlayer = TicPlayer.O,
    val currentPlayer: TicPlayer = player1,
    val board: List<TicPlayer?> = List(9) { null },
    val player1Score: Int = 0,
    val player2Score: Int = 0,
    val isGameOver: Boolean = false,
    val winner: TicPlayer? = null,
    val isDraw: Boolean = false
)
