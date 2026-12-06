import Color.ANY
import Color.entries

private enum class Color(val key: Char) {
    ANY('?'),
    RED('r'),
    ORANGE('o'),
    YELLOW('y'),
    GREEN('g'),
    BLUE('b'),
    VIOLET('v');
}

fun main() {
    fun minimumInstructions(barcode: List<Color>): Int {
        val n = barcode.size

        for (p in 1..n) {
            var valid = true

            for (offset in 0 until p) {
                var expectedColor: Color? = null

                for (i in offset until n step p) {
                    val c = barcode[i]
                    if (c != ANY) {
                        if (expectedColor == null) {
                            expectedColor = c
                        } else if (expectedColor != c) {
                            valid = false
                            break
                        }
                    }
                }

                if (!valid) break
            }

            if (valid) return p
        }

        return n
    }


    fun part1(sequences: List<List<Color>>): Int {
        return sequences.sumOf { minimumInstructions(it) }
    }

    fun part2(sequences: List<List<Color>>): Int {
        val all = sequences.fold(listOf<Color>()) { acc, list -> acc + list }
        return minimumInstructions(all)
    }

    val testInput = readInput("Day04_test").map { it.map { c -> c.toColor() } }
    part1(testInput).println()
    part2(testInput).println()

    val input = readInput("Day04").map { it.map { c -> c.toColor() } }
    part1(input).println()
    part2(input).println()
}

private fun Char.toColor(): Color = entries.firstOrNull { it.key == this } ?: ANY