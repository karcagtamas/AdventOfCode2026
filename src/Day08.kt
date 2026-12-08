import kotlin.math.sqrt

private data class PasswordData(
    val seed: String,
    val start: Long,
    val length: Int,
)

fun main() {

    fun List<String>.toPasswordData(): PasswordData {
        var seed = ""
        var start = 0L
        var length = 0

        this.take(3)
            .forEach {
                when {
                    it.startsWith("Seed") -> {
                        seed = it.substringAfter("Seed: ")
                    }

                    it.startsWith("Password start") -> {
                        start = it.substringAfter("Password start: ").toLong()
                    }

                    it.startsWith("Password length") -> {
                        length = it.substringAfter("Password length: ").toInt()
                    }
                }
            }

        return PasswordData(seed, start, length)
    }

    fun PasswordData.generatePassword(): String {
        val seedLength = seed.length.toLong()

        fun charAt(targetIndex: Long): Char {
            var idx = targetIndex
            while (idx >= seedLength) {
                val offset = idx - seedLength
                var n = ((sqrt((8.0 * offset + 1.0)) - 1.0) / 2.0).toLong()
                while (n * (n + 1) / 2 > offset) n--
                while ((n + 1) * (n + 2) / 2 <= offset) n++

                val prevLength = seedLength + n * (n + 1) / 2
                idx = prevLength + 2 * n - idx
            }

            return seed[idx.toInt()]
        }

        return buildString(length) {
            for (i in 0 until this@generatePassword.length) {
                append(charAt(start - 1 + i))
            }
        }
    }

    fun part1(passwordData: PasswordData): String {
        return passwordData.generatePassword()
    }

    fun part2(passwordData: PasswordData): String {
        return passwordData.copy(
            start = 100_000_000_000_000L + passwordData.start
        ).generatePassword()
    }

    val testInput = readInput("Day08_test").toPasswordData()
    part1(testInput).println()
    part2(testInput).println()

    val input = readInput("Day08").toPasswordData()
    part1(input).println()
    part2(input).println()
}