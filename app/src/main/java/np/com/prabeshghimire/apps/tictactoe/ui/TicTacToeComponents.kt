package np.com.prabeshghimire.apps.tictactoe.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import np.com.prabeshghimire.apps.tictactoe.R
import np.com.prabeshghimire.apps.tictactoe.model.TicGameState
import np.com.prabeshghimire.apps.tictactoe.model.TicPlayer
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicTacToeScreen(
    title: String,
    onBack: () -> Unit,
    state: TicGameState,
    onBoxClick: (Int) -> Unit,
    onReset: () -> Unit,
    player1Img: Int,
    player2Img: Int
) {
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
                    title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF4A7CFA)
                )
                IconButton(onClick = onReset) {
                    Icon(painterResource(id = R.drawable.ic_reload), contentDescription = "Reset", tint = Color(0xFF4A7CFA))
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF8F9FA)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ScoreBoard(state, player1Img, player2Img)
            Spacer(modifier = Modifier.height(32.dp))
            GameBoard(state, onBoxClick)
            Spacer(modifier = Modifier.height(32.dp))
            StatusMessage(state)
        }

        if (state.isGameOver) {
            GameOverDialog(state, onReset, onBack)
        }
    }
}

@Composable
fun ScoreBoard(gameState: TicGameState, player1Img: Int, player2Img: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlayerScore(
            player = gameState.player1,
            score = gameState.player1Score,
            isCurrent = gameState.currentPlayer == gameState.player1,
            avatarRes = player1Img
        )
        Text("VS", fontWeight = FontWeight.Black, fontSize = 24.sp, color = Color.LightGray)
        PlayerScore(
            player = gameState.player2,
            score = gameState.player2Score,
            isCurrent = gameState.currentPlayer == gameState.player2,
            avatarRes = player2Img
        )
    }
}

@Composable
fun PlayerScore(player: TicPlayer, score: Int, isCurrent: Boolean, avatarRes: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(CircleShape)
                .background(if (isCurrent) Color(0xFF004643) else Color.White)
                .border(2.dp, if (isCurrent) Color(0xFF004643) else Color.LightGray, CircleShape)
                .padding(8.dp)
        ) {
            Image(
                painter = painterResource(id = avatarRes),
                contentDescription = null,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(player.name, fontWeight = FontWeight.Bold, color = if (isCurrent) Color(0xFF004643) else Color.Black)
        Text(score.toString(), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun GameBoard(gameState: TicGameState, onBoxClick: (Int) -> Unit) {
    Box(
        modifier = Modifier
            .size(320.dp)
            .padding(8.dp)
            .shadow(10.dp, RoundedCornerShape(24.dp))
            .background(Color.White, RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 4.dp.toPx()
            val color = Color(0xFFE9ECEF)
            
            // Vertical lines
            drawLine(color, Offset(size.width / 3, 10f), Offset(size.width / 3, size.height - 10f), strokeWidth, StrokeCap.Round)
            drawLine(color, Offset(2 * size.width / 3, 10f), Offset(2 * size.width / 3, size.height - 10f), strokeWidth, StrokeCap.Round)
            
            // Horizontal lines
            drawLine(color, Offset(10f, size.height / 3), Offset(size.width - 10f, size.height / 3), strokeWidth, StrokeCap.Round)
            drawLine(color, Offset(10f, 2 * size.height / 3), Offset(size.width - 10f, 2 * size.height / 3), strokeWidth, StrokeCap.Round)
        }
        
        Column(modifier = Modifier.fillMaxSize()) {
            for (i in 0..2) {
                Row(modifier = Modifier.weight(1f)) {
                    for (j in 0..2) {
                        val index = i * 3 + j
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(enabled = gameState.board[index] == null && !gameState.isGameOver) {
                                    onBoxClick(index)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            gameState.board[index]?.let { player ->
                                Icon(
                                    painter = painterResource(id = if (player == gameState.player1) R.drawable.ic_cross else R.drawable.ic_circle),
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = if (player == gameState.player1) Color(0xFFE16162) else Color(0xFF004643)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusMessage(gameState: TicGameState) {
    val message = when {
        gameState.winner != null -> "${gameState.winner!!.name} Wins!"
        gameState.isDraw -> "It's a Draw!"
        else -> "${gameState.currentPlayer.name}'s Turn"
    }
    
    Text(
        text = message,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = if (gameState.winner != null) Color(0xFF004643) else Color.Black
    )
}

@Composable
fun GameOverDialog(gameState: TicGameState, onReset: () -> Unit, onBack: () -> Unit) {
    Dialog(onDismissRequest = {}) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val iconRes = when {
                    gameState.winner == gameState.player1 -> R.drawable.ic_tic_tac_toe
                    gameState.winner == gameState.player2 -> R.drawable.ic_computer
                    else -> R.drawable.game_draw
                }
                
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(100.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = when {
                        gameState.winner != null -> "Congratulations!"
                        else -> "Game Over"
                    },
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Text(
                    text = when {
                        gameState.winner != null -> "${gameState.winner!!.name} won the match!"
                        else -> "The match ended in a draw."
                    },
                    textAlign = TextAlign.Center,
                    color = Color.Gray
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = onReset,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF004643)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Play Again", modifier = Modifier.padding(vertical = 4.dp))
                }
                
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Back to Home", color = Color(0xFF004643))
                }
            }
        }
    }
}

@Composable
fun CustomBottomNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = { onTabSelected(0) },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF004643),
                selectedTextColor = Color(0xFF004643),
                indicatorColor = Color(0xFFEBEBEB)
            )
        )
        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = { onTabSelected(1) },
            icon = { Icon(Icons.Default.History, contentDescription = "History") },
            label = { Text("History") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF004643),
                selectedTextColor = Color(0xFF004643),
                indicatorColor = Color(0xFFEBEBEB)
            )
        )
        NavigationBarItem(
            selected = selectedTab == 2,
            onClick = { onTabSelected(2) },
            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
            label = { Text("Settings") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF004643),
                selectedTextColor = Color(0xFF004643),
                indicatorColor = Color(0xFFEBEBEB)
            )
        )
    }
}
