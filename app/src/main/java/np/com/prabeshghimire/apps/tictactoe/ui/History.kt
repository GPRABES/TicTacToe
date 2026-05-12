package np.com.prabeshghimire.apps.tictactoe.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import np.com.prabeshghimire.apps.tictactoe.model.MatchHistoryEntity
import np.com.prabeshghimire.apps.tictactoe.ui.components.EmptyStateView
import np.com.prabeshghimire.apps.tictactoe.ui.theme.ErrorRed
import np.com.prabeshghimire.apps.tictactoe.ui.theme.SuccessGreen
import np.com.prabeshghimire.apps.tictactoe.ui.theme.WarningAmber
import np.com.prabeshghimire.apps.tictactoe.viewmodel.HistoryViewModel
import np.com.prabeshghimire.apps.tictactoe.viewmodel.factory.HistoryViewModelFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val viewModel: HistoryViewModel = viewModel(factory = HistoryViewModelFactory())
    val historyList by viewModel.historyList.collectAsState()

    LaunchedEffect(Unit) { viewModel.refresh() }

    val wins = historyList.count { it.result == "VICTORY" }
    val losses = historyList.count { it.result == "DEFEAT" }
    val draws = historyList.count { it.result == "DRAW" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Match History", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = viewModel::refresh) { Icon(Icons.Default.Refresh, null) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = cs.background)
            )
        },
        containerColor = cs.background
    ) { padding ->
        if (historyList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                EmptyStateView(
                    title = "No matches yet",
                    subtitle = "Play a game to start your record.",
                    actionLabel = "Back to home",
                    onAction = onBack
                )
            }
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                StatisticsCard(wins, losses, draws)
                Spacer(modifier = Modifier.height(28.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Recent matches",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        "${historyList.size} total",
                        color = cs.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
            items(historyList, key = { it.id }) { match ->
                HistoryItem(match)
                Spacer(modifier = Modifier.height(12.dp))
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun StatisticsCard(wins: Int, losses: Int, draws: Int) {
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
                "CAREER STATS",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Text(
                "Hall of Fame",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatBlock("WINS", wins)
                StatBlock("LOSSES", losses)
                StatBlock("DRAWS", draws)
            }
        }
    }
}

@Composable
private fun StatBlock(label: String, value: Int) {
    Box(
        modifier = Modifier
            .size(width = 95.dp, height = 70.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp, letterSpacing = 1.sp)
            Text(value.toString(), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun HistoryItem(match: MatchHistoryEntity) {
    val cs = MaterialTheme.colorScheme
    val accent = when (match.result) {
        "VICTORY" -> SuccessGreen
        "DRAW" -> WarningAmber
        else -> ErrorRed
    }
    val dateStr = SimpleDateFormat("MMM dd · h:mm a", Locale.getDefault()).format(Date(match.date))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(cs.surface)
    ) {
        Box(
            modifier = Modifier
                .width(8.dp)
                .fillMaxHeight()
                .background(accent)
        )
        Row(
            modifier = Modifier.fillMaxSize().padding(start = 20.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = accent)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    match.result,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "${match.player1Name} vs ${match.player2Name} · ${modeLabel(match.mode)}",
                    color = cs.onSurfaceVariant,
                    fontSize = 12.sp
                )
                Text(dateStr, color = cs.onSurfaceVariant.copy(alpha = 0.7f), fontSize = 11.sp)
            }
            Text(
                "${match.score1}–${match.score2}",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = cs.onSurface
            )
        }
    }
}

private fun modeLabel(mode: String): String = when (mode) {
    "VS_COMPUTER" -> "AI"
    "LOCAL" -> "Local"
    "ONLINE" -> "Online"
    else -> mode.lowercase().replaceFirstChar { it.uppercase() }
}
