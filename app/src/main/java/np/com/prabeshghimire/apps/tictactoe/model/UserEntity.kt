package np.com.prabeshghimire.apps.tictactoe.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val displayName: String,
    val email: String,
    val avatar: String = "",
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val rating: Int = 1000,
    val gamesPlayed: Int = 0,
    val isAnonymous: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncedAt: Long = 0L
) {
    fun toDomain() = User(
        uid = uid,
        displayName = displayName,
        email = email,
        avatar = avatar,
        wins = wins,
        losses = losses,
        draws = draws,
        rating = rating,
        gamesPlayed = gamesPlayed,
        isAnonymous = isAnonymous,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(u: User, syncedAt: Long = System.currentTimeMillis()) = UserEntity(
            uid = u.uid,
            displayName = u.displayName,
            email = u.email,
            avatar = u.avatar,
            wins = u.wins,
            losses = u.losses,
            draws = u.draws,
            rating = u.rating,
            gamesPlayed = u.gamesPlayed,
            isAnonymous = u.isAnonymous,
            createdAt = u.createdAt,
            updatedAt = u.updatedAt,
            syncedAt = syncedAt
        )
    }
}
