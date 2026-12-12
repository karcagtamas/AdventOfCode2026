private data class RoomDef(
    val recursiveGrid: Array<CharArray>,
    val mundaneGrid: Array<CharArray>
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as RoomDef

        if (!recursiveGrid.contentDeepEquals(other.recursiveGrid)) return false
        if (!mundaneGrid.contentDeepEquals(other.mundaneGrid)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = recursiveGrid.contentDeepHashCode()
        result = 31 * result + mundaneGrid.contentDeepHashCode()
        return result
    }
}

fun main() {

    fun List<String>.rooms(): Map<Char, RoomDef> {
        val rooms = mutableMapOf<Char, RoomDef>()
        var i = 0
        while (i < this.size) {
            val line = this[i].trim()
            if (line.startsWith("Room \"")) {
                val name = line[6]
                i++
                while (i < this.size && this[i].isBlank()) i++

                val rec = mutableListOf<CharArray>()
                while (i < this.size && this[i].isNotBlank()) {
                    rec.add(this[i].trim().toCharArray())
                    i++
                }

                while (i < this.size && this[i].isBlank()) i++

                val mun = mutableListOf<CharArray>()
                while (i < this.size && this[i].isNotBlank()) {
                    mun.add(this[i].trim().toCharArray())
                    i++
                }

                rooms[name] = RoomDef(rec.toTypedArray(), mun.toTypedArray())
            } else {
                i++
            }
        }
        return rooms
    }

    fun solve(lines: List<String>, expansions: Int): Long {
        val dr = intArrayOf(-1, 0, 1, 0)
        val dc = intArrayOf(0, 1, 0, -1)

        val roomMap = lines.rooms()
        val roomChars = roomMap.keys.toList()
        val charToId = IntArray(128) { -1 }
        roomChars.forEachIndexed { idx, ch -> charToId[ch.code] = idx }
        val numTypes = roomChars.size

        val bSize = roomMap.values.first().recursiveGrid.size
        val mSize = roomMap.values.first().mundaneGrid.size
        val inf = Long.MAX_VALUE / 4

        val recTable = Array(numTypes) { id ->
            val grid = roomMap[roomChars[id]]!!.recursiveGrid
            IntArray(bSize * bSize) { idx ->
                charToId[grid[idx / bSize][idx % bSize].code]
            }
        }

        var portSides = Array(numTypes) { IntArray(0) }
        var portOffsets = Array(numTypes) { LongArray(0) }
        var distMatrix = Array(numTypes) { Array(0) { LongArray(0) } }
        var maxStepCost = 0L

        // Level 0: Mundane rooms
        for (id in 0 until numTypes) {
            val mun = roomMap[roomChars[id]]!!.mundaneGrid
            val ports = Array(4) { -1 to -1 }
            for (k in 0 until mSize) {
                if (mun[0][k] == '.') ports[0] = 0 to k
                if (mun[k][mSize - 1] == '.') ports[1] = k to (mSize - 1)
                if (mun[mSize - 1][k] == '.') ports[2] = (mSize - 1) to k
                if (mun[k][0] == '.') ports[3] = k to 0
            }

            val rawD = Array(4) { s ->
                val (sr, sc) = ports[s]
                val d = Array(mSize) { LongArray(mSize) { inf } }
                val q = java.util.ArrayDeque<Pair<Int, Int>>()
                d[sr][sc] = 0L
                q.add(sr to sc)
                while (q.isNotEmpty()) {
                    val (r, c) = q.removeFirst()
                    for (dir in 0..3) {
                        val nr = r + dr[dir]
                        val nc = c + dc[dir]
                        if (nr in 0 until mSize && nc in 0 until mSize &&
                            mun[nr][nc] == '.' && d[nr][nc] == inf
                        ) {
                            d[nr][nc] = d[r][c] + 1L
                            q.add(nr to nc)
                        }
                    }
                }
                LongArray(4) { e ->
                    val distVal = d[ports[e].first][ports[e].second]
                    if (distVal < inf && distVal + 1L > maxStepCost) {
                        maxStepCost = distVal + 1L
                    }
                    distVal
                }
            }

            val activeSides = (0..3).filter { s -> (0..3).any { e -> e != s && rawD[s][e] < inf } }
            portSides[id] = activeSides.toIntArray()
            portOffsets[id] = LongArray(activeSides.size) { 0L }
            distMatrix[id] = Array(activeSides.size) { i ->
                LongArray(activeSides.size) { j -> rawD[activeSides[i]][activeSides[j]] }
            }
        }

        var subSpan = 1L
        val totalLevels = expansions + 1

        repeat(totalLevels) {
            val nextPortSides = Array(numTypes) { IntArray(0) }
            val nextPortOffsets = Array(numTypes) { LongArray(0) }
            val nextDistMatrix = Array(numTypes) { Array(0) { LongArray(0) } }

            for (typeId in 0 until numTypes) {
                val subGrid = recTable[typeId]
                val blockNodeStart = IntArray(bSize * bSize + 1)
                for (b in 0 until bSize * bSize) {
                    blockNodeStart[b + 1] = blockNodeStart[b] + portSides[subGrid[b]].size
                }
                val numNodes = blockNodeStart[bSize * bSize]

                data class PortKey(val block: Int, val side: Int, val offset: Long)

                val nodeLookup = HashMap<PortKey, Int>(numNodes * 2)

                val outerNodesList = mutableListOf<Int>()
                val outerSidesList = mutableListOf<Int>()
                val outerOffsetsList = mutableListOf<Long>()

                for (br in 0 until bSize) {
                    for (bc in 0 until bSize) {
                        val b = br * bSize + bc
                        val subType = subGrid[b]
                        val sides = portSides[subType]
                        val offs = portOffsets[subType]
                        val base = blockNodeStart[b]

                        for (p in sides.indices) {
                            val side = sides[p]
                            val off = offs[p]
                            val nodeId = base + p
                            nodeLookup[PortKey(b, side, off)] = nodeId

                            val macroOff = when (side) {
                                0 if br == 0 -> bc * subSpan + off
                                1 if bc == bSize - 1 -> br * subSpan + off
                                2 if br == bSize - 1 -> bc * subSpan + off
                                3 if bc == 0 -> br * subSpan + off
                                else -> -1L
                            }
                            if (macroOff >= 0L) {
                                outerNodesList.add(nodeId)
                                outerSidesList.add(side)
                                outerOffsetsList.add(macroOff)
                            }
                        }
                    }
                }

                val crossNeighbor = IntArray(numNodes) { -1 }
                val nodeBlock = IntArray(numNodes)
                val nodeLocalIdx = IntArray(numNodes)

                for (br in 0 until bSize) {
                    for (bc in 0 until bSize) {
                        val b = br * bSize + bc
                        val subType = subGrid[b]
                        val sides = portSides[subType]
                        val offs = portOffsets[subType]
                        val base = blockNodeStart[b]

                        for (p in sides.indices) {
                            val u = base + p
                            nodeBlock[u] = b
                            nodeLocalIdx[u] = p

                            val side = sides[p]
                            val off = offs[p]
                            val nbr = br + dr[side]
                            val nbc = bc + dc[side]
                            if (nbr in 0 until bSize && nbc in 0 until bSize) {
                                val nb = nbr * bSize + nbc
                                val oppSide = (side + 2) and 3
                                crossNeighbor[u] = nodeLookup[PortKey(nb, oppSide, off)] ?: -1
                            }
                        }
                    }
                }

                val outerNodes = outerNodesList.toIntArray()
                val numOuter = outerNodes.size
                val rawOuterD = Array(numOuter) { LongArray(numOuter) { inf } }

                val dist = LongArray(numNodes)
                var heapD = LongArray(numNodes * 2 + 16)
                var heapU = IntArray(numNodes * 2 + 16)

                for (sOut in 0 until numOuter) {
                    dist.fill(inf)
                    val startNode = outerNodes[sOut]
                    dist[startNode] = 0L

                    var hSize = 1
                    heapD[0] = 0L
                    heapU[0] = startNode

                    while (hSize > 0) {
                        val d = heapD[0]
                        val u = heapU[0]
                        hSize--
                        if (hSize > 0) {
                            val ld = heapD[hSize]
                            val lu = heapU[hSize]
                            var idx = 0
                            while (true) {
                                var child = (idx shl 1) + 1
                                if (child >= hSize) break
                                if (child + 1 < hSize && heapD[child + 1] < heapD[child]) child++
                                if (ld <= heapD[child]) break
                                heapD[idx] = heapD[child]
                                heapU[idx] = heapU[child]
                                idx = child
                            }
                            heapD[idx] = ld
                            heapU[idx] = lu
                        }

                        if (d > dist[u]) continue

                        val vCross = crossNeighbor[u]
                        if (vCross != -1 && d + 1L < dist[vCross]) {
                            val nd = d + 1L
                            dist[vCross] = nd
                            if (hSize == heapD.size) {
                                heapD = heapD.copyOf(heapD.size shl 1)
                                heapU = heapU.copyOf(heapU.size shl 1)
                            }
                            var idx = hSize++
                            while (idx > 0) {
                                val p = (idx - 1) ushr 1
                                if (heapD[p] <= nd) break
                                heapD[idx] = heapD[p]
                                heapU[idx] = heapU[p]
                                idx = p
                            }
                            heapD[idx] = nd
                            heapU[idx] = vCross
                        }

                        val b = nodeBlock[u]
                        val subRow = distMatrix[subGrid[b]][nodeLocalIdx[u]]
                        val base = blockNodeStart[b]
                        for (vLocal in subRow.indices) {
                            val w = subRow[vLocal]
                            if (w < inf) {
                                val v = base + vLocal
                                val nd = d + w
                                if (nd < dist[v]) {
                                    dist[v] = nd
                                    if (hSize == heapD.size) {
                                        heapD = heapD.copyOf(heapD.size shl 1)
                                        heapU = heapU.copyOf(heapU.size shl 1)
                                    }
                                    var idx = hSize++
                                    while (idx > 0) {
                                        val p = (idx - 1) ushr 1
                                        if (heapD[p] <= nd) break
                                        heapD[idx] = heapD[p]
                                        heapU[idx] = heapU[p]
                                        idx = p
                                    }
                                    heapD[idx] = nd
                                    heapU[idx] = v
                                }
                            }
                        }
                    }

                    for (eOut in 0 until numOuter) {
                        rawOuterD[sOut][eOut] = dist[outerNodes[eOut]]
                    }
                }

                val connected = (0 until numOuter).filter { i ->
                    (0 until numOuter).any { j -> i != j && rawOuterD[i][j] < inf }
                }

                val keep = connected.filter { j ->
                    val sideJ = outerSidesList[j]
                    val offJ = outerOffsetsList[j]
                    val dominated = connected.any { k ->
                        k != j && outerSidesList[k] == sideJ && run {
                            val penalty = kotlin.math.abs(offJ - outerOffsetsList[k]) * maxStepCost
                            connected.all { i ->
                                rawOuterD[i][k] < inf && rawOuterD[i][k] + penalty <= rawOuterD[i][j]
                            }
                        }
                    }
                    !dominated
                }
                nextPortSides[typeId] = IntArray(keep.size) { idx -> outerSidesList[keep[idx]] }
                nextPortOffsets[typeId] = LongArray(keep.size) { idx -> outerOffsetsList[keep[idx]] }
                nextDistMatrix[typeId] = Array(keep.size) { i ->
                    LongArray(keep.size) { j -> rawOuterD[keep[i]][keep[j]] }
                }
            }
            portSides = nextPortSides
            portOffsets = nextPortOffsets
            distMatrix = nextDistMatrix
            subSpan *= bSize.toLong()
        }
        val rootId = charToId['T'.code]
        val rootSides = portSides[rootId]
        val rootD = distMatrix[rootId]
        var ans = inf
        for (i in rootSides.indices) {
            if (rootSides[i] != 3) continue
            for (j in rootSides.indices) {
                if (rootSides[j] != 1) continue
                if (rootD[i][j] < ans) ans = rootD[i][j]
            }
        }
        return ans
    }

    fun part1(lines: List<String>): Long {
        return solve(lines, expansions = 8)
    }

    fun part2(lines: List<String>): Long {
        return 0L
    }

    val testInput = readInput("Day12_test")
    part1(testInput).println()
    part2(testInput).println()

    val input = readInput("Day12")
    part1(input).println()
    part2(input).println()
}