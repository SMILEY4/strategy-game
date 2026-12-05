package io.github.smiley4.strategygame.engine.simulation.gamestate.content.economicgoods

class EconomicGoodDefinition(
    val key: Key
) {

    @JvmInline
    value class Key(val value: String)

}