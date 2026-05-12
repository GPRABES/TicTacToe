package np.com.prabeshghimire.apps.tictactoe.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import np.com.prabeshghimire.apps.tictactoe.model.MatchHistoryEntity

@Dao
interface HistoryDao {
    @Query("SELECT * FROM match_history ORDER BY date DESC")
    fun getAllHistory(): Flow<List<MatchHistoryEntity>>

    @Query("SELECT * FROM match_history WHERE ownerUid = :uid ORDER BY date DESC")
    fun getHistoryFor(uid: String): Flow<List<MatchHistoryEntity>>

    @Query("SELECT * FROM match_history WHERE syncedAt = 0")
    suspend fun getUnsynced(): List<MatchHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchHistoryEntity): Long

    @Update
    suspend fun update(match: MatchHistoryEntity)

    @Query("UPDATE match_history SET remoteId = :remoteId, syncedAt = :ts WHERE id = :id")
    suspend fun markSynced(id: Int, remoteId: String, ts: Long)

    @Query("DELETE FROM match_history")
    suspend fun clearHistory()
}
