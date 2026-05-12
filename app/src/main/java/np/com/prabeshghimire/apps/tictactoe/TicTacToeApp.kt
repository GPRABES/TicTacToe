package np.com.prabeshghimire.apps.tictactoe

import android.app.Application
import np.com.prabeshghimire.apps.tictactoe.auth.AuthManager
import np.com.prabeshghimire.apps.tictactoe.data.local.AppDatabase
import np.com.prabeshghimire.apps.tictactoe.data.local.SettingsDataStore
import np.com.prabeshghimire.apps.tictactoe.data.remote.FirestoreSource
import np.com.prabeshghimire.apps.tictactoe.data.repository.HistoryRepository
import np.com.prabeshghimire.apps.tictactoe.data.repository.UserRepository
import np.com.prabeshghimire.apps.tictactoe.network.ConnectivityObserver
import np.com.prabeshghimire.apps.tictactoe.network.SocketManager

class TicTacToeApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val firestore by lazy { FirestoreSource() }
    val authManager by lazy { AuthManager(this) }
    val settings by lazy { SettingsDataStore(this) }
    val historyRepo by lazy { HistoryRepository(database.historyDao(), firestore, authManager) }
    val userRepo by lazy { UserRepository(database.userDao(), firestore, authManager) }
    val socketManager by lazy { SocketManager() }
    val connectivity by lazy { ConnectivityObserver(this) }

    companion object {
        lateinit var instance: TicTacToeApp
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        authManager.init()
    }
}
