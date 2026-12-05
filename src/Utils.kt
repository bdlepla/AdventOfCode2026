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