package np.com.prabeshghimire.apps.tictactoe.model

data class OnlinePlayer(
    val uid: String = "",
    val name: String = "Opponent",
    val avatar: String = "",
    val symbol: String = "X",
    val rating: Int = 1000
)

enum class RoomStatus { Idle, Searching, Waiting, Playing, OpponentLeft, Finished, Error }

data class OnlineGameState(
    val roomId: String = "",
    val status: RoomStatus = RoomStatus.Idle,
    val me: OnlinePlayer = OnlinePlayer(),
    val opponent: OnlinePlayer? = null,
    val board: List<String?> = List(9) { null },
    val currentTurn: String = "",
    val mySymbol: String = "X",
    val winner: String? = null,
    val winningLine: List<Int>? = null,
    val isDraw: Boolean = false,
    val isGameOver: Boolean = false,
    val mySeconds: Int = 30,
    val opponentSeconds: Int = 30,
    val errorMessage: String? = null
) {
    val isMyTurn: Boolean
        get() = currentTurn.isNotEmpty() && currentTurn == me.uid
}
