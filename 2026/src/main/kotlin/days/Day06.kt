package days

import util.getAllPairs
import kotlin.Int
import util.plus
import util.minus

class Day06 : Day(6) {
    val inputs = inputList.map {
        val (first, rest) = it.split("-")
        val connections = rest.split(",")
        first.toInt() to connections.map { it.toInt() }
    }

    val points = inputs.flatMap { listOf(it.first) + it.second }.toSet()
    val graph = buildMap {
        inputs.forEach { (it, rest) ->
            rest.forEach { other ->
                set(it, getOrElse(it) { listOf<Int>() } + other)
                set(other, getOrElse(other) { listOf<Int>() } + it)
            }
        }
    }

    fun search(from: Int, foo: (Int) -> Boolean): List<Int> {
        val states = mutableListOf(from)
        val seen = mutableMapOf<Int, List<Int>>(from to listOf())

        while (states.isNotEmpty()) {
            val pos = states.removeFirst();

            if (foo(pos)) {
                return seen[pos]!! + pos
            }

            graph[pos]!!.filter { it !in seen }.forEach {
                states.add(it)
                seen[it] = seen[pos]!! + pos
            }
        }
        error("")
    }

    fun connect(tl: Int, tr: Int): Map<Int, Pair<Int,Int>> {
        var layer = 0
        val positions = mutableMapOf<Int, Pair<Int,Int>>()
        val others = points.filter { graph[it]!!.filter { it !in positions }.size == 2 }
            .filter { it !in listOf(tl, tr)}

        val (bl, br) = others.sortedBy { search(it) { it == tl }.size }
        val totalSize = search(tl) { it == tr }.size - 1
        val initCorners = listOf(tl, tr, bl, br)


        while(positions.size < points.size) {
            val corners =
                if (layer != 0) {
                    points.filter { graph[it]!!.filter { it !in positions }.size == 2 }
                } else {
                    initCorners
                }
            corners.firstOrNull() ?: break

            val tl = corners.minBy { search(it) { it == initCorners[0] }.size }
            val tr = corners.minBy { search(it) { it == initCorners[1] }.size }
            val bl = corners.minBy { search(it) { it == initCorners[2] }.size }
            val br = corners.minBy { search(it) { it == initCorners[3] }.size }

            search(tl) { it == tr }.withIndex().forEach { positions[it.value] = layer+it.index to layer }
            search(tl) { it == bl }.withIndex().forEach { positions[it.value] = layer to layer +it.index }
            search(bl) { it == br }.withIndex().forEach { positions[it.value] = layer + it.index to totalSize - layer }
            search(tr) { it == br }.withIndex().forEach { positions[it.value] = totalSize - layer to layer + it.index }

            layer++
        }
        return positions
    }

    override fun part1(): Int = points.maxBy { search(it) { graph[it]!!.size < 4 }.size }
    override fun part2(): Pair<Int,Int> {
        val corners = points.filter { graph[it]!!.size == 2 }
        val size = corners.drop(1).minOf { search(it) { it == corners.first() }.size }
        val rots = corners.getAllPairs().filter { (a, b) -> search(a) { it == b }.size == size }.take(1)

        val pos1 = 47 to 30
        val pos2 = 29 to 59
        val pos3 = 56 to 35

        return rots.map { (a, b) ->
            val result = connect(a, b)
            val diff = pos1 - result[1]!!
            result.mapValues { it.value + diff }
        }.first { it[1] == pos1 && it[2] == pos2 && it[3] == pos3 }
        .let { it[2026]!! }
        return 0 to 0
    }
}