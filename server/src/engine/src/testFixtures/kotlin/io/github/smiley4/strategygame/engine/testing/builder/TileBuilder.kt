package io.github.smiley4.strategygame.engine.testing.builder

import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Realm
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile

class TileBuilder internal constructor(private val name: String) {
    var position = HexPosition(0, 0)
    var elevation = Tile.Elevation.FLAT
    var biome = Tile.Biome.GRASSLAND
    var feature: Tile.Feature? = null
    var owner: String? = null
    var seed = 0
    var chunk = HexPosition(0, 0)
    val resources = mutableListOf<Tile.ResourceDeposit>()
    val discoveredBy = mutableSetOf<String>()

    fun resource(
        type: Tile.Resource,
        amount: Float,
        maxAmount: Float = amount,
        changeRate: Float = 0f,
        removeOnDeplete: Boolean = false,
    ) {
        resources += Tile.ResourceDeposit(type, amount, maxAmount, changeRate, removeOnDeplete)
    }

    internal fun build(realms: Map<String, Realm>): Tile {
        val ownerRealm = owner?.let { realms[it] ?: error("Unknown realm '$it' for tile '$name'") }
        return Tile(
            id = Tile.Id(position.q * 100_000 + position.r),
            position = position,
            world = Tile.WorldData(elevation, biome, feature, resources.toList()),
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
