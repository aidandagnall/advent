package days

import kotlin.math.sqrt

class Day08 : Day(8) {
    val seed = inputList[0].removePrefix("Seed: ")
    val start = inputList[1].removePrefix("Password start: ").toLong()
    val length = inputList[2].removePrefix("Password length: ").toInt()

    fun derive(start: Long) = (start - 1..<start+length - 1).joinToString("") { getAt(it) }

    fun getAt(index: Long): String {
        if (index < seed.length) {
            return seed[index.toInt()].toString()
        }

        val q = index - seed.length
        val previous = ((sqrt((8 * q + 1).toDouble()) - 1) / 2).toLong()
        val tri = previous * (previous + 1) / 2
        return getAt(2 * previous - (q - tri))
    }

    override fun part1() = derive(start)
    override fun part2() = derive(100000000000000L + start)
}