package com.example.chess

import kotlin.math.abs

object ChessEngine {

    const val INITIAL_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    fun initialPosition(): ChessPosition = fromFen(INITIAL_FEN)

    fun fromFen(fen: String): ChessPosition {
        val parts = fen.trim().split(Regex("\\s+"))
        val placement = parts.getOrNull(0) ?: return initialPosition()
        val board = arrayOfNulls<ChessPiece?>(64)

        val ranks = placement.split("/")
        for (fenRankIdx in ranks.indices) {
            val rank = 7 - fenRankIdx
            if (rank !in 0..7) continue
            var file = 0
            for (ch in ranks[fenRankIdx]) {
                if (ch.isDigit()) {
                    file += ch.digitToInt()
                } else {
                    val piece = ChessPiece.fromFenChar(ch)
                    if (piece != null && file in 0..7) {
                        board[rank * 8 + file] = piece
                    }
                    file++
                }
            }
        }

        val turn = if (parts.getOrNull(1) == "b") PieceColor.BLACK else PieceColor.WHITE
        val castling = parts.getOrNull(2) ?: "-"
        val epStr = parts.getOrNull(3) ?: "-"
        val halfMove = parts.getOrNull(4)?.toIntOrNull() ?: 0
        val fullMove = parts.getOrNull(5)?.toIntOrNull() ?: 1

        return ChessPosition(
            board = board,
            turn = turn,
            whiteKingSide = 'K' in castling,
            whiteQueenSide = 'Q' in castling,
            blackKingSide = 'k' in castling,
            blackQueenSide = 'q' in castling,
            enPassantSquare = if (epStr != "-") Square.fromAlgebraic(epStr) else null,
            halfMoveClock = halfMove,
            fullMoveNumber = fullMove
        )
    }

    fun toFen(pos: ChessPosition): String {
        val sb = StringBuilder()
        for (rank in 7 downTo 0) {
            var empty = 0
            for (file in 0..7) {
                val p = pos.pieceAt(rank, file)
                if (p == null) {
                    empty++
                } else {
                    if (empty > 0) {
                        sb.append(empty)
                        empty = 0
                    }
                    sb.append(p.toFenChar())
                }
            }
            if (empty > 0) sb.append(empty)
            if (rank > 0) sb.append('/')
        }
        sb.append(if (pos.turn == PieceColor.WHITE) " w " else " b ")
        val castling = buildString {
            if (pos.whiteKingSide) append('K')
            if (pos.whiteQueenSide) append('Q')
            if (pos.blackKingSide) append('k')
            if (pos.blackQueenSide) append('q')
        }
        sb.append(if (castling.isEmpty()) "-" else castling)
        sb.append(' ')
        sb.append(pos.enPassantSquare?.algebraic ?: "-")
        sb.append(' ')
        sb.append(pos.halfMoveClock)
        sb.append(' ')
        sb.append(pos.fullMoveNumber)
        return sb.toString()
    }

    fun findKing(pos: ChessPosition, color: PieceColor): Square? {
        for (i in 0 until 64) {
            val p = pos.board[i]
            if (p != null && p.color == color && p.type == PieceType.KING) {
                return Square.fromIndex(i)
            }
        }
        return null
    }

    fun isSquareAttacked(pos: ChessPosition, target: Square, byColor: PieceColor): Boolean {
        // Pawn attacks
        val pawnDir = if (byColor == PieceColor.WHITE) -1 else 1
        val pawnRank = target.rank + pawnDir
        if (pawnRank in 0..7) {
            for (df in intArrayOf(-1, 1)) {
                val pf = target.file + df
                if (pf in 0..7) {
                    val p = pos.pieceAt(pawnRank, pf)
                    if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
                }
            }
        }

        // Knight attacks
        for ((dr, df) in KNIGHT_OFFSETS) {
            val r = target.rank + dr
            val f = target.file + df
            if (r in 0..7 && f in 0..7) {
                val p = pos.pieceAt(r, f)
                if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) return true
            }
        }

