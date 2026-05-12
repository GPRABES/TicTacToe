package np.com.prabeshghimire.apps.tictactoe.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import np.com.prabeshghimire.apps.tictactoe.TicTacToeApp
import np.com.prabeshghimire.apps.tictactoe.data.repository.HistoryRepository
import np.com.prabeshghimire.apps.tictactoe.model.MatchHistoryEntity

class HistoryViewModel(
    private val repository: HistoryRepository = TicTacToeApp.instance.historyRepo
) : ViewModel() {

    val historyList: StateFlow<List<MatchHistoryEntity>> = repository.observeHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun refresh() {
        viewModelScope.launch {
            repository.syncDown()
            repository.syncUp()
        }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clear() }
    }
}
