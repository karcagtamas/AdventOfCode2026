fun main() {
    fun orderingInput(input: List<String>): List<Map.Entry<Int, List<Int>>> {
        return input
            .map { it.toInt() }
            .groupBy { it }
            .entries
            .sortedBy { it.value.size }
    }

    fun part1(input: List<String>): Int {
        return orderingInput(input)
            .takeLast(3)
            .fold(1) { acc, e -> acc * e.key }
    }

    fun part2(input: List<String>): Int {
        return orderingInput(input)
            .take(3)
            .fold(1) { acc, e -> acc * e.key }
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day01_test")
    part1(testInput).println()
    part2(testInput).println()

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day01")
    part1(input).println()
    part2(input).println()
}
