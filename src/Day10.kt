import java.util.PriorityQueue

private data class RegionPoint(val r: Int, val c: Int) {
    operator fun plus(other: RegionPoint) = RegionPoint(r + other.r, c + other.c)
}

fun main() {

    val directions = listOf(
        RegionPoint(-1, 0),
        RegionPoint(1, 0),
        RegionPoint(0, -1),
        RegionPoint(0, 1)
    )

    fun List<String>.regions(): List<List<String>> {
        val regions = mutableListOf<List<String>>()
        val current = mutableListOf<String>()

        for (line in this) {
            if (line.isBlank()) {
                if (current.isNotEmpty()) {
                    regions.add(current.toList())
                    current.clear()
                }
            } else {
                current.add(line)
            }
        }
        if (current.isNotEmpty()) {
            regions.add(current.toList())
        }

        return regions
    }

    fun bfsDistances(grid: List<String>, start: RegionPoint, shelters: List<RegionPoint>): IntArray {
        val rows = grid.size
        val cols = grid[0].length
        val dist = Array(rows) { IntArray(cols) { -1 } }
        val queue = ArrayDeque<RegionPoint>()

        dist[start.r][start.c] = 0
        queue.add(start)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (dir in directions) {
                val next = current + dir
                if (next.r in 0 until rows && next.c in 0 until cols && grid[next.r][next.c] != '#' && dist[next.r][next.c] == -1) {
                    dist[next.r][next.c] = dist[current.r][current.c] + 1
                    queue.add(next)
                }
            }
        }

        val inf = 1_000_000_000
        return IntArray(shelters.size) { i ->
            val shelter = shelters[i]
            if (dist[shelter.r][shelter.c] == -1) inf else dist[shelter.r][shelter.c]
        }
    }

    fun minAssignmentCost(cost: Array<IntArray>): Long {
        val n = cost.size
        val m = cost[0].size
        val u = IntArray(n + 1)
        val v = IntArray(m + 1)
        val p = IntArray(m + 1)
        val way = IntArray(m + 1)
        val inf = 1_000_000_000

        for (i in 1..n) {
            p[0] = i
            var j0 = 0
            val minv = IntArray(m + 1) { inf }
            val used = BooleanArray(m + 1)

            do {
                used[j0] = true
                val i0 = p[j0]
                var delta = inf
                var j1 = 0

                for (j in 1..m) {
                    if (!used[j]) {
                        val cur = cost[i0 - 1][j - 1] - u[i0] - v[j]
                        if (cur < minv[j]) {
                            minv[j] = cur
                            way[j] = j0
                        }
                        if (minv[j] < delta) {
                            delta = minv[j]
                            j1 = j
                        }
                    }
                }

                for (j in 0..m) {
                    if (used[j]) {
                        u[p[j]] += delta
                        v[j] -= delta
                    } else {
                        minv[j] -= delta
                    }
                }
                j0 = j1
            } while (p[j0] != 0)

            do {
                val j1 = way[j0]
                p[j0] = p[j1]
                j0 = j1
            } while (j0 != 0)
        }

        return -v[0].toLong()
    }

    fun solveRegionPart1(region: List<String>): Long {
        val robots = mutableListOf<RegionPoint>()
        val shelters = mutableListOf<RegionPoint>()

        for (r in region.indices) {
            for (c in region[r].indices) {
                when (region[r][c]) {
                    '@' -> robots.add(RegionPoint(r, c))
                    'S' -> shelters.add(RegionPoint(r, c))
                }
            }
        }

        val costMatrix = Array(robots.size) { i ->
            bfsDistances(region, robots[i], shelters)
        }

        return minAssignmentCost(costMatrix)
    }

    fun solveRegionPart2(region: List<String>): Long {
        val rows = region.size
        val cols = region[0].length
        val initialRobots = mutableListOf<RegionPoint>()
        val shelters = mutableListOf<RegionPoint>()

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                when (region[r][c]) {
                    '@' -> initialRobots.add(RegionPoint(r, c))
                    'S' -> shelters.add(RegionPoint(r, c))
                }
            }
        }

        val shelterSet = shelters.toSet()

        val minDistToShelter = Array(rows) { IntArray(cols) { Int.MAX_VALUE } }
        val bfsQueue = ArrayDeque<RegionPoint>()
        for (s in shelters) {
            minDistToShelter[s.r][s.c] = 0
            bfsQueue.add(s)
        }
        while (bfsQueue.isNotEmpty()) {
            val curr = bfsQueue.removeFirst()
            for (dir in directions) {
                val next = curr + dir
                if (next.r in 0 until rows && next.c in 0 until cols &&
                    region[next.r][next.c] != '#' && minDistToShelter[next.r][next.c] == Int.MAX_VALUE
                ) {
                    minDistToShelter[next.r][next.c] = minDistToShelter[curr.r][curr.c] + 1
                    bfsQueue.add(next)
                }
            }
        }

        fun heuristic(state: List<RegionPoint>): Int {
            return state.maxOf { p -> minDistToShelter[p.r][p.c] }
        }

        fun step(state: List<RegionPoint>, dir: RegionPoint): List<RegionPoint> {
            val k = state.size
            val targets = Array(k) { i -> state[i] + dir }
            val canMove = BooleanArray(k) { i ->
                val t = targets[i]
                t.r in 0 until rows && t.c in 0 until cols && region[t.r][t.c] != '#'
            }

            var changed = true
            while (changed) {
                changed = false
                val stationary = HashSet<RegionPoint>()
                for (i in 0 until k) {
                    if (!canMove[i]) stationary.add(state[i])
                }
                for (i in 0 until k) {
                    if (canMove[i] && targets[i] in stationary) {
                        canMove[i] = false
                        changed = true
                    }
                }
            }

            return List(k) { i -> if (canMove[i]) targets[i] else state[i] }
        }

        data class Node(val state: List<RegionPoint>, val g: Int, val f: Int)

        val openSet = PriorityQueue<Node>(compareBy { it.f })
        val bestG = HashMap<List<RegionPoint>, Int>()

        val startState = initialRobots.toList()
        bestG[startState] = 0
        openSet.add(Node(startState, 0, heuristic(startState)))

        while (openSet.isNotEmpty()) {
            val (currState, g, _) = openSet.poll()

            if (g > (bestG[currState] ?: Int.MAX_VALUE)) continue

            if (currState.all { it in shelterSet }) {
                return g.toLong()
            }

            for (dir in directions) {
                val nextState = step(currState, dir)
                val nextG = g + 1
                if (nextG < (bestG[nextState] ?: Int.MAX_VALUE)) {
                    bestG[nextState] = nextG
                    openSet.add(Node(nextState, nextG, nextG + heuristic(nextState)))
                }
            }
        }

        error("No valid broadcast sequence found for region")
    }

    fun part1(lines: List<String>): Long {
        return lines.regions()
            .map(::solveRegionPart1)
            .reduce(Long::times)
    }

    fun part2(lines: List<String>): Long {
        return lines.regions()
            .map(::solveRegionPart2)
            .reduce(Long::times)
    }

    val testInput = readInput("Day10_test")
    part1(testInput).println()
    part2(testInput).println()

    val input = readInput("Day10")
    part1(input).println()
    part2(input).println()
}