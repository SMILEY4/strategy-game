package io.github.smiley4.strategygame.engine.simulation.turn.tools

import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.distance
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.iterateNeighbours
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import io.github.smiley4.strategygame.engine.simulation.turn.tools.TileWalker.Cursor


internal interface TileWalker {

    fun walkPositions(consumer: (cursor: Cursor<HexPosition>) -> Unit)
    fun walkTiles(tiles: List<Tile>, consumer: (cursor: Cursor<Tile>) -> Unit)

    companion object {

        internal fun proxyWalk(
            tiles: List<Tile>,
            consumer: (cursor: Cursor<Tile>) -> Unit,
            positionWalk: ((cursor: Cursor<HexPosition>) -> Unit) -> Unit,
        ) {

            var cursor: CursorImpl<Tile>? = null

            fun getCursor(tile: Tile): Cursor<Tile> {
                if (cursor == null) {
                    cursor = CursorImpl(tile)
                    return cursor
                } else {
                    cursor.current = tile
                    return cursor
                }
            }

            positionWalk { positionCursor ->
                tiles.firstOrNull { it.position == positionCursor.current }?.also { tile ->
                    val tileCursor = getCursor(tile)
                    consumer(tileCursor)
                    if (tileCursor.isStopped()) {
                        positionCursor.stop()
                    }
                }
            }
        }

    }

    interface Cursor<T> {
        val current: T
        fun stop()
        fun isStopped(): Boolean
    }

    class CursorImpl<T>(
        override var current: T,
        var stopped: Boolean = false
    ) : Cursor<T> {
        override fun stop() {
            stopped = true
        }

        override fun isStopped() = stopped
    }

}


internal class NeighbourTileWalker(private val center: HexPosition) : TileWalker {

    companion object {
        private val NEIGHBOUR_OFFSETS = arrayOf(
            HexPosition(1, 0),
            HexPosition(1, -1),
            HexPosition(0, -1),
            HexPosition(-1, 0),
            HexPosition(-1, 1),
            HexPosition(0, 1),
        )
    }

    override fun walkPositions(consumer: (cursor: Cursor<HexPosition>) -> Unit) {

        var cursor: TileWalker.CursorImpl<HexPosition>? = null

        fun getCursor(current: HexPosition): Cursor<HexPosition> {
            if (cursor == null) {
                cursor = TileWalker.CursorImpl(current)
                return cursor
            } else {
                cursor.current = current
                return cursor
            }
        }

        for ((q, r) in NEIGHBOUR_OFFSETS) {
            val cursor = getCursor(HexPosition(q, r))
            consumer(cursor)
            if (cursor.isStopped()) {
                break
            }
        }

    }


    override fun walkTiles(tiles: List<Tile>, consumer: (cursor: Cursor<Tile>) -> Unit) {
        TileWalker.proxyWalk(tiles, consumer, this::walkPositions)
    }

}

internal class CircularTileWalker(private val center: HexPosition, private val radius: Int) : TileWalker {

    override fun walkPositions(consumer: (cursor: Cursor<HexPosition>) -> Unit) {

        var cursor: TileWalker.CursorImpl<HexPosition>? = null

        fun getCursor(current: HexPosition): Cursor<HexPosition> {
            if (cursor == null) {
                cursor = TileWalker.CursorImpl(current)
                return cursor
            } else {
                cursor.current = current
                return cursor
            }
        }

        iterQ@ for (iq in (center.q - radius)..(center.q + radius)) {
            iterR@ for (ir in (center.r - radius)..(center.r + radius)) {
                if (center.distance(iq, ir) <= radius) {
                    val cursor = getCursor(HexPosition(iq, ir))
                    consumer(cursor)
                    if (cursor.isStopped()) {
                        break@iterQ
                    }
                }
            }
        }
    }

    override fun walkTiles(tiles: List<Tile>, consumer: (cursor: Cursor<Tile>) -> Unit) {
        TileWalker.proxyWalk(tiles, consumer, this::walkPositions)
    }

}


internal class FloodTileWalker(
    private val sourcePosition: HexPosition,
    private val sourceValue: Float,
    private val costFunction: (from: Tile, to: Tile) -> Float
) : TileWalker {

    override fun walkPositions(consumer: (cursor: Cursor<HexPosition>) -> Unit) {
        throw UnsupportedOperationException("This walker does not support purely walking on positions.")
    }

    override fun walkTiles(tiles: List<Tile>, consumer: (cursor: Cursor<Tile>) -> Unit) {

        val tilesByPosition = tiles.associateBy { it.position }

        val sourceTile = tilesByPosition[sourcePosition] ?: return

        val cursor = TileWalker.CursorImpl(
            current = sourceTile,
            stopped = false,
        )

        val queue = ArrayDeque<Pair<Tile, Float>>()
        val visited = mutableMapOf<Tile.Id, Float>()

        queue.addLast(sourceTile to sourceValue)
        visited[sourceTile.id] = sourceValue

        while (queue.isNotEmpty()) {
            val (current, currentAmount) = queue.removeFirst()
            if (currentAmount != visited[current.id]) continue

            cursor.current = current
            consumer(cursor)
            if (cursor.isStopped()) {
                break
            }

            current.position.iterateNeighbours { neighbourPosition ->
                val neighbour = tilesByPosition[neighbourPosition] ?: return@iterateNeighbours
                val remainingAmount = currentAmount - costFunction(current, neighbour)
                val previousAmount = visited[neighbour.id] ?: -1f
                if (remainingAmount > 0 && remainingAmount > previousAmount) {
                    visited[neighbour.id] = remainingAmount
                    queue.addLast(neighbour to remainingAmount)
                }
            }
        }

    }

}