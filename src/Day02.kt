private const val pattern: String = "roygbv"

fun main() {

    fun distance(src: Char, target: Char): Int {
        val posSrc = pattern.indexOf(src)
        val posTarget = pattern.indexOf(target)

        if (posSrc == posTarget) {
            return pattern.length
        }

        return (posTarget - posSrc + pattern.length) % pattern.length
    }

    fun part1(pattern: String): Int {
        var total = 0
        var current = pattern.first()
        for (p in pattern) {
            val distance = distance(current, p)

            total += distance
            current = p
        }

        return total
    }

    fun part2(pattern: String): Int {
        val items = pattern.toMutableList()
        var current = pattern.first()
        var newPattern = ""

        repeat(pattern.indices.count()) {
            val best = items.maxBy { distance(current, it) }
            items.remove(best)

            current = best
            newPattern += best
        }

        return part1(newPattern)
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day02_test").first()
    part1(testInput).println()
    part2(testInput).println()

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day02").first()
    part1(input).println()
    part2(input).println()
}
