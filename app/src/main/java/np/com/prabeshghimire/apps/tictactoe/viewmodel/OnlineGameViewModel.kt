package np.com.prabeshghimire.apps.tictactoe.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import np.com.prabeshghimire.apps.tictactoe.BuildConfig
import np.com.prabeshghimire.apps.tictactoe.TicTacToeApp
import np.com.prabeshghimire.apps.tictactoe.auth.AuthManager
import np.com.prabeshghimire.apps.tictactoe.data.repository.GameResult
import np.com.prabeshghimire.apps.tictactoe.data.repository.HistoryRepository
import np.com.prabeshghimire.apps.tictactoe.data.repository.UserRepository
import np.com.prabeshghimire.apps.tictactoe.model.MatchHistoryEntity
import np.com.prabeshghimire.apps.tictactoe.model.OnlineGameState
import np.com.prabeshghimire.apps.tictactoe.model.OnlinePlayer
import np.com.prabeshghimire.apps.tictactoe.model.RoomStatus
import np.com.prabeshghimire.apps.tictactoe.network.ConnectionState
import np.com.prabeshghimire.apps.tictactoe.network.SocketEvents
import np.com.prabeshghimire.apps.tictactoe.network.SocketManager
import org.json.JSONArray
import org.json.JSONObject

class OnlineGameViewModel(
    private val socketManager: SocketManager = TicTacToeApp.instance.socketManager,
    private val authManager: AuthManager = TicTacToeApp.instance.authManager,
    private val userRepo: UserRepository = TicTacToeApp.instance.userRepo,
    private val historyRepo: HistoryRepository = TicTacToeApp.instance.historyRepo
) : ViewModel() {

    private val _state = MutableStateFlow(OnlineGameState())
    val state: StateFlow<OnlineGameState> = _state.asStateFlow()

    val connection: StateFlow<ConnectionState> = socketManager.connection
    val socketError: StateFlow<String?> = socketManager.lastError

    private var subscriptions: Job? = null
    private var connectionWatcher: Job? = null

    init {
        val user = authManager.currentUser
        if (user != null) {
            _state.update { it.copy(me = OnlinePlayer(uid = user.uid, name = user.displayName, avatar = user.avatar)) }
        }
    }

    fun connectAndIdentify() {
        if (subscriptions == null) startSubscriptions()
        if (socketManager.isConnected) {
            identify()
        } else {
            socketManager.connect(BuildConfig.SOCKET_SERVER_URL, authManager.currentUid)
        }
        if (connectionWatcher == null) {
            connectionWatcher = viewModelScope.launch {
                socketManager.connection.collect { conn ->
                    if (conn == ConnectionState.Connected) identify()
                }
            }
        }
    }

    private fun identify() {
        val u = authManager.currentUser ?: return
        _state.update {
            it.copy(me = it.me.copy(uid = u.uid, name = u.displayName, avatar = u.avatar))
        }
        socketManager.emit(
            SocketEvents.IDENTIFY,
            JSONObject(mapOf(
                "uid" to u.uid,
                "name" to u.displayName,
                "avatar" to u.avatar
            ))
        )
    }

    fun findMatch() {
        _state.update { it.copy(status = RoomStatus.Searching, errorMessage = null) }
        socketManager.emit(SocketEvents.FIND_MATCH, JSONObject())
    }

    fun cancelMatch() {
        socketManager.emit(SocketEvents.CANCEL_MATCH, JSONObject())
        _state.update { it.copy(status = RoomStatus.Idle) }
    }

    fun createRoom() {
        _state.update { it.copy(status = RoomStatus.Searching, errorMessage = null) }
        socketManager.emit(SocketEvents.CREATE_ROOM, JSONObject())
    }

    fun joinRoom(code: String) {
        val trimmed = code.trim().uppercase()
        if (trimmed.length < 4) {
            _state.update { it.copy(errorMessage = "Room code looks too short.") }
            return
        }
        _state.update { it.copy(status = RoomStatus.Searching, errorMessage = null) }
        socketManager.emit(SocketEvents.JOIN_ROOM, JSONObject(mapOf("roomId" to trimmed)))
    }

    fun playMove(index: Int) {
        val s = _state.value
        if (!s.isMyTurn || s.isGameOver || s.board[index] != null) return
        socketManager.emit(
            SocketEvents.MAKE_MOVE,
            JSONObject(mapOf("roomId" to s.roomId, "index" to index))
        )
    }

    fun leaveRoom() {
        val rid = _state.value.roomId
        if (rid.isNotEmpty()) {
            socketManager.emit(SocketEvents.LEAVE_ROOM, JSONObject(mapOf("roomId" to rid)))
        }
        _state.update { OnlineGameState(me = it.me) }
    }

    fun requestRematch() {
        val rid = _state.value.roomId
        if (rid.isNotEmpty()) {
            socketManager.emit(SocketEvents.SEND_REMATCH, JSONObject(mapOf("roomId" to rid)))
        }
    }

    fun clearError() = _state.update { it.copy(errorMessage = null) }

    override fun onCleared() {
        super.onCleared()
        subscriptions?.cancel()
        leaveRoom()
        socketManager.disconnect()
    }

    private fun startSubscriptions() {
        subscriptions?.cancel()
        subscriptions = viewModelScope.launch {
            listOf(
                launch { socketManager.on(SocketEvents.SEARCHING).collect { _state.update { it.copy(status = RoomStatus.Searching) } } },
                launch { socketManager.on(SocketEvents.ROOM_CREATED).collect { obj -> handleRoomCreated(obj) } },
                launch { socketManager.on(SocketEvents.ROOM_WAITING).collect { obj -> handleRoomCreated(obj) } },
                launch { socketManager.on(SocketEvents.ROOM_JOINED).collect { obj -> handleRoomJoined(obj) } },
                launch { socketManager.on(SocketEvents.MATCH_FOUND).collect { obj -> handleRoomJoined(obj) } },
                launch { socketManager.on(SocketEvents.GAME_STATE).collect { obj -> handleGameState(obj) } },
                launch { socketManager.on(SocketEvents.MOVE_REJECTED).collect { obj -> _state.update { it.copy(errorMessage = obj.optString("reason", "Invalid move.")) } } },
                launch { socketManager.on(SocketEvents.OPPONENT_LEFT).collect { _state.update { it.copy(status = RoomStatus.OpponentLeft) } } },
                launch { socketManager.on(SocketEvents.GAME_OVER).collect { obj -> handleGameOver(obj) } },
                launch { socketManager.on(SocketEvents.ROOM_FULL).collect { _state.update { it.copy(status = RoomStatus.Idle, errorMessage = "That room is already full.") } } },
                launch { socketManager.on(SocketEvents.ERROR).collect { obj -> _state.update { it.copy(errorMessage = obj.optString("message", "Server error.")) } } }
            )
        }
    }

    private fun handleRoomCreated(obj: JSONObject) {
        val roomId = obj.optString("roomId")
        val symbol = obj.optString("symbol", "X")
        _state.update {
            it.copy(roomId = roomId, status = RoomStatus.Waiting, mySymbol = symbol, me = it.me.copy(symbol = symbol))
        }
    }

    private fun handleRoomJoined(obj: JSONObject) {
        val roomId = obj.optString("roomId")
        val mySymbol = obj.optString("mySymbol", "X")
        val opponentObj = obj.optJSONObject("opponent")
        val opponent = opponentObj?.let {
            OnlinePlayer(
                uid = it.optString("uid"),
                name = it.optString("name", "Opponent"),
                avatar = it.optString("avatar"),
                symbol = it.optString("symbol", if (mySymbol == "X") "O" else "X"),
                rating = it.optInt("rating", 1000)
            )
        }
        _state.update {
            it.copy(
                roomId = roomId,
                status = RoomStatus.Playing,
                mySymbol = mySymbol,
                me = it.me.copy(symbol = mySymbol),
                opponent = opponent,
                currentTurn = obj.optString("startingTurn", it.me.uid)
            )
        }
    }

    private fun handleGameState(obj: JSONObject) {
        val board = obj.optJSONArray("board") ?: JSONArray()
        val parsed: List<String?> = (0 until 9).map { i ->
            val v = board.opt(i)
            when {
                v == null || v == JSONObject.NULL -> null
                v is String -> v.ifBlank { null }
                else -> v.toString().ifBlank { null }
            }
        }
        _state.update {
            it.copy(
                board = parsed,
                currentTurn = obj.optString("currentTurn", it.currentTurn),
                mySeconds = obj.optInt("mySeconds", it.mySeconds),
                opponentSeconds = obj.optInt("opponentSeconds", it.opponentSeconds),
                status = RoomStatus.Playing,
                errorMessage = null
            )
        }
    }

    private fun handleGameOver(obj: JSONObject) {
        val winnerUid = obj.optString("winnerUid").takeIf { it.isNotBlank() }
        val draw = obj.optBoolean("isDraw", false)
        val rawLine = obj.optJSONArray("winningLine")
        val line: List<Int>? = rawLine?.let { arr ->
            (0 until arr.length()).mapNotNull { runCatching { arr.getInt(it) }.getOrNull() }
        }
        _state.update {
            it.copy(
                winner = winnerUid,
                isDraw = draw,
                winningLine = line,
                isGameOver = true,
                status = RoomStatus.Finished
            )
        }
        persistResult()
    }

    private fun persistResult() {
        val s = _state.value
        val me = s.me
        val opponent = s.opponent ?: return
        val gameResult = when {
            s.isDraw -> GameResult.DRAW
            s.winner == me.uid -> GameResult.WIN
            else -> GameResult.LOSS
        }
        viewModelScope.launch {
            userRepo.applyResult(gameResult)
            historyRepo.insert(
                MatchHistoryEntity(
                    ownerUid = me.uid,
                    mode = "ONLINE",
                    result = when (gameResult) {
                        GameResult.WIN -> "VICTORY"
                        GameResult.LOSS -> "DEFEAT"
                        GameResult.DRAW -> "DRAW"
                    },
                    date = System.currentTimeMillis(),
                    player1Name = me.name,
                    player1Symbol = me.symbol,
                    player2Name = opponent.name,
                    player2Symbol = opponent.symbol,
                    score1 = if (gameResult == GameResult.WIN) 1 else 0,
                    score2 = if (gameResult == GameResult.LOSS) 1 else 0,
                    statusText = if (s.isDraw) "STALEMATE" else if (gameResult == GameResult.WIN) "WIN" else "LOSS"
                )
            )
        }
    }
}
