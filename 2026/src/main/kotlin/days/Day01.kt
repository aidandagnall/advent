package days

import util.product

class Day01 : Day(1) {
    val ids = inputList.groupingBy{ it }.eachCount().toList()
        .sortedBy{ it.second }
        .map { it.first.toInt() }

    override fun part1() = ids.takeLast(3).product()
    override fun part2() = ids.take(3).product()
}