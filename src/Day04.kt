import kotlin.to

fun main() {
    val sampleInput11 = """
        rgbrgbrgbr
        ?rv
        o??v???y
        ??bg?v??
        ??b?????
        ???
    """.trimIndent().split('\n')

    val sampleInput21 = """
        rro??
        ?g
        ?g???
        ??r?????
        ??g?
        ??
        yy?v?o
        ???v
        b?g??
        ?y??v?or
        ????r?o
        ??
        ?????
        ?r??v?r
    """.trimIndent().split('\n')

    fun matchPattern(input:String, len:Int):Boolean {
        //println("matchPattern($input, $len)")
        for (rem in 0 until len) {
            //println("rem is $rem")
            var ch:Char? = null
            for (idx in rem until input.length step len) {
                //println("idx is $idx")
                val inputAtIdx = input[idx]
                //println("input[idx] is $inputAtIdx")
                if (inputAtIdx == '?') continue
                if (ch == null) {
                    ch = input[idx]
                    //println("ch is $ch")
                }
                else if (ch != input[idx]) {
                    //println("ch $ch != input[idx] $inputAtIdx")
                    return false
                }
            }
        }
        return true
    }

    fun cost(input:String):Int {
        for (len in 1 until input.length) {
            if (matchPattern(input, len)) {
                return len
            }
        }
        return input.length
    }

    fun part1(input: List<String>): Int {
        return input.sumOf { cost(it) }
    }

    fun part2(input: List<String>): Int {
        val barcode = input.joinToString("")
        return cost(barcode)
    }

    // Test if implementation meets criteria from the description, like:
    check(cost(sampleInput11.first()) == 3)
    check(cost(sampleInput11[1]) == 2)
    check(cost(sampleInput11[2]) == 5)
    check(cost(sampleInput11[3]) == 4)
    check(cost(sampleInput11[4]) == 1)
    check(cost(sampleInput11.last()) == 1)
    check(part1(sampleInput11) == 16)
    check(part2(sampleInput21) == 16)

    // Read the input from the `src/Day04.txt` file.
    val input = readInput("Day04")
    part1(input).println()
    part2(input).println()
}
