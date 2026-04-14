package np.com.prabeshghimire.apps.tictactoe.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val avatarResId: Int,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val globalRank: Int = 0
)
