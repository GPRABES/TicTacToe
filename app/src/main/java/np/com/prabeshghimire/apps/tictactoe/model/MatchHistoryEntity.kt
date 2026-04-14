package np.com.prabeshghimire.apps.tictactoe.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "match_history")
data class MatchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val result: String, // VICTORY, DRAW, DEFEAT
    val date: Long, // Timestamp
    val player1Name: String,
    val player1Symbol: String,
    val player2Name: String,
    val player2Symbol: String,
    val score1: Int,
    val score2: Int,
    val statusText: String // PERFECT, STALEMATE, WINNER, LOST
)
