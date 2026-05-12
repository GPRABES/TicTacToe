package np.com.prabeshghimire.apps.tictactoe.ui.online

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import np.com.prabeshghimire.apps.tictactoe.model.RoomStatus
import np.com.prabeshghimire.apps.tictactoe.ui.components.Avatar
import np.com.prabeshghimire.apps.tictactoe.ui.components.PrimaryGradientButton
import np.com.prabeshghimire.apps.tictactoe.ui.components.StatusPill
import np.com.prabeshghimire.apps.tictactoe.ui.theme.SuccessGreen
import np.com.prabeshghimire.apps.tictactoe.viewmodel.OnlineGameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnlineGameScreen(viewModel: OnlineGameViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsState()
    val cs = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Online Match", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.leaveRoom()
                        onBack()
                    }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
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
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PlayersHeader(state)
            Spacer(modifier = Modifier.height(24.dp))
            TurnIndicator(state)
            Spacer(modifier = Modifier.height(20.dp))
            OnlineBoard(state, onCellClick = viewModel::playMove)
            Spacer(modifier = Modifier.height(24.dp))
            ControlsRow(state, viewModel)
        }
    }

    if (state.isGameOver) {
        OnlineGameOverDialog(
            state = state,
            onRematch = viewModel::requestRematch,
            onLeave = {
                viewModel.leaveRoom()
                onBack()
            }
        )
    }
    if (state.status == RoomStatus.OpponentLeft) {
        OpponentLeftDialog(onLeave = {
            viewModel.leaveRoom()
            onBack()
        })
    }
}

@Composable
private fun PlayersHeader(state: np.com.prabeshghimire.apps.tictactoe.model.OnlineGameState) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlayerCard(
            name = state.me.name.ifBlank { "You" },
            avatarUrl = state.me.avatar,
            symbol = state.mySymbol,
            isActive = state.isMyTurn && !state.isGameOver,
            isLocal = true
        )
        Text(
            "VS",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = cs.onSurfaceVariant
        )
        PlayerCard(
            name = state.opponent?.name ?: "Opponent",
            avatarUrl = state.opponent?.avatar,
            symbol = if (state.mySymbol == "X") "O" else "X",
            isActive = !state.isMyTurn && state.opponent != null && !state.isGameOver,
            isLocal = false
        )
    }
}

@Composable
private fun PlayerCard(name: String, avatarUrl: String?, symbol: String, isActive: Boolean, isLocal: Boolean) {
    val cs = MaterialTheme.colorScheme
    val borderColor = if (isActive) cs.primary else Color.Transparent
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Avatar(
            name = name,
            photoUrl = avatarUrl,
            size = 72.dp,
            showOnline = isLocal,
            borderColor = borderColor
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (symbol == "X") cs.primaryContainer else cs.secondaryContainer)
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            Text(
                symbol,
                fontWeight = FontWeight.ExtraBold,
                color = if (symbol == "X") cs.primary else cs.secondary,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun TurnIndicator(state: np.com.prabeshghimire.apps.tictactoe.model.OnlineGameState) {
    val (label, color) = when {
        state.isGameOver -> "Game over" to MaterialTheme.colorScheme.onSurfaceVariant
        state.isMyTurn -> "Your turn" to SuccessGreen
        else -> "Opponent's turn" to MaterialTheme.colorScheme.secondary
    }
    StatusPill(label = label, color = color)
}

@Composable
private fun OnlineBoard(
    state: np.com.prabeshghimire.apps.tictactoe.model.OnlineGameState,
    onCellClick: (Int) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(cs.surface, cs.surfaceVariant)))
            .padding(10.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            for (row in 0..2) {
                Row(modifier = Modifier.weight(1f)) {
                    for (col in 0..2) {
                        val i = row * 3 + col
                        Cell(
                            symbol = state.board[i],
                            winning = state.winningLine?.contains(i) == true,
                            enabled = state.isMyTurn && state.board[i] == null && !state.isGameOver,
                            mySymbol = state.mySymbol,
                            modifier = Modifier.weight(1f).fillMaxHeight().padding(6.dp),
                            onClick = { onCellClick(i) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Cell(
    symbol: String?,
    winning: Boolean,
    enabled: Boolean,
    mySymbol: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val scale by animateFloatAsState(
        targetValue = if (symbol != null) 1f else 0.95f,
        animationSpec = tween(300),
        label = "cell-scale"
    )
    val symbolColor = when (symbol) {
        "X" -> cs.primary
        "O" -> cs.secondary
        else -> cs.onSurfaceVariant
    }
    val background = when {
        winning -> cs.primaryContainer
        symbol != null -> cs.surface
        else -> cs.surface
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (symbol != null) {
            Text(
                text = symbol,
                color = symbolColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 48.sp,
                modifier = Modifier.scale(scale)
            )
        }
    }
}

@Composable
private fun ControlsRow(
    state: np.com.prabeshghimire.apps.tictactoe.model.OnlineGameState,
    viewModel: OnlineGameViewModel
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = viewModel::leaveRoom,
            modifier = Modifier
                .weight(1f)
                .height(50.dp),
            shape = RoundedCornerShape(16.dp)
        ) { Text("Leave") }

        PrimaryGradientButton(
            text = if (state.isGameOver) "Rematch" else "Resign",
            onClick = {
                if (state.isGameOver) viewModel.requestRematch() else viewModel.leaveRoom()
            },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
    AnimatedVisibility(visible = !state.errorMessage.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            state.errorMessage.orEmpty(),
            color = MaterialTheme.colorScheme.error,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun OnlineGameOverDialog(
    state: np.com.prabeshghimire.apps.tictactoe.model.OnlineGameState,
    onRematch: () -> Unit,
    onLeave: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val (title, subtitle) = when {
        state.isDraw -> "It's a draw" to "Well played — try again?"
        state.winner == state.me.uid -> "Victory" to "You out-played your opponent."
        else -> "Defeat" to "Don't worry, climb the ranks next round."
    }
    Dialog(onDismissRequest = {}) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = cs.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(title, style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    subtitle,
                    color = cs.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                PrimaryGradientButton(
                    text = "Rematch",
                    onClick = onRematch,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onLeave, modifier = Modifier.fillMaxWidth()) {
                    Text("Back to lobby")
                }
            }
        }
    }
}

@Composable
private fun OpponentLeftDialog(onLeave: () -> Unit) {
    Dialog(onDismissRequest = onLeave) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Opponent left", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Your opponent disconnected. The match has ended.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                PrimaryGradientButton(
                    text = "Back to lobby",
                    onClick = onLeave,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
