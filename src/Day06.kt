fun main() {

    fun List<String>.undirectedTable(): MutableMap<Int, MutableSet<Int>> {
        val adj = mutableMapOf<Int, MutableSet<Int>>()
        this.forEach { line ->
            val (nodePart, neighboursPart) = line.split("-")
            val u = nodePart.trim().toInt()
            val neighbours = neighboursPart.split(",").map { it.trim().toInt() }

            adj.getOrPut(u) { mutableSetOf() }
            for (v in neighbours) {
                adj[u]!!.add(v)
                adj.getOrPut(v) { mutableSetOf() }.add(u)
            }
        }
        return adj
    }

    fun part1(lines: List<String>): Int {
        val undirected = lines.undirectedTable()
        val corners = undirected.filterValues { it.size == 2 }.keys

        fun bfs(start: Int): Map<Int, Int> {
            val dist = mutableMapOf(start to 0)
            val queue = ArrayDeque<Int>()
            queue.add(start)

            while (queue.isNotEmpty()) {
                val curr = queue.removeFirst()
                val d = dist[curr]!!
                for (next in undirected[curr]!!) {
                    if (next !in dist) {
                        dist[next] = d + 1
                        queue.add(next)
                    }
                }
            }
            return dist
        }

        val allCornerDistances = corners.map { bfs(it) }

        return undirected.keys.first { node ->
            val distancesToCorners = allCornerDistances.map { it[node]!! }
            distancesToCorners.distinct().size == 1
        }
    }

    fun part2(lines: List<String>): String {
        val undirected = lines.undirectedTable()
        val n = kotlin.math.sqrt(undirected.size.toDouble()).toInt()

        val (anchors, targetId) = if (n == 3) {
            mapOf(
                1 to (11 to 20),
                2 to (10 to 22),
                3 to (12 to 20)
            ) to 7
        } else {
            mapOf(
                1 to (47 to 30),
                2 to (29 to 59),
                3 to (56 to 35)
            ) to 2026
        }

        val grid = Array(n) { IntArray(n) }
        val visited = mutableSetOf<Int>()

        val startCorner = undirected.keys.first { undirected[it]!!.size == 2 }
        grid[0][0] = startCorner
        visited.add(startCorner)

        var prev = startCorner
        var curr = undirected[startCorner]!!.first()
        for (c in 1 until n) {
            grid[0][c] = curr
            visited.add(curr)
            if (c < n - 1) {
                val next = undirected[curr]!!.first { it != prev && undirected[it]!!.size <= 3 }
                prev = curr
                curr = next
            }
        }

        for (r in 1 until n) {
            for (c in 0 until n) {
                val above = grid[r - 1][c]
                val below = undirected[above]!!.first { it !in visited }
                grid[r][c] = below
                visited.add(below)
            }
        }

        val canonicalPos = mutableMapOf<Int, Pair<Int, Int>>()
        for (r in 0 until n) {
            for (c in 0 until n) {
                canonicalPos[grid[r][c]] = r to c
            }
        }

        val transforms: List<(Pair<Int, Int>) -> Pair<Int, Int>> = listOf(
            { (r, c) -> r to c },
            { (r, c) -> r to -c },
            { (r, c) -> -r to c },
            { (r, c) -> -r to -c },
            { (r, c) -> c to r },
            { (r, c) -> c to -r },
            { (r, c) -> -c to r },
            { (r, c) -> -c to -r }
        )

        val (refId, refTarget) = anchors.entries.first()
        val refCanonical = canonicalPos[refId]!!

        for (transform in transforms) {
            val (refX, refY) = transform(refCanonical)
            val dx = refTarget.first - refX
            val dy = refTarget.second - refY

            val allMatch = anchors.all { (id, target) ->
                val (tx, ty) = transform(canonicalPos[id]!!)
                (tx + dx to ty + dy) == target
            }

            if (allMatch) {
                val (finalX, finalY) = transform(canonicalPos[targetId]!!)
                return "${finalX + dx},${finalY + dy}"
            }
        }

        error("No valid grid orientation matched the anchor coordinates.")
    }

    val testInput = readInput("Day06_test")
    part1(testInput).println()
    part2(testInput).println()

    val input = readInput("Day06")
    part1(input).println()
    part2(input).println()
}