package io.github.smiley4.strategygame.engine.simulation.gamestate.runtime

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.EntityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.EntityDefinitionRegistry

class EntityFactory(
    private val definitions: EntityDefinitionRegistry,
) {

    fun create(constructionProjectEntity: Entity): Entity {
        val constructionProject = constructionProjectEntity.getComponent<EntityComponent.ConstructionProject>()

        val entityDefinition = definitions.get(constructionProject.result)

        val entityComponents = entityDefinition.components.map { componentDefinition ->
            when (componentDefinition) {
                is EntityDefinition.ComponentDefinition.Control -> TODO()
                is EntityDefinition.ComponentDefinition.Production -> TODO()
                is EntityDefinition.ComponentDefinition.Settlement -> EntityComponent.Settlement("todo", false)
                is EntityDefinition.ComponentDefinition.TileImprovement -> EntityComponent.TileImprovement(null)
            }
        }

        return Entity(
            id = Entity.Id(),
            owner = constructionProjectEntity.owner,
            position = constructionProjectEntity.position,
            components = entityComponents,
            definition = constructionProject.result,
        )
    }
}
