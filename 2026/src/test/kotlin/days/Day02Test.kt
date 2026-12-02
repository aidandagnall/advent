package days

import kotlin.test.Test
import kotlin.test.assertEquals

class Day02Test {
    private val day = Day02()

    @Test
    fun testPartOne() {
        assertEquals(16, day.run("obbvb"))
        assertEquals(11, day.run("roygbv"))
        assertEquals(30, day.run("vbgyor"))
        assertEquals(35, day.run("vvvvvv"))
    }

    @Test
    fun testPartTwo() {
        assertEquals(33, day.run(day.optimise("vrvbvg")))
        assertEquals(55, day.run(day.optimise("groovyyoyo")))
        assertEquals(103, day.run(day.optimise("roygbvroygbvroygbv")))
    }

    @Test
    fun testOptimise() {
        assertEquals("rvvvbg", day.optimise("vrvbvg"))
    }
}