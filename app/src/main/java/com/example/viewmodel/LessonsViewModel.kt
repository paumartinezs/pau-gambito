package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.chess.ChessEngine
import com.example.chess.ChessPosition
import com.example.chess.Square
import com.example.data.LessonCatalog
import com.example.model.LessonItem
import com.example.model.LessonStep
import com.example.model.LessonTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LessonsUiState(
    val selectedTier: LessonTier = LessonTier.BEGINNER,
    val activeLesson: LessonItem? = null,
    val stepIndex: Int = 0,
    val boardPosition: ChessPosition = ChessEngine.initialPosition(),
    val selectedSquare: Square? = null,
    val legalTargets: Set<Square> = emptySet(),
    val lastMove: Pair<Square, Square>? = null,
    val hintMove: Pair<Square, Square>? = null,
    val stepCompleted: Boolean = false,
    val lessonCompleted: Boolean = false,
    val feedbackText: String = "",
    val isErrorFeedback: Boolean = false
) {
    val filteredLessons: List<LessonItem>
        get() = LessonCatalog.lessons.filter { it.tier == selectedTier }

    val currentStep: LessonStep?
        get() = activeLesson?.steps?.getOrNull(stepIndex)
}

class LessonsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LessonsUiState())
    val uiState: StateFlow<LessonsUiState> = _uiState.asStateFlow()

    fun selectTier(tier: LessonTier) {
        _uiState.update {
            it.copy(
                selectedTier = tier,
                activeLesson = null
            )
        }
    }

    fun startLesson(lesson: LessonItem) {
        val firstStep = lesson.steps.first()
        _uiState.update {
            it.copy(
                activeLesson = lesson,
                stepIndex = 0,
                boardPosition = ChessEngine.fromFen(firstStep.fen),
                selectedSquare = null,
                legalTargets = emptySet(),
                lastMove = null,
                hintMove = null,
                stepCompleted = false,
                lessonCompleted = false,
                feedbackText = firstStep.instruction,
                isErrorFeedback = false
            )
        }
    }

    fun closeLesson() {
        _uiState.update { it.copy(activeLesson = null) }
    }

    fun showHint() {
        val step = _uiState.value.currentStep ?: return
        val from = Square.fromAlgebraic(step.expectedMoveUci.take(2))
        val to = Square.fromAlgebraic(step.expectedMoveUci.drop(2).take(2))
        val arrow = if (from != null && to != null) from to to else null
        _uiState.update {
            it.copy(
                hintMove = arrow,
                feedbackText = "Pista: ${step.hintText}",
                isErrorFeedback = false
            )
        }
    }

    fun nextStep() {
        val state = _uiState.value
        val lesson = state.activeLesson ?: return
        val nextIdx = state.stepIndex + 1
        if (nextIdx >= lesson.steps.size) return
        val step = lesson.steps[nextIdx]
        _uiState.update {
            it.copy(
                stepIndex = nextIdx,
                boardPosition = ChessEngine.fromFen(step.fen),
                selectedSquare = null,
                legalTargets = emptySet(),
                lastMove = null,
                hintMove = null,
                stepCompleted = false,
                feedbackText = step.instruction,
                isErrorFeedback = false
            )
        }
    }

    fun onSquareTap(
        square: Square,
        onLessonFinished: (LessonItem) -> Unit
    ) {
        val state = _uiState.value
        val lesson = state.activeLesson ?: return
        val step = state.currentStep ?: return
        if (state.stepCompleted) return

        val selected = state.selectedSquare
        if (selected != null && square in state.legalTargets) {
            val move = ChessEngine.legalMovesFrom(state.boardPosition, selected)
                .firstOrNull { it.to == square } ?: return
            if (move.toUci() == step.expectedMoveUci) {
                val nextPos = ChessEngine.makeMove(state.boardPosition, move)
                val isLast = state.stepIndex == lesson.steps.lastIndex
                if (isLast) {
                    onLessonFinished(lesson)
                }
                _uiState.update {
                    it.copy(
                        boardPosition = nextPos,
                        selectedSquare = null,
                        legalTargets = emptySet(),
                        lastMove = move.from to move.to,
                        hintMove = null,
                        stepCompleted = true,
                        lessonCompleted = isLast,
                        feedbackText = step.successFeedback,
                        isErrorFeedback = false
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        selectedSquare = null,
                        legalTargets = emptySet(),
                        feedbackText = "Casi... Prueba otra jugada o toca 'Pista' para ver la idea.",
                        isErrorFeedback = true
                    )
                }
            }
            return
        }

        val piece = state.boardPosition.pieceAt(square)
        if (piece != null && piece.color == state.boardPosition.turn) {
            val targets = ChessEngine.legalMovesFrom(state.boardPosition, square).map { it.to }.toSet()
            _uiState.update { it.copy(selectedSquare = square, legalTargets = targets) }
        } else {
            _uiState.update { it.copy(selectedSquare = null, legalTargets = emptySet()) }
        }
    }
}
