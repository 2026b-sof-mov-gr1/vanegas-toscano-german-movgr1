package com.example.holamundokmp.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PostViewModelTest {

    /** Imita a JSONPlaceholder: GET de los IDs 1..100 y PUT que devuelve lo recibido. */
    private val viewModel = PostViewModel(PostsApi(HttpClient(MockEngine { request ->
        val id = request.url.encodedPath.substringAfterLast('/').toInt()
        when {
            id > 100 -> respondError(HttpStatusCode.NotFound)
            request.method == HttpMethod.Put -> respond(
                request.body.toByteArray().decodeToString(),
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
            else -> respond(
                """{"userId":1,"id":$id,"title":"original","body":"texto"}""",
                headers = headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
    })))

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private suspend fun awaitResult() = viewModel.state.first { !it.isLoading && (it.success != null || it.error != null) }

    @Test
    fun getFillsTheFormAndPutShowsTheServerResponse() = runTest {
        viewModel.onIdChange("7")
        viewModel.fetch()
        val fetched = awaitResult()
        // El formulario muestra un ejemplo legible, pero se conserva la respuesta real del servidor.
        val example = Post(7, 1, "original", "texto").withExampleText()
        assertEquals(Post(7, 1, "original", "texto"), fetched.post)
        assertEquals(example.title, fetched.title)
        assertEquals(example.body, fetched.body)
        assertTrue(fetched.showsExample)

        viewModel.onTitleChange("modificado")
        assertNull(viewModel.state.value.success)
        // Cambiar el ID escrito no debe cambiar el post que se está editando.
        viewModel.onIdChange("50")
        viewModel.update()
        val updated = awaitResult()
        assertEquals(Post(7, 1, "modificado", example.body), updated.post)
        assertFalse(updated.showsExample)
        assertTrue("200" in assertNotNull(updated.success))
    }

    @Test
    fun unknownIdShowsErrorAndClearsThePreviousPost() = runTest {
        viewModel.onIdChange("1")
        viewModel.fetch()
        awaitResult()
        viewModel.onIdChange("999")
        viewModel.fetch()
        val state = awaitResult()
        assertNull(state.post)
        assertTrue("404" in assertNotNull(state.error))
    }

    @Test
    fun emptyIdIsRejected() {
        viewModel.onIdChange("abc")
        viewModel.fetch()
        assertNotNull(viewModel.state.value.error)
    }
}
