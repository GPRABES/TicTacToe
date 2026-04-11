package np.com.prabeshghimire.apps.tictactoe

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(id = R.drawable.ic_tic_tac_toe), contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onReset) {
                        Icon(painterResource(id = R.drawable.ic_reload), contentDescription = "Reload")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Scores and Players
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlayerInfo(
                    imgRes = player1Img,
                    flagRes = player1Flag,
                    score = state.score1,
                    color = player1Color,
                    isActive = state.currentPlayer == TicPlayer.O
                )
                Text("VS", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                PlayerInfo(
                    imgRes = player2Img,
                    flagRes = player2Flag,
                    score = state.score2,
                    color = player2Color,
                    isActive = state.currentPlayer == TicPlayer.X
                )
            }

            // Game Board
            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .background(Color.LightGray, RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Column {
                    for (row in 0..2) {
                        Row(modifier = Modifier.weight(1f)) {
                            for (col in 0..2) {
                                val index = row * 3 + col
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(4.dp)
                                        .background(Color.White, RoundedCornerShape(4.dp))
                                        .clickable { onBoxClick(index) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    val player = state.board[index]
                                    if (player != TicPlayer.NONE) {
                                        Image(
                                            painter = painterResource(id = if (player == TicPlayer.O) player1Flag else player2Flag),
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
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
fun PlayerInfo(imgRes: Int, flagRes: Int, score: Int, color: Color, isActive: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Image(
                painter = painterResource(id = imgRes),
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .padding(if (isActive) 0.dp else 8.dp),
                contentScale = ContentScale.Crop
            )
            Image(
                painter = painterResource(id = flagRes),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }
        Surface(
            color = color.copy(alpha = 0.7f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(
                text = score.toString(),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun GameOverDialog(winner: TicPlayer, isDraw: Boolean, player1Img: Int, player2Img: Int, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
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
                    modifier = Modifier.size(120.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (isDraw) "It's a Draw!" else "Winner!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onDismiss) {
                    Text("Continue")
                }
            }
        }
    }
}
