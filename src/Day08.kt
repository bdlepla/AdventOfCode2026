fun main() {
    val sampleInput = """
        Seed: abcde
        Password start: 60
        Password length: 8
    """.trimIndent().split('\n')

    data class Information(val seed:String, val start:Int, val length:Int)

    fun parse(input:List<String>):Information {
        val seed = input[0].substring(6)
        val start = input[1].substring(16).toInt()
        val length = input[2].substring(17).toInt()
        return Information(seed, start, length)
    }

    fun Information.solve():String{
        var str = seed
        var step = 1
        while (str.length < start+length) {
            //println("$step: $str")
            val sub = str.substring(step-1, step-1+step)
            val rcopy = sub.reversed()
            str += rcopy
            step++
        }
        return str.substring(start-1, start-1+length)
    }


    val memoryStep = 10000

    fun part1(input: List<String>): String {
        return parse(input).solve()
    }

    fun List<Long>.getInfoFromMemory(writePos:Long):Pair<Int, Long> {
        val memory = this
        var index = memory.size - 1
        while (memory[index] > writePos) {index--}
        val step = index * memoryStep
        return step to memory[index]
    }

    fun findReadPosition(seedLen:Long, writePos:Long, memory:List<Long>):Long {
        if (writePos <= seedLen) return writePos
        var [step, lastWritten] = memory.getInfoFromMemory(writePos)
        while (lastWritten < writePos){
            step++
            lastWritten += step
        }

        val distanceFromEnd = lastWritten - writePos
        return step + distanceFromEnd
    }

    // seed position is 1-based
    tailrec fun findSeedPosition(seedLen:Long, writePos:Long, memory:List<Long>):Int {
        if (writePos <= seedLen) return writePos.toInt()
        val readPos = findReadPosition(seedLen, writePos, memory)
        return findSeedPosition(seedLen, readPos, memory)
    }

    fun findPassword(seed:String, start:Long, length:Int, memory:List<Long>):String {
        var ret = ""
        repeat (length) { offset ->
            val seedPos = findSeedPosition(seed.length.toLong(), start + offset, memory)
            ret += seed[seedPos-1]
        }
        return ret
    }

    fun fillMemory(seedLen:Int, passwordStart:Long):List<Long> {
        var step = 0

        var firstBlock = 0
        var secondBlock = 0

        repeat (memoryStep) {
            step++
            firstBlock += step
        }

        repeat (memoryStep) {
            step++
            secondBlock += step
        }

        val increment = secondBlock - firstBlock

        var block = firstBlock.toLong()
        var lastWritten = seedLen.toLong()

        val memory = mutableListOf(lastWritten)

        while (lastWritten < passwordStart) {
            lastWritten += block
            memory.add(lastWritten)
            block += increment
        }

        return memory
    }


    fun part2(input: List<String>): String {
        val [seed, pwStart, length] = parse(input)
        val start = 100000000000000 + pwStart
        val memory = fillMemory(seed.length, start)
        val result = findPassword(seed, start, length, memory)
        return result
    }

    // Test if implementation meets criteria from the description, like:
    check(part1(sampleInput) == "dceacbed")
    check(part2(sampleInput) == "edebcaac")

    // Read the input from the `src/Day08.txt` file.
    val input = readInput("Day08")
    part1(input).println()
    part2(input).println()
}
