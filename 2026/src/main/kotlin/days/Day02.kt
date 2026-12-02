package days

class Day02 : Day(2) {
    val pattern = "roygbv"
    val optimalOrdering = pattern.take(1) + pattern.drop(1).reversed()

    fun run(input: String) = input.fold(1) { acc, it -> acc + distance(acc, it) } - 1
    fun optimise(input: String) = input.toList().sortedBy { optimalOrdering.indexOf(it) }.joinToString("")

    fun distance(from: Int, to: Char): Int {
        val dist = (pattern.indexOf(to) - from + 1).mod(6)
        return if (dist == 0) 6 else dist
    }

    override fun part1() = run(inputList.first())
    override fun part2() = run(optimise(inputList.first()))
}