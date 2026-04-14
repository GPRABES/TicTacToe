package np.com.prabeshghimire.apps.tictactoe.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import np.com.prabeshghimire.apps.tictactoe.model.MatchHistoryEntity

@Dao
interface HistoryDao {
    @Query("SELECT * FROM match_history ORDER BY date DESC")
    fun getAllHistory(): Flow<List<MatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchHistoryEntity)

    @Query("DELETE FROM match_history")
    suspend fun clearHistory()
}
