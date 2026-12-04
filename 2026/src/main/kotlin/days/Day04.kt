package days

import util.filterNotEmpty

class Day04 : Day(4) {
    val colours = listOf("r", "o", "y", "g", "b", "v")

    fun String.produces(other: String): Boolean {
        val expanded = this.toString().repeat(other.length / this.length + 1)
//        println("  This: '$this' ($expanded) Other: '$other'")
        return expanded.zip(other).all { (a, b) -> a == b || b == '?' }
    }

    val codes = inputList.filterNotEmpty()
    fun min(barcode: String): Int {
        println(barcode.length)
        val known = barcode.withIndex().filter { it.value != '?' }

        (1..barcode.length).forEach outer@ {
            val ins = mutableMapOf<Int,Char>()

            known.forEach { (i, c) ->
                val pos = i %it
                if (pos in ins && ins[pos] != c ) {
                   return@outer
                }
                ins[pos] = c
            }

            return it
        }
        error("Not found")
    }

    override fun part1(): Int {
        return codes.sumOf { min(it)}
        return codes.sumOf { barcode ->
            val defined = barcode.trim().filter { it != '?'}.split("").filterNotEmpty().toSet()
            val perms = defined.toSet().joinToString("").permute()
            println("$barcode")

            if (defined.isEmpty()) {
                println("1")
                return@sumOf 1
            }

            if (perms.any { it.produces(barcode) }) {
                println("${perms.first().count()}")
                return@sumOf perms.first().count()
            }


            //tree search

            val states = mutableListOf(defined.toList())
            val seen = mutableSetOf(defined.toList().sorted())
            colours.filter { it in barcode }.forEach {
                states.add(defined.toList() + it)
            }

            while (colours.isNotEmpty() && colours.first().length <= barcode.length) {
                val s = states.removeFirst()
                println("   ")
                println(s)
                println(states)
                println(states.size)
                val p = s.joinToString("").permute()

                val n = p.firstOrNull { it.produces(barcode) }
                if (n != null) {
                    println("${s.size}")
                    return@sumOf s.size
                }

                seen.add(s.sorted())
                colours.filter { it in barcode }.map { s + it }.filter { it.sorted() !in seen }.forEach { states.add(it) }
            }

            error("ahh")
        }
    }


    fun String.permute(result: String = ""): List<String> =
        if (isEmpty()) listOf(result) else flatMapIndexed { i, c -> removeRange(i, i + 1).permute(result + c) }
    override fun part2() = min(codes.joinToString(""))
}