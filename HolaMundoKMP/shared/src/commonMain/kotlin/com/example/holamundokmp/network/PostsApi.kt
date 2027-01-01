package com.example.holamundokmp.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class Post(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String
)

/** Respuesta exitosa: conserva el código HTTP para mostrarlo en pantalla. */
data class PostResponse(val statusCode: Int, val post: Post)

class HttpStatusException(val statusCode: Int) : Exception("HTTP $statusCode")

/** Cliente de https://jsonplaceholder.typicode.com. En Android usa OkHttp y en iOS, Darwin. */
class PostsApi(baseClient: HttpClient = HttpClient()) {

    private val client = baseClient.config {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        install(HttpTimeout) { requestTimeoutMillis = 15_000 }
    }

    suspend fun getPost(id: Int): PostResponse =
        client.get("$BASE_URL/posts/$id").toPostResponse()

    suspend fun updatePost(post: Post): PostResponse =
        client.put("$BASE_URL/posts/${post.id}") {
            contentType(ContentType.Application.Json)
            setBody(post)
        }.toPostResponse()

    private suspend fun HttpResponse.toPostResponse(): PostResponse {
        if (!status.isSuccess()) throw HttpStatusException(status.value)
        return PostResponse(status.value, body())
    }

    private companion object {
        const val BASE_URL = "https://jsonplaceholder.typicode.com"
    }
}
