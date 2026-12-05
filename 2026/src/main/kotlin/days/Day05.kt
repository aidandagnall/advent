package days

class Day05 : Day(5) {
    val buttons = inputList.first().split(" ").map { it.removePrefix("[").removeSuffix("]") }

    fun press(value: Int, button: String): Int = when {
        button.startsWith("*") -> value * button.drop(1).toInt()
        button.startsWith("/") -> value / button.drop(1).toInt()
        button.contains("->") -> {
            val old = button.substringBefore("-")
            val new = button.substringAfter(">")
            value.toString().replace(old, new).toInt()
        }

        button.toIntOrNull() != null -> (value.toString() + button).toInt()
        button == "oct" -> value.toString(8).toInt()
        button == "bksp" -> value.toString().dropLast(1).toIntOrNull() ?: 0
        else -> error("")
    }

    fun spam(limit: Int?): Int {
        val visited = mutableSetOf<Int>()
        val states = mutableListOf(0 to emptyList<String>())

        while (states.isNotEmpty()) {
            val (display, presses) = states.removeFirst()
            visited.add(display)

            if (limit != null && presses.size == limit) {
                continue
            }

            states.addAll(buttons.map { b -> press(display, b) to presses + b }.filter {
                it.first.toString().length <= 4 && it.first !in visited
            })
        }
        return visited.sum()
    }

    override fun part1() = spam(3)
    override fun part2() = spam(null)
}
