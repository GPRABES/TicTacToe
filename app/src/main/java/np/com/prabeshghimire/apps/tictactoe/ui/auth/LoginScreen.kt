package np.com.prabeshghimire.apps.tictactoe.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import np.com.prabeshghimire.apps.tictactoe.R
import np.com.prabeshghimire.apps.tictactoe.auth.AuthViewModel
import np.com.prabeshghimire.apps.tictactoe.ui.components.PrimaryGradientButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(viewModel: AuthViewModel) {
    val ui by viewModel.ui.collectAsState()
    val cs = MaterialTheme.colorScheme

    Surface(color = cs.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(36.dp))

            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(cs.primary, cs.secondary))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_tic_tac_toe),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(56.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                if (ui.isSignUp) "Create your account" else "Welcome back",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                if (ui.isSignUp) "Join the global Tic-Tac-Toe arena" else "Sign in to keep your wins synced",
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            if (!viewModel.isFirebaseReady) {
                FirebaseUnavailableNotice(onGuest = viewModel::continueAsGuest)
            } else {
                AnimatedVisibility(visible = ui.isSignUp) {
                    Column {
                        OutlinedTextField(
                            value = ui.displayName,
                            onValueChange = viewModel::setDisplayName,
                            label = { Text("Display name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                OutlinedTextField(
                    value = ui.email,
                    onValueChange = viewModel::setEmail,
                    label = { Text("Email") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = ui.password,
                    onValueChange = viewModel::setPassword,
                    label = { Text("Password") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = if (ui.passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = viewModel::togglePasswordVisibility) {
                            Icon(
                                if (ui.passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                AnimatedVisibility(visible = ui.isSignUp) {
                    Column {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = ui.confirmPassword,
                            onValueChange = viewModel::setConfirm,
                            label = { Text("Confirm password") },
                            singleLine = true,
                            visualTransformation = if (ui.passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = !ui.isSignUp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = viewModel::sendPasswordReset) {
                            Text("Forgot password?", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                AnimatedVisibility(visible = ui.resetEmailSent) {
                    Text(
                        "Reset email sent. Check your inbox.",
                        color = cs.primary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                AnimatedContent(
                    targetState = ui.errorMessage,
                    label = "auth-error"
                ) { err ->
                    if (err != null) {
                        Text(
                            err,
                            color = cs.error,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                PrimaryGradientButton(
                    text = if (ui.isSignUp) "Create Account" else "Sign in",
                    onClick = viewModel::submit,
                    isLoading = ui.isSubmitting,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = viewModel::toggleMode,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (ui.isSignUp) "Have an account? Sign in"
                        else "New here? Create an account",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                OrDivider()
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = viewModel::continueAsGuest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Continue as guest", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "By continuing you agree to our Terms & Privacy Policy.",
                fontSize = 11.sp,
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun OrDivider() {
    val cs = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(modifier = Modifier
            .weight(1f)
            .height(1.dp)
            .background(cs.outline))
        Text("  OR  ", color = cs.onSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Box(modifier = Modifier
            .weight(1f)
            .height(1.dp)
            .background(cs.outline))
    }
}

@Composable
private fun FirebaseUnavailableNotice(onGuest: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Firebase isn't configured yet",
                fontWeight = FontWeight.SemiBold,
                color = cs.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Add app/google-services.json to enable account sign-in and cloud sync. " +
                    "For now you can still play locally.",
                fontSize = 13.sp,
                color = cs.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            PrimaryGradientButton(
                text = "Play locally",
                onClick = onGuest,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
