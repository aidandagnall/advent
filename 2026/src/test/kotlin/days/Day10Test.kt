package days

import kotlin.test.Test
import kotlin.test.assertEquals

class Day10Test {
    private val day = Day10()

    @Test
    fun testPartOne() {
        assertEquals(48384, day.part1())
    }


    @Test
    fun testPartTwo() {
        assertEquals(11424, day.part2())
    }
}