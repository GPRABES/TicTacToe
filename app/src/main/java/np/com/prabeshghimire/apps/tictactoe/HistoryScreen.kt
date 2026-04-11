package np.com.prabeshghimire.apps.tictactoe

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class MatchHistory(
    val id: Int,
    val result: String, // VICTORY, DRAW, DEFEAT
    val date: String,
    val player1Name: String,
    val player1Symbol: String,
    val player2Name: String,
    val player2Symbol: String,
    val score1: Int,
    val score2: Int,
    val statusText: String // PERFECT, STALEMATE, WINNER, LOST
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    profileImg: Int
) {
    val historyList = listOf(
        MatchHistory(1, "VICTORY", "TODAY, 2:45 PM", "Alex", "X", "CPU Expert", "O", 3, 0, "PERFECT"),
        MatchHistory(2, "DRAW", "YESTERDAY, 10:12 AM", "Alex", "O", "Jordan", "X", 2, 2, "STALEMATE"),
        MatchHistory(3, "VICTORY", "NOV 12, 6:30 PM", "Alex", "X", "Sarah", "O", 3, 1, "WINNER"),
        MatchHistory(4, "DEFEAT", "NOV 10, 1:15 PM", "Alex", "O", "CPU Insane", "X", 0, 3, "LOST")
    )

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
        },
        bottomBar = {
            CustomBottomNavigation(selectedTab = 1, onTabSelected = {})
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
                StatisticsCard()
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

            items(historyList) { match ->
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
fun StatisticsCard() {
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
        // Decorative bars background
        Row(
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Box(modifier = Modifier.size(width = 12.dp, height = 40.dp).background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)))
            Box(modifier = Modifier.size(width = 12.dp, height = 60.dp).background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)))
            Box(modifier = Modifier.size(width = 12.dp, height = 30.dp).background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)))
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
                StatItem("Wins", "42")
                StatItem("Losses", "18")
                StatItem("Draws", "12")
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
fun HistoryItem(match: MatchHistory) {
    val accentColor = when (match.result) {
        "VICTORY" -> Color(0xFF4A7CFA)
        "DRAW" -> Color(0xFF9E7D00)
        else -> Color(0xFFC65D5D)
    }
    
    val iconRes = when (match.result) {
        "VICTORY" -> R.drawable.ic_continue // Using existing drawables as placeholders
        "DRAW" -> R.drawable.ic_game_draw
        else -> R.drawable.ic_cross
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .shadow(4.dp, RoundedCornerShape(32.dp))
            .background(Color.White, RoundedCornerShape(32.dp))
    ) {
        // Left accent bar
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
            // Icon
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(accentColor.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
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
                        match.date,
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
