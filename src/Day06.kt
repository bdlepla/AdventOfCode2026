import com.sun.jmx.remote.internal.ArrayQueue
import java.util.ArrayDeque
import javax.management.InvalidApplicationException
import kotlin.math.sqrt
import kotlin.to

@OptIn(ExperimentalStdlibApi::class)
fun main() {
    val sampleInput11 = """
        7-8
        6-9,8
        1-4,6
        5-7,6,2
        9-2,4
        3-1
        8-3
    """.trimIndent().split('\n')

    val sampleInitial = listOf(11 to 20, 10 to 22, 12 to 20)

    fun buildInstructions(input:List<String>):MutableMap<Int, MutableSet<Int>> {
        val ret = mutableMapOf<Int, MutableSet<Int>>()
        input.forEach { line ->
            val [sKey, sValues] = line.split('-')
            val key = sKey.toInt()
            val values = sValues.split(',').map{it.toInt()}
            values.forEach { value ->
                ret.getOrPutIfMissing(key){mutableSetOf()}.add(value)
                ret.getOrPutIfMissing(value){mutableSetOf()}.add(key)
            }
        }
        return ret
    }
    
    fun part1(input: List<String>): Int {
        val instructions = buildInstructions(input)
        // loop:
        // If there is only one instruction left, the key is the return value
        // find the minimum connection count and remove all
        // key/values rows with that connection count
        // AND for each of the values, remove the key (as value) for the value (as key). If the set is empty, remove that key also
        while (instructions.size > 1) {
            val min = instructions.minOf{it.value.size}
            val toRemove = instructions.filter{it.value.size == min}
            val toReduce = toRemove.flatMap { kv -> kv.value.map { v -> v to kv.key} }
            toRemove.forEach{ kv -> instructions.remove(kv.key)}
            toReduce.forEach{ p -> instructions.getOrDefault(p.first, null)?.remove(p.second)}
            if (instructions.size == 1) break
            val zeroValuesToRemove = instructions.filter{kv -> kv.value.isEmpty() }
            zeroValuesToRemove.forEach{kv -> instructions.remove(kv.key)}
        }
        return if (instructions.size == 1) instructions.keys.first() else 0
    }



    fun findCoord(grid:Array<Array<Int>>, id:Int):Pair<Int, Int> {
        for (r in grid.indices) {
            for (c in grid[0].indices) {
                if (grid[r][c] == id) return r to c
            }
        }

        return -1 to -1
    }

    fun buildGrid(graph:Map<Int, Set<Int>>):Array<Array<Int>> {
        val dim = sqrt(graph.size.toFloat()).toInt()
        val grid = Array(dim) {Array(dim){ 0 } }
        val corners = graph.filter { it.value.size == 2 }.map{ it.key }

        // what does nbrs mean?
        val wow = corners[0]
        val wow2 = graph[wow]
        val nbrs = wow2!!.toIntArray()
        grid[0][0] = corners[0]
        grid[0][1] = nbrs[0]
        grid[1][0] = nbrs[1]

        // fill in left col
        for (c in 2 until dim) {
            val nbr = graph[grid[0][c-1]]!!.filter{(graph[it]!!.size < 4) && (it != grid[0][c-2])}
            grid[0][c] = nbr[0]
        }

        // fill in top row
        for (r in 2 until dim) {
            val nbr = graph[grid[r-1][0]]!!.filter{(graph[it]!!.size < 4) && (it != grid[r-2][0])}
            grid[r][0] = nbr[0]
        }

        // fill in the rest of the grid
        for (r in 1 until dim) {
            for (c in 1 until dim) {
                val top = graph[grid[r-1][c]]!!
                val left = graph[grid[r][c-1]]!!
                val common = top.intersect(left).filter{it != grid[r-1][c-1]}
                grid[r][c] = common[0]
            }
        }

        return grid

    }

    fun orient(coord:Pair<Int, Int>, rotate:Boolean, flipR:Boolean, flipC:Boolean):Pair<Int, Int>
    {
        val [r, c] = coord
        val rr = if (flipR) -r else r
        val cc = if (flipC) -c else c
        return if (rotate) cc to rr else rr to cc
    }

    fun part2(input: List<String>, initial:List<Pair<Int, Int>>, whichId:Int): String {
        val instructions = buildInstructions(input)
        val grid = buildGrid(instructions)
        val coord1 = findCoord(grid, 1)
        val coord2 = findCoord(grid, 2)
        val coord3 = findCoord(grid, 3)
        val target = findCoord(grid, whichId)

        val [tr1, tc1] = initial[0]
        val [tr2, tc2] = initial[1]
        val [tr3, tc3] = initial[2]

        val dr2 = tr2 - tr1
        val dc2 = tc2 - tc1
        val dr3 = tr3 - tr1
        val dc3 = tc3 - tc1

        val bools = listOf(false, true)
        for (rotate in bools)
        for (flipR in bools)
        for (flipC in bools) {
            val [or1, oc1] = orient(coord1, rotate, flipR, flipC)
            val [or2, oc2] = orient(coord2, rotate, flipR, flipC)
            val [or3, oc3] = orient(coord3, rotate, flipR, flipC)

            val match2 = ((or2 - or1) == dr2) && ((oc2 - oc1) == dc2)
            val match3 = ((or3 - or1) == dr3) && ((oc3 - oc1) == dc3)

            if (match2 && match3) {
                val [targetR, targetC] = orient(target, rotate, flipR, flipC)
                val finalR = tr1 + (targetR - or1)
                val finalC = tc1 + (targetC - oc1)
                return "$finalR,$finalC";
            }
        }


        return "no answer"
    }

    val part2Initial = listOf(47 to 30, 29 to 59, 56 to 35)
    // Test if implementation meets criteria from the description, like:

    //check(part1(sampleInput11) == 6)
    check(part2(sampleInput11, sampleInitial, 7) == "12,22")

    // Read the input from the `src/Day06.txt` file.
    val input = readInput("Day06")
    part1(input).println()
    part2(input, part2Initial, 2026).println()
}
