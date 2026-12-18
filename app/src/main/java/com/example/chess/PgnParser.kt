package com.example.chess

data class PgnGame(
    val event: String,
    val whiteName: String,
    val blackName: String,
    val result: String,
    val moves: List<PlayedMove>,
    val cleanPgn: String
)

object PgnParser {

    private val TAG_REGEX = Regex("""\[(\w+)\s+"([^"]*)"\]""")

    fun parse(rawPgn: String): Result<PgnGame> {
        return try {
            val tags = mutableMapOf<String, String>()
            for (match in TAG_REGEX.findAll(rawPgn)) {
                tags[match.groupValues[1]] = match.groupValues[2]
            }

            // Strip tags, brace comments, semicolon comments, and NAGs
            var body = TAG_REGEX.replace(rawPgn, " ")
            body = body.replace(Regex("""\{[^}]*\}"""), " ")
            body = body.replace(Regex(""";[^\n]*"""), " ")
            body = body.replace(Regex("""\$\d+"""), " ")

            // Remove nested parentheses variations iteratively
            while (body.contains('(')) {
                val next = body.replace(Regex("""\([^()]*\)"""), " ")
                if (next == body) break
                body = next
            }

            val tokens = body.trim().split(Regex("\\s+")).filter { token ->
                token.isNotBlank() &&
                    !token.matches(Regex("""^\d+\.+$""")) &&
                    token !in setOf("1-0", "0-1", "1/2-1/2", "*")
            }

            var pos = ChessEngine.initialPosition()
            val played = mutableListOf<PlayedMove>()
            val cleanTokens = mutableListOf<String>()

            for ((idx, rawToken) in tokens.withIndex()) {
                val token = rawToken.replace(Regex("""^\d+\.+"""), "")
                if (token.isBlank() || token in setOf("1-0", "0-1", "1/2-1/2", "*")) continue

                val move = ChessEngine.parseSan(pos, token)
                    ?: return Result.failure(IllegalArgumentException("Movimiento inválido o ilegal en PGN: '$token' (jugada ${idx / 2 + 1})"))

                val san = ChessEngine.toSan(pos, move)
                val fenBefore = ChessEngine.toFen(pos)
                pos = ChessEngine.makeMove(pos, move)
                val fenAfter = ChessEngine.toFen(pos)
                val evalAfter = ChessEngine.evaluateStatic(pos)

                played.add(
                    PlayedMove(
                        ply = idx + 1,
                        san = san,
                        move = move,
                        fenBefore = fenBefore,
                        fenAfter = fenAfter,
                        evalCpAfter = evalAfter
                    )
                )
                if (idx % 2 == 0) {
                    cleanTokens.add("${idx / 2 + 1}. $san")
                } else {
                    cleanTokens.add(san)
                }
            }

            if (played.isEmpty()) {
                return Result.failure(IllegalArgumentException("No se encontraron jugadas válidas en el PGN."))
            }

            Result.success(
                PgnGame(
                    event = tags["Event"]?.takeIf { it.isNotBlank() } ?: "Partida Analizada",
                    whiteName = tags["White"]?.takeIf { it.isNotBlank() } ?: "Blancas",
                    blackName = tags["Black"]?.takeIf { it.isNotBlank() } ?: "Negras",
                    result = tags["Result"]?.takeIf { it.isNotBlank() } ?: "*",
                    moves = played,
                    cleanPgn = cleanTokens.joinToString(" ")
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun formatMoveList(moves: List<PlayedMove>): String {
        val sb = StringBuilder()
        for (i in moves.indices) {
            if (i % 2 == 0) {
                if (i > 0) sb.append(' ')
                sb.append("${i / 2 + 1}. ")
            } else {
                sb.append(' ')
            }
            sb.append(moves[i].san)
        }
        return sb.toString()
    }
}
