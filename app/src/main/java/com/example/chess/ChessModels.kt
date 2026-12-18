package com.example.chess

enum class PieceColor {
    WHITE,
    BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val fenChar: Char, val sanLetter: String, val valueCp: Int) {
    PAWN('p', "", 100),
    KNIGHT('n', "N", 320),
    BISHOP('b', "B", 330),
    ROOK('r', "R", 500),
    QUEEN('q', "Q", 900),
    KING('k', "K", 20000);

    companion object {
        fun fromChar(c: Char): PieceType? = when (c.lowercaseChar()) {
            'p' -> PAWN
            'n' -> KNIGHT
            'b' -> BISHOP
            'r' -> ROOK
            'q' -> QUEEN
            'k' -> KING
            else -> null
        }
    }
}

data class ChessPiece(
    val color: PieceColor,
    val type: PieceType
) {
    fun toFenChar(): Char =
        if (color == PieceColor.WHITE) type.fenChar.uppercaseChar() else type.fenChar.lowercaseChar()

    companion object {
        fun fromFenChar(c: Char): ChessPiece? {
            val type = PieceType.fromChar(c) ?: return null
            val color = if (c.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
            return ChessPiece(color, type)
        }
    }
}

data class Square(val rank: Int, val file: Int) {
    val index: Int get() = rank * 8 + file
    val isValid: Boolean get() = rank in 0..7 && file in 0..7
    val algebraic: String get() = "${'a' + file}${'1' + rank}"

    companion object {
        fun fromIndex(index: Int): Square = Square(index / 8, index % 8)

        fun fromAlgebraic(str: String): Square? {
            if (str.length != 2) return null
            val file = str[0].lowercaseChar() - 'a'
            val rank = str[1] - '1'
            val sq = Square(rank, file)
            return if (sq.isValid) sq else null
        }
    }
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isEnPassant: Boolean = false,
    val isCastling: Boolean = false
) {
    fun toUci(): String {
        val promo = promotion?.fenChar?.lowercaseChar()?.toString() ?: ""
        return "${from.algebraic}${to.algebraic}$promo"
    }
}

enum class GameStatus {
    ONGOING,
    CHECK,
    CHECKMATE,
    STALEMATE,
    DRAW_FIFTY_MOVE,
    DRAW_INSUFFICIENT
}

class ChessPosition(
    val board: Array<ChessPiece?>,
    val turn: PieceColor,
    val whiteKingSide: Boolean,
    val whiteQueenSide: Boolean,
    val blackKingSide: Boolean,
    val blackQueenSide: Boolean,
    val enPassantSquare: Square?,
    val halfMoveClock: Int,
    val fullMoveNumber: Int
) {
    fun pieceAt(square: Square): ChessPiece? =
        if (square.isValid) board[square.index] else null

    fun pieceAt(rank: Int, file: Int): ChessPiece? =
        if (rank in 0..7 && file in 0..7) board[rank * 8 + file] else null

    fun copyWith(
        board: Array<ChessPiece?> = this.board.copyOf(),
        turn: PieceColor = this.turn,
        whiteKingSide: Boolean = this.whiteKingSide,
        whiteQueenSide: Boolean = this.whiteQueenSide,
        blackKingSide: Boolean = this.blackKingSide,
        blackQueenSide: Boolean = this.blackQueenSide,
        enPassantSquare: Square? = this.enPassantSquare,
        halfMoveClock: Int = this.halfMoveClock,
        fullMoveNumber: Int = this.fullMoveNumber
    ): ChessPosition = ChessPosition(
        board = board,
        turn = turn,
        whiteKingSide = whiteKingSide,
        whiteQueenSide = whiteQueenSide,
        blackKingSide = blackKingSide,
        blackQueenSide = blackQueenSide,
        enPassantSquare = enPassantSquare,
        halfMoveClock = halfMoveClock,
        fullMoveNumber = fullMoveNumber
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ChessPosition) return false
        return board.contentEquals(other.board) &&
            turn == other.turn &&
            whiteKingSide == other.whiteKingSide &&
            whiteQueenSide == other.whiteQueenSide &&
            blackKingSide == other.blackKingSide &&
            blackQueenSide == other.blackQueenSide &&
            enPassantSquare == other.enPassantSquare
    }

    override fun hashCode(): Int {
        var result = board.contentHashCode()
        result = 31 * result + turn.hashCode()
        result = 31 * result + whiteKingSide.hashCode()
        result = 31 * result + whiteQueenSide.hashCode()
        result = 31 * result + blackKingSide.hashCode()
        result = 31 * result + blackQueenSide.hashCode()
        result = 31 * result + (enPassantSquare?.hashCode() ?: 0)
        return result
    }
}

data class PlayedMove(
    val ply: Int,
    val san: String,
    val move: ChessMove,
    val fenBefore: String,
    val fenAfter: String,
    val evalCpAfter: Int
)
