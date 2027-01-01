package com.example.holamundokmp.secrets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SecretResult {
    data class Saved(val storage: SecretStorage) : SecretResult
    data class Found(val value: String, val storage: SecretStorage) : SecretResult
    data class NotFound(val storage: SecretStorage) : SecretResult
    data class Error(val message: String) : SecretResult
}

data class SecretsUiState(
    val key: String = "",
    val value: String = "",
    val storage: SecretStorage = SecretStorage.SHARED_PREFERENCES,
    val isBusy: Boolean = false,
    val result: SecretResult? = null
)

class SecretsViewModel(private val stores: Map<SecretStorage, SecretStore>) : ViewModel() {

    private val _state = MutableStateFlow(SecretsUiState())
    val state: StateFlow<SecretsUiState> = _state.asStateFlow()

    // Cualquier cambio en el formulario oculta el resultado anterior.
    fun onKeyChange(key: String) = _state.update { it.copy(key = key, result = null) }

    fun onValueChange(value: String) = _state.update { it.copy(value = value, result = null) }

    fun onStorageChange(storage: SecretStorage) = _state.update { it.copy(storage = storage, result = null) }

    fun save() = run { key, store ->
        val current = _state.value
        if (current.value.isEmpty()) {
            SecretResult.Error("Ingresa el valor que quieres guardar.")
        } else {
            store.save(key, current.value)
            // Se limpia el campo para que el secreto no quede expuesto en pantalla.
            _state.update { it.copy(value = "") }
            SecretResult.Saved(current.storage)
        }
    }

    fun read() = run { key, store ->
        val storage = _state.value.storage
        store.read(key)?.let { SecretResult.Found(it, storage) } ?: SecretResult.NotFound(storage)
    }

    private fun run(operation: suspend (key: String, store: SecretStore) -> SecretResult) {
        val current = _state.value
        if (current.isBusy) return
        val key = current.key.trim()
        if (key.isEmpty()) {
            _state.update { it.copy(result = SecretResult.Error("Ingresa la llave.")) }
            return
        }
        _state.update { it.copy(isBusy = true, result = null) }
        viewModelScope.launch {
            val result = try {
                operation(key, stores.getValue(current.storage))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SecretResult.Error("No se pudo acceder a ${current.storage.label}.")
            }
            _state.update { it.copy(isBusy = false, result = result) }
        }
    }
}
