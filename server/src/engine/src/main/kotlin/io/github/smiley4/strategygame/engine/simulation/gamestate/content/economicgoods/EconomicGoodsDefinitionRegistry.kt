package io.github.smiley4.strategygame.engine.simulation.gamestate.content.economicgoods

class EconomicGoodsDefinitionRegistry {

    companion object {
        val KEY_SUPPLIES = EconomicGoodDefinition.Key("supplies")
        val KEY_MATERIALS_LIGHT = EconomicGoodDefinition.Key("materials-light")
        val KEY_MATERIALS_HEAVY = EconomicGoodDefinition.Key("materials-heavy")
    }

    private val definitions = listOf(
        EconomicGoodDefinition(
            key = KEY_SUPPLIES
        ),
        EconomicGoodDefinition(
            key = KEY_MATERIALS_LIGHT
        ),
        EconomicGoodDefinition(
            key = KEY_MATERIALS_HEAVY
        ),
    )


    fun get(key: EconomicGoodDefinition.Key): EconomicGoodDefinition =
        getOrNull(key) ?: error("Could not find economic goods definition '$key'")

    fun getOrNull(key: EconomicGoodDefinition.Key): EconomicGoodDefinition? = definitions.find { it.key == key }
}