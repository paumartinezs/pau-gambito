package com.example.chess

import kotlin.random.Random

object ChessBotEngine {

    private const val INF = 1_000_000
    private const val MATE_SCORE = 100_000

    private val OPENING_BOOK: Map<String, List<String>> = mapOf(
        "" to listOf("e4", "d4", "c4", "Nf3"),
        "e4" to listOf("e5", "c5", "e6", "c6"),
        "d4" to listOf("d5", "Nf6", "e6"),
        "e4 e5" to listOf("Nf3", "Bc4"),
        "e4 e5 Nf3" to listOf("Nc6", "Nf6"),
        "e4 e5 Nf3 Nc6" to listOf("Bb5", "Bc4", "d4"),
        "e4 e5 Nf3 Nc6 Bc4" to listOf("Bc5", "Nf6"),
        "e4 e5 Nf3 Nc6 Bb5" to listOf("a6", "Nf6"),
        "e4 c5" to listOf("Nf3", "c3"),
        "e4 c5 Nf3" to listOf("d6", "Nc6", "e6"),
        "d4 d5" to listOf("c4", "Bf4"),
        "d4 d5 c4" to listOf("e6", "c6"),
        "d4 Nf6" to listOf("c4", "Bf4"),
        "d4 Nf6 c4" to listOf("g6", "e6")
    )

    fun chooseMove(
        pos: ChessPosition,
        targetElo: Int,
        moveHistorySan: List<String> = emptyList()
    ): ChessMove? {
        val legal = ChessEngine.legalMoves(pos)
        if (legal.isEmpty()) return null

        // Use opening book for intermediate and master bots
        if (targetElo >= 1150) {
            val key = moveHistorySan.joinToString(" ")
            val bookReplies = OPENING_BOOK[key]
            if (!bookReplies.isNullOrEmpty()) {
                val chosenSan = bookReplies.random()
                ChessEngine.parseSan(pos, chosenSan)?.let { return it }
            }
        }

        val depth = when {
            targetElo < 600 -> 1
            targetElo < 1000 -> 1
            targetElo < 1350 -> 2
            targetElo < 1700 -> 2
            else -> 3
        }

        val ordered = orderMoves(pos, legal)
        val scored = ordered.map { move ->
            val next = ChessEngine.makeMove(pos, move)
            val scoreForSide = -negamax(
                pos = next,
                depth = depth - 1,
                alpha = -INF,
                beta = INF,
                quiescenceDepth = if (targetElo >= 1700) 2 else 0
            )
            move to scoreForSide
        }.sortedByDescending { it.second }

        return when {
            targetElo <= 500 -> {
                // Beginner bot: occasional blunders, picks from top 60% or completely random 35% of the time
                if (Random.nextFloat() < 0.35f) {
                    legal.random()
                } else {
                    val poolSize = (scored.size / 2).coerceAtLeast(1)
                    scored.take(poolSize).random().first
                }
            }
            targetElo <= 900 -> {
                // Park player: sees 1-move captures most of the time, mixes top 3 moves
                if (Random.nextFloat() < 0.22f) {
                    scored.take(4.coerceAtMost(scored.size)).random().first
                } else {
                    scored.take(2.coerceAtMost(scored.size)).random().first
                }
            }
            targetElo <= 1300 -> {
                // Club tactician: usually picks best or 2nd best
                if (Random.nextFloat() < 0.15f && scored.size > 1) {
                    scored[1].first
                } else {
                    scored.first().first
                }
            }
            else -> {
                // Strong club / expert / master: plays strongest evaluated move (ties broken slightly)
                val bestScore = scored.first().second
                val nearBest = scored.filter { it.second >= bestScore - 8 }
                nearBest.random().first
            }
        }
    }

    private fun negamax(
        pos: ChessPosition,
        depth: Int,
        alpha: Int,
        beta: Int,
        quiescenceDepth: Int
    ): Int {
        val legal = ChessEngine.legalMoves(pos)
        if (legal.isEmpty()) {
            return if (ChessEngine.isInCheck(pos, pos.turn)) {
                -MATE_SCORE - depth
            } else {
                0
            }
        }
        if (pos.halfMoveClock >= 100 || ChessEngine.isInsufficientMaterial(pos)) {
            return 0
        }
        if (depth <= 0) {
            return if (quiescenceDepth > 0) {
                quiescence(pos, alpha, beta, quiescenceDepth)
            } else {
                evalForTurn(pos)
            }
        }

        var localAlpha = alpha
        var best = -INF
        val ordered = orderMoves(pos, legal)
        for (move in ordered) {
            val next = ChessEngine.makeMove(pos, move)
            val score = -negamax(next, depth - 1, -beta, -localAlpha, quiescenceDepth)
            if (score > best) best = score
            if (score > localAlpha) localAlpha = score
            if (localAlpha >= beta) break
        }
        return best
    }

    private fun quiescence(pos: ChessPosition, alpha: Int, beta: Int, qDepth: Int): Int {
        val standPat = evalForTurn(pos)
        if (qDepth <= 0) return standPat
        var localAlpha = alpha
        if (standPat >= beta) return beta
        if (localAlpha < standPat) localAlpha = standPat

        val captures = ChessEngine.legalMoves(pos).filter {
            pos.pieceAt(it.to) != null || it.promotion != null
        }
        for (move in orderMoves(pos, captures)) {
            val next = ChessEngine.makeMove(pos, move)
            val score = -quiescence(next, -beta, -localAlpha, qDepth - 1)
            if (score >= beta) return beta
            if (score > localAlpha) localAlpha = score
        }
        return localAlpha
    }

    private fun evalForTurn(pos: ChessPosition): Int {
        val whiteScore = ChessEngine.evaluateStatic(pos)
        return if (pos.turn == PieceColor.WHITE) whiteScore else -whiteScore
    }

    private fun orderMoves(pos: ChessPosition, moves: List<ChessMove>): List<ChessMove> {
        return moves.sortedByDescending { move ->
            var score = 0
            val victim = pos.pieceAt(move.to)
            val attacker = pos.pieceAt(move.from)
            if (victim != null && attacker != null) {
                score += 10 * victim.type.valueCp - attacker.type.valueCp
            }
            if (move.promotion != null) {
                score += move.promotion.valueCp
            }
            if (move.isCastling) {
                score += 60
            }
            score
        }
    }
}
