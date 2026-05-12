package np.com.prabeshghimire.apps.tictactoe.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import np.com.prabeshghimire.apps.tictactoe.BuildConfig
import np.com.prabeshghimire.apps.tictactoe.TicTacToeApp
import np.com.prabeshghimire.apps.tictactoe.ui.auth.AuthActivity
import np.com.prabeshghimire.apps.tictactoe.ui.components.Avatar
import np.com.prabeshghimire.apps.tictactoe.ui.theme.TicTacToeTheme

class Settings : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            TicTacToeTheme {
                SettingsScreen(onBack = { finish() }, onSignedOut = {
                    startActivity(Intent(this, AuthActivity::class.java))
                    finish()
                })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit, onSignedOut: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val app = TicTacToeApp.instance
    val userFlow = remember { app.userRepo.observeCurrentUser() }
    val user by userFlow.collectAsState(initial = null)
    val authUser = app.authManager.currentUser
    val settingsFlow = remember { app.settings.settingsFlow }
    val settings by settingsFlow.collectAsState(initial = np.com.prabeshghimire.apps.tictactoe.data.local.AppSettings())
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = cs.background)
            )
        },
        containerColor = cs.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            ProfileCard(
                name = user?.displayName ?: authUser?.displayName ?: "Guest",
                email = user?.email?.ifBlank { null } ?: authUser?.email?.ifBlank { null } ?: "Not signed in",
                avatarUrl = user?.avatar ?: authUser?.avatar,
                rating = user?.rating ?: 1000,
                isAnonymous = user?.isAnonymous == true || authUser?.isAnonymous == true
            )

            SettingsSection(title = "Game") {
                SettingsToggleItem(
                    icon = Icons.Default.VolumeUp,
                    title = "Sound effects",
                    checked = settings.soundEnabled,
                    onChange = { scope.launch { app.settings.setSound(it) } }
                )
                Divider()
                SettingsToggleItem(
                    icon = Icons.Default.Vibration,
                    title = "Vibration",
                    checked = settings.vibrationEnabled,
                    onChange = { scope.launch { app.settings.setVibration(it) } }
                )
                Divider()
                SettingsToggleItem(
                    icon = Icons.Default.DarkMode,
                    title = "Dark mode (follows system)",
                    checked = true,
                    enabled = false,
                    onChange = {}
                )
            }

            SettingsSection(title = "Account") {
                SettingsActionItem(
                    icon = Icons.Default.CloudSync,
                    title = "Sync now",
                    subtitle = if (BuildConfig.FIREBASE_ENABLED) "Pull and push your data" else "Add google-services.json to enable",
                    enabled = BuildConfig.FIREBASE_ENABLED,
                    onClick = {
                        scope.launch {
                            app.historyRepo.syncUp()
                            app.historyRepo.syncDown()
                            app.userRepo.pushProfile()
                            app.userRepo.pullProfile()
                        }
                    }
                )
                Divider()
                SettingsActionItem(
                    icon = Icons.Default.PrivacyTip,
                    title = "Privacy policy",
                    onClick = { /* TODO open privacy */ }
                )
                Divider()
                SettingsActionItem(
                    icon = Icons.Default.Info,
                    title = "Terms of service",
                    onClick = { /* TODO open terms */ }
                )
                Divider()
                SettingsActionItem(
                    icon = Icons.Default.Logout,
                    title = "Sign out",
                    isDestructive = true,
                    onClick = {
                        app.authManager.signOut()
                        onSignedOut()
                    }
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                Text("TicTacToe", fontWeight = FontWeight.Bold, color = cs.onSurfaceVariant)
                Text("Version ${BuildConfig.VERSION_NAME}", fontSize = 12.sp, color = cs.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ProfileCard(
    name: String,
    email: String,
    avatarUrl: String?,
    rating: Int,
    isAnonymous: Boolean
) {
    val cs = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cs.surface)
    ) {
        Row(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Avatar(name = name, photoUrl = avatarUrl, size = 72.dp)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(email, color = cs.onSurfaceVariant, fontSize = 13.sp)
                if (isAnonymous) {
                    Box(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(cs.tertiary.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Guest", color = cs.tertiary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(cs.primaryContainer)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text("⭐ $rating", color = cs.onPrimaryContainer, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column {
        Text(
            title.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = cs.onSurfaceVariant,
            letterSpacing = 1.2.sp,
            modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cs.surface)
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun SettingsToggleItem(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = cs.primary)
        Spacer(modifier = Modifier.width(14.dp))
        Text(title, modifier = Modifier.weight(1f), fontSize = 15.sp, color = cs.onSurface)
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}

@Composable
private fun SettingsActionItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    isDestructive: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (isDestructive) cs.error else cs.primary
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                fontSize = 15.sp,
                color = if (isDestructive) cs.error else cs.onSurface,
                fontWeight = FontWeight.Medium
            )
            subtitle?.let {
                Text(it, fontSize = 12.sp, color = cs.onSurfaceVariant)
            }
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = cs.onSurfaceVariant.copy(alpha = 0.5f))
    }
}

@Composable
private fun Divider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 20.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    )
}
