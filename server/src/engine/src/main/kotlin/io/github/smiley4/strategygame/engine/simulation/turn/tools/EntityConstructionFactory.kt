package io.github.smiley4.strategygame.engine.simulation.turn.tools

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityComponentDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinitionRegistry
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.Entity
import io.github.smiley4.strategygame.engine.simulation.gamestate.runtime.EntityComponent.*

internal class EntityConstructionFactory(
    private val definitions: EntityDefinitionRegistry,
) {

    fun create(constructionProjectEntity: Entity): Entity {
        val constructionProject = constructionProjectEntity.getComponent<ConstructionProject>()

        val entityDefinition = definitions.get(constructionProject.result)

        val entityComponents = entityDefinition.components.map { componentDefinition ->
            when (componentDefinition) {
                is EntityComponentDefinition.Control -> Control(
                    amount = componentDefinition.amount,
                )
                is EntityComponentDefinition.EconomicGoodsProvider -> EconomicGoodsProvider(
                    goods = listOf(componentDefinition.good to 1f) // todo
                )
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
