package io.github.smiley4.strategygame.engine.simulation.gamestate.runtime

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability.CapabilityDefinition
import io.github.smiley4.strategygame.engine.simulation.gamestate.content.entity.EntityDefinition
import kotlin.random.Random

/** Mutable simulation entity. Its shape is defined by [definition], its state by components. */
class Entity(
    val id: Id,
    var definition: EntityDefinition.Key,
    val owner: Realm.Id,
    var position: Tile.Ref,
    components: Collection<EntityComponent>,
) {

    @JvmInline
    value class Id(val id: Int = Random.nextInt(from = 1, until = Int.MAX_VALUE))

    val components: MutableList<EntityComponent> = components.toMutableList()

    inline fun <reified T : EntityComponent> hasComponent(): Boolean =
        components.any { it is T }

    inline fun <reified T : EntityComponent> getComponent(): T =
        getComponentOrNull() ?: error("Entity '$id' has no ${T::class.simpleName} component")

    inline fun <reified T : EntityComponent> getComponentOrNull(): T? =
        components.filterIsInstance<T>().singleOrNull()

}


/** Runtime state shared by systems. */
sealed interface EntityComponent {

    data class Control(val amount: Float) : EntityComponent

    data class ConstructionProject(
        val result: EntityDefinition.Key,
        var workRemaining: Int,
    ) : EntityComponent

    data class Capabilities(
        val capabilities: MutableMap<CapabilityDefinition.Key, Int>
    ) : EntityComponent

}
