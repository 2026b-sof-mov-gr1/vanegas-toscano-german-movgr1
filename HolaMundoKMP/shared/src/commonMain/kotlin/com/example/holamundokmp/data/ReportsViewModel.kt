package com.example.holamundokmp.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.holamundokmp.Report
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReportsUiState(
    val storage: StorageType = StorageType.SQL,
    val reports: List<Report> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

/** Mantiene el origen de datos activo; todas las pantallas del CRUD leen y escriben a través de él. */
class ReportsViewModel(private val repositories: Map<StorageType, ReportRepository>) : ViewModel() {

    private val _state = MutableStateFlow(ReportsUiState())
    val state: StateFlow<ReportsUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun selectStorage(storage: StorageType) {
        if (storage == _state.value.storage) return
        // La lista se vacía para que nunca se vean datos de un motor con la etiqueta del otro.
        _state.update { it.copy(storage = storage, reports = emptyList()) }
        load()
    }

    fun insert(report: Report, onSuccess: () -> Unit) = write(onSuccess) { it.insert(report) }

    fun update(report: Report, onSuccess: () -> Unit) = write(onSuccess) { it.update(report) }

    fun delete(id: String, onSuccess: () -> Unit) = write(onSuccess) { it.delete(id) }

    fun dismissError() = _state.update { it.copy(error = null) }

    private fun load() {
        val storage = _state.value.storage
        // Si se alterna rápido el interruptor, solo cuenta la última carga.
        loadJob?.cancel()
        _state.update { it.copy(isLoading = true) }
        loadJob = viewModelScope.launch {
            try {
                val reports = repositories.getValue(storage).getAll()
                _state.update { it.copy(reports = reports, isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = "No se pudo leer de ${storage.engine}.") }
            }
        }
    }

    private fun write(onSuccess: () -> Unit, operation: suspend (ReportRepository) -> Unit) {
        val storage = _state.value.storage
        viewModelScope.launch {
            try {
                operation(repositories.getValue(storage))
                load()
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(error = "No se pudo guardar en ${storage.engine}.") }
            }
        }
    }
}
