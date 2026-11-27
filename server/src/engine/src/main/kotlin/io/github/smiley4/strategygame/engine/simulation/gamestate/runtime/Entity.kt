package io.github.smiley4.strategygame.engine.simulation.gamestate.runtime

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.EntityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.domain.HexPosition
import kotlin.random.Random
import kotlin.reflect.jvm.javaType
import kotlin.reflect.typeOf

data class Entity(
    val id: Id,
    val definition: EntityDefinition.Key,
    val owner: Realm.Id?,
    val position: HexPosition,
    val components: List<EntityComponent>,
) {

    @JvmInline
    value class Id(val id: Int = Random.nextInt(from = 1, until = Int.MAX_VALUE))

    inline fun <reified T : EntityComponent> hasComponent(): Boolean {
        return components.any { it is T }
    }

    inline fun <reified T : EntityComponent> getComponent(): T {
        return getComponentOrNull()
            ?: throw IllegalStateException("EntityComponent not found: ${typeOf<T>().javaType.typeName}")
    }

    inline fun <reified T : EntityComponent> getComponentOrNull(): T? {
        return components.filterIsInstance<T>().firstOrNull()
    }

}


sealed interface EntityComponent {

    class ConstructionProgress(
        var turnsRemaining: Int,
        val result: EntityDefinition.Key
    ) : EntityComponent

}
