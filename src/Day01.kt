fun main() {
    val sampleInput = """
        57
        57
        55
        57
        76
        78
        57
        45
        43
        78
        43
        76
        43
        78
        57
        45
        57
        76
        43
        43
        76
    """.trimIndent().split('\n')


    fun part1(input: List<String>): Int {
        val list = input.toInts()
        val map = list.groupBy { it }
        val pairs = map.map{e -> e.key to e.value.size}
        val sortedKeys = pairs.sortedByDescending { it.second }.map{it.first}
        val ret = sortedKeys.take(3).product()
        return ret
    }

    fun part2(input: List<String>): Int {
        val list = input.toInts()
        val map = list.groupBy { it }
        val pairs = map.map{e -> e.key to e.value.size}
        val sortedKeys = pairs.sortedBy { it.second }.map{it.first}
        val ret = sortedKeys.take(3).product()
        return ret
    }

    // Test if implementation meets criteria from the description, like:
    check(part1(sampleInput) == 186276)
    check(part2(sampleInput) == 193050)

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day01")
    part1(input).println()
    part2(input).println()
}
