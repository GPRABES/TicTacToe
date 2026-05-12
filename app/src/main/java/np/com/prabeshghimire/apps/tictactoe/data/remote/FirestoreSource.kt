package np.com.prabeshghimire.apps.tictactoe.data.remote

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import np.com.prabeshghimire.apps.tictactoe.BuildConfig
import np.com.prabeshghimire.apps.tictactoe.model.MatchHistoryEntity
import np.com.prabeshghimire.apps.tictactoe.model.User

class FirestoreSource {
    private val db: FirebaseFirestore? by lazy {
        if (!BuildConfig.FIREBASE_ENABLED) null
        else runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    }

    val isAvailable: Boolean get() = db != null

    private fun users() = db?.collection("users")
    private fun matches(uid: String) = users()?.document(uid)?.collection("matches")

    suspend fun upsertUser(user: User): Result<Unit> = runCatching {
        val ref = users()?.document(user.uid) ?: error("Firestore not available")
        ref.set(
            mapOf(
                "uid" to user.uid,
                "displayName" to user.displayName,
                "email" to user.email,
                "avatar" to user.avatar,
                "wins" to user.wins,
                "losses" to user.losses,
                "draws" to user.draws,
                "rating" to user.rating,
                "gamesPlayed" to user.gamesPlayed,
                "isAnonymous" to user.isAnonymous,
                "createdAt" to user.createdAt,
                "updatedAt" to System.currentTimeMillis()
            ),
            SetOptions.merge()
        ).await()
    }

    suspend fun fetchUser(uid: String): Result<User?> = runCatching {
        val ref = users()?.document(uid) ?: error("Firestore not available")
        val snap = ref.get().await()
        if (!snap.exists()) null
        else User(
            uid = snap.getString("uid") ?: uid,
            displayName = snap.getString("displayName").orEmpty(),
            email = snap.getString("email").orEmpty(),
            avatar = snap.getString("avatar").orEmpty(),
            wins = snap.getLong("wins")?.toInt() ?: 0,
            losses = snap.getLong("losses")?.toInt() ?: 0,
            draws = snap.getLong("draws")?.toInt() ?: 0,
            rating = snap.getLong("rating")?.toInt() ?: 1000,
            gamesPlayed = snap.getLong("gamesPlayed")?.toInt() ?: 0,
            isAnonymous = snap.getBoolean("isAnonymous") ?: false,
            createdAt = snap.getLong("createdAt") ?: System.currentTimeMillis(),
            updatedAt = snap.getLong("updatedAt") ?: System.currentTimeMillis()
        )
    }

    suspend fun incrementStats(uid: String, wins: Int, losses: Int, draws: Int, ratingDelta: Int): Result<Unit> = runCatching {
        val ref = users()?.document(uid) ?: error("Firestore not available")
        ref.set(
            mapOf(
                "wins" to FieldValue.increment(wins.toLong()),
                "losses" to FieldValue.increment(losses.toLong()),
                "draws" to FieldValue.increment(draws.toLong()),
                "rating" to FieldValue.increment(ratingDelta.toLong()),
                "gamesPlayed" to FieldValue.increment(1L),
                "updatedAt" to System.currentTimeMillis()
            ),
            SetOptions.merge()
        ).await()
    }

    suspend fun uploadMatch(match: MatchHistoryEntity): Result<String> = runCatching {
        val col = matches(match.ownerUid) ?: error("Firestore not available")
        val doc = col.document()
        doc.set(
            mapOf(
                "mode" to match.mode,
                "result" to match.result,
                "date" to match.date,
                "player1Name" to match.player1Name,
                "player1Symbol" to match.player1Symbol,
                "player2Name" to match.player2Name,
                "player2Symbol" to match.player2Symbol,
                "score1" to match.score1,
                "score2" to match.score2,
                "statusText" to match.statusText
            )
        ).await()
        doc.id
    }

    suspend fun fetchMatches(uid: String, limit: Long = 100): Result<List<MatchHistoryEntity>> = runCatching {
        val col = matches(uid) ?: error("Firestore not available")
        val docs = col.orderBy("date", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(limit).get().await()
        docs.documents.map { doc ->
            MatchHistoryEntity(
                remoteId = doc.id,
                ownerUid = uid,
                mode = doc.getString("mode") ?: "LOCAL",
                result = doc.getString("result") ?: "DRAW",
                date = doc.getLong("date") ?: 0L,
                player1Name = doc.getString("player1Name").orEmpty(),
                player1Symbol = doc.getString("player1Symbol") ?: "X",
                player2Name = doc.getString("player2Name").orEmpty(),
                player2Symbol = doc.getString("player2Symbol") ?: "O",
                score1 = doc.getLong("score1")?.toInt() ?: 0,
                score2 = doc.getLong("score2")?.toInt() ?: 0,
                statusText = doc.getString("statusText").orEmpty(),
                syncedAt = System.currentTimeMillis()
            )
        }
    }
}
