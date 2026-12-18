package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.ChessAiRepository
import com.example.chess.ChessEngine
import com.example.chess.ChessPosition
import com.example.chess.PgnParser
import com.example.chess.Square
import com.example.data.SampleGamesCatalog
import com.example.model.AnalyzedMoveDetail
import com.example.model.GameAnalysisReport
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AnalysisUiState {
    data object Idle : AnalysisUiState
    data object Loading : AnalysisUiState
    data class Success(val report: GameAnalysisReport) : AnalysisUiState
    data class Error(val message: String) : AnalysisUiState
}

sealed interface CoachUiState {
    data object Idle : CoachUiState
    data object Loading : CoachUiState
    data class Streaming(val text: String) : CoachUiState
    data class Success(val text: String) : CoachUiState
    data class Error(val message: String) : CoachUiState
}

data class AnalysisScreenState(
    val pgnInput: String = SampleGamesCatalog.games.first().pgn,
    val analysisState: AnalysisUiState = AnalysisUiState.Idle,
    val currentPly: Int = 0,
    val flipped: Boolean = false,
    val coachInput: String = "",
    val coachState: CoachUiState = CoachUiState.Idle,
    val hasSavedCurrent: Boolean = false
) {
    val currentReport: GameAnalysisReport?
        get() = (analysisState as? AnalysisUiState.Success)?.report

    val currentMoveDetail: AnalyzedMoveDetail?
        get() = currentReport?.moves?.getOrNull(currentPly - 1)

    val displayedPosition: ChessPosition
        get() {
            val detail = currentMoveDetail
            return if (detail != null) {
                ChessEngine.fromFen(detail.fenAfter)
            } else {
                ChessEngine.initialPosition()
            }
        }

    val lastMoveSquares: Pair<Square, Square>?
        get() {
            val uci = currentMoveDetail?.uci ?: return null
            val from = Square.fromAlgebraic(uci.take(2)) ?: return null
            val to = Square.fromAlgebraic(uci.drop(2).take(2)) ?: return null
            return from to to
        }
}

class AnalysisViewModel(
    private val aiRepository: ChessAiRepository = ChessAiRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalysisScreenState())
    val uiState: StateFlow<AnalysisScreenState> = _uiState.asStateFlow()

    fun setPgnInput(pgn: String) {
        _uiState.update { it.copy(pgnInput = pgn) }
    }

    fun setCoachInput(text: String) {
        _uiState.update { it.copy(coachInput = text) }
    }

    fun toggleFlip() {
        _uiState.update { it.copy(flipped = !it.flipped) }
    }

    fun stepToPly(ply: Int) {
        val maxPly = _uiState.value.currentReport?.moves?.size ?: 0
        _uiState.update {
            it.copy(
                currentPly = ply.coerceIn(0, maxPly),
                coachState = CoachUiState.Idle
            )
        }
    }

    fun resetToInput() {
        _uiState.update {
            it.copy(
                analysisState = AnalysisUiState.Idle,
                currentPly = 0,
                coachState = CoachUiState.Idle,
                hasSavedCurrent = false
            )
        }
    }

    fun analyzePgn(rawPgn: String = _uiState.value.pgnInput) {
        val parsed = PgnParser.parse(rawPgn)
        if (parsed.isFailure) {
            val msg = parsed.exceptionOrNull()?.localizedMessage ?: "No se pudo leer el PGN."
            _uiState.update {
                it.copy(
                    pgnInput = rawPgn,
                    analysisState = AnalysisUiState.Error(msg)
                )
            }
            return
        }

        val pgnGame = parsed.getOrThrow()
        _uiState.update {
            it.copy(
                pgnInput = rawPgn,
                analysisState = AnalysisUiState.Loading,
                currentPly = 0,
                coachState = CoachUiState.Idle,
                hasSavedCurrent = false
            )
        }

        viewModelScope.launch {
            try {
                val report = aiRepository.analyzeGame(pgnGame)
                _uiState.update {
                    it.copy(
                        analysisState = AnalysisUiState.Success(report),
                        currentPly = if (report.moves.isNotEmpty()) 1 else 0
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI analysis timed out", e)
                _uiState.update {
                    it.copy(
                        analysisState = AnalysisUiState.Error(
                            "El análisis tardó demasiado tiempo. Comprueba tu conexión e inténtalo de nuevo."
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI analysis failed", e)
                _uiState.update {
                    it.copy(
                        analysisState = AnalysisUiState.Error(
                            e.localizedMessage ?: "Error analizando la partida con IA."
                        )
                    )
                }
            }
        }
    }

    fun askCoach(questionOverride: String? = null) {
        val state = _uiState.value
        val question = (questionOverride ?: state.coachInput).trim()
        if (question.isEmpty()) return

        val fen = ChessEngine.toFen(state.displayedPosition)
        val san = state.currentMoveDetail?.san ?: "Inicio"

        _uiState.update {
            it.copy(
                coachInput = if (questionOverride == null) "" else it.coachInput,
                coachState = CoachUiState.Loading
            )
        }

        viewModelScope.launch {
            try {
                var latest = ""
                aiRepository.askCoachAboutPosition(fen, san, question).collect { partial ->
                    latest = partial
                    _uiState.update { it.copy(coachState = CoachUiState.Streaming(partial)) }
                }
                if (latest.isNotBlank()) {
                    _uiState.update { it.copy(coachState = CoachUiState.Success(latest)) }
                } else {
                    _uiState.update { it.copy(coachState = CoachUiState.Error("El entrenador no devolvió respuesta.")) }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Coach query timed out", e)
                _uiState.update {
                    it.copy(coachState = CoachUiState.Error("Tiempo de espera agotado. Inténtalo de nuevo."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Coach query failed", e)
                _uiState.update {
                    it.copy(coachState = CoachUiState.Error(e.localizedMessage ?: "Error consultando al entrenador."))
                }
            }
        }
    }

    fun markSaved() {
        _uiState.update { it.copy(hasSavedCurrent = true) }
    }

    private companion object {
        const val TAG = "AnalysisVM"
    }
}
