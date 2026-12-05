package io.github.smiley4.strategygame.engine.simulation.turn.tools.gooddistribution

import kotlin.math.min

class DistributionSim {

    private companion object {
        const val EPS = 1e-9
    }

    class Probe(
        val origin: Node,
        val current: Node,
        val visited: List<Node>,
    ) {
        override fun toString(): String = "Probe(${origin.name}->${current.name})"
    }

    class Grant(
        val from: Node,
        val to: Node,
        val amount: Double
    ) {
        override fun toString(): String = "Grant(${from.name}->${to.name}::${amount})"
    }

    fun simulate(nodes: List<Node>): List<Grant> {

        // grants ledger
        val grants = mutableListOf<Grant>()

        // initial probes
        val probes = mutableListOf<Probe>()
        nodes.forEach {
            if (it.produced > 0) {
                probes += Probe(it, it, listOf(it))
            }
        }

        // iterate
        while (probes.isNotEmpty()) {

            // create grants for current locations
            grants += createGrants(probes, grants)

            val nextProbes = mutableListOf<Probe>()

            // create next probes
            probes.forEach { probe ->
                if (probe.origin.available(grants) > EPS) {
                    probe.current.connected.forEach { neighbor ->
                        if (!probe.visited.contains(neighbor) && nextProbes.none { it.origin == probe.origin && it.current == neighbor }) {
                            nextProbes.add(
                                Probe(
                                    origin = probe.origin,
                                    current = neighbor,
                                    visited = probe.visited + neighbor,
                                )
                            )
                        }
                    }
                }
            }
            probes.clear()
            probes.addAll(nextProbes)
        }

        return grants
    }

    /**
     * Fairly allocates grants for all probes of one iteration:
     * - a node splits its remaining requirement evenly among the probes currently on it
     * - an origin splits its remaining supply evenly among its own probes
     * - leftovers (a probe's share that its origin/node can't use) are redistributed in further rounds
     */
    private fun createGrants(probes: List<Probe>, ledger: List<Grant>): List<Grant> {

        val remainingSupply = probes.map { it.origin }.distinct()
            .associateWith { it.available(ledger) }
            .toMutableMap()
        val remainingDemand = probes.map { it.current }.distinct()
            .associateWith { it.required(ledger) }
            .toMutableMap()
        val granted = DoubleArray(probes.size)

        var active = probes.indices.filter {
            remainingSupply.getValue(probes[it].origin) > EPS && remainingDemand.getValue(probes[it].current) > EPS
        }

        while (active.isNotEmpty()) {
            val probesPerNode = active.groupingBy { probes[it].current }.eachCount()
            val probesPerOrigin = active.groupingBy { probes[it].origin }.eachCount()

            // compute all shares first (based on the state at the start of the round), then apply
            val shares = active.associateWith { i ->
                val probe = probes[i]
                min(
                    remainingDemand.getValue(probe.current) / probesPerNode.getValue(probe.current),
                    remainingSupply.getValue(probe.origin) / probesPerOrigin.getValue(probe.origin)
                )
            }
            shares.forEach { (i, share) ->
                granted[i] += share
                remainingSupply.merge(probes[i].origin, -share, Double::plus)
                remainingDemand.merge(probes[i].current, -share, Double::plus)
            }

            active = active.filter {
                remainingSupply.getValue(probes[it].origin) > EPS && remainingDemand.getValue(probes[it].current) > EPS
            }
        }

        return probes.indices
            .filter { granted[it] > EPS }
            .map { Grant(probes[it].origin, probes[it].current, granted[it]) }
    }

}

private fun Node.available(grants: List<DistributionSim.Grant>): Double {
    return (this.produced - grants.filter { it.from == this }.sumOf { it.amount }).coerceAtLeast(0.0)
}

private fun Node.required(grants: List<DistributionSim.Grant>): Double {
    return (this.required - grants.filter { it.to == this }.sumOf { it.amount }).coerceAtLeast(0.0)
}