package days

import util.takeWhileInclusive

import com.microsoft.z3.Context
import com.microsoft.z3.RatNum

class Day07 : Day(7) {

    sealed interface Instruction {}

    data class At(val x: Int, val y: Int): Instruction
    data class From(val x: Int, val y: Int, val from: String): Instruction
    data class Between(val a: String, val b: String): Instruction

    val instructions = inputList.map {
        val (point, rest) = it.split(" is ")

        point to when {
            rest.startsWith("at ") -> rest.removePrefix("at ").split(",").map { it.toInt() }
                .let { (a, b) -> At(a, b) }

            rest.startsWith("+") || rest.startsWith("-") -> {
                val (diff, point) = rest.split(" from ")
                val (x, y) = diff.split(",")
                From(x.toInt(), y.toInt(), point)
            }

            rest.startsWith("between") -> rest.removePrefix("between ").split(" and ")
                .let { (a, b) -> Between(a, b) }

            else -> error("")
        }
    }

    override fun part1(): Pair<Int,Int> {
        val points = generateSequence(instructions.toMap()) {
            val ats = it.filter{ (_, ins) -> ins is At }
            val (known, unknown) = it.toList().partition { (_, ins) -> ins is At }

            val computable = unknown.filter { (_, ins) -> (ins is From && ins.from in ats) || (ins is Between && ins.a in ats && ins.b in ats) }

            val computed = computable.map { (a, ins) -> a to when(ins) {
                is From -> {
                    val p = ats[ins.from]!! as At
                    At(p.x + ins.x, p.y + ins.y)
                }
                is Between -> {
                    val a = ats[ins.a]!! as At
                    val b = ats[ins.b]!! as At
                    At((a.x + b.x) / 2, (a.y + b.y) / 2)
                }

                is At -> error("")
            } }
            (known + unknown.filter { it.first !in computed.map { it.first }} + computed).toMap()
        }.takeWhileInclusive { it["SHOVEL"] !is At }.last()

        return (points["SHOVEL"]!! as At).let { it.x to it.y}
    }

    override fun part2(): Pair<Int,Int> = with(Context()) {
        val opt = mkOptimize()

        opt.MkMinimize(mkRealConst("X-Y"))

        instructions.forEach { (point, ins) ->
            when(ins) {
                is At -> {
                    opt.Add(mkEq(mkRealConst("${point}-X"), mkReal(ins.x)))
                    opt.Add(mkEq(mkRealConst("${point}-Y"), mkReal(ins.y)))
                }
                is Between -> {
                    opt.Add(mkEq(mkRealConst("${point}-X"), mkDiv(mkAdd(mkRealConst("${ins.a}-X"), mkRealConst("${ins.b}-X")), mkReal(2))))
                    opt.Add(mkEq(mkRealConst("${point}-Y"), mkDiv(mkAdd(mkRealConst("${ins.a}-Y"), mkRealConst("${ins.b}-Y")), mkReal(2))))
                }
                is From -> {
                    opt.Add(mkEq(mkRealConst("${point}-X"), mkAdd(mkRealConst("${ins.from}-X"), mkReal(ins.x))))
                    opt.Add(mkEq(mkRealConst("${point}-Y"), mkAdd(mkRealConst("${ins.from}-Y"), mkReal(ins.y))))
                }
            }
        }

        opt.Add(mkIsInteger(mkRealConst("X-X")))
        opt.Add(mkIsInteger(mkRealConst("X-Y")))

        opt.Check()
        val x = opt.model.eval(mkRealConst("X-X"), false).let { it as RatNum}.toDecimalString(0)
        val y = opt.model.eval(mkRealConst("X-Y"), false).let { it as RatNum}.toDecimalString(0)
        return x.toInt() to y.toInt()
    }
}