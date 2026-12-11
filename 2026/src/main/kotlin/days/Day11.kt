package days

import kotlin.math.max
import kotlin.math.min
import kotlin.text.toLong

class Day11 : Day(11) {
    enum class Op { PLUS, MINUS }
    enum class Comparison { LT, GT }
    data class Condition(val comparison: Comparison, val value: Long)
    data class Instruction(val operator: String, val operand: Long, val condition: Pair<String,Long>?) {
        fun meetsCondition(value: Long) = condition == null ||
                (condition.first == "<" && value < condition.second) ||
                (condition.first == ">" && value > condition.second)

        fun run(value: Long): Long {
            if (!meetsCondition(value)) return value

            return when (operator) {
                "+" -> value + operand
                "-" -> operand - value
                else -> error("")
            }
        }

        fun invertRange(range: LongRange): List<LongRange> {
            val start = range.start
            val end = range.endInclusive
            val nextLow = if (operator == "+") start - operand else operand - end
            val nextHigh = if (operator == "+") end - operand else operand - start

            if (condition == null) {
                return listOf(nextLow .. nextHigh)
            }

            return if (condition.first == "<") {
                listOf(
                    max(condition.second, start) .. end,
                    nextLow .. min(condition.second - 1, nextHigh)
                )
            } else {
                listOf(
                    start .. min(condition.second, end),
                    max(condition.second + 1, nextLow) .. nextHigh
                )
            }.filter { range.first <= range.endInclusive }
        }
    }

    val ins: List<Instruction> = inputList.map {
        val words = it.removePrefix("acc = ").split(" ")

        val op = words[1]
        val operand = if (op == "+") words[2] else words[0]

        val condition = if (words.size > 3) {
            words.takeLast(2).let { (a,b) -> a to b.toLong() }
        } else null

        Instruction(op, operand.toLong(), condition)
    }
    override fun part1() = ins.fold(2026L) { acc, instruction -> instruction.run(acc) }

    override fun part2(): Long = ins.reversed()
        .foldIndexed (listOf(2026L..2026L)) { i, acc, instruction ->
            acc.flatMap { instruction.invertRange(it) }.consolidate()
        }.sumOf { it.endInclusive - it.start + 1 }

    fun List<LongRange>.consolidate(): List<LongRange> =
        sortedBy { it.first }
        .fold(mutableListOf()) { merged, range ->
            val last = merged.lastOrNull()
            if (last != null && range.first <= last.last + 1) {
                merged.removeLast()
                merged.add(last.first..maxOf(last.last, range.last))
            } else {
                merged += range
            }
            merged
        }
}