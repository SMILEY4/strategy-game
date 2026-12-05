package io.github.smiley4.strategygame.engine.simulation.gamestate.content.capability

class CapabilityDefinitionRegistry {

    companion object {
        val AGRICULTURE = CapabilityDefinition.Key("agriculture")
        val ANIMAL_HUSBANDRY = CapabilityDefinition.Key("animal-husbandry")
        val FORESTRY = CapabilityDefinition.Key("forestry")
        val FISHING = CapabilityDefinition.Key("fishing")
        val MINING = CapabilityDefinition.Key("mining")
        val QUARRYING = CapabilityDefinition.Key("quarrying")
        val METALWORKING = CapabilityDefinition.Key("metalworking")
        val WOODWORKING = CapabilityDefinition.Key("woodworking")
        val MASONRY = CapabilityDefinition.Key("masonry")
        val TEXTILE_PRODUCTION = CapabilityDefinition.Key("textile-production")
        val COMMERCE = CapabilityDefinition.Key("commerce")
        val ADMINISTRATION = CapabilityDefinition.Key("administration")
        val MILITARY_ORGANIZATION = CapabilityDefinition.Key("military-organization")
    }

    private val definitions = listOf(
        capabilityDefinition(AGRICULTURE) {
            tier(1) {
                CapabilityDefinition.Condition.True
            }
        },
        capabilityDefinition(ANIMAL_HUSBANDRY) {
            tier(1) {
                CapabilityDefinition.Condition.True
            }
        },
        capabilityDefinition(FORESTRY) {
            tier(1) {
                CapabilityDefinition.Condition.True
            }
        },
        capabilityDefinition(FISHING) {
            tier(1) {
                CapabilityDefinition.Condition.True
            }
        },
        capabilityDefinition(MINING) {
            tier(1) {
                CapabilityDefinition.Condition.True
            }
        },
        capabilityDefinition(QUARRYING) {
            tier(1) {
                CapabilityDefinition.Condition.True
            }
        },
        capabilityDefinition(METALWORKING) {
            tier(1) {
                CapabilityDefinition.Condition.True
            }
        },
        capabilityDefinition(WOODWORKING) {
            tier(1) {
                CapabilityDefinition.Condition.True
            }
        },
        capabilityDefinition(MASONRY) {
            tier(1) {
                CapabilityDefinition.Condition.True
            }
        },
        capabilityDefinition(TEXTILE_PRODUCTION) {
            tier(1) {
                CapabilityDefinition.Condition.True
            }
        },
        capabilityDefinition(COMMERCE) {
            tier(1) {
                CapabilityDefinition.Condition.True
            }
        },
        capabilityDefinition(ADMINISTRATION) {
            tier(1) {
                CapabilityDefinition.Condition.True
            }
        },
        capabilityDefinition(MILITARY_ORGANIZATION) {
            tier(1) {
                CapabilityDefinition.Condition.True
            }
        },
    )

    fun get(key: CapabilityDefinition.Key): CapabilityDefinition =
        definitions.firstOrNull { it.key == key } ?: error("Unknown capability '$key'")

    fun all(): List<CapabilityDefinition> = definitions
}
