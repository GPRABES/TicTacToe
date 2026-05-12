package np.com.prabeshghimire.apps.tictactoe.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import np.com.prabeshghimire.apps.tictactoe.auth.AuthManager
import np.com.prabeshghimire.apps.tictactoe.data.local.HistoryDao
import np.com.prabeshghimire.apps.tictactoe.data.remote.FirestoreSource
import np.com.prabeshghimire.apps.tictactoe.model.MatchHistoryEntity

class HistoryRepository(
    private val historyDao: HistoryDao,
    private val firestore: FirestoreSource,
    private val authManager: AuthManager
) {
    fun observeHistory(): Flow<List<MatchHistoryEntity>> = flow {
        val uid = authManager.currentUid
        if (uid == null) {
            historyDao.getAllHistory().collect { emit(it) }
        } else {
            historyDao.getHistoryFor(uid).collect { emit(it) }
        }
    }

    suspend fun insert(match: MatchHistoryEntity) {
        val uid = authManager.currentUid.orEmpty()
        val entity = match.copy(ownerUid = uid)
        val rowId = historyDao.insertMatch(entity)
        if (firestore.isAvailable && uid.isNotEmpty()) {
            firestore.uploadMatch(entity).onSuccess { remoteId ->
                historyDao.markSynced(rowId.toInt(), remoteId, System.currentTimeMillis())
            }
        }
    }

    suspend fun syncUp() {
        if (!firestore.isAvailable) return
        val uid = authManager.currentUid ?: return
        historyDao.getUnsynced()
            .filter { it.ownerUid == uid }
            .forEach { entity ->
                firestore.uploadMatch(entity).onSuccess { remoteId ->
                    historyDao.markSynced(entity.id, remoteId, System.currentTimeMillis())
                }
            }
    }

    suspend fun syncDown() {
        if (!firestore.isAvailable) return
        val uid = authManager.currentUid ?: return
        firestore.fetchMatches(uid).onSuccess { remote ->
            remote.forEach { historyDao.insertMatch(it.copy(ownerUid = uid)) }
        }
    }

    suspend fun clear() = historyDao.clearHistory()
}
