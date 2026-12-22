package com.nuestroviaje.app.ui.train

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nuestroviaje.app.data.MemoryRepository
import com.nuestroviaje.app.data.model.Memory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TrainUiState(
    val memories: List<Memory> = emptyList(),
    val isLoading: Boolean = true,
    val isOffline: Boolean = false,
    val scrollToId: String? = null,
    val message: String? = null,
)

class TrainViewModel(private val repository: MemoryRepository) : ViewModel() {
    private val _state = MutableStateFlow(TrainUiState())
    val state: StateFlow<TrainUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            // Show the saved wagons right away (NFR-01), then fetch new ones.
            val cached = repository.cached()
            _state.update { it.copy(memories = cached, isLoading = cached.isEmpty()) }
            refresh()
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = it.memories.isEmpty()) }
            try {
                val fresh = repository.refresh()
                _state.update { it.copy(memories = fresh, isLoading = false, isOffline = false) }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                _state.update { it.copy(isLoading = false, isOffline = true) }
            }
        }
    }

    /** Called after the Memory Maker saved a wagon: reload and ride to it. */
    fun onMemoryAdded(memory: Memory) {
        _state.update { it.copy(scrollToId = memory.id) }
        refresh()
    }

    fun delete(memory: Memory) {
        viewModelScope.launch {
            try {
                repository.deleteMemory(memory.id)
                _state.update { it.copy(memories = repository.cached(), message = null) }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                _state.update { it.copy(message = "No se pudo quitar el vagón. Revisa la conexión.") }
            }
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }
}
