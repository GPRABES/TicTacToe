package np.com.prabeshghimire.apps.tictactoe.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import np.com.prabeshghimire.apps.tictactoe.R
import np.com.prabeshghimire.apps.tictactoe.model.TicGameState
import np.com.prabeshghimire.apps.tictactoe.model.TicPlayer
import np.com.prabeshghimire.apps.tictactoe.ui.components.PrimaryGradientButton
import np.com.prabeshghimire.apps.tictactoe.ui.components.StatusPill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicTacToeScreen(
    title: String,
    state: TicGameState,
    onBoxClick: (Int) -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit,
    winningLine: List<Int>? = null
) {
    val cs = MaterialTheme.colorScheme
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                },
                actions = {
                    IconButton(onClick = onReset) { Icon(Icons.Default.Refresh, null) }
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
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ScoreBoard(state)
            Spacer(modifier = Modifier.height(20.dp))
            TurnStatus(state)
            Spacer(modifier = Modifier.height(16.dp))
            GameBoard(state = state, winningLine = winningLine, onBoxClick = onBoxClick)
            Spacer(modifier = Modifier.height(24.dp))
            ActionRow(onReset = onReset, onBack = onBack)
        }
        if (state.isGameOver) {
            GameOverDialog(state, onReset, onBack)
        }
    }
}

@Composable
private fun ScoreBoard(state: TicGameState) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlayerChip(player = state.player1, score = state.player1Score, isCurrent = state.currentPlayer == state.player1, symbol = "X")
        Text("VS", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        PlayerChip(player = state.player2, score = state.player2Score, isCurrent = state.currentPlayer == state.player2, symbol = "O")
    }
}

@Composable
private fun PlayerChip(player: TicPlayer, score: Int, isCurrent: Boolean, symbol: String) {
    val cs = MaterialTheme.colorScheme
    val borderColor = if (isCurrent) {
        if (symbol == "X") cs.primary else cs.secondary
    } else Color.Transparent
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(CircleShape)
                .background(if (symbol == "X") cs.primaryContainer else cs.secondaryContainer)
                .border(2.dp, borderColor, CircleShape)
                .padding(6.dp)
        ) {
            Image(
                painter = painterResource(id = player.avatarRes),
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(player.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
        Text(
            score.toString(),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = if (symbol == "X") cs.primary else cs.secondary
        )
    }
}

@Composable
private fun TurnStatus(state: TicGameState) {
    val cs = MaterialTheme.colorScheme
    val (label, color) = when {
        state.winner != null -> "${state.winner.name} wins!" to cs.primary
        state.isDraw -> "Stalemate" to cs.tertiary
        else -> "${state.currentPlayer.name}'s turn" to if (state.currentPlayer == state.player1) cs.primary else cs.secondary
    }
    StatusPill(label = label, color = color)
}

@Composable
private fun GameBoard(state: TicGameState, winningLine: List<Int>?, onBoxClick: (Int) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(cs.surface, cs.surfaceVariant)))
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            for (row in 0..2) {
                Row(modifier = Modifier.weight(1f)) {
                    for (col in 0..2) {
                        val i = row * 3 + col
                        BoardCell(
                            player = state.board[i],
                            highlight = winningLine?.contains(i) == true,
                            enabled = state.board[i] == null && !state.isGameOver,
                            isPlayer1 = state.player1 == state.board[i],
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(6.dp),
                            onClick = { onBoxClick(i) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BoardCell(
    player: TicPlayer?,
    highlight: Boolean,
    enabled: Boolean,
    isPlayer1: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val scale by animateFloatAsState(
        targetValue = if (player != null) 1f else 0.92f,
        animationSpec = tween(220),
        label = "cell"
    )
    val color = when {
        highlight -> cs.primaryContainer
        else -> cs.surface
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(color)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (player != null) {
            Icon(
                painter = painterResource(
                    id = if (isPlayer1) R.drawable.ic_cross else R.drawable.ic_circle
                ),
                contentDescription = null,
                tint = if (isPlayer1) cs.primary else cs.secondary,
                modifier = Modifier
                    .size(56.dp)
                    .scale(scale)
            )
        }
    }
}

@Composable
private fun ActionRow(onReset: () -> Unit, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.weight(1f).height(50.dp),
            shape = RoundedCornerShape(16.dp)
        ) { Text("Quit") }
        PrimaryGradientButton(
            text = "Reset",
            onClick = onReset,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )
    }
}

@Composable
private fun GameOverDialog(state: TicGameState, onReset: () -> Unit, onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val (title, subtitle) = when {
        state.isDraw -> "Stalemate" to "A clean tie. Try again?"
        state.winner != null -> "${state.winner.name} wins!" to "Great match — care for a rematch?"
        else -> "Game over" to "Ready for another round?"
    }
    Dialog(onDismissRequest = {}) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = cs.surface),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(
                        id = when {
                            state.isDraw -> R.drawable.game_draw
                            else -> R.drawable.ic_tic_tac_toe
                        }
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(title, style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    subtitle,
                    color = cs.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                PrimaryGradientButton(
                    text = "Play again",
                    onClick = onReset,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Back to home")
                }
            }
        }
    }
}
