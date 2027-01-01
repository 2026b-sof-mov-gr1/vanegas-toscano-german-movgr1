package com.example.holamundokmp.network

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PostRequest { GET, PUT }

data class PostUiState(
    val idInput: String = "",
    /** Última versión del post devuelta por el servidor, sin modificar. */
    val post: Post? = null,
    /** True si el formulario muestra un texto de ejemplo en vez del que devolvió el GET. */
    val showsExample: Boolean = false,
    val title: String = "",
    val body: String = "",
    /** Petición en tránsito; null si no hay ninguna. */
    val inFlight: PostRequest? = null,
    val success: String? = null,
    val error: String? = null
) {
    val isLoading get() = inFlight != null
}

class PostViewModel(private val api: PostsApi) : ViewModel() {

    private val _state = MutableStateFlow(PostUiState())
    val state: StateFlow<PostUiState> = _state.asStateFlow()

    fun onIdChange(value: String) =
        _state.update { it.copy(idInput = value.filter(Char::isDigit).take(6), error = null) }

    fun onTitleChange(value: String) =
        _state.update { it.copy(title = value, success = null, error = null) }

    fun onBodyChange(value: String) =
        _state.update { it.copy(body = value, success = null, error = null) }

    fun fetch() {
        val id = _state.value.idInput.toIntOrNull()
        if (id == null) {
            _state.update { it.copy(error = "Ingresa un ID numérico.", success = null) }
            return
        }
        // Se descarta el post anterior para no mostrar datos de otro ID si la consulta falla.
        _state.update { it.copy(post = null, title = "", body = "") }
        request(PostRequest.GET) { api.getPost(id) }
    }

    fun update() {
        val current = _state.value
        val post = current.post ?: return
        if (current.title.isBlank() || current.body.isBlank()) {
            _state.update { it.copy(error = "El título y el contenido son obligatorios.", success = null) }
            return
        }
        request(PostRequest.PUT) { api.updatePost(post.copy(title = current.title, body = current.body)) }
    }

    private fun request(type: PostRequest, call: suspend () -> PostResponse) {
        if (_state.value.isLoading) return
        _state.update { it.copy(inFlight = type, success = null, error = null) }
        viewModelScope.launch {
            try {
                val (status, post) = call()
                val action = if (type == PostRequest.GET) "Publicación obtenida" else "Publicación actualizada"
                // El PUT devuelve lo que se envió, así que se muestra tal cual.
                val shown = if (type == PostRequest.GET) post.withExampleText() else post
                _state.update {
                    it.copy(
                        post = post,
                        showsExample = type == PostRequest.GET,
                        title = shown.title,
                        body = shown.body,
                        inFlight = null,
                        success = "${type.name} /posts/${post.id} → HTTP $status. $action."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpStatusException) {
                val message = if (e.statusCode == 404) {
                    "No existe una publicación con ese ID (HTTP 404)."
                } else {
                    "El servidor respondió con un error (HTTP ${e.statusCode})."
                }
                _state.update { it.copy(inFlight = null, error = message) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(inFlight = null, error = "No se pudo completar la petición. Revisa tu conexión a internet.")
                }
            }
        }
    }
}
