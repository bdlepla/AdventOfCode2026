fun main() {
    val sampleInput11 = """
        roygbv
    """.trimIndent().split('\n')

    val sampleInput12 = """
        vbgyor
    """.trimIndent().split('\n')

    val sampleInput13 = """
        vvvvvv
    """.trimIndent().split('\n')

    val sampleInput21 = """
        rybryb
    """.trimIndent().split('\n')

    val sampleInput22 = """
        vrvbvg
    """.trimIndent().split('\n')

    val sampleInput23 = """
        groovyyoyo
    """.trimIndent().split('\n')

    val sampleInput24 = """
        roygbvroygbvroygbv
    """.trimIndent().split('\n')


    fun Char.colorValue():Int {
        return when (this) {
            'r' -> 0
            'o' -> 1
            'y' -> 2
            'g' -> 3
            'b' -> 4
            'v' -> 5
            else -> throw IllegalArgumentException("Unknown Color {this}")
        }
    }
    fun part1(input: List<String>): Int {
        val line = input.first()
        val destinations = line.map {c -> c.colorValue()}
        val ret = destinations.fold(0) { r, i ->
            // r is current position in 'roygbvroygbv...'
            // i is the value of the next destination
            // so get r mod 6 so that we get the start of the 6
            // i is the dest of the 6
            // count how many moves to get from start to dest
            val start = r % 6
            // 0 to 5 -> 5
            // 0 to 0 -> 6
            // 1 to 0 -> 5
            val count = ((i - start) + 6) % 6
            r + if (count == 0) 6 else count
        }

        return ret
    }


    fun getMaxColor(current: Int, list: MutableList<Int>): Pair<Int, MutableList<Int>> {
        val idx = list.indexOfMax {
            val start = current % 6
            val count = ((it - start) + 6) % 6
            if (count == 0) 6 else count
        }
        val value = list[idx]
        list.removeAt(idx)
        val start = current % 6
        val count = ((value - start) + 6) % 6
        val maxValue = if (count == 0) 6 else count
        return maxValue to list
    }

    fun part2(input: List<String>): Int {
        val line = input.first()
        var destinations = line.map {c -> c.colorValue()}.toMutableList()
        var currentPosition = 0
        while (destinations.isNotEmpty()) {
            val current = currentPosition % 6
            val (count, remaining) = getMaxColor(current, destinations)
            currentPosition += count
            destinations = remaining
        }


        return currentPosition
    }

    // Test if implementation meets criteria from the description, like:
    check(part1(sampleInput11) == 11)
    check(part1(sampleInput12) == 30)
    check(part1(sampleInput13) == 35)

    check(part2(sampleInput21) == 32)
    check(part2(sampleInput22) == 33)
    check(part2(sampleInput23) == 55)
    check(part2(sampleInput24) == 103)

    // Read the input from the `src/Day02.txt` file.
    val input = readInput("Day02")
    part1(input).println()
    part2(input).println()
}
