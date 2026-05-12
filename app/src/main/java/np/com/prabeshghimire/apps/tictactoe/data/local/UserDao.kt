package np.com.prabeshghimire.apps.tictactoe.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import np.com.prabeshghimire.apps.tictactoe.model.UserEntity

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    fun observe(uid: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun get(uid: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)

    @Query("UPDATE users SET wins = wins + :w, losses = losses + :l, draws = draws + :d, gamesPlayed = gamesPlayed + 1, rating = rating + :ratingDelta, updatedAt = :ts WHERE uid = :uid")
    suspend fun applyResult(uid: String, w: Int, l: Int, d: Int, ratingDelta: Int, ts: Long)

    @Query("DELETE FROM users WHERE uid = :uid")
    suspend fun delete(uid: String)

    @Query("UPDATE users SET syncedAt = :ts WHERE uid = :uid")
    suspend fun markSynced(uid: String, ts: Long)
}
