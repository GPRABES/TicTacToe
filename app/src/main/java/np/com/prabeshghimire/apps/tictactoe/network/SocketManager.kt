package np.com.prabeshghimire.apps.tictactoe.network

import io.socket.client.IO
import io.socket.client.Socket
import io.socket.emitter.Emitter
import io.socket.engineio.client.EngineIOException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import org.json.JSONObject
import java.net.URISyntaxException

enum class ConnectionState { Disconnected, Connecting, Connected, Reconnecting, Failed }

class SocketManager {
    private var socket: Socket? = null
    private val _connection = MutableStateFlow(ConnectionState.Disconnected)
    val connection: StateFlow<ConnectionState> = _connection.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    fun connect(serverUrl: String, authToken: String?) {
        if (socket?.connected() == true) return
        try {
            val options = IO.Options().apply {
                reconnection = true
                reconnectionAttempts = 5
                reconnectionDelay = 1500
                reconnectionDelayMax = 8000
                timeout = 10_000
                forceNew = true
                authToken?.let { auth = mapOf("token" to it) }
            }
            socket = IO.socket(serverUrl, options)
        } catch (e: URISyntaxException) {
            _connection.value = ConnectionState.Failed
            _lastError.value = "Invalid server URL: ${e.message}"
            return
        }

        socket?.apply {
            on(Socket.EVENT_CONNECT, Emitter.Listener {
                _connection.value = ConnectionState.Connected
                _lastError.value = null
            })
            on(Socket.EVENT_DISCONNECT, Emitter.Listener {
                _connection.value = ConnectionState.Disconnected
            })
            on(Socket.EVENT_CONNECT_ERROR, Emitter.Listener { args ->
                _connection.value = ConnectionState.Reconnecting
                val err = (args?.firstOrNull() as? EngineIOException)?.message
                    ?: args?.firstOrNull()?.toString()
                _lastError.value = err
            })
        }
        _connection.value = ConnectionState.Connecting
        socket?.connect()
    }

    fun disconnect() {
        socket?.disconnect()
        socket?.off()
        socket = null
        _connection.value = ConnectionState.Disconnected
    }

    val isConnected: Boolean get() = socket?.connected() == true

    fun emit(event: String, payload: JSONObject) {
        socket?.emit(event, payload)
    }

    fun on(event: String): Flow<JSONObject> = callbackFlow {
        val listener = Emitter.Listener { args ->
            val obj = (args?.firstOrNull() as? JSONObject) ?: JSONObject()
            trySend(obj)
        }
        socket?.on(event, listener)
        awaitClose { socket?.off(event, listener) }
    }
}
