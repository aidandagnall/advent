package days

import util.Direction
import util.neighbours4
import util.parseGrid
import util.product
import java.util.PriorityQueue

class Day10 : Day(10) {

    val maps = inputGroupedList.map { lines ->
        lines.parseGrid { point, ch ->
            if (ch == '#') null else point to ch
        }.toMap()
    }

    val cache = mutableMapOf<Pair<Int, Pair<Int,Int>>, Int>()

    init {
        maps.forEachIndexed { i, map -> map.forEach { search(i, it.key) } }
    }

    fun search(pointsIndex: Int, start: Pair<Int, Int>): Long {
        val points = maps[pointsIndex]
        val states = mutableListOf(start)
        val seen = mutableMapOf<Pair<Int,Int>,Pair<Int,Int>>()

        while(states.isNotEmpty()) {
            val point = states.removeFirst()

            if (points[point] == 'S') {
                val seq = generateSequence(point) {
                    seen[it]
                }.toList().dropLast(1)
                seq.forEachIndexed { i, it ->
                    cache[pointsIndex to it] = i + 1
                }
                cache[pointsIndex to start] = seq.size
                return seq.size.toLong()
            }

            point.neighbours4()
                .filter { it !in seen}
                .filter { it in points && it != start }
                .forEach {
                    states.add(it)
                    seen[it] = point
                }
        }
        error("No path found")
    }

    fun massSearch(pointsIndex: Int): Int {
        val points = maps[pointsIndex]
        val starts = points.filter { it.value == '@' }.keys.toList()
        val directions = listOf(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)

        val h = { p: List<Pair<Int,Int>> -> p.maxOf { point -> cache[pointsIndex to point]!! } }

        val fScore = mutableMapOf<List<Pair<Int,Int>>, Int>().withDefault { h.invoke(it) }
        val gScore = mutableMapOf<List<Pair<Int,Int>>, Int>(starts to 0).withDefault { 100000 }

        val states = PriorityQueue<List<Pair<Int,Int>>>(compareBy { fScore.getValue(it) })
        states.add(starts)

        while(states.isNotEmpty()) {
            val positions = states.poll()

            if (positions.all { points[it] == 'S' }) {
                return gScore[positions]!!
            }

            directions.map { it.toVector() }
                .map { dir ->
                    positions.map {
                        val new = it.first + dir.x to it.second + dir.y
                        if (new in points) new else it
                    }
                }.forEach {
                    val tent = gScore.getValue(positions) + 1
                    if (tent < gScore.getValue(it)) {
                        gScore[it] = tent
                        fScore[it] = tent + h.invoke(it)

                        states.add(it)
                    }
                }
        }
        error("No path found")
    }

    override fun part1(): Long = maps.mapIndexed { index, map ->
        map.filter { it.value == '@' }.toList().sumOf { search(index, it.first) }
    }.product()
    override fun part2(): Long = maps.mapIndexed { map, _ -> massSearch(map).toLong() }.product()
}