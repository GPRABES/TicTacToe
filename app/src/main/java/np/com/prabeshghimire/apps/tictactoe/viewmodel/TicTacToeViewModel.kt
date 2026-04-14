package np.com.prabeshghimire.apps.tictactoe.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import np.com.prabeshghimire.apps.tictactoe.data.HistoryRepository
import np.com.prabeshghimire.apps.tictactoe.model.MatchHistoryEntity
import np.com.prabeshghimire.apps.tictactoe.model.TicGameState
import np.com.prabeshghimire.apps.tictactoe.model.TicPlayer
import kotlin.random.Random

class TicTacToeViewModel(private val repository: HistoryRepository? = null) : ViewModel() {
    private val _state = MutableStateFlow(TicGameState())
    val state: StateFlow<TicGameState> = _state.asStateFlow()

    fun onBoxClick(index: Int, vsComputer: Boolean) {
        if (_state.value.board[index] != null || _state.value.isGameOver) return

        _state.update { currentState ->
            val newBoard = currentState.board.toMutableList()
            newBoard[index] = currentState.currentPlayer
            
            val winner = checkWinner(newBoard)
            val isDraw = !newBoard.contains(null) && winner == null
            
            if (winner != null || isDraw) {
                val newState = currentState.copy(
                    board = newBoard,
                    winner = winner,
                    isDraw = isDraw,
                    player1Score = if (winner == currentState.player1) currentState.player1Score + 1 else currentState.player1Score,
                    player2Score = if (winner == currentState.player2) currentState.player2Score + 1 else currentState.player2Score,
                    isGameOver = true
                )
                saveMatchResult(newState)
                newState
            } else {
                val nextPlayer = if (currentState.currentPlayer == currentState.player1) currentState.player2 else currentState.player1
                currentState.copy(
                    board = newBoard,
                    currentPlayer = nextPlayer
                )
            }
        }

        if (vsComputer && _state.value.currentPlayer == _state.value.player2 && !_state.value.isGameOver) {
            makeBotMove()
        }
    }

    private fun saveMatchResult(finalState: TicGameState) {
        repository?.let { repo ->
            viewModelScope.launch {
                val resultText = when {
                    finalState.winner == finalState.player1 -> "VICTORY"
                    finalState.winner == finalState.player2 -> "DEFEAT"
                    else -> "DRAW"
                }
                
                val match = MatchHistoryEntity(
                    result = resultText,
                    date = System.currentTimeMillis(),
                    player1Name = finalState.player1.name,
                    player1Symbol = "X",
                    player2Name = finalState.player2.name,
                    player2Symbol = "O",
                    score1 = finalState.player1Score,
                    score2 = finalState.player2Score,
                    statusText = if (finalState.isDraw) "STALEMATE" else "GAME OVER"
                )
                repo.insertMatch(match)
            }
        }
    }

    private fun makeBotMove() {
        val board = _state.value.board
        val botIndex = getBestMove(board)
        if (botIndex != -1) {
            onBoxClick(botIndex, true)
        }
    }

    private fun getBestMove(board: List<TicPlayer?>): Int {
        // 1. Try to win
        findWinningMove(board, _state.value.player2)?.let { return it }
        // 2. Block player
        findWinningMove(board, _state.value.player1)?.let { return it }
        // 3. Center
        if (board[4] == null) return 4
        // 4. Random
        val available = board.indices.filter { board[it] == null }
        return if (available.isNotEmpty()) available[Random.nextInt(available.size)] else -1
    }

    private fun findWinningMove(board: List<TicPlayer?>, player: TicPlayer): Int? {
        for (i in 0..8) {
            if (board[i] == null) {
                val testBoard = board.toMutableList()
                testBoard[i] = player
                if (checkWinner(testBoard) == player) return i
            }
        }
        return null
    }

    fun resetGame() {
        _state.update { it.copy(
            board = List(9) { null },
            currentPlayer = it.player1,
            winner = null,
            isDraw = false,
            isGameOver = false
        ) }
    }

    private fun checkWinner(board: List<TicPlayer?>): TicPlayer? {
        val winPatterns = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), // Rows
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8), // Cols
            listOf(0, 4, 8), listOf(2, 4, 6)             // Diagonals
        )

        winPatterns.forEach { pattern ->
            if (board[pattern[0]] != null &&
                board[pattern[0]] == board[pattern[1]] &&
                board[pattern[0]] == board[pattern[2]]
            ) {
                return board[pattern[0]]
            }
        }
        return null
    }
}
