package io.github.smiley4.strategygame.engine.testing.builder

import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Realm
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile

class TileBuilder internal constructor(private val name: String) {
    var position = HexPosition(0, 0)
    var elevation = Tile.Elevation.FLAT
    var terrain = Tile.Terrain.GRASSLAND
    var fertility = 0.5f
    var owner: String? = null
    var seed = 0
    var chunk = HexPosition(0, 0)
    val resources = mutableListOf<Tile.ResourcePresence>()
    val discoveredBy = mutableSetOf<String>()

    fun resource(
        type: Tile.Resource,
        quality: Float = 1f,
    ) {
        resources += Tile.ResourcePresence(type, quality)
    }

    internal fun build(realms: Map<String, Realm>): Tile {
        val ownerRealm = owner?.let { realms[it] ?: error("Unknown realm '$it' for tile '$name'") }
        return Tile(
            id = Tile.Id(position.q * 100_000 + position.r),
            position = position,
            world = Tile.WorldData(terrain, elevation, fertility, resources.toList()),
            political = Tile.PoliticalData(
                discoveredBy = discoveredBy.map { realms[it]?.id ?: error("Unknown realm '$it'") }.toMutableSet(),
                control = mutableMapOf(),
                ownerRealm = ownerRealm?.id,
                conversion = null,
            ),
            meta = Tile.Metadata(seed, chunk),
        )
    }
}
