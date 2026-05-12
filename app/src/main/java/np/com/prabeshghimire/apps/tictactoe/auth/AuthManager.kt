package np.com.prabeshghimire.apps.tictactoe.auth

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import np.com.prabeshghimire.apps.tictactoe.BuildConfig
import np.com.prabeshghimire.apps.tictactoe.model.User

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class SignedIn(val user: User) : AuthState()
    object SignedOut : AuthState()
    data class Failure(val message: String) : AuthState()
}

class AuthManager(private val appContext: Context) {
    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state.asStateFlow()

    private var firebaseAuth: FirebaseAuth? = null
    private var localGuest: User? = null

    val isFirebaseReady: Boolean
        get() = BuildConfig.FIREBASE_ENABLED && firebaseAuth != null

    fun init() {
        if (!BuildConfig.FIREBASE_ENABLED) {
            _state.value = AuthState.SignedOut
            return
        }
        runCatching {
            FirebaseApp.initializeApp(appContext)
            firebaseAuth = FirebaseAuth.getInstance()
        }.onFailure {
            _state.value = AuthState.SignedOut
            return
        }
        firebaseAuth?.addAuthStateListener { auth ->
            val current = auth.currentUser
            _state.value = if (current == null) AuthState.SignedOut else AuthState.SignedIn(current.toDomain())
        }
        firebaseAuth?.currentUser?.let { _state.value = AuthState.SignedIn(it.toDomain()) }
            ?: run { _state.value = AuthState.SignedOut }
    }

    val currentUid: String?
        get() = firebaseAuth?.currentUser?.uid ?: localGuest?.uid

    val currentUser: User?
        get() = firebaseAuth?.currentUser?.toDomain() ?: localGuest

    suspend fun signInWithEmail(email: String, password: String): Result<User> {
        val auth = firebaseAuth ?: return Result.failure(IllegalStateException("Auth unavailable. Add google-services.json."))
        _state.value = AuthState.Loading
        return runCatching {
            val res = auth.signInWithEmailAndPassword(email, password).await()
            val user = res.user ?: error("Sign-in returned null user")
            user.toDomain().also { _state.value = AuthState.SignedIn(it) }
        }.onFailure { _state.value = AuthState.Failure(friendly(it)) }
    }

    suspend fun signUpWithEmail(email: String, password: String, displayName: String): Result<User> {
        val auth = firebaseAuth ?: return Result.failure(IllegalStateException("Auth unavailable. Add google-services.json."))
        _state.value = AuthState.Loading
        return runCatching {
            val res = auth.createUserWithEmailAndPassword(email, password).await()
            val user = res.user ?: error("Sign-up returned null user")
            val updates = com.google.firebase.auth.userProfileChangeRequest {
                this.displayName = displayName
            }
            user.updateProfile(updates).await()
            user.toDomain().copy(displayName = displayName).also { _state.value = AuthState.SignedIn(it) }
        }.onFailure { _state.value = AuthState.Failure(friendly(it)) }
    }

    suspend fun signInAnonymously(): Result<User> {
        val auth = firebaseAuth
        if (auth == null) {
            val uid = "local-${System.currentTimeMillis()}"
            val guest = User(uid = uid, displayName = "Guest", isAnonymous = true)
            localGuest = guest
            _state.value = AuthState.SignedIn(guest)
            return Result.success(guest)
        }
        _state.value = AuthState.Loading
        return runCatching {
            val res = auth.signInAnonymously().await()
            val user = res.user ?: error("Anonymous sign-in returned null user")
            user.toDomain().also { _state.value = AuthState.SignedIn(it) }
        }.onFailure { _state.value = AuthState.Failure(friendly(it)) }
    }

    suspend fun signInWithGoogleIdToken(idToken: String): Result<User> {
        val auth = firebaseAuth ?: return Result.failure(IllegalStateException("Auth unavailable. Add google-services.json."))
        _state.value = AuthState.Loading
        return runCatching {
            val cred = GoogleAuthProvider.getCredential(idToken, null)
            val res = auth.signInWithCredential(cred).await()
            val user = res.user ?: error("Google sign-in returned null user")
            user.toDomain().also { _state.value = AuthState.SignedIn(it) }
        }.onFailure { _state.value = AuthState.Failure(friendly(it)) }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        val auth = firebaseAuth ?: return Result.failure(IllegalStateException("Auth unavailable."))
        return runCatching { auth.sendPasswordResetEmail(email).await() }
    }

    fun signOut() {
        firebaseAuth?.signOut()
        localGuest = null
        if (firebaseAuth == null) _state.value = AuthState.SignedOut
    }

    private fun friendly(t: Throwable): String = when {
        t.message.orEmpty().contains("password is invalid", true) ||
            t.message.orEmpty().contains("INVALID_LOGIN_CREDENTIALS", true) -> "Email or password is incorrect."
        t.message.orEmpty().contains("email address is already", true) -> "That email is already in use."
        t.message.orEmpty().contains("network", true) -> "Network error. Check your connection."
        t.message.orEmpty().contains("badly formatted", true) -> "Email address is not valid."
        else -> t.message ?: "Something went wrong."
    }
}

private fun FirebaseUser.toDomain() = User(
    uid = uid,
    displayName = displayName.orEmpty().ifBlank { email?.substringBefore('@').orEmpty().ifBlank { "Player" } },
    email = email.orEmpty(),
    avatar = photoUrl?.toString().orEmpty(),
    isAnonymous = isAnonymous
)
