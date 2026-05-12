package np.com.prabeshghimire.apps.tictactoe.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import np.com.prabeshghimire.apps.tictactoe.TicTacToeApp
import np.com.prabeshghimire.apps.tictactoe.auth.AuthManager
import np.com.prabeshghimire.apps.tictactoe.data.repository.GameResult
import np.com.prabeshghimire.apps.tictactoe.data.repository.HistoryRepository
import np.com.prabeshghimire.apps.tictactoe.data.repository.UserRepository
import np.com.prabeshghimire.apps.tictactoe.model.MatchHistoryEntity
import np.com.prabeshghimire.apps.tictactoe.model.TicGameState
import np.com.prabeshghimire.apps.tictactoe.model.TicPlayer
import kotlin.random.Random

class TicTacToeViewModel(
    private val historyRepo: HistoryRepository = TicTacToeApp.instance.historyRepo,
    private val userRepo: UserRepository = TicTacToeApp.instance.userRepo,
    private val authManager: AuthManager = TicTacToeApp.instance.authManager
) : ViewModel() {

    private val _state = MutableStateFlow(TicGameState())
    val state: StateFlow<TicGameState> = _state.asStateFlow()

    private var modeIsComputer: Boolean = true
    private var winningLine: List<Int>? = null

    fun configure(vsComputer: Boolean, player1: TicPlayer, player2: TicPlayer) {
        modeIsComputer = vsComputer
        _state.update {
            TicGameState(
                player1 = player1,
                player2 = player2,
                currentPlayer = player1
            )
        }
    }

    val currentWinningLine: List<Int>? get() = winningLine

    fun onBoxClick(index: Int, vsComputer: Boolean) {
        modeIsComputer = vsComputer
        val current = _state.value
        if (current.board[index] != null || current.isGameOver) return
        applyMoveBy(current.currentPlayer, index)

        if (vsComputer && !_state.value.isGameOver && _state.value.currentPlayer == _state.value.player2) {
            viewModelScope.launch {
                delay(400)
                val botIndex = getBestMove(_state.value.board, _state.value.player2, _state.value.player1)
                if (botIndex != -1) applyMoveBy(_state.value.player2, botIndex)
            }
        }
    }

    private fun applyMoveBy(player: TicPlayer, index: Int) {
        _state.update { current ->
            val newBoard = current.board.toMutableList().also { it[index] = player }
            val winnerCheck = checkWinnerWithLine(newBoard)
            val winner = winnerCheck?.first
            val line = winnerCheck?.second
            val draw = winner == null && !newBoard.contains(null)
            if (winner != null || draw) {
                winningLine = line
                val ended = current.copy(
                    board = newBoard,
                    winner = winner,
                    isDraw = draw,
                    player1Score = current.player1Score + if (winner == current.player1) 1 else 0,
                    player2Score = current.player2Score + if (winner == current.player2) 1 else 0,
                    isGameOver = true
                )
                persist(ended)
                ended
            } else {
                val next = if (current.currentPlayer == current.player1) current.player2 else current.player1
                current.copy(board = newBoard, currentPlayer = next)
            }
        }
    }

    fun resetGame() {
        winningLine = null
        _state.update {
            it.copy(
                board = List(9) { null },
                currentPlayer = it.player1,
                winner = null,
                isDraw = false,
                isGameOver = false
            )
        }
    }

    private fun persist(state: TicGameState) {
        val player1IsLocalUser = !modeIsComputer || state.player1.isUser
        val resultForUser = when {
            state.isDraw -> "DRAW"
            state.winner == state.player1 && player1IsLocalUser -> "VICTORY"
            state.winner == state.player2 && state.player2.isUser -> "VICTORY"
            else -> "DEFEAT"
        }
        val statusText = when {
            state.isDraw -> "STALEMATE"
            resultForUser == "VICTORY" -> "WIN"
            else -> "LOSS"
        }
        val match = MatchHistoryEntity(
            ownerUid = authManager.currentUid.orEmpty(),
            mode = if (modeIsComputer) "VS_COMPUTER" else "LOCAL",
            result = resultForUser,
            date = System.currentTimeMillis(),
            player1Name = state.player1.name,
            player1Symbol = "X",
            player2Name = state.player2.name,
            player2Symbol = "O",
            score1 = state.player1Score,
            score2 = state.player2Score,
            statusText = statusText
        )
        viewModelScope.launch {
            historyRepo.insert(match)
            val gameResult = when (resultForUser) {
                "VICTORY" -> GameResult.WIN
                "DEFEAT" -> GameResult.LOSS
                else -> GameResult.DRAW
            }
            userRepo.applyResult(gameResult)
        }
    }

    private fun getBestMove(board: List<TicPlayer?>, self: TicPlayer, opponent: TicPlayer): Int {
        findWinningMove(board, self)?.let { return it }
        findWinningMove(board, opponent)?.let { return it }
        if (board[4] == null) return 4
        val corners = listOf(0, 2, 6, 8).filter { board[it] == null }
        if (corners.isNotEmpty()) return corners[Random.nextInt(corners.size)]
        val available = board.indices.filter { board[it] == null }
        return if (available.isNotEmpty()) available[Random.nextInt(available.size)] else -1
    }

    private fun findWinningMove(board: List<TicPlayer?>, player: TicPlayer): Int? {
        for (i in 0..8) {
            if (board[i] == null) {
                val test = board.toMutableList().also { it[i] = player }
                if (checkWinner(test) == player) return i
            }
        }
        return null
    }

    private fun checkWinner(board: List<TicPlayer?>): TicPlayer? = checkWinnerWithLine(board)?.first

    private fun checkWinnerWithLine(board: List<TicPlayer?>): Pair<TicPlayer, List<Int>>? {
        val patterns = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        patterns.forEach { p ->
            if (board[p[0]] != null && board[p[0]] == board[p[1]] && board[p[0]] == board[p[2]]) {
                return board[p[0]]!! to p
            }
        }
        return null
    }
}
