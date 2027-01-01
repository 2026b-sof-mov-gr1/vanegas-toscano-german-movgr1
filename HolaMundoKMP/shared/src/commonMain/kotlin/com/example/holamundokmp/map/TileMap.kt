package com.example.holamundokmp.map

import androidx.compose.animation.core.animate
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.holamundokmp.GreenPrimary
import kotlinx.coroutines.launch
import kotlin.math.floor
import kotlin.math.log2
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

private const val TILE_SIZE = 256
private const val MIN_ZOOM = 11.0
private const val MAX_ZOOM = 19.0
private const val MAX_TILE_ZOOM = 19

/** Centro y zoom del mapa. */
@Stable
class MapState(center: GeoPoint, zoom: Double = 15.0) {
    internal var world by mutableStateOf(center.toWorld())
        private set
    var zoom by mutableDoubleStateOf(zoom)
        private set

    val center: GeoPoint get() = world.toGeo()

    internal fun worldSize(density: Float) = TILE_SIZE * density * 2.0.pow(zoom)

    /** Desplaza y amplía el mapa; [focus] (relativo al centro) es el punto que queda fijo al ampliar. */
    internal fun transform(pan: Offset, zoomFactor: Float, focus: Offset, density: Float) {
        val before = worldSize(density)
        zoom = (zoom + log2(zoomFactor.toDouble())).coerceIn(MIN_ZOOM, MAX_ZOOM)
        val after = worldSize(density)
        world = WorldPoint(
            (world.x + focus.x / before - (focus.x + pan.x) / after).coerceIn(0.0, 1.0),
            (world.y + focus.y / before - (focus.y + pan.y) / after).coerceIn(0.0, 1.0)
        )
    }

    /** Encuadra todos los puntos en [available] (tamaño en dp, ya sin márgenes). */
    fun fit(points: List<GeoPoint>, availableWidth: Float, availableHeight: Float) {
        if (points.isEmpty()) return
        val all = points.map { it.toWorld() }
        val left = all.minOf { it.x }
        val right = all.maxOf { it.x }
        val top = all.minOf { it.y }
        val bottom = all.maxOf { it.y }
        world = WorldPoint((left + right) / 2, (top + bottom) / 2)
        // Con un solo punto la extensión es 0 y el zoom sería infinito: se limita a 16.
        val zoomX = log2(availableWidth / ((right - left) * TILE_SIZE))
        val zoomY = log2(availableHeight / ((bottom - top) * TILE_SIZE))
        zoom = min(zoomX, zoomY).coerceIn(MIN_ZOOM, 16.0)
    }

    suspend fun animateTo(point: GeoPoint, targetZoom: Double = zoom) {
        val start = world
        val startZoom = zoom
        val end = point.toWorld()
        val endZoom = targetZoom.coerceIn(MIN_ZOOM, MAX_ZOOM)
        animate(0f, 1f) { t, _ ->
            world = WorldPoint(start.x + (end.x - start.x) * t, start.y + (end.y - start.y) * t)
            zoom = startZoom + (endZoom - startZoom) * t
        }
    }
}

class MapScope internal constructor(private val state: MapState, private val density: Float, box: BoxScope) :
    BoxScope by box {
    /** Ancla el centro del elemento a una coordenada. */
    fun Modifier.atLocation(point: GeoPoint): Modifier = align(Alignment.Center).offset {
        val position = point.toWorld().offsetFrom(state.world, state.worldSize(density))
        IntOffset(position.x.roundToInt(), position.y.roundToInt())
    }
}

