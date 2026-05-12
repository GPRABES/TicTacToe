package np.com.prabeshghimire.apps.tictactoe.viewmodel.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import np.com.prabeshghimire.apps.tictactoe.viewmodel.TicTacToeViewModel

class TicTacToeViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TicTacToeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TicTacToeViewModel() as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
