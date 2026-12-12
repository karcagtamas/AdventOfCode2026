private data class Interval(val start: Long, val endInclusive: Long) {
    val size: Long get() = if (start <= endInclusive) endInclusive - start + 1L else 0L

    fun intersect(other: Interval): Interval? {
        val lo = maxOf(start, other.start)
        val hi = minOf(endInclusive, other.endInclusive)
        return if (lo <= hi) Interval(lo, hi) else null
    }
}

private sealed interface Operation {
    fun apply(acc: Long): Long
    fun invert(range: Interval): Interval

    data class Add(val x: Long) : Operation {
        override fun apply(acc: Long): Long = acc + x
        override fun invert(range: Interval): Interval = Interval(range.start - x, range.endInclusive - x)
    }

    data class SubFrom(val x: Long) : Operation {
        override fun apply(acc: Long): Long = x - acc
        override fun invert(range: Interval): Interval = Interval(x - range.endInclusive, x - range.start)
    }
}

private sealed interface Condition {
    fun test(acc: Long): Boolean
    fun trueDomain(): Interval
    fun falseDomain(): Interval

    data object Always : Condition {
        override fun test(acc: Long): Boolean = true
        override fun trueDomain(): Interval = Interval(Long.MIN_VALUE / 4, Long.MAX_VALUE / 4)
        override fun falseDomain(): Interval = Interval(1L, 0L)
    }

    data class LessThan(val y: Long) : Condition {
        override fun test(acc: Long): Boolean = acc < y
        override fun trueDomain(): Interval = Interval(Long.MIN_VALUE / 4, y - 1)
        override fun falseDomain(): Interval = Interval(y, Long.MAX_VALUE / 4)
    }

    data class GreaterThan(val y: Long) : Condition {
        override fun test(acc: Long): Boolean = acc > y
        override fun trueDomain(): Interval = Interval(y + 1, Long.MAX_VALUE / 4)
        override fun falseDomain(): Interval = Interval(Long.MIN_VALUE / 4, y)
    }
}

private data class ComputerInstruction(val operation: Operation, val condition: Condition) {
    fun execute(acc: Long): Long {
        return if (condition.test(acc)) operation.apply(acc) else acc
    }

    fun invert(outputRange: Interval): List<Interval> {
        val results = mutableListOf<Interval>()

        operation.invert(outputRange)
            .intersect(condition.trueDomain())
            ?.let { results.add(it) }

        outputRange
            .intersect(condition.falseDomain())
            ?.let { results.add(it) }

        return results
    }
}

fun main() {

    fun List<String>.parse(): List<ComputerInstruction> {
        return this.map { line ->
            val parts = line.split(" if ")
            val opPart = parts[0].removePrefix("acc = ").trim()

            val operation = if (opPart.startsWith("acc + ")) {
                Operation.Add(opPart.removePrefix("acc + ").trim().toLong())
            } else {
                Operation.SubFrom(opPart.removeSuffix(" - acc").trim().toLong())
            }

            val condition = if (parts.size == 1) {
                Condition.Always
            } else {
                val condPart = parts[1].removePrefix("acc ").trim()
                if (condPart.startsWith("< ")) {
                    Condition.LessThan(condPart.removePrefix("< ").trim().toLong())
                } else {
                    Condition.GreaterThan(condPart.removePrefix("> ").trim().toLong())
                }
            }

            ComputerInstruction(operation, condition)
        }
    }

    fun List<Interval>.merge(): List<Interval> {
        if (this.isEmpty()) return emptyList()

        val sorted = this.sortedBy { it.start }
        val merged = mutableListOf(sorted.first())

        for (i in 1 until sorted.size) {
            val prev = merged.last()
            val curr = sorted[i]
            if (curr.start <= prev.endInclusive + 1L) {
                merged[merged.lastIndex] = Interval(prev.start, maxOf(prev.endInclusive, curr.endInclusive))
            } else {
                merged.add(curr)
            }
        }

        return merged
    }

    fun List<ComputerInstruction>.run(initialAcc: Long): Long {
        return this.fold(initialAcc) { acc, instruction -> instruction.execute(acc) }
    }

    fun part1(lines: List<String>): Long {
        return lines.parse().run(2026L)
    }

    fun part2(lines: List<String>): Long {
        val program = lines.parse()
        var possibleRanges = listOf(Interval(2026L, 2026L))

        for (instruction in program.asReversed()) {
            val nextRanges = possibleRanges.flatMap { instruction.invert(it) }
            possibleRanges = nextRanges.merge()
        }

        return possibleRanges.sumOf { it.size }
    }

    val testInput = readInput("Day11_test")
    part1(testInput).println()
    part2(testInput).println()

    val input = readInput("Day11")
    part1(input).println()
    part2(input).println()
}