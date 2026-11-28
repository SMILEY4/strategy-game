package io.github.smiley4.strategygame.engine.simulation.gamestate.runtime

import io.github.smiley4.strategygame.engine.simulation.gamestate.content.EntityDefinition
import kotlin.random.Random

/** Mutable simulation entity. Its shape is defined by [definition], its state by components. */
class Entity(
    val id: Id,
    val owner: Realm.Id,
    var position: Tile.Ref,
    var definition: EntityDefinition.Key,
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


/** Runtime state shared by systems. Components should represent meaningful capabilities, not individual fields. */
sealed interface EntityComponent {

    data class Control(val amount: Float) : EntityComponent {
        init {
            require(amount >= 0f) { "Control amount must not be negative" }
        }
    }

    data class Settlement(
        val name: String,
        val isRealmCapital: Boolean = false,
    ) : EntityComponent

    data class TileImprovement(
        val administeringSettlement: Entity.Id?,
    ) : EntityComponent

    data class Production(
        val output: Map<Tile.Resource, Float>,
    ) : EntityComponent

    data class ConstructionProject(
        val result: EntityDefinition.Key,
        var workRemaining: Int,
        val createdName: String? = null,
    ) : EntityComponent
}
