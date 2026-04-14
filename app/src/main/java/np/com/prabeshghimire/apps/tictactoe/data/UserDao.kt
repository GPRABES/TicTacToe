package np.com.prabeshghimire.apps.tictactoe.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import np.com.prabeshghimire.apps.tictactoe.model.UserEntity

@Dao
interface UserDao {
    @Query("SELECT * FROM users LIMIT 1")
    fun getUser(): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET wins = wins + 1 WHERE id = :userId")
    suspend fun incrementWins(userId: Int)

    @Query("UPDATE users SET losses = losses + 1 WHERE id = :userId")
    suspend fun incrementLosses(userId: Int)

    @Query("UPDATE users SET draws = draws + 1 WHERE id = :userId")
    suspend fun incrementDraws(userId: Int)
}
