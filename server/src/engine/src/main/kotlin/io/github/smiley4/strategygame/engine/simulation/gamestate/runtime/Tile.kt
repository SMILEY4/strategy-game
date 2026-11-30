package io.github.smiley4.strategygame.engine.simulation.gamestate.runtime

import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition

data class Tile(
    /** The id of this tile */
    val id: Id,
    /** The position of this tile */
    val position: HexPosition,
    /** General world data of this tile */
    val world: WorldData,
    /** General political data of this tile */
    val political: PoliticalData,
    /** Additional metadata */
    val meta: Metadata,
) {

    @JvmInline
    value class Id(val id: Int)

    data class Ref(
        val id: Id,
        val position: HexPosition,
    )

    fun ref() = Ref(id = this.id, position = this.position)

    data class WorldData(
        /** The broad terrain type of this tile. */
        val terrain: Terrain,
        /** The elevation level. */
        val elevation: Elevation,
        /** The agricultural fertility of this tile, in the range 0 to 1. */
        val fertility: Float,
        /** List of resources present on the tile */
        val resources: List<ResourcePresence>,
    )


    data class PoliticalData(
        /** List of realms that had vision on this tile in the past or know otherwise of this tile */
        val discoveredBy: MutableSet<Realm.Id>,
        /** The amount of control over this tile from any source */
        val control: MutableMap<Entity.Id, ControlEntry>,
        /** The realm actually owning this tile */
        var ownerRealm: Realm.Id?,
        /** The current process of converting this tiles owner */
        var conversion: TileConversion?,
    )

    data class ControlEntry(
        /** The entity acting as the source of the control */
        val entity: Entity.Id,
        /** The realm the control belongs to */
        val realm: Realm.Id,
        /** The amount of control */
        val amount: Float,
    )

    data class TileConversion(
        /** The realm that will become owner (or null if tile converts to neutral) */
        val targetRealm: Realm.Id?,
        /** The current progress (in range 0 to 1) */
        var progress: Float,
    )

    enum class Elevation {
        FLAT, HILLS, MOUNTAINS
    }

    enum class Terrain {
        OCEAN, GRASSLAND, FOREST, MARSH, DESERT
    }

    data class ResourcePresence(
        val type: Resource,
        val quality: Float,
    )

    enum class Resource {
        STONE, TIMBER, METAL
    }

    data class Metadata(
        val seed: Int,
        val chunk: HexPosition,
    )
}
