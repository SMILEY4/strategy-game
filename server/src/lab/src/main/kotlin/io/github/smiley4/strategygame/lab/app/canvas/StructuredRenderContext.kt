package io.github.smiley4.strategygame.lab.app.canvas

import androidx.compose.ui.graphics.Color
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import io.github.smiley4.strategygame.lab.app.Hex
import kotlin.random.Random

class StructuredRenderContext(private val context: RenderCtx) {

    private val actions = mutableListOf<(() -> Unit)>()

    fun layerDirect(block: RenderCtx.() -> Unit) {
        actions.add {
            context.apply(block)
        }
    }

    fun layerTileTerrain(tiles: List<Tile>, opacity: Float?) {
        tiles.forEach { tile ->
            val color = when (tile.world.terrain) {
                Tile.Terrain.OCEAN -> Color(0.161f, 0.4f, 0.769f, 1.0f)
                Tile.Terrain.GRASSLAND -> Color(0.388f, 0.816f, 0.314f, 1.0f)
                Tile.Terrain.FOREST -> Color(0.02f, 0.416f, 0.118f, 1.0f)
                Tile.Terrain.MARSH -> Color(0.42f, 0.502f, 0.2f, 1.0f)
                Tile.Terrain.DESERT -> Color(0.714f, 0.667f, 0.259f, 1.0f)
            }.let {
                if (opacity != null) it.copy(alpha = opacity) else it
            }
            context.fillHex(Hex(tile.position.q, tile.position.r), color)
        }
    }

    fun layerTileElevation(tiles: List<Tile>, opacity: Float?) {
        tiles.forEach { tile ->
            val color = if (tile.world.terrain == Tile.Terrain.OCEAN) {
                when (tile.world.elevation) {
                    Tile.Elevation.FLAT -> Color(0.11f, 0.133f, 0.22f, 1.0f)
                    Tile.Elevation.HILLS -> Color(0.18f, 0.224f, 0.353f, 1.0f)
                    Tile.Elevation.MOUNTAINS -> Color(0.373f, 0.455f, 0.749f, 1.0f)
                }
            } else {
                when (tile.world.elevation) {
                    Tile.Elevation.FLAT -> Color(0.153f, 0.224f, 0.114f, 1.0f)
                    Tile.Elevation.HILLS -> Color(0.282f, 0.408f, 0.212f, 1.0f)
                    Tile.Elevation.MOUNTAINS -> Color(0.525f, 0.776f, 0.396f, 1.0f)
                }
            }.let {
                if (opacity != null) it.copy(alpha = opacity) else it
            }
            context.fillHex(Hex(tile.position.q, tile.position.r), color)
        }
    }

    fun layerTileFertility(tiles: List<Tile>, opacity: Float?) {
        tiles.forEach { tile ->
            val color = if (tile.world.terrain == Tile.Terrain.OCEAN) {
                Color(0.11f, 0.133f, 0.22f, 1.0f)
            } else {
                val color0 = Color(0.553f, 0.0f, 0.0f, 1.0f)
                val color1 = Color(0.102f, 0.553f, 0.0f, 1.0f)
                val a = tile.world.fertility
                Color(
                    color0.red * (1f - a) + color1.red * a,
                    color0.green * (1f - a) + color1.green * a,
                    color0.blue * (1f - a) + color1.blue * a,
                )
            }.let {
                if (opacity != null) it.copy(alpha = opacity) else it
            }
            context.fillHex(Hex(tile.position.q, tile.position.r), color)
        }
    }

    fun layerTileTiles(tiles: List<Tile>, opacity: Float?) {
        tiles.forEach { tile ->
            val color = randomColor(tile.position.q.toLong(), tile.position.r.toLong()).let {
                if (opacity != null) it.copy(alpha = opacity) else it
            }
            context.fillHex(Hex(tile.position.q, tile.position.r), color)
        }
    }

    fun layerTileChunks(tiles: List<Tile>, opacity: Float?) {
        tiles.forEach { tile ->
            val color = randomColor(tile.meta.chunk.q.toLong(), tile.meta.chunk.r.toLong()).let {
                if (opacity != null) it.copy(alpha = opacity) else it
            }
            context.fillHex(Hex(tile.position.q, tile.position.r), color)
        }
    }

    fun internalRender() {
        actions.forEach { it() }
    }

    fun randomColor(seed: Long, saturation: Float = 0.7f, value: Float = 0.95f): Color {
        val hue = Random(seed).nextFloat() * 360f
        return Color.hsv(hue, saturation, value)
    }

    fun randomColor(seedA: Long, seedB: Long, saturation: Float = 0.7f, value: Float = 0.95f): Color {
        val combined = (seedA shl 32) or (seedB and 0xFFFFFFFFL)
        return randomColor(combined, saturation, value)
    }

}