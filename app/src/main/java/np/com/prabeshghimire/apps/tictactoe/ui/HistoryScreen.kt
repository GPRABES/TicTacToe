package np.com.prabeshghimire.apps.tictactoe.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import np.com.prabeshghimire.apps.tictactoe.R
import np.com.prabeshghimire.apps.tictactoe.data.AppDatabase
import np.com.prabeshghimire.apps.tictactoe.data.HistoryRepository
import np.com.prabeshghimire.apps.tictactoe.model.MatchHistoryEntity
import np.com.prabeshghimire.apps.tictactoe.viewmodel.HistoryViewModel
import np.com.prabeshghimire.apps.tictactoe.viewmodel.factory.HistoryViewModelFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    profileImg: Int
) {
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val repository = HistoryRepository(database.historyDao())
    val viewModel: HistoryViewModel = viewModel(factory = HistoryViewModelFactory(repository))

    val historyList by viewModel.historyList.collectAsState()
    val dummyHistory = listOf(
        MatchHistoryEntity(1, "VICTORY", System.currentTimeMillis(), "Alex", "X", "CPU Expert", "O", 3, 0, "PERFECT"),
        MatchHistoryEntity(2, "DRAW", System.currentTimeMillis() - 86400000, "Alex", "O", "Jordan", "X", 2, 2, "STALEMATE"),
        MatchHistoryEntity(3, "VICTORY", System.currentTimeMillis() - 172800000, "Alex", "X", "Sarah", "O", 3, 1, "WINNER"),
    )
    val displayList = if (historyList.isEmpty()) dummyHistory else historyList
    
    val wins = if (historyList.isEmpty()) 42 else historyList.count { it.result == "VICTORY" }
    val losses = if (historyList.isEmpty()) 18 else historyList.count { it.result == "DEFEAT" }
    val draws = if (historyList.isEmpty()) 12 else historyList.count { it.result == "DRAW" }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF4A7CFA))
                }
                Text(
                    "Tic-Tac-Toe",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF4A7CFA)
                )
                Image(
                    painter = painterResource(id = profileImg),
                    contentDescription = "Profile",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                StatisticsCard(wins, losses, draws)
                Spacer(modifier = Modifier.height(32.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Recent Games",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                    Text(
                        "Last 30 days",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            items(displayList) { match ->
                HistoryItem(match)
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { /* Load more */ },
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F3F5))
                ) {
                    Text("LOAD MORE HISTORY", color = Color(0xFF4A7CFA), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun StatisticsCard(wins: Int, losses: Int, draws: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .shadow(16.dp, RoundedCornerShape(32.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0052D4), Color(0xFF4364F7), Color(0xFF6FB1FC))
                ),
                shape = RoundedCornerShape(32.dp)
            )
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Box(modifier = Modifier
                .size(width = 12.dp, height = 40.dp)
                .background(
                    Color.White.copy(alpha = 0.1f),
                    RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                ))
            Box(modifier = Modifier
                .size(width = 12.dp, height = 60.dp)
                .background(
                    Color.White.copy(alpha = 0.1f),
                    RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                ))
            Box(modifier = Modifier
                .size(width = 12.dp, height = 30.dp)
                .background(
                    Color.White.copy(alpha = 0.1f),
                    RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                ))
        }

        Column {
            Text(
                "CAREER STATISTICS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.8f),
                letterSpacing = 1.sp
            )
            Text(
                "Match History",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem("Wins", wins.toString())
                StatItem("Losses", losses.toString())
                StatItem("Draws", draws.toString())
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Box(
        modifier = Modifier
            .size(width = 85.dp, height = 70.dp)
            .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.9f))
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
    }
}

@Composable
fun HistoryItem(match: MatchHistoryEntity) {
    val accentColor = when (match.result) {
        "VICTORY" -> Color(0xFF4A7CFA)
        "DRAW" -> Color(0xFF9E7D00)
        else -> Color(0xFFC65D5D)
    }

    val sdf = SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault())
    val dateString = sdf.format(Date(match.date))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .shadow(10.dp, RoundedCornerShape(32.dp))
            .background(Color.White, RoundedCornerShape(32.dp))
    ) {
        Box(
            modifier = Modifier
                .width(12.dp)
                .fillMaxHeight()
                .background(
                    accentColor,
                    RoundedCornerShape(topStart = 32.dp, bottomStart = 32.dp)
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 24.dp, end = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(accentColor.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_tic_tac_toe),
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        match.result,
                        color = accentColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        dateString,
                        color = Color.Gray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${match.player1Name} (${match.player1Symbol})", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                    Text(" vs ", fontSize = 10.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, color = Color.LightGray)
                    Text("${match.player2Name} (${match.player2Symbol})", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${match.score1} - ${match.score2}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.DarkGray
                )
                Text(
                    match.statusText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
            }
        }
    }
}
