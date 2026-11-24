package io.github.smiley4.strategygame.engine.simulation.gamestate.content

data class MapProjectDefinition(
    val key: Key,
    val locationCondition: LocationCondition
) {

    @JvmInline
    value class Key(val key: String)

    sealed interface LocationCondition {

        data class AllOf(val conditions: Collection<LocationCondition>) : LocationCondition

        data class AnyOf(val conditions: Collection<LocationCondition>) : LocationCondition

        data class Not(val condition: LocationCondition) : LocationCondition

        

    }

}