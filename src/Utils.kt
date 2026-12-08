import java.math.BigInteger
import java.security.MessageDigest
import kotlin.io.path.Path
import kotlin.io.path.readText

/**
 * Reads lines from the given input txt file.
 */
fun readInput(name: String) = Path("src/$name.txt").readText().trim().lines()

/**
 * Converts string to md5 hash.
 */
fun String.md5() = BigInteger(1, MessageDigest.getInstance("MD5").digest(toByteArray()))
    .toString(16)
    .padStart(32, '0')

/**
 * The cleaner shorthand for printing output.
 */
fun Any?.println() = println(this)
fun List<String>.toInts() = this.map{it.toInt()}
fun Iterable<Int>.product() = this.fold(1){r,i -> r * i}

// return the index of the element that evaluates to the max value
fun <T, R : Comparable<R>> Iterable<T>.indexOfMax(selector: (T) -> R): Int {
    val iterator = iterator()
    if (!iterator.hasNext()) throw NoSuchElementException()
    var maxIdx = 0
    var curIdx = 0
    var maxValue = selector(iterator.next())
    while (iterator.hasNext()) {
        curIdx++
        val v = selector(iterator.next())
        if (maxValue < v) {
            maxValue = v
            maxIdx = curIdx
        }
    }
    return maxIdx
}

// give me all pairs (unordered) of elements
// if a,b,c return (a,b), (a,c), (b,c)
// note (b,a), (c,a) and (c,b) are not returned
fun <T> List<T>.pairs():List<Pair<T, T>> {
    val input = this
    return buildList {
        for (idx in input.indices) {
            val first = input[idx]
            for (second in input.drop(idx+1)) {
                add(first to second)
            }
        }
    }
}

fun <T> List<T>.getPermutationsWithReplacementUpToX(x: Int): List<List<T>> {
    val elements = this
    val results = mutableListOf<List<T>>()
    if (elements.isEmpty() || x <= 0) return results

    // Optional: use elements.distinct() if your input list itself might contain duplicates
    // (e.g., listOf("A", "A", "B")) and you want to avoid duplicate outputs.
    val currentPath = mutableListOf<T>()

    fun backtrack() {
        if (currentPath.isNotEmpty()) {
            results.add(currentPath.toList())
        }
        if (currentPath.size == x) return

        for (element in elements) {
            currentPath.add(element)
            backtrack()
            currentPath.removeAt(currentPath.lastIndex) // Backtrack
        }
    }

    backtrack()
    return results
}