        // King attacks
        for (dr in -1..1) {
            for (df in -1..1) {
                if (dr == 0 && df == 0) continue
                val r = target.rank + dr
                val f = target.file + df
                if (r in 0..7 && f in 0..7) {
                    val p = pos.pieceAt(r, f)
                    if (p != null && p.color == byColor && p.type == PieceType.KING) return true
                }
            }
        }

        // Rook / Queen orthogonal rays
        for ((dr, df) in ORTHOGONAL_DIRS) {
            var r = target.rank + dr
            var f = target.file + df
            while (r in 0..7 && f in 0..7) {
                val p = pos.pieceAt(r, f)
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                r += dr
                f += df
            }
        }

        // Bishop / Queen diagonal rays
        for ((dr, df) in DIAGONAL_DIRS) {
            var r = target.rank + dr
            var f = target.file + df
            while (r in 0..7 && f in 0..7) {
                val p = pos.pieceAt(r, f)
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                r += dr
                f += df
            }
        }

        return false
    }

    fun isInCheck(pos: ChessPosition, color: PieceColor): Boolean {
        val kingSq = findKing(pos, color) ?: return false
        return isSquareAttacked(pos, kingSq, color.opposite())
    }

    fun legalMoves(pos: ChessPosition): List<ChessMove> {
        val pseudo = generatePseudoLegalMoves(pos)
        return pseudo.filter { move ->
            val next = applyMoveUnchecked(pos, move)
            !isInCheck(next, pos.turn)
        }
    }

    fun legalMovesFrom(pos: ChessPosition, from: Square): List<ChessMove> {
        val p = pos.pieceAt(from) ?: return emptyList()
        if (p.color != pos.turn) return emptyList()
        return legalMoves(pos).filter { it.from == from }
    }

    fun makeMove(pos: ChessPosition, move: ChessMove): ChessPosition {
        return applyMoveUnchecked(pos, move)
    }

    private fun applyMoveUnchecked(pos: ChessPosition, move: ChessMove): ChessPosition {
        val newBoard = pos.board.copyOf()
        val moving = newBoard[move.from.index] ?: return pos
        val captured = newBoard[move.to.index]

        newBoard[move.from.index] = null
        val placedPiece = if (move.promotion != null) ChessPiece(moving.color, move.promotion) else moving
        newBoard[move.to.index] = placedPiece

        // En passant capture removes opponent pawn behind target square
        if (move.isEnPassant) {
            val capturedPawnRank = if (moving.color == PieceColor.WHITE) move.to.rank - 1 else move.to.rank + 1
            newBoard[capturedPawnRank * 8 + move.to.file] = null
        }

        // Castling moves the rook
        if (move.isCastling) {
            val rank = move.from.rank
            if (move.to.file == 6) {
                newBoard[rank * 8 + 5] = newBoard[rank * 8 + 7]
                newBoard[rank * 8 + 7] = null
            } else if (move.to.file == 2) {
                newBoard[rank * 8 + 3] = newBoard[rank * 8 + 0]
                newBoard[rank * 8 + 0] = null
            }
        }

        // Update castling rights
        var wKs = pos.whiteKingSide
        var wQs = pos.whiteQueenSide
        var bKs = pos.blackKingSide
        var bQs = pos.blackQueenSide

        if (moving.type == PieceType.KING) {
            if (moving.color == PieceColor.WHITE) {
                wKs = false; wQs = false
            } else {
                bKs = false; bQs = false
            }
        }
        if (move.from == Square(0, 7) || move.to == Square(0, 7)) wKs = false
        if (move.from == Square(0, 0) || move.to == Square(0, 0)) wQs = false
        if (move.from == Square(7, 7) || move.to == Square(7, 7)) bKs = false
        if (move.from == Square(7, 0) || move.to == Square(7, 0)) bQs = false

        val newEp = if (moving.type == PieceType.PAWN && abs(move.to.rank - move.from.rank) == 2) {
            Square((move.from.rank + move.to.rank) / 2, move.from.file)
        } else {
            null
        }

        val resetClock = moving.type == PieceType.PAWN || captured != null || move.isEnPassant
        val newHalfMove = if (resetClock) 0 else pos.halfMoveClock + 1
        val newFullMove = if (pos.turn == PieceColor.BLACK) pos.fullMoveNumber + 1 else pos.fullMoveNumber

        return ChessPosition(
            board = newBoard,
            turn = pos.turn.opposite(),
            whiteKingSide = wKs,
            whiteQueenSide = wQs,
            blackKingSide = bKs,
            blackQueenSide = bQs,
            enPassantSquare = newEp,
            halfMoveClock = newHalfMove,
            fullMoveNumber = newFullMove
        )
    }

    private fun generatePseudoLegalMoves(pos: ChessPosition): List<ChessMove> {
        val moves = ArrayList<ChessMove>(40)
        val color = pos.turn

        for (idx in 0 until 64) {
            val piece = pos.board[idx] ?: continue
            if (piece.color != color) continue
            val from = Square.fromIndex(idx)

            when (piece.type) {
                PieceType.PAWN -> addPawnMoves(pos, from, color, moves)
                PieceType.KNIGHT -> addJumpMoves(pos, from, color, KNIGHT_OFFSETS, moves)
                PieceType.BISHOP -> addSlideMoves(pos, from, color, DIAGONAL_DIRS, moves)
                PieceType.ROOK -> addSlideMoves(pos, from, color, ORTHOGONAL_DIRS, moves)
                PieceType.QUEEN -> {
                    addSlideMoves(pos, from, color, ORTHOGONAL_DIRS, moves)
                    addSlideMoves(pos, from, color, DIAGONAL_DIRS, moves)
                }
                PieceType.KING -> addKingMoves(pos, from, color, moves)
            }
        }
        return moves
    }

    private fun addPawnMoves(
        pos: ChessPosition,
        from: Square,
        color: PieceColor,
        out: MutableList<ChessMove>
    ) {
        val dir = if (color == PieceColor.WHITE) 1 else -1
        val startRank = if (color == PieceColor.WHITE) 1 else 6
        val promoRank = if (color == PieceColor.WHITE) 7 else 0

        val oneRank = from.rank + dir
        if (oneRank in 0..7) {
            val oneSq = Square(oneRank, from.file)
            if (pos.pieceAt(oneSq) == null) {
                if (oneRank == promoRank) {
                    for (promo in PROMO_TYPES) {
                        out.add(ChessMove(from, oneSq, promotion = promo))
                    }
                } else {
                    out.add(ChessMove(from, oneSq))
                    if (from.rank == startRank) {
                        val twoSq = Square(from.rank + 2 * dir, from.file)
                        if (pos.pieceAt(twoSq) == null) {
                            out.add(ChessMove(from, twoSq))
                        }
                    }
                }
            }

            // Captures
            for (df in intArrayOf(-1, 1)) {
                val cf = from.file + df
                if (cf !in 0..7) continue
                val capSq = Square(oneRank, cf)
                val target = pos.pieceAt(capSq)
                if (target != null && target.color != color) {
                    if (oneRank == promoRank) {
                        for (promo in PROMO_TYPES) {
                            out.add(ChessMove(from, capSq, promotion = promo))
                        }
                    } else {
                        out.add(ChessMove(from, capSq))
                    }
                } else if (pos.enPassantSquare == capSq) {
                    out.add(ChessMove(from, capSq, isEnPassant = true))
                }
            }
        }
    }

    private fun addJumpMoves(
        pos: ChessPosition,
        from: Square,
        color: PieceColor,
        offsets: Array<Pair<Int, Int>>,
        out: MutableList<ChessMove>
    ) {
        for ((dr, df) in offsets) {
            val r = from.rank + dr
            val f = from.file + df
            if (r in 0..7 && f in 0..7) {
                val dest = pos.pieceAt(r, f)
                if (dest == null || dest.color != color) {
                    out.add(ChessMove(from, Square(r, f)))
                }
            }
        }
    }

    private fun addSlideMoves(
        pos: ChessPosition,
        from: Square,
        color: PieceColor,
        dirs: Array<Pair<Int, Int>>,
        out: MutableList<ChessMove>
    ) {
        for ((dr, df) in dirs) {
            var r = from.rank + dr
            var f = from.file + df
            while (r in 0..7 && f in 0..7) {
                val dest = pos.pieceAt(r, f)
                if (dest == null) {
                    out.add(ChessMove(from, Square(r, f)))
                } else {
                    if (dest.color != color) {
                        out.add(ChessMove(from, Square(r, f)))
                    }
                    break
                }
                r += dr
                f += df
            }
        }
    }

    private fun addKingMoves(
        pos: ChessPosition,
        from: Square,
        color: PieceColor,
        out: MutableList<ChessMove>
    ) {
        for (dr in -1..1) {
            for (df in -1..1) {
                if (dr == 0 && df == 0) continue
                val r = from.rank + dr
                val f = from.file + df
                if (r in 0..7 && f in 0..7) {
                    val dest = pos.pieceAt(r, f)
                    if (dest == null || dest.color != color) {
                        out.add(ChessMove(from, Square(r, f)))
                    }
                }
            }
        }

        // Castling
        val homeRank = if (color == PieceColor.WHITE) 0 else 7
        if (from == Square(homeRank, 4) && !isInCheck(pos, color)) {
            val canKs = if (color == PieceColor.WHITE) pos.whiteKingSide else pos.blackKingSide
            val canQs = if (color == PieceColor.WHITE) pos.whiteQueenSide else pos.blackQueenSide
            val enemy = color.opposite()

            if (canKs &&
                pos.pieceAt(homeRank, 5) == null &&
                pos.pieceAt(homeRank, 6) == null &&
                pos.pieceAt(homeRank, 7)?.let { it.color == color && it.type == PieceType.ROOK } == true &&
                !isSquareAttacked(pos, Square(homeRank, 5), enemy) &&
                !isSquareAttacked(pos, Square(homeRank, 6), enemy)
            ) {
                out.add(ChessMove(from, Square(homeRank, 6), isCastling = true))
            }

            if (canQs &&
                pos.pieceAt(homeRank, 3) == null &&
                pos.pieceAt(homeRank, 2) == null &&
                pos.pieceAt(homeRank, 1) == null &&
                pos.pieceAt(homeRank, 0)?.let { it.color == color && it.type == PieceType.ROOK } == true &&
                !isSquareAttacked(pos, Square(homeRank, 3), enemy) &&
                !isSquareAttacked(pos, Square(homeRank, 2), enemy)
            ) {
                out.add(ChessMove(from, Square(homeRank, 2), isCastling = true))
            }
        }
    }

    fun isInsufficientMaterial(pos: ChessPosition): Boolean {
        val whitePieces = mutableListOf<Pair<PieceType, Square>>()
        val blackPieces = mutableListOf<Pair<PieceType, Square>>()
        for (i in 0 until 64) {
            val p = pos.board[i] ?: continue
            if (p.type == PieceType.KING) continue
            val sq = Square.fromIndex(i)
            if (p.color == PieceColor.WHITE) whitePieces.add(p.type to sq)
            else blackPieces.add(p.type to sq)
        }
        if (whitePieces.isEmpty() && blackPieces.isEmpty()) return true
        if (whitePieces.size == 1 && blackPieces.isEmpty() &&
            (whitePieces[0].first == PieceType.BISHOP || whitePieces[0].first == PieceType.KNIGHT)
        ) return true
        if (blackPieces.size == 1 && whitePieces.isEmpty() &&
            (blackPieces[0].first == PieceType.BISHOP || blackPieces[0].first == PieceType.KNIGHT)
        ) return true
        if (whitePieces.size == 1 && blackPieces.size == 1 &&
            whitePieces[0].first == PieceType.BISHOP && blackPieces[0].first == PieceType.BISHOP
        ) {
            val wLight = (whitePieces[0].second.rank + whitePieces[0].second.file) % 2
            val bLight = (blackPieces[0].second.rank + blackPieces[0].second.file) % 2
            if (wLight == bLight) return true
        }
        return false
    }

    fun gameStatus(pos: ChessPosition): GameStatus {
        val moves = legalMoves(pos)
        val inCheck = isInCheck(pos, pos.turn)
        if (moves.isEmpty()) {
            return if (inCheck) GameStatus.CHECKMATE else GameStatus.STALEMATE
        }
        if (pos.halfMoveClock >= 100) return GameStatus.DRAW_FIFTY_MOVE
        if (isInsufficientMaterial(pos)) return GameStatus.DRAW_INSUFFICIENT
        return if (inCheck) GameStatus.CHECK else GameStatus.ONGOING
    }

    fun toSan(pos: ChessPosition, move: ChessMove): String {
        val moving = pos.pieceAt(move.from) ?: return move.toUci()
        val next = makeMove(pos, move)
        val nextMoves = legalMoves(next)
        val inCheck = isInCheck(next, next.turn)
        val suffix = when {
            inCheck && nextMoves.isEmpty() -> "#"
            inCheck -> "+"
            else -> ""
        }

        if (move.isCastling) {
            val base = if (move.to.file == 6) "O-O" else "O-O-O"
            return "$base$suffix"
        }

        val isCapture = pos.pieceAt(move.to) != null || move.isEnPassant
        val promoSuffix = move.promotion?.let { "=${it.sanLetter}" } ?: ""

        if (moving.type == PieceType.PAWN) {
            val base = if (isCapture) {
                "${'a' + move.from.file}x${move.to.algebraic}"
            } else {
                move.to.algebraic
            }
            return "$base$promoSuffix$suffix"
        }

        val siblings = legalMoves(pos).filter {
            it != move &&
                it.to == move.to &&
                pos.pieceAt(it.from)?.type == moving.type
        }
        val disambig = when {
            siblings.isEmpty() -> ""
            siblings.none { it.from.file == move.from.file } -> "${'a' + move.from.file}"
            siblings.none { it.from.rank == move.from.rank } -> "${'1' + move.from.rank}"
            else -> move.from.algebraic
        }
        val capStr = if (isCapture) "x" else ""
        return "${moving.type.sanLetter}$disambig$capStr${move.to.algebraic}$promoSuffix$suffix"
    }

    fun parseUci(pos: ChessPosition, uci: String): ChessMove? {
        val trimmed = uci.trim()
        if (trimmed.length < 4) return null
        val from = Square.fromAlgebraic(trimmed.substring(0, 2)) ?: return null
        val to = Square.fromAlgebraic(trimmed.substring(2, 4)) ?: return null
        val promo = trimmed.getOrNull(4)?.let { PieceType.fromChar(it) }
        return legalMoves(pos).firstOrNull {
            it.from == from && it.to == to && it.promotion == promo
        }
    }

    fun parseSan(pos: ChessPosition, rawSan: String): ChessMove? {
        val clean = rawSan.trim()
            .replace("+", "")
            .replace("#", "")
            .replace("!", "")
            .replace("?", "")
        if (clean.isEmpty()) return null

        val legal = legalMoves(pos)
        if (clean == "O-O" || clean == "0-0") {
            return legal.firstOrNull { it.isCastling && it.to.file == 6 }
        }
        if (clean == "O-O-O" || clean == "0-0-0") {
            return legal.firstOrNull { it.isCastling && it.to.file == 2 }
        }

        var working = clean
        var promo: PieceType? = null
        val eqIdx = working.indexOf('=')
        if (eqIdx != -1 && eqIdx + 1 < working.length) {
            promo = PieceType.fromChar(working[eqIdx + 1])
            working = working.substring(0, eqIdx)
        } else if (working.length >= 3 && working.last() in charArrayOf('Q', 'R', 'B', 'N')) {
            promo = PieceType.fromChar(working.last())
            working = working.dropLast(1)
        }

        val pieceType = if (working[0] in charArrayOf('N', 'B', 'R', 'Q', 'K')) {
            val pt = PieceType.fromChar(working[0])!!
            working = working.substring(1)
            pt
        } else {
            PieceType.PAWN
        }

        working = working.replace("x", "")
        if (working.length < 2) return null
        val destStr = working.takeLast(2)
        val dest = Square.fromAlgebraic(destStr) ?: return null
        val disambig = working.dropLast(2)

        var filterFile: Int? = null
        var filterRank: Int? = null
        for (ch in disambig) {
            if (ch in 'a'..'h') filterFile = ch - 'a'
            if (ch in '1'..'8') filterRank = ch - '1'
        }

        return legal.firstOrNull { move ->
            val p = pos.pieceAt(move.from)
            p != null &&
                p.type == pieceType &&
                move.to == dest &&
                move.promotion == promo &&
                (filterFile == null || move.from.file == filterFile) &&
                (filterRank == null || move.from.rank == filterRank)
        }
    }

    /**
     * Evaluates position in centipawns from White's perspective (+ = White better).
     */
    fun evaluateStatic(pos: ChessPosition): Int {
        var score = 0
        for (i in 0 until 64) {
            val p = pos.board[i] ?: continue
            val sq = Square.fromIndex(i)
            val pstRank = if (p.color == PieceColor.WHITE) sq.rank else 7 - sq.rank
            val pstVal = when (p.type) {
                PieceType.PAWN -> PAWN_PST[pstRank][sq.file]
                PieceType.KNIGHT -> KNIGHT_PST[pstRank][sq.file]
                PieceType.BISHOP -> BISHOP_PST[pstRank][sq.file]
                PieceType.ROOK -> ROOK_PST[pstRank][sq.file]
                PieceType.QUEEN -> QUEEN_PST[pstRank][sq.file]
                PieceType.KING -> KING_PST[pstRank][sq.file]
            }
            val total = p.type.valueCp + pstVal
            if (p.color == PieceColor.WHITE) score += total else score -= total
        }
        return score
    }

    private val PROMO_TYPES = arrayOf(
        PieceType.QUEEN,
        PieceType.ROOK,
        PieceType.BISHOP,
        PieceType.KNIGHT
    )

    private val KNIGHT_OFFSETS = arrayOf(
        -2 to -1, -2 to 1, -1 to -2, -1 to 2,
        1 to -2, 1 to 2, 2 to -1, 2 to 1
    )

    private val ORTHOGONAL_DIRS = arrayOf(
        -1 to 0, 1 to 0, 0 to -1, 0 to 1
    )

    private val DIAGONAL_DIRS = arrayOf(
        -1 to -1, -1 to 1, 1 to -1, 1 to 1
    )

    // Piece-Square Tables indexed [rank 0..7 from piece's side][file 0..7]
    private val PAWN_PST = arrayOf(
        intArrayOf(0, 0, 0, 0, 0, 0, 0, 0),
        intArrayOf(5, 10, 10, -20, -20, 10, 10, 5),
        intArrayOf(5, -5, -10, 0, 0, -10, -5, 5),
        intArrayOf(0, 0, 0, 22, 22, 0, 0, 0),
        intArrayOf(5, 5, 10, 28, 28, 10, 5, 5),
        intArrayOf(10, 10, 20, 30, 30, 20, 10, 10),
        intArrayOf(50, 50, 50, 50, 50, 50, 50, 50),
        intArrayOf(0, 0, 0, 0, 0, 0, 0, 0)
    )

    private val KNIGHT_PST = arrayOf(
        intArrayOf(-50, -40, -30, -30, -30, -30, -40, -50),
        intArrayOf(-40, -20, 0, 5, 5, 0, -20, -40),
        intArrayOf(-30, 5, 10, 15, 15, 10, 5, -30),
        intArrayOf(-30, 0, 15, 20, 20, 15, 0, -30),
        intArrayOf(-30, 5, 15, 20, 20, 15, 5, -30),
        intArrayOf(-30, 0, 10, 15, 15, 10, 0, -30),
        intArrayOf(-40, -20, 0, 0, 0, 0, -20, -40),
        intArrayOf(-50, -40, -30, -30, -30, -30, -40, -50)
    )

    private val BISHOP_PST = arrayOf(
        intArrayOf(-20, -10, -10, -10, -10, -10, -10, -20),
        intArrayOf(-10, 5, 0, 0, 0, 0, 5, -10),
        intArrayOf(-10, 10, 10, 10, 10, 10, 10, -10),
        intArrayOf(-10, 0, 10, 10, 10, 10, 0, -10),
        intArrayOf(-10, 5, 5, 10, 10, 5, 5, -10),
        intArrayOf(-10, 0, 5, 10, 10, 5, 0, -10),
        intArrayOf(-10, 0, 0, 0, 0, 0, 0, -10),
        intArrayOf(-20, -10, -10, -10, -10, -10, -10, -20)
    )

    private val ROOK_PST = arrayOf(
        intArrayOf(0, 0, 0, 5, 5, 0, 0, 0),
        intArrayOf(-5, 0, 0, 0, 0, 0, 0, -5),
        intArrayOf(-5, 0, 0, 0, 0, 0, 0, -5),
        intArrayOf(-5, 0, 0, 0, 0, 0, 0, -5),
        intArrayOf(-5, 0, 0, 0, 0, 0, 0, -5),
        intArrayOf(-5, 0, 0, 0, 0, 0, 0, -5),
        intArrayOf(5, 10, 10, 10, 10, 10, 10, 5),
        intArrayOf(0, 0, 0, 0, 0, 0, 0, 0)
    )

    private val QUEEN_PST = arrayOf(
        intArrayOf(-20, -10, -10, -5, -5, -10, -10, -20),
        intArrayOf(-10, 0, 5, 0, 0, 0, 0, -10),
        intArrayOf(-10, 5, 5, 5, 5, 5, 0, -10),
        intArrayOf(0, 0, 5, 5, 5, 5, 0, -5),
        intArrayOf(-5, 0, 5, 5, 5, 5, 0, -5),
        intArrayOf(-10, 0, 5, 5, 5, 5, 0, -10),
        intArrayOf(-10, 0, 0, 0, 0, 0, 0, -10),
        intArrayOf(-20, -10, -10, -5, -5, -10, -10, -20)
    )

    private val KING_PST = arrayOf(
        intArrayOf(20, 30, 10, 0, 0, 10, 30, 20),
        intArrayOf(20, 20, 0, 0, 0, 0, 20, 20),
        intArrayOf(-10, -20, -20, -20, -20, -20, -20, -10),
        intArrayOf(-20, -30, -30, -40, -40, -30, -30, -20),
        intArrayOf(-30, -40, -40, -50, -50, -40, -40, -30),
        intArrayOf(-30, -40, -40, -50, -50, -40, -40, -30),
        intArrayOf(-30, -40, -40, -50, -50, -40, -40, -30),
        intArrayOf(-30, -40, -40, -50, -50, -40, -40, -30)
    )
}
