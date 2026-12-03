fun main() {

    fun Char.isTree(): Boolean = this == '#'

    fun List<String>.isSquare(r: Int, c: Int, d: Int): Boolean {
        return listOf(
            this[r][c],
            this[r + d][c],
            this[r][c + d],
            this[r + d][c + d],
        ).all { it.isTree() }
    }

    fun List<String>.isTiltedSquare(r: Int, c: Int, a: Int, b: Int): Boolean {
        return listOf(
            this[r][c],
            this[r + a][c - b],
            this[r + b][c + a],
            this[r + a + b][c + a - b]
        ).all { it.isTree() }
    }

    fun List<String>.squares(r: Int, c: Int, checkTilted: Boolean = false): Int {
        val rows = this.size
        val cols = this[0].length

        var cnt = 0

        val maxD = minOf(rows - 1 - r, cols - 1 - c)
        cnt += (1..maxD).count { this.isSquare(r, c, it) }

        if (checkTilted) {
            for (a in 1..maxD) {
                val maxB = minOf(c, rows - 1 - r - a)

                for (b in 1..maxB) {
                    if (this.isTiltedSquare(r, c, a, b)) {
                        cnt++
                    }
                }
            }
        }

        return cnt
    }

    fun countOfAllSquares(grid: List<String>, checkDiagonal: Boolean = false): Int {
        var cnt = 0

        for (r in grid.indices) {
            for (c in grid[r].indices) {
                cnt += grid.squares(r, c, checkDiagonal)
            }
        }

        return cnt
    }

    fun part1(grid: List<String>): Int = countOfAllSquares(grid)

    fun part2(grid: List<String>): Int = countOfAllSquares(grid, true)

    val testInput = readInput("Day03_test2")
    part1(testInput).println()
    part2(testInput).println()

    val input = readInput("Day03")
    part1(input).println()
    part2(input).println()
}
