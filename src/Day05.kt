import com.sun.jmx.remote.internal.ArrayQueue
import javax.management.InvalidApplicationException
import kotlin.to

fun main() {
    val sampleInput11 = """
        [9] [*9] [/2] [1->9] [oct] [bksp]
    """.trimIndent().split('\n')

    val sampleInput21 = """

    """.trimIndent().split('\n')

    fun performOperation(value:Int, operation:String, limitDisplay:Boolean):Int {
        // operation is without []
        val ret = when {
            operation == "oct" ->  value.toString(8).toInt()
            operation == "bksp" -> (value.toString().dropLast(1).takeIf{it != ""} ?: "0").toInt()
            operation[0] == '*' -> value * operation[1].toString().toInt()
            operation[0] == '/' -> value / operation[1].toString().toInt()
            operation.contains("->") -> { value.toString().replace(operation[0], operation[3]).toInt() }
            operation[0].isDigit() -> ((if (value == 0) "" else value.toString()) + operation[0]).toInt()

            else -> throw IllegalArgumentException("Unknown operation '$operation'")
        }

        return if (limitDisplay && ret.toString().length > 4) value else ret
    }

    fun calculate(value:Int, operations:List<String>, limitDisplay:Boolean):Pair<Int, List<String>> {
        val logs = mutableListOf<String>()
        return operations.fold(value) { r, op ->
            val ret = performOperation(r, op, limitDisplay)
            logs.add("        $value -> $op -> $ret")
            ret
        } to logs
    }

    fun calculate(line: String, limitDisplay:Boolean):Int {
        val operations = line.split(' ').map { it.drop(1).dropLast(1) } // remove []
        val opGroups = operations.getPermutationsWithReplacementUpToX(3)
        val uniqueValues = opGroups.map {
            val pre = "Evaluating $it"
            val [innerRet, logs] = calculate(0, it, limitDisplay)
            if (innerRet != 0) {
                println(pre)
                println(logs)
                println("Returning $it = $innerRet")
                println()
            }
            innerRet
        }.toSet().sorted()
        println(uniqueValues)
        val ret = uniqueValues.sum()
        return ret
    }

    fun part1(input: List<String>): Int {
        return calculate(input[0], false)
    }

    fun part2(input: List<String>): Int {
        // the idea here is to use a breadth first search approach to build up operations
        // with a set to keep track of return values
        // and a set to keep track of value and operation, so if we come across that again, we can skip it.
        val operations = input[0].split(' ').map { it.drop(1).dropLast(1) } // remove []
        val ret = mutableSetOf<Int>()
        val queue = java.util.ArrayDeque<Pair<Int, String>>()
        operations.forEach{ queue.add(0 to it)}
        val visited = mutableSetOf<Pair<Int, String>>()
        while (queue.isNotEmpty()) {
            val [value, operation] = queue.removeFirst()
            if (!visited.add(value to operation)) continue
            val newValue = performOperation(value, operation, true)
            ret.add(newValue)
            operations.forEach{queue.add(newValue to it)}
        }

        return ret.sum()
    }

    // Test if implementation meets criteria from the description, like:

    //check(part1(sampleInput11) == 4268)
    check(part2(sampleInput11) == 35332647)

    // Read the input from the `src/Day05.txt` file.
    val input = readInput("Day05")
    part1(input).println()
    part2(input).println()
}
