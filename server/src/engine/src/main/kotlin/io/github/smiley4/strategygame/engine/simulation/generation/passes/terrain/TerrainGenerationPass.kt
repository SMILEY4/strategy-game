package io.github.smiley4.strategygame.engine.simulation.generation.passes.terrain

import io.github.smiley4.strategygame.engine.simulation.GameSettings
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.GameStateContext
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.distance
import io.github.smiley4.strategygame.engine.simulation.generation.GenerationContext
import io.github.smiley4.strategygame.engine.simulation.generation.passes.GenerationPass
import io.github.smiley4.strategygame.engine.simulation.generation.tools.FastNoiseLite
import io.github.smiley4.strategygame.engine.simulation.generation.tools.TilemapPositionsProvider
import kotlin.math.ceil
import kotlin.random.Random
import kotlin.random.nextInt

/**
 * Builds the map terrain and tiles
 */
internal class TerrainGenerationPass(private val settings: GameSettings) : GenerationPass {

    private val noise = FastNoiseLite().apply {
        this.SetNoiseType(FastNoiseLite.NoiseType.OpenSimplex2)
        this.SetFrequency(0.05f)
        this.SetFractalType(FastNoiseLite.FractalType.FBm)
        this.SetFractalOctaves(6)
        this.SetFractalLacunarity(2.0f)
        this.SetFractalGain(0.6f)
        this.SetFractalWeightedStrength(0.2f)
    }

    override fun execute(gameState: GameStateContext, generationContext: GenerationContext) {
        val tiles = generateTiles(settings.worldGenerationSettings.worldRadius, Random.nextInt())
        gameState.tiles.clear()
        gameState.tiles.addAll(tiles)
    }

    private fun generateTiles(radius: Int, seed: Int): List<Tile> {

        noise.SetSeed(seed)
        val random = Random(seed)

        val tilePositions = buildTilePositionsWithChunks(radius, settings.worldGenerationSettings.chunkRadius)

        val tiles = tilePositions.mapIndexed { index, (tilePositions, chunkPosition) ->
            val height = noise.GetNoise(tilePositions.q.toFloat(), tilePositions.r.toFloat())
            Tile(
                id = Tile.Id(index + 1),
                position = tilePositions,
                world = Tile.WorldData(
                    biome = if (height < 0) Tile.Biome.OCEAN
                    else Tile.Biome.entries.filter { b -> b != Tile.Biome.OCEAN }[random.nextInt(Tile.Biome.entries.size - 1)],
                    elevation = Tile.Elevation.entries[random.nextInt(Tile.Elevation.entries.size)],
                    feature = (Tile.Feature.entries + listOf(null))[random.nextInt(Tile.Feature.entries.size + 1)],
                    resources = (1..random.nextInt(1..3)).map {
                        Tile.ResourceDeposit(
                            type = Tile.Resource.entries[random.nextInt(Tile.Resource.entries.size)],
                            amount = 100f,
                            maxAmount = 100f,
                            changeRate = 1f,
                            removeOnDeplete = false
                        )
                    },
                ),
                political = Tile.PoliticalData(
                    discoveredBy = mutableSetOf(),
                    control = mutableMapOf(),
                    ownerRealm = null,
                    conversion = null,
                ),
                meta = Tile.Metadata(
                    seed = random.nextInt(),
                    chunk = chunkPosition
                )
            )
        }

        return tiles
    }

    private fun buildTilePositionsWithChunks(mapRadius: Int, chunkRadius: Int): List<Pair<HexPosition, HexPosition>> {
        val chunkPositions = buildChunkPositions(mapRadius, chunkRadius)
        val tilesPositions = buildTilePositions(mapRadius)
        return tilesPositions.map {
            it to findChunk(it, chunkPositions)
        }
    }

    private fun findChunk(tilePosition: HexPosition, chunkPositions: List<HexPosition>): HexPosition {
        var nearestChunkPosition: HexPosition? = null
        var nearestChunkDistance = Int.MAX_VALUE

        chunkPositions.forEach { chunkPosition ->
            val distance = chunkPosition.distance(tilePosition)
            if (distance < nearestChunkDistance) {
                nearestChunkDistance = distance
                nearestChunkPosition = chunkPosition
            }
        }

        return nearestChunkPosition ?: error(
            "Could not find chunk position for tile at $tilePosition"
        )
    }

    private fun buildTilePositions(mapRadius: Int): List<HexPosition> {
        return TilemapPositionsProvider().createHexagon(mapRadius)
    }

    private fun buildChunkPositions(mapRadius: Int, chunkRadius: Int): List<HexPosition> {

        val chunkGridRadius = ceil((mapRadius.toDouble() / chunkRadius.toDouble())).toInt()
        val chunks = mutableListOf<HexPosition>()

        for (q in -chunkGridRadius..chunkGridRadius) {
            for (r in -chunkGridRadius..chunkGridRadius) {
                val chunkPos = HexPosition(q, r)
                if (maxOf(chunkPos.q, chunkPos.r, chunkPos.s) > chunkGridRadius) {
                    continue
                }
                chunks.add(HexPosition(q * chunkRadius, r * chunkRadius))
            }
        }

        return chunks
    }
}
