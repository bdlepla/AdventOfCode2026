import kotlin.collections.mutableSetOf
import kotlin.math.abs
import kotlin.math.roundToInt

data class Point(val x:Int, val y:Int)
data class FPoint(var x:Float, var y:Float)
open class Instruction(val name:String)
class LocationAt(name:String, val pt:Point):Instruction(name)
class LocationFrom(name:String, val pt:Point, val from:String):Instruction(name)
class LocationBetween(name:String, val first:String, val second:String):Instruction(name)

typealias Graph = Map<String,Set<Instruction>>

data class Equation(val terms:MutableMap<String, Float>, val rhs:FPoint)
// this was solved with the Gaussian Elimination
// https://nickymeuleman.netlify.app/blog/aoc2026-day07/
fun main() {
    val sampleInput = """
        A is at 10606,13707
        B is +17,-161 from A
        C is -91,+60 from D
        E is at 10379,13888
        G is +0,-0 from H
        SHOVEL is between F and C
        F is at 9960,13817
        D is between E and B
    """.trimIndent().split('\n')

    val EPS = 1e-9f
    fun Point.toFPoint() = FPoint(this.x.toFloat(), this.y.toFloat())
    
    fun Instruction.toEquation():Equation {
        return when (this) {
            is LocationAt -> Equation(mutableMapOf(this.name to 1.0f ), this.pt.toFPoint() )
            is LocationFrom -> Equation(mutableMapOf(this.name to 1.0f, this.from to -1.0f), this.pt.toFPoint())
            is LocationBetween -> Equation(mutableMapOf(this.name to 2.0f, this.first to -1.0f, this.second to -1.0f), FPoint(0f, 0f))
            else -> throw Exception("unknown $this")
        }
    }

    fun Equation.eliminate(name:String, other:Equation) {
        val mine = this.terms[name] ?: return
        val theirs = other.terms[name] ?: return
        val factor = mine / theirs
        for ([key, coefficient] in other.terms) {
            val update = this.terms.getOrDefault(key, 0f) - factor * coefficient
            this.terms[key] = update
        }

        this.rhs.x -= factor * other.rhs.x
        this.rhs.y -= factor * other.rhs.y

        this.terms.remove(name)
        val zeroTerms = this.terms.filter{ abs(it.value) < EPS}
        zeroTerms.forEach{this.terms.remove(it.key)}
    }

    fun String.toPoint():Point{
        val [x,y] = split(',').map{it.toInt()}
        return Point(x,y)
    }

    fun parse(input:List<String>):Graph{
        val ret = mutableMapOf<String, MutableSet<Instruction>>()
        input.forEach {
            val parts = it.split(' ')
            val key = parts[0]
            when (parts.count()) {
                4 -> {
                    val pt = parts[3].toPoint()
                    ret.getOrPut(key) {mutableSetOf()}.add(LocationAt(key, pt))
                }

                5 -> {
                    val pt = parts[2].toPoint()
                    val from = parts[4]
                    ret.getOrPut(key){mutableSetOf()}.add(LocationFrom(key, pt, from))
                }

                6 -> {
                    val first = parts[3]
                    val second = parts[5]
                        ret.getOrPut(key){mutableSetOf()}.add(LocationBetween(key, first, second))
                }

                else -> throw Exception("Not a valid instruction: '$it'")
            }
        }

        return ret
    }

    fun Graph.solve(target:String):String {
        val graph = this
        val solved = mutableMapOf<String, Equation>()
        for (instruction in graph.values.flatten()) {
            val equation = instruction.toEquation()

            // Use everything we already know to simplify the new equation.
            for ([pivot, known] in solved) {
                equation.eliminate(pivot, known)
            }

            // If anything is left, pick one of its variables as the new pivot.
            val pivot = equation.terms.keys.firstOrNull() ?: continue
            for (known in solved.values) {
                known.eliminate(pivot, equation)
            }

            solved[pivot] = equation
        }

        val row = solved[target] ?: throw Exception("Not enough information to find value of $target")
        if (row.terms.size != 1) throw Exception("Not enough information to find value of $target")
        val scale = row.terms[target] ?: throw Exception("Could not find info for $target")
        val x = (row.rhs.x / scale).roundToInt()
        val y = (row.rhs.y / scale).roundToInt()
        return "$x,$y"
    }




    fun part1(input: List<String>): String = parse(input).solve("SHOVEL")

    fun part2(input: List<String>): String = parse(input).solve("X")

    // Test if implementation meets criteria from the description, like:
    check(part1(sampleInput) == "10185,13797")
    //check(part2(sampleInput) == 0)

    // Read the input from the `src/Day07.txt` file.
    val input = readInput("Day07")
    part1(input).println()
    part2(input).println()
}

private operator fun Int.minus(lhx: Any) {}
