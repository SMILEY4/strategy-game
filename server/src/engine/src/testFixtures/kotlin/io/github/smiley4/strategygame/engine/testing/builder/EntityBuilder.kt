package io.github.smiley4.strategygame.engine.testing.builder

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Realm
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Tile

class EntityBuilder internal constructor(private val name: String) {
    var definition: EntityDefinition.Key = EntityDefinition.Key("test-entity")
    var owner: String? = null
    var position: String? = null
    val components = mutableListOf<EntityComponent>()
    private var construction: EntityComponent.ConstructionProject? = null

    fun constructionProject(result: EntityDefinition.Key, workRemaining: Int) {
        construction = EntityComponent.ConstructionProject(result, workRemaining)
    }

    fun component(component: EntityComponent) {
        components += component
    }

    internal fun build(
        realms: Map<String, Realm>,
        tiles: Map<String, Tile>,
        id: Int,
    ): Entity {
        val realmName = owner ?: error("Entity '$name' has no owner")
        val tileName = position ?: error("Entity '$name' has no position")
        val allComponents = components + listOfNotNull(construction)
        return Entity(
            id = Entity.Id(id),
            owner = realms[realmName]?.id ?: error("Unknown realm '$realmName' for entity '$name'"),
            position = tiles[tileName]?.ref() ?: error("Unknown tile '$tileName' for entity '$name'"),
            definition = definition,
            components = allComponents,
        )
    }
}
