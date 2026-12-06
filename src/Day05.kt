import Command

private sealed class Command {
    data class Append(val n: Int) : Command()

    data class Multiply(val n: Int) : Command()

    data class Divide(val n: Int) : Command()

    data class Convert(val a: Int, val b: Int) : Command()

    data object ToggleOctal : Command()

    data object Backspace : Command()
}

fun main() {

    fun String.parse(): List<Command> {
        return this.split(" ")
            .map {
                val main = it.replace("[", "").replace("]", "")

                when {
                    main == "bksp" -> Command.Backspace
                    main == "oct" -> Command.ToggleOctal
                    main.contains("->") -> {
                        val elements = main.split("->")
                        Command.Convert(elements[0].toInt(), elements[1].toInt())
                    }

                    main.startsWith("/") -> Command.Divide(main.substring(1).toInt())
                    main.startsWith("*") -> Command.Multiply(main.substring(1).toInt())
                    else -> Command.Append(main.toInt())
                }
            }
    }

    fun Int.applyCommand(command: Command): Int {
        return when (command) {
            is Command.Append -> this * 10 + command.n
            Command.Backspace -> this / 10
            is Command.Convert -> this.toString().replace(command.a.toString(), command.b.toString()).toInt()
            is Command.Divide -> this / command.n
            is Command.Multiply -> this * command.n
            Command.ToggleOctal -> this.toString(8).toInt()
        }
    }

    fun List<Command>.calculate(): Int {
        var value = 0

        this.forEach { command ->
            value = value.applyCommand(command)
        }

        return value
    }


    fun part1(commands: List<Command>): Int {
        val values = mutableSetOf(0)

        for (i in commands) {
            for (j in commands) {
                for (k in commands) {
                    values.add(listOf(i, j, k).calculate())
                }
            }
        }

        return values.sum()
    }

    fun part2(commands: List<Command>): Long {
        val visited = mutableSetOf(0)
        val queue = ArrayDeque<Int>()
        queue.add(0)

        while (queue.isNotEmpty()) {
            val curr = queue.removeFirst()

            for (command in commands) {
                val next = curr.applyCommand(command)

                if (next in 0..9999 && visited.add(next)) {
                    queue.add(next)
                }
            }
        }

        return visited.sumOf { it.toLong() }
    }

    val testInput = readInput("Day05_test").first().parse()
    part1(testInput).println()
    part2(testInput).println()

    val input = readInput("Day05").first().parse()
    part1(input).println()
    part2(input).println()
}