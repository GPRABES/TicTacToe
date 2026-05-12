package np.com.prabeshghimire.apps.tictactoe.model

data class User(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val avatar: String = "",
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val rating: Int = 1000,
    val gamesPlayed: Int = 0,
    val isAnonymous: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val winRate: Float
        get() = if (gamesPlayed == 0) 0f else wins.toFloat() / gamesPlayed.toFloat()
}
