package np.com.prabeshghimire.apps.tictactoe.data

import kotlinx.coroutines.flow.Flow
import np.com.prabeshghimire.apps.tictactoe.model.MatchHistoryEntity

class HistoryRepository(private val historyDao: HistoryDao) {
    val allHistory: Flow<List<MatchHistoryEntity>> = historyDao.getAllHistory()

    suspend fun insertMatch(match: MatchHistoryEntity) {
        historyDao.insertMatch(match)
    }

    suspend fun clearHistory() {
        historyDao.clearHistory()
    }
}
