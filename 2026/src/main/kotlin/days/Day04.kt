package days

import util.filterNotEmpty

class Day04 : Day(4) {
    val codes = inputList.filterNotEmpty()

    fun min(barcode: String): Int = (1..barcode.length).first {
        val chunks = barcode.chunked(it)
        (0..<it).all { pos ->
            chunks.map { it.getOrNull(pos) ?: '?' }.filter { it != '?' }.distinct().size <= 1
        }
    }

    override fun part1() = codes.sumOf { min(it)}
    override fun part2() = min(codes.joinToString(""))
}