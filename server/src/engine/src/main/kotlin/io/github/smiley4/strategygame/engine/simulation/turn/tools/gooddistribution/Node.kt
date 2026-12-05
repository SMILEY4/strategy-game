package io.github.smiley4.strategygame.engine.simulation.turn.tools.gooddistribution

data class Node(
    val name: String,
    val produced: Double,
    val required: Double,
    val connected: MutableList<Node> = mutableListOf(),
) {
    override fun toString(): String = "Node(${name})"
    override fun hashCode(): Int = name.hashCode()
}