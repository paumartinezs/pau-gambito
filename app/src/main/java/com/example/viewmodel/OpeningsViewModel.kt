package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.chess.ChessEngine
import com.example.chess.ChessPosition
import com.example.chess.Square
import com.example.data.OpeningCatalog
import com.example.model.OpeningCategory
import com.example.model.OpeningItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class OpeningsUiState(
    val selectedCategory: OpeningCategory? = null,
    val searchQuery: String = "",
    val activeOpening: OpeningItem? = null,
    val currentMoveIndex: Int = 0,
    val positions: List<ChessPosition> = listOf(ChessEngine.initialPosition()),
    val lastMoves: List<Pair<Square, Square>?> = listOf(null),
    val flipped: Boolean = false,
    val isDrillMode: Boolean = false,
    val drillStepIndex: Int = 0,
    val selectedSquare: Square? = null,
    val legalTargets: Set<Square> = emptySet(),
    val drillFeedback: String = "",
    val drillCompleted: Boolean = false
) {
    val filteredOpenings: List<OpeningItem>
        get() = OpeningCatalog.openings.filter { op ->
            val catMatch = selectedCategory == null || op.category == selectedCategory
            val q = searchQuery.trim()
            val textMatch = q.isEmpty() ||
                op.name.contains(q, ignoreCase = true) ||
                op.eco.contains(q, ignoreCase = true) ||
                op.tagline.contains(q, ignoreCase = true)
            catMatch && textMatch
        }

    val displayedPosition: ChessPosition
        get() = positions.getOrElse(currentMoveIndex) { ChessEngine.initialPosition() }

    val displayedLastMove: Pair<Square, Square>?
        get() = lastMoves.getOrNull(currentMoveIndex)
}

class OpeningsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(OpeningsUiState())
    val uiState: StateFlow<OpeningsUiState> = _uiState.asStateFlow()

    fun setCategory(category: OpeningCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openOpening(opening: OpeningItem) {
        val posList = mutableListOf(ChessEngine.initialPosition())
        val moveList = mutableListOf<Pair<Square, Square>?>(null)
        var current = ChessEngine.initialPosition()
        for (note in opening.moves) {
            val move = ChessEngine.parseSan(current, note.san) ?: break
            current = ChessEngine.makeMove(current, move)
            posList.add(current)
            moveList.add(move.from to move.to)
        }
        _uiState.value = _uiState.value.copy(
            activeOpening = opening,
            currentMoveIndex = posList.lastIndex,
            positions = posList,
            lastMoves = moveList,
            flipped = opening.side == "Negras",
            isDrillMode = false,
            drillStepIndex = 0,
            selectedSquare = null,
            legalTargets = emptySet(),
            drillFeedback = "",
            drillCompleted = false
        )
    }

    fun closeOpening() {
        _uiState.update { it.copy(activeOpening = null, isDrillMode = false) }
    }

    fun toggleFlip() {
        _uiState.update { it.copy(flipped = !it.flipped) }
    }

    fun goToMove(index: Int) {
        val state = _uiState.value
        val safe = index.coerceIn(0, state.positions.lastIndex)
        _uiState.update {
            it.copy(
                currentMoveIndex = safe,
                isDrillMode = false,
                selectedSquare = null,
                legalTargets = emptySet()
            )
        }
    }

    fun startDrill(onOpeningMastered: (OpeningItem) -> Unit) {
        val opening = _uiState.value.activeOpening ?: return
        _uiState.update {
            it.copy(
                isDrillMode = true,
                currentMoveIndex = 0,
                drillStepIndex = 0,
                selectedSquare = null,
                legalTargets = emptySet(),
                drillCompleted = false,
                drillFeedback = "Modo práctica: ejecuta la jugada 1 (${opening.moves.firstOrNull()?.san ?: ""}) sobre el tablero."
            )
        }
        if (opening.moves.isEmpty()) {
            onOpeningMastered(opening)
        }
    }

    fun onDrillSquareTap(
        square: Square,
        onOpeningMastered: (OpeningItem) -> Unit
    ) {
        val state = _uiState.value
        val opening = state.activeOpening ?: return
        if (!state.isDrillMode || state.drillCompleted) return

        val pos = state.displayedPosition
        val selected = state.selectedSquare
        if (selected != null && square in state.legalTargets) {
            val played = ChessEngine.legalMovesFrom(pos, selected).firstOrNull { it.to == square } ?: return
            val expectedSan = opening.moves.getOrNull(state.drillStepIndex)?.san ?: return
            val expectedMove = ChessEngine.parseSan(pos, expectedSan)
            if (played == expectedMove) {
                val nextIdx = state.drillStepIndex + 1
                val finished = nextIdx >= opening.moves.size
                if (finished) {
                    onOpeningMastered(opening)
                }
                _uiState.update {
                    it.copy(
                        currentMoveIndex = nextIdx,
                        drillStepIndex = nextIdx,
                        selectedSquare = null,
                        legalTargets = emptySet(),
                        drillCompleted = finished,
                        drillFeedback = if (finished) {
                            "¡Línea completada! Has dominado ${opening.name}."
                        } else {
                            "¡Correcto! ${opening.moves[state.drillStepIndex].comment} Siguiente jugada: ${opening.moves[nextIdx].san}"
                        }
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        selectedSquare = null,
                        legalTargets = emptySet(),
                        drillFeedback = "La línea teórica aquí es ${expectedSan}. ¡Inténtalo de nuevo!"
                    )
                }
            }
            return
        }

        val piece = pos.pieceAt(square)
        if (piece != null && piece.color == pos.turn) {
            val targets = ChessEngine.legalMovesFrom(pos, square).map { it.to }.toSet()
            _uiState.update { it.copy(selectedSquare = square, legalTargets = targets) }
        } else {
            _uiState.update { it.copy(selectedSquare = null, legalTargets = emptySet()) }
        }
    }
}
