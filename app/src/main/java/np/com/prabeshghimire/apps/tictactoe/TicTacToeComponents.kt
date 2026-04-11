package np.com.prabeshghimire.apps.tictactoe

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
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import java.util.Locale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicTacToeScreen(
    title: String,
    onBack: () -> Unit,
    state: TicGameState,
    onBoxClick: (Int) -> Unit,
    onReset: () -> Unit,
    player1Img: Int,
    player2Img: Int,
    player1Flag: Int,
    player2Flag: Int,
    player1Color: Color,
    player2Color: Color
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
                Image(
                    painter = painterResource(id = player1Img),
                    contentDescription = "Profile",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                )
            }
        },
        bottomBar = {
            CustomBottomNavigation(selectedTab = 0, onTabSelected = {})
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Player Score Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScoreCard(
                    name = "Alex",
                    score = state.score1,
                    isTurn = state.currentPlayer == TicPlayer.O,
                    symbolColor = Color(0xFF4A7CFA),
                    isX = true
                )
                
                Text(
                    "vs",
                    modifier = Modifier.padding(horizontal = 12.dp),
                    fontSize = 20.sp,
                    fontStyle = FontStyle.Italic,
                    color = Color.LightGray
                )

                ScoreCard(
                    name = "Jordan",
                    score = state.score2,
                    isTurn = state.currentPlayer == TicPlayer.X,
                    symbolColor = Color(0xFFE57373),
                    isX = false
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Game Board
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .shadow(16.dp, RoundedCornerShape(32.dp))
                    .background(Color(0xFFF1F3F5), RoundedCornerShape(32.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (row in 0..2) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            for (col in 0..2) {
                                val index = row * 3 + col
                                GridBox(
                                    player = state.board[index],
                                    onClick = { onBoxClick(index) }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Action Buttons
            Button(
                onClick = onReset,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(8.dp, RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4A7CFA)
                )
            ) {
                Text("RESET BOARD", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            }

            TextButton(
                onClick = onBack,
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                Text("QUIT GAME", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (state.isGameOver) {
            GameOverDialog(
                winner = state.winner,
                isDraw = state.isDraw,
                player1Img = player1Img,
                player2Img = player2Img,
                onDismiss = onReset
            )
        }
    }
}

@Composable
fun ScoreCard(name: String, score: Int, isTurn: Boolean, symbolColor: Color, isX: Boolean) {
    val borderColor = if (isTurn) symbolColor else Color.Transparent
    Box(
        modifier = Modifier
            .size(width = 130.dp, height = 110.dp)
            .shadow(if (isTurn) 8.dp else 0.dp, RoundedCornerShape(24.dp))
            .background(Color.White, RoundedCornerShape(24.dp))
            .border(2.dp, borderColor, RoundedCornerShape(24.dp))
            .padding(12.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(symbolColor.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isX) {
                        Text("X", color = Color.White, fontWeight = FontWeight.Bold)
                    } else {
                        Canvas(modifier = Modifier.size(12.dp)) {
                            drawCircle(color = Color.White, radius = size.minDimension / 2)
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        if (isTurn) "TURN NOW" else "WAITING",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isTurn) symbolColor else Color.Gray
                    )
                    Text(name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                String.format(Locale.getDefault(), "%02d", score),
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black
            )
        }
    }
}

@Composable
fun RowScope.GridBox(player: TicPlayer, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .weight(1f)
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .background(Color.White, RoundedCornerShape(24.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        when (player) {
            TicPlayer.X -> {
                Icon(
                    painter = painterResource(id = R.drawable.ic_cross),
                    contentDescription = "X",
                    modifier = Modifier.size(40.dp),
                    tint = Color(0xFF2196F3)
                )
            }
            TicPlayer.O -> {
                Canvas(modifier = Modifier.size(32.dp)) {
                    drawCircle(
                        color = Color(0xFFB71C1C),
                        radius = size.minDimension / 2,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 12f)
                    )
                }
            }
            TicPlayer.NONE -> {}
        }
    }
}

@Composable
fun CustomBottomNavigation(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                icon = Icons.Default.Home,
                label = "HOME",
                isSelected = selectedTab == 0,
                onClick = { onTabSelected(0) }
            )
            BottomNavItem(
                icon = Icons.Default.History,
                label = "HISTORY",
                isSelected = selectedTab == 1,
                onClick = { onTabSelected(1) }
            )
            BottomNavItem(
                icon = Icons.Default.Settings,
                label = "SETTINGS",
                isSelected = selectedTab == 2,
                onClick = { onTabSelected(2) }
            )
        }
    }
}

@Composable
fun BottomNavItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 64.dp, height = 32.dp)
                .clip(CircleShape)
                .background(if (isSelected) Color(0xFF4A7CFA) else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (isSelected) Color.White else Color.Gray,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color(0xFF4A7CFA) else Color.Gray
        )
    }
}

@Composable
fun GameOverDialog(winner: TicPlayer, isDraw: Boolean, player1Img: Int, player2Img: Int, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val imgRes = when {
                    isDraw -> R.drawable.ic_game_draw
                    winner == TicPlayer.O -> player1Img
                    else -> player2Img
                }
                Image(
                    painter = painterResource(id = imgRes),
                    contentDescription = null,
                    modifier = Modifier.size(120.dp).clip(CircleShape)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (isDraw) "IT'S A DRAW!" else "WINNER!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF4A7CFA)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A7CFA))
                ) {
                    Text("CONTINUE", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
