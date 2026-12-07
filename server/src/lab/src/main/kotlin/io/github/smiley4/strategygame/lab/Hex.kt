package io.github.smiley4.strategygame.lab.app

import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Axial coordinates (q, r), pointy-top layout. Swap with your own Hex type later if you have one. */
data class Hex(val q: Int, val r: Int) {
    operator fun plus(o: Hex) = Hex(q + o.q, r + o.r)
    fun neighbors(): List<Hex> = DIRS.map { this + it }
    fun distanceTo(o: Hex): Int = (abs(q - o.q) + abs(q + r - o.q - o.r) + abs(r - o.r)) / 2

    companion object {
        val DIRS = listOf(Hex(1, 0), Hex(1, -1), Hex(0, -1), Hex(-1, 0), Hex(-1, 1), Hex(0, 1))


        /** All hexes within [radius] of the origin. */
        fun area(radius: Int): List<Hex> = buildList {
            for (q in -radius..radius)
                for (r in max(-radius, -q - radius)..min(radius, -q + radius)) add(Hex(q, r))
        }
    }
}

private val SQRT3 = sqrt(3f)


/** Hex center in "world" pixels for a given hex size (center-to-corner). */
fun Hex.toWorld(size: Float) = Offset(size * SQRT3 * (q + r / 2f), size * 1.5f * r)

fun worldToHex(p: Offset, size: Float): Hex {
    val qf = (SQRT3 / 3f * p.x - p.y / 3f) / size
    val rf = (2f / 3f * p.y) / size
    return roundHex(qf, rf)
}

private fun roundHex(qf: Float, rf: Float): Hex {
    val sf = -qf - rf
    var q = qf.roundToInt()
    var r = rf.roundToInt()
    val s = sf.roundToInt()
    val dq = abs(q - qf)
    val dr = abs(r - rf)
    val ds = abs(s - sf)
    if (dq > dr && dq > ds) q = -r - s else if (dr > ds) r = -q - s
    return Hex(q, r)
}
