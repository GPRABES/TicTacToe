package np.com.prabeshghimire.apps.tictactoe.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import np.com.prabeshghimire.apps.tictactoe.TicTacToeApp
import np.com.prabeshghimire.apps.tictactoe.data.repository.UserRepository

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val displayName: String = "",
    val confirmPassword: String = "",
    val isSignUp: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val passwordVisible: Boolean = false,
    val resetEmailSent: Boolean = false
)

class AuthViewModel(
    private val authManager: AuthManager = TicTacToeApp.instance.authManager,
    private val userRepo: UserRepository = TicTacToeApp.instance.userRepo
) : ViewModel() {

    private val _ui = MutableStateFlow(AuthUiState())
    val ui: StateFlow<AuthUiState> = _ui.asStateFlow()
    val authState: StateFlow<AuthState> = authManager.state

    val isFirebaseReady: Boolean get() = authManager.isFirebaseReady

    fun setEmail(value: String) = _ui.update { copy(email = value, errorMessage = null) }
    fun setPassword(value: String) = _ui.update { copy(password = value, errorMessage = null) }
    fun setConfirm(value: String) = _ui.update { copy(confirmPassword = value, errorMessage = null) }
    fun setDisplayName(value: String) = _ui.update { copy(displayName = value, errorMessage = null) }
    fun toggleMode() = _ui.update { copy(isSignUp = !isSignUp, errorMessage = null) }
    fun togglePasswordVisibility() = _ui.update { copy(passwordVisible = !passwordVisible) }

    fun submit() {
        val state = _ui.value
        val email = state.email.trim()
        val pwd = state.password
        if (!isValidEmail(email)) return setError("Enter a valid email.")
        if (pwd.length < 6) return setError("Password must be at least 6 characters.")
        if (state.isSignUp) {
            if (state.displayName.isBlank()) return setError("Please choose a display name.")
            if (pwd != state.confirmPassword) return setError("Passwords don't match.")
        }
        _ui.update { copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            val result = if (state.isSignUp) {
                authManager.signUpWithEmail(email, pwd, state.displayName.trim())
            } else {
                authManager.signInWithEmail(email, pwd)
            }
            result.onSuccess { u ->
                userRepo.ensureLocalProfile(u.copy(displayName = if (state.isSignUp) state.displayName.trim() else u.displayName))
                if (state.isSignUp) userRepo.pushProfile()
                else userRepo.pullProfile()
            }.onFailure { setError(it.message ?: "Sign-in failed.") }
            _ui.update { copy(isSubmitting = false) }
        }
    }

    fun continueAsGuest() {
        _ui.update { copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            authManager.signInAnonymously()
                .onSuccess {
                    userRepo.ensureLocalProfile(it.copy(displayName = "Guest"))
                    userRepo.pushProfile()
                }
                .onFailure { setError(it.message ?: "Could not continue as guest.") }
            _ui.update { copy(isSubmitting = false) }
        }
    }

    fun signInWithGoogleIdToken(idToken: String) {
        _ui.update { copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            authManager.signInWithGoogleIdToken(idToken)
                .onSuccess {
                    userRepo.ensureLocalProfile(it)
                    userRepo.pullProfile()
                }
                .onFailure { setError(it.message ?: "Google sign-in failed.") }
            _ui.update { copy(isSubmitting = false) }
        }
    }

    fun sendPasswordReset() {
        val email = _ui.value.email.trim()
        if (!isValidEmail(email)) return setError("Enter your email above first.")
        viewModelScope.launch {
            authManager.sendPasswordReset(email)
                .onSuccess { _ui.update { copy(resetEmailSent = true, errorMessage = null) } }
                .onFailure { setError(it.message ?: "Could not send reset email.") }
        }
    }

    private fun setError(message: String) = _ui.update { copy(errorMessage = message) }

    private fun isValidEmail(email: String): Boolean =
        email.contains('@') && email.contains('.') && email.length >= 5

    private fun MutableStateFlow<AuthUiState>.update(block: AuthUiState.() -> AuthUiState) {
        value = value.block()
    }
}
