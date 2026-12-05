import kotlin.to

fun main() {
    val sampleInput11 = """
        #...#
        .....
        .....
        .....
        #...#
    """.trimIndent().split('\n')

    val sampleInput12 = """
        #.###
        .##.#
        ##.##
        .#.#.
        .##.#      
    """.trimIndent().split('\n')

    val sampleInput13 = """
        .##..
        .##.#
        .....
        #.##.
        ..##.
    """.trimIndent().split('\n')

    val sampleInput14 = """
        #.#.#
        .....
        #.#.#
        .....
        #.#.#
    """.trimIndent().split('\n')

    val sampleInput15 = """
        #####
        #####
        #####
        #####
        #####
    """.trimIndent().split('\n')

    val sampleInput21 = """
        .#...
        ....#
        .....
        #....
        ...#.
    """.trimIndent().split('\n')

    val sampleInput22 = """
        ..#..
        .....
        #...#
        .....
        ..#..
    """.trimIndent().split('\n')

    val sampleInput23 = """
        ..#....
        ....#..
        .#....#
        ...#...
        #....#.
        ..#....
        ....#..
    """.trimIndent().split('\n')

    val sampleInput24 = """
        #.###
        .##.#
        ##.##
        .#.#.
        .##.#
    """.trimIndent().split('\n')

    val sampleInput25 = """
        #######
        #######
        #######
        #######
        #######
        #######
        #######
    """.trimIndent().split('\n')

    data class RCPoint(val row: Int, val col: Int)

    fun buildTreeMap(input: List<String>):Pair<Pair<Int, Int>, Set<RCPoint>> {
        val maxRow = input.size
        val maxCol = input[0].length
        val trees = buildSet {
            for (row in 0 until maxRow) {
                val line = input[row]
                for (col in 0 until maxCol) {
                    val c = line[col]
                    if (c == '#') {
                        this.add(RCPoint(row, col))
                    }
                }
            }
        }

        return (maxRow to maxCol) to trees
    }

    // Given the topLeft and topRight of a potential square,
    // does there exist two points that are the same distance down from these
    // two points as the distance between the two incoming points that would
    // form a square?
    fun Set<RCPoint>.pairsFormSquare(pair:Pair<RCPoint, RCPoint>):Boolean {
        val (topLeft, topRight) = pair
        val dist = topRight.col - topLeft.col
        val bottomLeft = RCPoint(topLeft.row+dist, topLeft.col)
        val bottomRight = RCPoint(topRight.row+dist, topRight.col)
        return this.contains(bottomLeft) && this.contains(bottomRight)
    }

    fun part1(input: List<String>): Int {
        val (max, trees) = buildTreeMap(input)
        val (maxRow, _) = max
        var ret = 0
        for (row in 0 until maxRow) {
            // get all points in row, sorted by col
            val treesInRow = trees.filter{it.row == row}.sortedBy { it.col }
            val pairsOfTrees = treesInRow.pairs()
            ret += pairsOfTrees.count {trees.pairsFormSquare(it)}
        }
        return ret
    }

    // Given the topLeft and topRight of a potential square,
    // does there exist two points that are the same distance down from these
    // two points as the distance between the two incoming points that would
    // form a square?
    // The twist for this is that the square could be rotated so consider
    // the delta row and col as the distance and calculate the perpendicular
    // distance to the bottom points
    fun Set<RCPoint>.pairsFormRotatedSquare(pair:Pair<RCPoint, RCPoint>):Boolean {
        val (topLeft, topRight) = pair
        val deltaCol = topRight.col - topLeft.col
        val deltaRow = topRight.row - topLeft.row
        val bottomLeft = RCPoint(topLeft.row+deltaCol, topLeft.col-deltaRow)
        val bottomRight = RCPoint(topRight.row+deltaCol, topRight.col-deltaRow)
        return this.contains(bottomLeft) && this.contains(bottomRight)
    }

    fun part2(input: List<String>): Int {
        val (_, trees) = buildTreeMap(input)
        var ret = 0
        for (tree in trees) {
            val otherTrees = trees.filter { it.row >= tree.row && it.col > tree.col }
            val topPairs = otherTrees.map{tree to it}
            ret += topPairs.count{trees.pairsFormRotatedSquare(it)}

        }
        // consider every point
        // consider every other point that is either directly to the right or down and to the right
        //  but not straight down.
        // pair up the first with the other point either to the right or down and to the right
        // consider each pair as the "top left" and "top right"
        // based on the diff x and y between the two, calculate where a potential
        //  bottom left and bottom right should be

        return ret
    }

    // Test if implementation meets criteria from the description, like:
    check(part1(sampleInput11) == 1)
    check(part1(sampleInput12) == 1)
    check(part1(sampleInput13) == 2)
    check(part1(sampleInput14) == 5)
    check(part1(sampleInput15) == 30)

    check(part2(sampleInput11) == 1)
    check(part2(sampleInput21) == 1)
    check(part2(sampleInput22) == 1)
    check(part2(sampleInput23) == 6)
    check(part2(sampleInput24) == 5)
    check(part2(sampleInput25) == 196)

    // Read the input from the `src/Day03.txt` file.
    val input = readInput("Day03")
    part1(input).println()
    part2(input).println()
}
