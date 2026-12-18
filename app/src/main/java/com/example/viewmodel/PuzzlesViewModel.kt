package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.ChessPosition
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.data.PuzzleCatalog
import com.example.model.PuzzleItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PuzzleStatus {
    IN_PROGRESS,
    WRONG_MOVE,
    SOLVED
}

data class PuzzlesUiState(
    val puzzles: List<PuzzleItem> = PuzzleCatalog.puzzles,
    val currentIndex: Int = 0,
    val position: ChessPosition = ChessEngine.fromFen(PuzzleCatalog.puzzles.first().fen),
    val playerColor: PieceColor = ChessEngine.fromFen(PuzzleCatalog.puzzles.first().fen).turn,
    val solutionStep: Int = 0,
    val selectedSquare: Square? = null,
    val legalTargets: Set<Square> = emptySet(),
    val lastMove: Pair<Square, Square>? = null,
    val hintMove: Pair<Square, Square>? = null,
    val status: PuzzleStatus = PuzzleStatus.IN_PROGRESS,
    val showHintText: Boolean = false,
    val feedbackMessage: String = "Encuentra la mejor jugada para ${if (ChessEngine.fromFen(PuzzleCatalog.puzzles.first().fen).turn == PieceColor.WHITE) "Blancas" else "Negras"}.",
    val pendingPromotion: Pair<Square, Square>? = null,
    val isOpponentReplying: Boolean = false
) {
    val currentPuzzle: PuzzleItem get() = puzzles[currentIndex]
}

class PuzzlesViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PuzzlesUiState())
    val uiState: StateFlow<PuzzlesUiState> = _uiState.asStateFlow()

    fun selectPuzzle(index: Int) {
        val safeIdx = index.coerceIn(0, PuzzleCatalog.puzzles.lastIndex)
        val puzzle = PuzzleCatalog.puzzles[safeIdx]
        val pos = ChessEngine.fromFen(puzzle.fen)
        _uiState.value = PuzzlesUiState(
            currentIndex = safeIdx,
            position = pos,
            playerColor = pos.turn,
            feedbackMessage = "Turno de ${if (pos.turn == PieceColor.WHITE) "Blancas" else "Negras"} • ${puzzle.theme}"
        )
    }

    fun nextPuzzle() {
        val next = (_uiState.value.currentIndex + 1) % PuzzleCatalog.puzzles.size
        selectPuzzle(next)
    }

    fun retryCurrent() {
        selectPuzzle(_uiState.value.currentIndex)
    }

    fun toggleHint() {
        val state = _uiState.value
        val expectedUci = state.currentPuzzle.solutionUci.getOrNull(state.solutionStep)
        val arrow = expectedUci?.let { uci ->
            val from = Square.fromAlgebraic(uci.take(2))
            val to = Square.fromAlgebraic(uci.drop(2).take(2))
            if (from != null && to != null) from to to else null
        }
        _uiState.update {
            it.copy(
                showHintText = true,
                hintMove = arrow
            )
        }
    }

    fun onSquareTap(
        square: Square,
        onPuzzleResult: (puzzle: PuzzleItem, solved: Boolean) -> Unit
    ) {
        val state = _uiState.value
        if (state.status == PuzzleStatus.SOLVED || state.isOpponentReplying) return
        if (state.position.turn != state.playerColor) return

        val selected = state.selectedSquare
        if (selected != null && square in state.legalTargets) {
            val matchingMoves = ChessEngine.legalMovesFrom(state.position, selected).filter { it.to == square }
            if (matchingMoves.any { it.promotion != null }) {
                _uiState.update { it.copy(pendingPromotion = selected to square) }
                return
            }
            val move = matchingMoves.firstOrNull() ?: return
            executePlayerMove(move, onPuzzleResult)
            return
        }

        val piece = state.position.pieceAt(square)
        if (piece != null && piece.color == state.playerColor) {
            val targets = ChessEngine.legalMovesFrom(state.position, square).map { it.to }.toSet()
            _uiState.update {
                it.copy(
                    selectedSquare = square,
                    legalTargets = targets
                )
            }
        } else {
            _uiState.update {
                it.copy(selectedSquare = null, legalTargets = emptySet())
            }
        }
    }

    fun choosePromotion(
        pieceType: PieceType,
        onPuzzleResult: (puzzle: PuzzleItem, solved: Boolean) -> Unit
    ) {
        val state = _uiState.value
        val (from, to) = state.pendingPromotion ?: return
        val move = ChessEngine.legalMovesFrom(state.position, from)
            .firstOrNull { it.to == to && it.promotion == pieceType }
            ?: return
        _uiState.update { it.copy(pendingPromotion = null) }
        executePlayerMove(move, onPuzzleResult)
    }

    fun dismissPromotion() {
        _uiState.update { it.copy(pendingPromotion = null, selectedSquare = null, legalTargets = emptySet()) }
    }

    private fun executePlayerMove(
        move: ChessMove,
        onPuzzleResult: (puzzle: PuzzleItem, solved: Boolean) -> Unit
    ) {
        val state = _uiState.value
        val puzzle = state.currentPuzzle
        val expectedUci = puzzle.solutionUci.getOrNull(state.solutionStep) ?: return
        val playedUci = move.toUci()

        // Allow alternate checkmates if user finds a different mate-in-1!
        val nextPos = ChessEngine.makeMove(state.position, move)
        val isAlternateMate = ChessEngine.gameStatus(nextPos) == com.example.chess.GameStatus.CHECKMATE &&
            state.solutionStep == puzzle.solutionUci.lastIndex

        if (playedUci != expectedUci && !isAlternateMate) {
            onPuzzleResult(puzzle, false)
            _uiState.update {
                it.copy(
                    selectedSquare = null,
                    legalTargets = emptySet(),
                    status = PuzzleStatus.WRONG_MOVE,
                    feedbackMessage = "Esa no es la jugada más precisa. ¡Inténtalo de nuevo o usa una pista!"
                )
            }
            return
        }

        val nextStep = state.solutionStep + 1
        if (nextStep >= puzzle.solutionUci.size || isAlternateMate) {
            onPuzzleResult(puzzle, true)
            _uiState.update {
                it.copy(
                    position = nextPos,
                    solutionStep = nextStep,
                    selectedSquare = null,
                    legalTargets = emptySet(),
                    lastMove = move.from to move.to,
                    hintMove = null,
                    status = PuzzleStatus.SOLVED,
                    feedbackMessage = puzzle.explanation
                )
            }
        } else {
            // Auto-play opponent's forced reply
            _uiState.update {
                it.copy(
                    position = nextPos,
                    solutionStep = nextStep,
                    selectedSquare = null,
                    legalTargets = emptySet(),
                    lastMove = move.from to move.to,
                    hintMove = null,
                    status = PuzzleStatus.IN_PROGRESS,
                    isOpponentReplying = true,
                    feedbackMessage = "¡Bien visto! Calculando respuesta del rival..."
                )
            }
            viewModelScope.launch {
                delay(420)
                val replyUci = puzzle.solutionUci.getOrNull(nextStep)
                val currentPos = _uiState.value.position
                val replyMove = replyUci?.let { ChessEngine.parseUci(currentPos, it) }
                if (replyMove != null) {
                    val afterReply = ChessEngine.makeMove(currentPos, replyMove)
                    _uiState.update {
                        it.copy(
                            position = afterReply,
                            solutionStep = nextStep + 1,
                            lastMove = replyMove.from to replyMove.to,
                            isOpponentReplying = false,
                            feedbackMessage = "¡Tu turno! Completa el remate táctico."
                        )
                    }
                } else {
                    _uiState.update { it.copy(isOpponentReplying = false) }
                }
            }
        }
    }
}
