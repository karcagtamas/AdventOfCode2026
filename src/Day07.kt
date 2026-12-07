import jdk.internal.org.jline.keymap.KeyMap.key
import kotlin.math.abs
import kotlin.math.round

data class Point(val x: Int, val y: Int) {
    override fun toString() = "$x,$y"
}

sealed class Instruction(open val key: String) {

    data class Position(override val key: String, val x: Int, val y: Int) : Instruction(key)

    data class Jump(override val key: String, val dx: Int, val dy: Int, val from: String) : Instruction(key)

    data class Between(override val key: String, val a: String, val b: String) : Instruction(key)
}

data class Expr(val x: Int, val y: Int, val coeff: Int = 0) {
    operator fun plus(other: Expr) = Expr(x + other.x, y + other.y, coeff + other.coeff)
    operator fun minus(other: Expr) = Expr(x - other.x, y - other.y, coeff - other.coeff)
    operator fun times(k: Int) = Expr(x * k, y * k, coeff * k)
    operator fun div(k: Int) = Expr(x / k, y / k, coeff / k)
}

val positionRegex = Regex("""at (-?\d+),(-?\d+)""")
val fromRegex = Regex("""([+-]?\d+),([+-]?\d+) from (\w+)""")
val betweenRegex = Regex("""between (\w+) and (\w+)""")

fun main() {
    fun List<String>.instructions(): List<Instruction> {
        return this
            .map { it.split(" is ") }
            .map {
                val key = it[0]
                val entry = it[1]

                when {
                    entry.startsWith("at") -> {
                        val match = positionRegex.find(entry)
                        if (match != null) {
                            val (x, y) = match.destructured
                            Instruction.Position(key, x.toInt(), y.toInt())
                        } else {
                            error("Invalid instruction: $key")
                        }
                    }

                    entry.contains("from") -> {
                        val match = fromRegex.find(entry)
                        if (match != null) {
                            val (dx, dy, from) = match.destructured
                            Instruction.Jump(key, dx.toInt(), dy.toInt(), from)
                        } else {
                            error("Invalid instruction: $key")
                        }
                    }

                    entry.startsWith("between") -> {
                        val match = betweenRegex.find(entry)
                        if (match != null) {
                            val (first, second) = match.destructured
                            Instruction.Between(key, first, second)
                        } else {
                            error("Invalid instruction: $key")
                        }
                    }

                    else -> error("Invalid instruction: $key")
                }
            }
    }

    fun List<Instruction>.getPositionOf(
        key: String,
    ): Point {
        val entry = this.find { it.key == key }

        when (entry) {
            is Instruction.Position -> {
                return Point(entry.x, entry.y)
            }

            is Instruction.Jump -> {
                val i = this.getPositionOf(entry.from)
                return Point(i.x + entry.dx, i.y + entry.dy)
            }

            is Instruction.Between -> {
                val a = this.getPositionOf(entry.a)
                val b = this.getPositionOf(entry.b)
                return Point((a.x + b.x) / 2, (a.y + b.y) / 2)
            }

            else -> error("Invalid instruction: $key")
        }
    }

    fun List<Instruction>.solvePositionOf(target: String): Point {
        val names = this.flatMap {
            when (it) {
                is Instruction.Position -> listOf(it.key)
                is Instruction.Jump -> listOf(it.key, it.from)
                is Instruction.Between -> listOf(it.key, it.a, it.b)
            }
        }.distinct()

        val idx = names.withIndex().associate { (i, name) -> name to i }
        val n = names.size
        val targetCol = idx[target] ?: error("Unknows key: $target")

        val rows = mutableListOf<DoubleArray>()
        for (ins in this) {
            val row = DoubleArray(n + 2)
            when (ins) {
                is Instruction.Position -> {
                    row[idx.getValue(ins.key)] = 1.0
                    row[n] = ins.x.toDouble()
                    row[n + 1] = ins.y.toDouble()
                }

                is Instruction.Jump -> {
                    row[idx.getValue(ins.key)] += 1.0
                    row[idx.getValue(ins.from)] -= 1.0
                    row[n] = ins.dx.toDouble()
                    row[n + 1] = ins.dy.toDouble()
                }

                is Instruction.Between -> {
                    row[idx.getValue(ins.key)] += 2.0
                    row[idx.getValue(ins.a)] -= 1.0
                    row[idx.getValue(ins.b)] -= 1.0
                }
            }
            rows.add(row)
        }

        var pivotRow = 0
        val pivotColForRow = IntArray(rows.size) { -1 }
        for (col in 0 until n) {
            var best = pivotRow
            for (r in pivotRow + 1 until rows.size) {
                if (abs(rows[r][col]) > kotlin.math.abs(rows[best][col])) {
                    best = r
                }
            }
            if (best >= rows.size || abs(rows[best][col]) < 1e-9) continue

            val tmp = rows[pivotRow]
            rows[pivotRow] = rows[best]
            rows[best] = tmp

            val pivotVal = rows[pivotRow][col]
            for (c in col until n + 2) rows[pivotRow][c] /= pivotVal

            for (r in rows.indices) {
                if (r != pivotRow && abs(rows[r][col]) > 1e-9) {
                    val factor = rows[r][col]
                    for (c in col until n + 2) {
                        rows[r][c] -= factor * rows[pivotRow][c]
                    }
                }
            }

            pivotColForRow[pivotRow] = col
            pivotRow++
        }

        for (r in 0 until pivotRow) {
            if (pivotColForRow[r] == targetCol) {
                return Point(
                    round(rows[r][n]).toInt(),
                    round(rows[r][n + 1]).toInt()
                )
            }
        }

        error("Could not resolve position for: $target")
    }

    fun part1(instructions: List<Instruction>): Point {
        return instructions.getPositionOf("SHOVEL")
    }

    fun part2(instructions: List<Instruction>): Point {
        return instructions.solvePositionOf("X")
    }

    val testInput = readInput("Day07_test2").instructions()
    part1(testInput).println()
    part2(testInput).println()

    val input = readInput("Day07").instructions()
    part1(input).println()
    part2(input).println()
}