package com.example.holamundokmp.map

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap

/** Imagen cuadrada de 256 px del mapa; en cada nivel de zoom hay 2^zoom por lado. */
internal data class TileKey(val zoom: Int, val x: Int, val y: Int)

/** Descarga las teselas de OpenStreetMap y conserva las más recientes en memoria. */
class TileStore(private val client: HttpClient) {

    private val tiles = mutableStateMapOf<TileKey, ImageBitmap>()
    private val recentlyUsed = LinkedHashSet<TileKey>()

    var isOffline by mutableStateOf(false)
        private set

    internal operator fun get(key: TileKey): ImageBitmap? = tiles[key]

    /** Reintenta hasta conseguir la tesela; se cancela sola cuando deja de estar en pantalla. */
    internal suspend fun load(key: TileKey) {
        while (key !in tiles) {
            try {
                // La política de uso de OpenStreetMap exige identificar la aplicación.
                val response = client.get("https://tile.openstreetmap.org/${key.zoom}/${key.x}/${key.y}.png") {
                    header(HttpHeaders.UserAgent, "ReportesBarrioApp/1.0")
                }
                isOffline = false
                if (!response.status.isSuccess()) return
                val bytes: ByteArray = response.body()
                tiles[key] = withContext(Dispatchers.Default) { bytes.decodeToImageBitmap() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                isOffline = true
                delay(RETRY_MILLIS)
            }
        }
        recentlyUsed.remove(key)
        recentlyUsed.add(key)
        while (recentlyUsed.size > MAX_TILES) {
            val oldest = recentlyUsed.first()
            recentlyUsed.remove(oldest)
            tiles.remove(oldest)
        }
    }

    private companion object {
        const val MAX_TILES = 150
        const val RETRY_MILLIS = 4_000L
    }
}
