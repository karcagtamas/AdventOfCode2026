private enum class Trace(
    val character: Char,
    val shapeDirs: Set<Int>,
    val baseTime: Long,
) {
    VerticalLine('|', setOf(0, 2), baseTime = 2L),
    HorizontalLine('-', setOf(1, 3), baseTime = 3L),
    LeftTopCorner('F', setOf(1, 2), baseTime = 5L),
    RightTopCorner('7', setOf(2, 3), baseTime = 7L),
    LeftBottomCorner('L', setOf(0, 1), baseTime = 11L),
    RightBottomCorner('J', setOf(0, 3), baseTime = 13L);

    companion object {
        private val byCharMap = entries.associateBy { it.character }

        fun byCharacter(c: Char): Trace = byCharMap[c]!!

        fun byCharacterOrNull(c: Char): Trace? = byCharMap[c]
    }
}

fun main() {

    val dr = intArrayOf(-1, 0, 1, 0)
    val dc = intArrayOf(0, 1, 0, -1)

    fun getValidTraces(grid: Array<CharArray>, r: Int, c: Int): List<Trace> {
        val rows = grid.size
        val cols = grid[0].size
        val mustConnect = mutableSetOf<Int>()
        val cannotConnect = mutableSetOf<Int>()

        for (dir in 0..3) {
            val nr = r + dr[dir]
            val nc = c + dc[dir]
            val oppDir = (dir + 2) % 4

            if (nr !in 0 until rows || nc !in 0 until cols || grid[nr][nc] == '#') {
                cannotConnect.add(dir)
            } else {
                val neighbourTrace = Trace.byCharacterOrNull(grid[nr][nc])
                if (neighbourTrace != null) {
                    if (oppDir in neighbourTrace.shapeDirs) {
                        mustConnect.add(dir)
                    } else {
                        cannotConnect.add(dir)
                    }
                }
            }
        }

        return Trace.entries.filter { trace ->
            mustConnect.all { it in trace.shapeDirs } && cannotConnect.none { it in trace.shapeDirs }
        }
    }

    fun propagate(grid: Array<CharArray>): Boolean {
        val rows = grid.size
        val cols = grid[0].size
        var changed = true

        while (changed) {
            changed = false
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val ch = grid[r][c]
                    if (ch == '#') continue

                    val validTraces = getValidTraces(grid, r, c)
                    val currentTrace = Trace.byCharacterOrNull(ch)

                    if (currentTrace != null) {
                        if (currentTrace !in validTraces) return false
                    } else {
                        if (validTraces.isEmpty()) return false
                        if (validTraces.size == 1) {
                            grid[r][c] = validTraces.first().character
                            changed = true
                        }
                    }
                }
            }
        }
        return true
    }

    fun calculateScore(grid: Array<CharArray>): Long {
        var totalTime = 0L
        for (r in grid.indices) {
            for (c in grid[0].indices) {
                val trace = Trace.byCharacterOrNull(grid[r][c])
                if (trace != null) {
                    val positionFactor = 1L + r + (1000L * c)
                    totalTime += trace.baseTime * positionFactor
                }
            }
        }
        return totalTime
    }

    fun part1(lines: List<String>): Long {
        if (lines.isEmpty()) return 0L
        val grid = Array(lines.size) { r -> lines[r].toCharArray() }
        propagate(grid)
        return calculateScore(grid)
    }

    fun part2(lines: List<String>): Long {
        if (lines.isEmpty()) return 0L
        val rows = lines.size
        val cols = lines[0].length
        val initialGrid = Array(rows) { r -> lines[r].toCharArray() }

        val totalTrackTiles = initialGrid.sumOf { row -> row.count { it != '#' } }

        fun isValidLoopState(grid: Array<CharArray>, isComplete: Boolean): Boolean {
            val parent = IntArray(rows * cols) { it }
            val compSize = IntArray(rows * cols) { 1 }

            fun find(x: Int): Int {
                var curr = x
                while (parent[curr] != curr) {
                    parent[curr] = parent[parent[curr]]
                    curr = parent[curr]
                }
                return curr
            }

            var closedLoops = 0

            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val trace = Trace.byCharacterOrNull(grid[r][c]) ?: continue
                    val u = r * cols + c

                    for (dir in trace.shapeDirs) {
                        if (dir != 1 && dir != 2) continue

                        val nr = r + dr[dir]
                        val nc = c + dc[dir]
                        if (nr !in 0 until rows || nc !in 0 until cols || grid[nr][nc] == '#') return false

                        val neighborTrace = Trace.byCharacterOrNull(grid[nr][nc]) ?: continue
                        val oppDir = (dir + 2) % 4
                        if (oppDir !in neighborTrace.shapeDirs) return false

                        val v = nr * cols + nc
                        val rootU = find(u)
                        val rootV = find(v)

                        if (rootU == rootV) {
                            closedLoops++
                            if (compSize[rootU] < totalTrackTiles) return false
                        } else {
                            parent[rootV] = rootU
                            compSize[rootU] += compSize[rootV]
                        }
                    }
                }
            }

            return !isComplete || closedLoops == 1
        }

        fun solve(grid: Array<CharArray>): Array<CharArray>? {
            if (!propagate(grid)) return null

            var bestR = -1
            var bestC = -1
            var bestCandidates: List<Trace>? = null

            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    if (grid[r][c] == '.') {
                        val valid = getValidTraces(grid, r, c)
                        if (valid.isEmpty()) return null
                        if (bestCandidates == null || valid.size < bestCandidates.size) {
                            bestR = r
                            bestC = c
                            bestCandidates = valid
                        }
                    }
                }
            }

            if (bestCandidates == null) {
                return if (isValidLoopState(grid, isComplete = true)) grid else null
            }

            if (!isValidLoopState(grid, isComplete = false)) return null

            for (candidate in bestCandidates) {
                val nextGrid = Array(rows) { grid[it].copyOf() }
                nextGrid[bestR][bestC] = candidate.character
                val result = solve(nextGrid)
                if (result != null) return result
            }

            return null
        }

        val solvedGrid = solve(initialGrid) ?: error("No valid single-loop solution found")
        return calculateScore(solvedGrid)
    }

    val testInput = readInput("Day09_test2")
    part1(testInput).println()
    part2(testInput).println()

    val input = readInput("Day09")
    part1(input).println()
    part2(input).println()
}