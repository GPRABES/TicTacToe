package np.com.prabeshghimire.apps.tictactoe.network

object SocketEvents {
    // Client -> Server
    const val IDENTIFY = "identify"
    const val FIND_MATCH = "findMatch"
    const val CANCEL_MATCH = "cancelMatch"
    const val CREATE_ROOM = "createRoom"
    const val JOIN_ROOM = "joinRoom"
    const val LEAVE_ROOM = "leaveRoom"
    const val MAKE_MOVE = "makeMove"
    const val SEND_REMATCH = "sendRematch"
    const val CHAT = "chat"

    // Server -> Client
    const val CONNECTED = "connected"
    const val SEARCHING = "searching"
    const val MATCH_FOUND = "matchFound"
    const val ROOM_CREATED = "roomCreated"
    const val ROOM_JOINED = "roomJoined"
    const val ROOM_WAITING = "roomWaiting"
    const val ROOM_FULL = "roomFull"
    const val GAME_STATE = "gameState"
    const val MOVE_REJECTED = "moveRejected"
    const val OPPONENT_LEFT = "opponentLeft"
    const val GAME_OVER = "gameOver"
    const val ERROR = "errorEvent"
}
