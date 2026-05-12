package np.com.prabeshghimire.apps.tictactoe.ui.online

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import np.com.prabeshghimire.apps.tictactoe.model.RoomStatus
import np.com.prabeshghimire.apps.tictactoe.network.ConnectionState
import np.com.prabeshghimire.apps.tictactoe.ui.components.PrimaryGradientButton
import np.com.prabeshghimire.apps.tictactoe.ui.components.StatusPill
import np.com.prabeshghimire.apps.tictactoe.ui.theme.SuccessGreen
import np.com.prabeshghimire.apps.tictactoe.ui.theme.WarningAmber
import np.com.prabeshghimire.apps.tictactoe.viewmodel.OnlineGameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnlineLobbyScreen(viewModel: OnlineGameViewModel, onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val state by viewModel.state.collectAsState()
    val connection by viewModel.connection.collectAsState()
    val socketError by viewModel.socketError.collectAsState()
    val clipboard = LocalClipboardManager.current
    var roomCode by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Online Multiplayer", fontWeight = FontWeight.Bold) },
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
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ConnectionIndicator(connection = connection)
            Spacer(modifier = Modifier.height(16.dp))

            HeroPanel(state.status)

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = cs.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    LobbyAction(
                        icon = Icons.Default.AutoAwesome,
                        title = "Quick Match",
                        subtitle = "Find an opponent of similar skill",
                        ctaText = if (state.status == RoomStatus.Searching) "Searching…" else "Find match",
                        isLoading = state.status == RoomStatus.Searching && state.roomId.isEmpty(),
                        onClick = {
                            if (state.status == RoomStatus.Searching) viewModel.cancelMatch()
                            else viewModel.findMatch()
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = cs.outline)

                    LobbyAction(
                        icon = Icons.Default.SportsEsports,
                        title = "Create Private Room",
                        subtitle = "Share a 6-letter code with a friend",
                        ctaText = if (state.status == RoomStatus.Waiting) "Waiting…" else "Create room",
                        isLoading = state.status == RoomStatus.Waiting,
                        onClick = viewModel::createRoom
                    )

                    AnimatedVisibility(visible = state.status == RoomStatus.Waiting && state.roomId.isNotBlank()) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(cs.primaryContainer)
                                    .padding(16.dp)
                            ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Room code",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = cs.onPrimaryContainer.copy(alpha = 0.7f),
                                        letterSpacing = 1.2.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        state.roomId,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = cs.onPrimaryContainer,
                                        letterSpacing = 4.sp
                                    )
                                }
                                IconButton(onClick = { clipboard.setText(AnnotatedString(state.roomId)) }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                                }
                            }
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = cs.outline)

                    Text(
                        "Join with code",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = roomCode,
                        onValueChange = { roomCode = it.uppercase().take(8) },
                        label = { Text("Enter room code") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.PersonAdd, null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PrimaryGradientButton(
                        text = "Join room",
                        onClick = { viewModel.joinRoom(roomCode) },
                        enabled = roomCode.length >= 4 && connection == ConnectionState.Connected,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (!state.errorMessage.isNullOrBlank()) {
                ErrorBanner(state.errorMessage!!, onDismiss = viewModel::clearError)
            } else if (connection != ConnectionState.Connected && socketError != null) {
                ErrorBanner(
                    "Can't reach the game server. Check $SOCKET_URL_HINT and your internet.",
                    onDismiss = {}
                )
            }
        }
    }
}

private const val SOCKET_URL_HINT = "the server URL"

@Composable
private fun ConnectionIndicator(connection: ConnectionState) {
    val (label, color) = when (connection) {
        ConnectionState.Connected -> "Connected" to SuccessGreen
        ConnectionState.Connecting -> "Connecting…" to WarningAmber
        ConnectionState.Reconnecting -> "Reconnecting…" to WarningAmber
        ConnectionState.Disconnected -> "Offline" to MaterialTheme.colorScheme.error
        ConnectionState.Failed -> "Server unreachable" to MaterialTheme.colorScheme.error
    }
    StatusPill(label = label, color = color)
}

@Composable
private fun HeroPanel(status: RoomStatus) {
    val cs = MaterialTheme.colorScheme
    val infinite = rememberInfiniteTransition(label = "pulse")
    val scale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1200)),
        label = "scale"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(cs.primary, cs.secondary)))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.scale(if (status == RoomStatus.Searching) scale else 1f)
        ) {
            Text(
                text = when (status) {
                    RoomStatus.Searching -> "Looking for a worthy opponent…"
                    RoomStatus.Waiting -> "Waiting for a friend to join"
                    RoomStatus.Playing -> "Match in progress"
                    RoomStatus.OpponentLeft -> "Your opponent left"
                    RoomStatus.Finished -> "Game over"
                    RoomStatus.Error -> "Something went wrong"
                    else -> "Ready to play?"
                },
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Bring your A-game — every win climbs your rating.",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LobbyAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    ctaText: String,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(cs.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = cs.primary)
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = cs.onSurface)
            Text(subtitle, fontSize = 12.sp, color = cs.onSurfaceVariant)
        }
        PrimaryGradientButton(
            text = ctaText,
            onClick = onClick,
            isLoading = isLoading,
            modifier = Modifier.width(130.dp)
        )
    }
}

@Composable
private fun ErrorBanner(message: String, onDismiss: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cs.errorContainer),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                message,
                modifier = Modifier.weight(1f),
                color = cs.onErrorContainer,
                fontSize = 13.sp
            )
            TextButton(onClick = onDismiss) { Text("Dismiss") }
        }
    }
}
