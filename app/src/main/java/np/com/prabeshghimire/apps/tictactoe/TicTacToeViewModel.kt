package np.com.prabeshghimire.apps.tictactoe

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

enum class TicPlayer { X, O, NONE }

data class TicGameState(
    val board: List<TicPlayer> = List(9) { TicPlayer.NONE },
    val currentPlayer: TicPlayer = TicPlayer.O, // 'o' starts
    val winner: TicPlayer = TicPlayer.NONE,
    val winLine: Int? = null,
    val isDraw: Boolean = false,
    val score1: Int = 0,
    val score2: Int = 0,
    val isGameOver: Boolean = false
)

class TicTacToeViewModel : ViewModel() {
    private val _state = MutableStateFlow(TicGameState())
    val state: StateFlow<TicGameState> = _state.asStateFlow()

    fun onBoxClick(index: Int, vsComputer: Boolean) {
        if (_state.value.board[index] != TicPlayer.NONE || _state.value.isGameOver) return

        _state.update { currentState ->
            val newBoard = currentState.board.toMutableList()
            newBoard[index] = currentState.currentPlayer
            
            val (winner, winLine) = checkWinner(newBoard)
            val isDraw = !newBoard.contains(TicPlayer.NONE) && winner == TicPlayer.NONE
            
            val nextState = if (winner != TicPlayer.NONE || isDraw) {
                currentState.copy(
                    board = newBoard,
                    winner = winner,
                    winLine = winLine,
                    isDraw = isDraw,
                    score1 = if (winner == TicPlayer.O) currentState.score1 + 1 else currentState.score1,
                    score2 = if (winner == TicPlayer.X) currentState.score2 + 1 else currentState.score2,
                    isGameOver = true
                )
            } else {
                val nextPlayer = if (currentState.currentPlayer == TicPlayer.O) TicPlayer.X else TicPlayer.O
                currentState.copy(
                    board = newBoard,
                    currentPlayer = nextPlayer
                )
            }
            nextState
        }

        if (vsComputer && _state.value.currentPlayer == TicPlayer.X && !_state.value.isGameOver) {
            makeBotMove()
        }
    }

    private fun makeBotMove() {
        val board = _state.value.board
        val botIndex = getBestMove(board)
        if (botIndex != -1) {
            onBoxClick(botIndex, false)
        }
    }

    private fun getBestMove(board: List<TicPlayer>): Int {
        // 1. Try to win
        findWinningMove(board, TicPlayer.X)?.let { return it }
        // 2. Block player
        findWinningMove(board, TicPlayer.O)?.let { return it }
        // 3. Center
        if (board[4] == TicPlayer.NONE) return 4
        // 4. Random
        val available = board.indices.filter { board[it] == TicPlayer.NONE }
        return if (available.isNotEmpty()) available[Random.nextInt(available.size)] else -1
    }

    private fun findWinningMove(board: List<TicPlayer>, player: TicPlayer): Int? {
        for (i in 0..8) {
            if (board[i] == TicPlayer.NONE) {
                val testBoard = board.toMutableList()
                testBoard[i] = player
                if (checkWinner(testBoard).first == player) return i
            }
        }
        return null
    }

    fun resetGame() {
        _state.update { it.copy(
            board = List(9) { TicPlayer.NONE },
            currentPlayer = TicPlayer.O,
            winner = TicPlayer.NONE,
            winLine = null,
            isDraw = false,
            isGameOver = false
        ) }
    }

    private fun checkWinner(board: List<TicPlayer>): Pair<TicPlayer, Int?> {
        val winPatterns = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), // Rows
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8), // Cols
            listOf(0, 4, 8), listOf(2, 4, 6)             // Diagonals
        )

        winPatterns.forEachIndexed { index, pattern ->
            if (board[pattern[0]] != TicPlayer.NONE &&
                board[pattern[0]] == board[pattern[1]] &&
                board[pattern[0]] == board[pattern[2]]
            ) {
                return Pair(board[pattern[0]], index + 1)
            }
        }
        return Pair(TicPlayer.NONE, null)
    }
}
