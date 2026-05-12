package np.com.prabeshghimire.apps.tictactoe.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PublicOff
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.map
import np.com.prabeshghimire.apps.tictactoe.TicTacToeApp
import np.com.prabeshghimire.apps.tictactoe.auth.AuthState
import np.com.prabeshghimire.apps.tictactoe.auth.AuthViewModel
import np.com.prabeshghimire.apps.tictactoe.network.NetworkStatus
import np.com.prabeshghimire.apps.tictactoe.ui.auth.AuthActivity
import np.com.prabeshghimire.apps.tictactoe.ui.components.Avatar
import np.com.prabeshghimire.apps.tictactoe.ui.components.OfflineBanner
import np.com.prabeshghimire.apps.tictactoe.ui.components.PrimaryGradientButton
import np.com.prabeshghimire.apps.tictactoe.ui.online.OnlineLobbyActivity
import np.com.prabeshghimire.apps.tictactoe.ui.theme.TicTacToeTheme
import np.com.prabeshghimire.apps.tictactoe.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            TicTacToeTheme {
                val authVm: AuthViewModel = viewModel()
                val auth by authVm.authState.collectAsState()
                LaunchedEffect(auth) {
                    if (auth is AuthState.SignedIn) {
                        val app = TicTacToeApp.instance
                        app.userRepo.ensureLocalProfile(
                            (auth as AuthState.SignedIn).user
                        )
                        app.userRepo.pullProfile()
                        app.historyRepo.syncDown()
                        app.historyRepo.syncUp()
                    }
                }
                when (auth) {
                    is AuthState.SignedIn -> MainScreen()
                    is AuthState.SignedOut, is AuthState.Idle -> {
                        LaunchedEffect(auth) {
                            startActivity(Intent(this@MainActivity, AuthActivity::class.java))
                            finish()
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                        )
                    }
                    else -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }

    @Composable
    fun MainScreen(viewModel: MainViewModel = viewModel()) {
        val selectedTab by viewModel.selectedTab.collectAsState()
        val connectivity = TicTacToeApp.instance.connectivity
        val networkFlow = remember {
            connectivity.observe().map { it == NetworkStatus.Available }
        }
        val network by networkFlow.collectAsState(initial = true)

        Scaffold(
            bottomBar = {
                AppBottomBar(selected = selectedTab) { idx ->
                    when (idx) {
                        2 -> startActivity(Intent(this@MainActivity, Settings::class.java))
                        else -> viewModel.onTabSelected(idx)
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                OfflineBanner(visible = !network)
                Box(modifier = Modifier.fillMaxSize()) {
                    when (selectedTab) {
                        1 -> HistoryScreen(onBack = { viewModel.onTabSelected(0) })
                        else -> HomeContent(
                            onStartLocal = { mode -> launchGame(mode) },
                            onStartOnline = {
                                startActivity(Intent(this@MainActivity, OnlineLobbyActivity::class.java))
                            }
                        )
                    }
                }
            }
        }
    }

    private fun launchGame(mode: String) {
        val intent = Intent(this, GameActivity::class.java).apply {
            putExtra(GameActivity.EXTRA_GAME_MODE, mode)
        }
        startActivity(intent)
    }
}

@Composable
private fun HomeContent(
    onStartLocal: (String) -> Unit,
    onStartOnline: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val app = TicTacToeApp.instance
    val userFlow = remember { app.userRepo.observeCurrentUser() }
    val user by userFlow.collectAsState(initial = null)
    val authUser = app.authManager.currentUser

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        TopProfileBar(
            name = user?.displayName ?: authUser?.displayName ?: "Player",
            rating = user?.rating ?: 1000,
            avatarUrl = user?.avatar ?: authUser?.avatar
        )

        Spacer(modifier = Modifier.height(20.dp))
        HeroCard(
            wins = user?.wins ?: 0,
            losses = user?.losses ?: 0,
            draws = user?.draws ?: 0
        )
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "Choose your battle",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(12.dp))

        ModeCard(
            title = "Online Multiplayer",
            subtitle = "Play live with friends or strangers",
            icon = Icons.Default.Public,
            highlight = true,
            onClick = onStartOnline
        )
        Spacer(modifier = Modifier.height(12.dp))
        ModeCard(
            title = "Versus AI",
            subtitle = "Sharpen your tactics solo",
            icon = Icons.Default.SmartToy,
            onClick = { onStartLocal(GameActivity.MODE_COMPUTER) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        ModeCard(
            title = "Local Multiplayer",
            subtitle = "Same device, two players",
            icon = Icons.Default.Groups,
            onClick = { onStartLocal(GameActivity.MODE_FRIEND) }
        )

        Spacer(modifier = Modifier.height(24.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(label = "Win Rate", value = "${((user?.winRate ?: 0f) * 100).toInt()}%", color = cs.primary)
            StatTile(label = "Played", value = (user?.gamesPlayed ?: 0).toString(), color = cs.secondary)
            StatTile(label = "Rating", value = (user?.rating ?: 1000).toString(), color = cs.tertiary)
        }
        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun TopProfileBar(name: String, rating: Int, avatarUrl: String?) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(name = name, photoUrl = avatarUrl, size = 48.dp, showOnline = true)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("Welcome back", fontSize = 12.sp, color = cs.onSurfaceVariant)
            Text(name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(cs.primaryContainer)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                "⭐ $rating",
                color = cs.onPrimaryContainer,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun HeroCard(wins: Int, losses: Int, draws: Int) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(cs.primary, cs.secondary)))
            .padding(20.dp)
    ) {
        Column {
            Text(
                "PLAY THE",
                color = Color.White.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 2.sp
            )
            Text(
                "Ultimate Tic-Tac-Toe",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                "Compete globally. Climb the ratings. Sync your stats across devices.",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniStat("W", wins)
                MiniStat("L", losses)
                MiniStat("D", draws)
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: Int) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.18f))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(6.dp))
            Text(value.toString(), color = Color.White, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun ModeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    highlight: Boolean = false
) {
    val cs = MaterialTheme.colorScheme
    val bg = if (highlight) Brush.linearGradient(listOf(cs.primary, cs.secondary))
    else Brush.linearGradient(listOf(cs.surface, cs.surface))
    val onColor = if (highlight) Color.White else cs.onSurface
    val subColor = if (highlight) Color.White.copy(alpha = 0.85f) else cs.onSurfaceVariant
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (highlight) Color.White.copy(alpha = 0.18f) else cs.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = if (highlight) Color.White else cs.primary)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = onColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(subtitle, color = subColor, fontSize = 12.sp)
            }
            if (highlight) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(8.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = cs.primary)
                }
            }
        }
    }
}

@Composable
private fun RowScope.StatTile(label: String, value: String, color: Color) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .weight(1f)
            .height(80.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(cs.surface),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = cs.onSurfaceVariant, fontSize = 11.sp, letterSpacing = 0.8.sp)
            Text(value, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
        }
    }
}

@Composable
private fun AppBottomBar(selected: Int, onSelected: (Int) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) {
        NavigationBarItem(
            selected = selected == 0,
            onClick = { onSelected(0) },
            icon = { Icon(Icons.Default.Home, null) },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = selected == 1,
            onClick = { onSelected(1) },
            icon = { Icon(Icons.Default.History, null) },
            label = { Text("History") }
        )
        NavigationBarItem(
            selected = selected == 2,
            onClick = { onSelected(2) },
            icon = { Icon(Icons.Default.Settings, null) },
            label = { Text("Settings") }
        )
    }
}
