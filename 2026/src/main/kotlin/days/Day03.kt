package days

import util.manhattan
import util.plus
import util.parseGrid
import kotlin.math.abs

class Day03 : Day(3) {
    val points = inputList.parseGrid { pos, char -> if (char == '#') pos else null }.toSet()

    override fun part1() = points.sumOf { tl ->
        points.filter { other -> other.second == tl.second && other.first > tl.first }
            .count { tr ->
                val dist = tr.first - tl.first
                val bl = tl + (0 to dist)
                val br = tl + (dist to dist)
                bl in points && br in points
            }
    }

    override fun part2(): Int = points.sumOf { tl ->
        points.filter { it != tl && it.first > tl.first }
            .count { tr ->
                val diffX = abs(tl.first - tr.first)
                val diffY = abs(tl.second - tr.second)

                val bl = tl.first - diffY to tl.second - diffX
                val br = tr.first - diffY to tr.second - diffX
                bl in points && br in points && tl.manhattan(br) == tr.manhattan(bl)
            }
    }
}