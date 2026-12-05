package io.github.smiley4.strategygame.engine.simulation.turn.tools.gooddistribution

fun main() {
    globalDeficit2Producers()
}


private fun globalSurplus1Producer() {
    val n1 = Node(
        name = "n1",
        produced = 40.0,
        required = 0.0
    )
    val n2 = Node(
        name = "n2",
        produced = 0.0,
        required = 10.0
    )
    val n3 = Node(
        name = "n3",
        produced = 0.0,
        required = 7.0
    )
    val n4 = Node(
        name = "n4",
        produced = 0.0,
        required = 1.0
    )
    val n5 = Node(
        name = "n5",
        produced = 0.0,
        required = 4.0
    )
    val n6= Node(
        name = "n6",
        produced = 0.0,
        required = 2.0
    )
    val n7 = Node(
        name = "n7",
        produced = 0.0,
        required = 0.0
    )
    val n8 = Node(
        name = "n8",
        produced = 0.0,
        required = 5.0
    )
    val n9 = Node(
        name = "n9",
        produced = 0.0,
        required = 1.0
    )

    connect(n1, n2)
    connect(n2, n3)
    connect(n2, n4)
    connect(n2, n5)
    connect(n2, n6)
    connect(n3, n4)
    connect(n4, n5)
    connect(n4, n7)
    connect(n5, n7)
    connect(n5, n8)
    connect(n6, n8)
    connect(n6, n9)

    val result = DistributionSim().simulate(listOf(n1, n2, n3, n4, n5, n6, n8, n9))
    print(result)
}

private fun globalDeficit1Producer() {
    val n1 = Node(
        name = "n1",
        produced = 20.0,
        required = 0.0
    )
    val n2 = Node(
        name = "n2",
        produced = 0.0,
        required = 10.0
    )
    val n3 = Node(
        name = "n3",
        produced = 0.0,
        required = 7.0
    )
    val n4 = Node(
        name = "n4",
        produced = 0.0,
        required = 1.0
    )
    val n5 = Node(
        name = "n5",
        produced = 0.0,
        required = 4.0
    )
    val n6= Node(
        name = "n6",
        produced = 0.0,
        required = 2.0
    )
    val n7 = Node(
        name = "n7",
        produced = 0.0,
        required = 0.0
    )
    val n8 = Node(
        name = "n8",
        produced = 0.0,
        required = 5.0
    )
    val n9 = Node(
        name = "n9",
        produced = 0.0,
        required = 1.0
    )

    connect(n1, n2)
    connect(n2, n3)
    connect(n2, n4)
    connect(n2, n5)
    connect(n2, n6)
    connect(n3, n4)
    connect(n4, n5)
    connect(n4, n7)
    connect(n5, n7)
    connect(n5, n8)
    connect(n6, n8)
    connect(n6, n9)

    val result = DistributionSim().simulate(listOf(n1, n2, n3, n4, n5, n6, n8, n9))
    print(result)
}

private fun globalDeficit2Producers() {
    val n1 = Node(
        name = "n1",
        produced = 20.0,
        required = 0.0
    )
    val n2 = Node(
        name = "n2",
        produced = 0.0,
        required = 10.0
    )
    val n3 = Node(
        name = "n3",
        produced = 0.0,
        required = 7.0
    )
    val n4 = Node(
        name = "n4",
        produced = 0.0,
        required = 1.0
    )
    val n5 = Node(
        name = "n5",
        produced = 0.0,
        required = 4.0
    )
    val n6= Node(
        name = "n6",
        produced = 0.0,
        required = 2.0
    )
    val n7 = Node(
        name = "n7",
        produced = 0.0,
        required = 0.0
    )
    val n8 = Node(
        name = "n8",
        produced = 9.0,
        required = 5.0
    )
    val n9 = Node(
        name = "n9",
        produced = 0.0,
        required = 1.0
    )

    connect(n1, n2)
    connect(n2, n3)
    connect(n2, n4)
    connect(n2, n5)
    connect(n2, n6)
    connect(n3, n4)
    connect(n4, n5)
    connect(n4, n7)
    connect(n5, n7)
    connect(n5, n8)
    connect(n6, n8)
    connect(n6, n9)

    val result = DistributionSim().simulate(listOf(n1, n2, n3, n4, n5, n6, n8, n9))
    print(result)
}

fun connect(a: Node, b: Node) {
    a.connected.add(b)
    b.connected.add(a)
}

fun print(grants: List<DistributionSim.Grant>) {
    println("")
    println("==== GRANTS ====")
    grants.forEach {
        println("- ${it.from.name} -> ${it.to.name}: ${it.amount}")
    }
    println("----------------")
    println("")
}