/** Mapa de OpenStreetMap dibujado en Compose, común a Android e iOS: se arrastra, se amplía y acepta marcadores. */
@Composable
fun TileMap(
    state: MapState,
    tiles: TileStore,
    modifier: Modifier = Modifier,
    content: @Composable MapScope.() -> Unit
) {
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()

    BoxWithConstraints(
        modifier
            .clipToBounds()
            .background(Color(0xFFE6ECEF))
            .pointerInput(density) {
                detectTransformGestures { centroid, pan, zoom, _ ->
                    val focus = centroid - pan - Offset(size.width / 2f, size.height / 2f)
                    state.transform(pan, zoom, focus, density)
                }
            }
            .pointerInput(density) {
                detectTapGestures(onDoubleTap = { tap ->
                    state.transform(Offset.Zero, 2f, tap - Offset(size.width / 2f, size.height / 2f), density)
                })
            }
    ) {
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val visible by remember(width, height, density) {
            derivedStateOf { visibleTiles(state, width, height, density) }
        }

        visible.forEach { tile ->
            key(tile) { LaunchedEffect(tile) { tiles.load(tile) } }
        }
        Canvas(Modifier.fillMaxSize()) {
            visible.forEach { drawTile(it, state, tiles, density) }
        }

        MapScope(state, density, this).content()

        Column(
            Modifier.align(Alignment.TopEnd).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MapButton(Icons.Default.Add, "Acercar") {
                scope.launch { state.animateTo(state.center, state.zoom + 1) }
            }
            MapButton(Icons.Default.Remove, "Alejar") {
                scope.launch { state.animateTo(state.center, state.zoom - 1) }
            }
            MapButton(Icons.Default.MyLocation, "Volver al punto de referencia") {
                scope.launch { state.animateTo(REFERENCE_LOCATION, 16.0) }
            }
        }

        if (tiles.isOffline) {
            Surface(
                color = Color(0xDD333333),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.align(Alignment.TopStart).padding(start = 10.dp, top = 10.dp, end = 66.dp)
            ) {
                Text(
                    "Sin conexión: no se pudo descargar parte del mapa.",
                    color = Color.White,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        // La licencia de OpenStreetMap obliga a mostrar la atribución.
        val uriHandler = LocalUriHandler.current
        Text(
            "© OpenStreetMap",
            color = Color(0xFF333333),
            fontSize = 10.sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .background(Color(0xCCFFFFFF))
                .clickable { uriHandler.openUri("https://www.openstreetmap.org/copyright") }
                .padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun MapButton(icon: ImageVector, description: String, onClick: () -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(12.dp), shadowElevation = 3.dp) {
        IconButton(onClick = onClick, modifier = Modifier.size(44.dp)) {
            Icon(icon, contentDescription = description, tint = GreenPrimary)
        }
    }
}

private fun visibleTiles(state: MapState, width: Int, height: Int, density: Float): List<TileKey> {
    // En pantallas densas se usa un nivel más de detalle para que las calles no salgan borrosas.
    val detail = if (density >= 2f) 1 else 0
    val tileZoom = (state.zoom.roundToInt() + detail).coerceAtMost(MAX_TILE_ZOOM)
    val count = 1 shl tileZoom
    val world = state.worldSize(density)
    val center = state.world
    fun range(position: Double, pixels: Int): IntRange {
        val half = pixels / 2.0 / world
        val first = floor((position - half) * count).toInt().coerceAtLeast(0)
        val last = floor((position + half) * count).toInt().coerceAtMost(count - 1)
        return first..last
    }
    val columns = range(center.x, width)
    return range(center.y, height).flatMap { y -> columns.map { x -> TileKey(tileZoom, x, y) } }
}

private fun DrawScope.drawTile(tile: TileKey, state: MapState, tiles: TileStore, density: Float) {
    val world = state.worldSize(density)
    val tileSize = world / (1 shl tile.zoom)
    val center = state.world
    // Se redondean los bordes, no el tamaño, para que no queden líneas entre teselas.
    fun left(x: Int) = (x * tileSize - center.x * world + size.width / 2).roundToInt()
    fun top(y: Int) = (y * tileSize - center.y * world + size.height / 2).roundToInt()
    val topLeft = IntOffset(left(tile.x), top(tile.y))
    val area = IntSize(left(tile.x + 1) - topLeft.x, top(tile.y + 1) - topLeft.y)

    // Mientras llega la tesela se amplía el trozo equivalente de un nivel menos detallado, si ya está descargado.
    for (levels in 0..4) {
        val parent = TileKey(tile.zoom - levels, tile.x shr levels, tile.y shr levels)
        val image = tiles[parent] ?: continue
        val part = TILE_SIZE shr levels
        val mask = (1 shl levels) - 1
        drawImage(
            image,
            srcOffset = IntOffset((tile.x and mask) * part, (tile.y and mask) * part),
            srcSize = IntSize(part, part),
            dstOffset = topLeft,
            dstSize = area
        )
        return
    }
}
