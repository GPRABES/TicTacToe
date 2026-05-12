package np.com.prabeshghimire.apps.tictactoe.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import np.com.prabeshghimire.apps.tictactoe.auth.AuthManager
import np.com.prabeshghimire.apps.tictactoe.data.local.UserDao
import np.com.prabeshghimire.apps.tictactoe.data.remote.FirestoreSource
import np.com.prabeshghimire.apps.tictactoe.model.User
import np.com.prabeshghimire.apps.tictactoe.model.UserEntity

class UserRepository(
    private val userDao: UserDao,
    private val firestore: FirestoreSource,
    private val authManager: AuthManager
) {
    fun observeCurrentUser(): Flow<User?> {
        val uid = authManager.currentUid ?: return flowOf(null)
        return flow {
            userDao.observe(uid).collect { entity ->
                emit(entity?.toDomain())
            }
        }
    }

    suspend fun ensureLocalProfile(user: User): User {
        val existing = userDao.get(user.uid)
        if (existing == null) {
            val entity = UserEntity.fromDomain(user, syncedAt = 0L)
            userDao.upsert(entity)
            return user
        }
        return existing.toDomain()
    }

    suspend fun pullProfile(): Result<User?> {
        val uid = authManager.currentUid ?: return Result.success(null)
        if (!firestore.isAvailable) return Result.success(userDao.get(uid)?.toDomain())
        return firestore.fetchUser(uid).onSuccess { remote ->
            if (remote != null) {
                userDao.upsert(UserEntity.fromDomain(remote, System.currentTimeMillis()))
            } else {
                authManager.currentUser?.let { local ->
                    val entity = UserEntity.fromDomain(local, 0L)
                    userDao.upsert(entity)
                    firestore.upsertUser(local).onSuccess {
                        userDao.markSynced(uid, System.currentTimeMillis())
                    }
                }
            }
        }
    }

    suspend fun pushProfile(): Result<Unit> {
        val uid = authManager.currentUid ?: return Result.success(Unit)
        if (!firestore.isAvailable) return Result.success(Unit)
        val local = userDao.get(uid)?.toDomain() ?: authManager.currentUser ?: return Result.success(Unit)
        return firestore.upsertUser(local).onSuccess {
            userDao.markSynced(uid, System.currentTimeMillis())
        }
    }

    suspend fun applyResult(result: GameResult, ratingDelta: Int = result.defaultRatingDelta()) {
        val uid = authManager.currentUid ?: return
        val (w, l, d) = when (result) {
            GameResult.WIN -> Triple(1, 0, 0)
            GameResult.LOSS -> Triple(0, 1, 0)
            GameResult.DRAW -> Triple(0, 0, 1)
        }
        val now = System.currentTimeMillis()
        if (userDao.get(uid) == null) {
            authManager.currentUser?.let { userDao.upsert(UserEntity.fromDomain(it)) }
        }
        userDao.applyResult(uid, w, l, d, ratingDelta, now)
        if (firestore.isAvailable) {
            firestore.incrementStats(uid, w, l, d, ratingDelta)
                .onSuccess { userDao.markSynced(uid, now) }
        }
    }
}

enum class GameResult {
    WIN, LOSS, DRAW;

    fun defaultRatingDelta(): Int = when (this) {
        WIN -> 12
        LOSS -> -10
        DRAW -> 2
    }
}
