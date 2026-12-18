package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChessProgressRepository
import com.example.model.AnalyzedGameRecord
import com.example.model.GameAnalysisReport
import com.example.model.TrainingProgress
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

class ProfileViewModel(
    private val repository: ChessProgressRepository,
    private val currentUserId: String,
    private val displayName: String
) : ViewModel() {

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    val profileState: StateFlow<DataUiState<UserProfile>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, DataUiState<UserProfile>> { profile ->
            DataUiState.Success(
                profile ?: UserProfile(
                    userId = currentUserId,
                    displayName = displayName
                )
            )
        }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val rootError = fsError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(DataUiState.Error(rootError.localizedMessage ?: "Error cargando perfil"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = DataUiState.Loading
        )

    val progressState: StateFlow<DataUiState<List<TrainingProgress>>> =
        repository.observeTrainingProgress(currentUserId)
            .map<List<TrainingProgress>, DataUiState<List<TrainingProgress>>> { DataUiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val rootError = fsError ?: error
                Log.w(TAG, "Error observing progress", rootError)
                emit(DataUiState.Error(rootError.localizedMessage ?: "Error cargando progreso"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataUiState.Loading
            )

    val analyzedGamesState: StateFlow<DataUiState<List<AnalyzedGameRecord>>> =
        repository.observeAnalyzedGames(currentUserId)
            .map<List<AnalyzedGameRecord>, DataUiState<List<AnalyzedGameRecord>>> { DataUiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val rootError = fsError ?: error
                Log.w(TAG, "Error observing analyzed games", rootError)
                emit(DataUiState.Error(rootError.localizedMessage ?: "Error cargando partidas guardadas"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataUiState.Loading
            )

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(displayName)
                .onFailure { e ->
                    Log.w(TAG, "Failed ensuring profile", e)
                }
        }
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    fun recordPuzzleOutcome(
        puzzleId: String,
        puzzleTitle: String,
        puzzleElo: Int,
        solved: Boolean
    ) {
        viewModelScope.launch {
            val current = (profileState.value as? DataUiState.Success)?.data
                ?: UserProfile(userId = currentUserId, displayName = displayName)
            val delta = if (solved) {
                if (puzzleElo >= current.puzzleElo) 18L else 12L
            } else {
                -10L
            }
            val newElo = (current.puzzleElo + delta).coerceIn(400L, 3200L)
            val newStreak = if (solved) current.puzzleStreak + 1 else 0L
            val newSolved = if (solved) current.puzzlesSolved + 1 else current.puzzlesSolved

            repository.recordPuzzleResult(
                puzzleId = puzzleId,
                puzzleTitle = puzzleTitle,
                solved = solved,
                newElo = newElo,
                newStreak = newStreak,
                newSolvedCount = newSolved
            ).onFailure {
                _syncMessage.value = it.localizedMessage ?: "No se pudo guardar el resultado del puzle."
            }
        }
    }

    fun recordLessonCompleted(lessonId: String, lessonTitle: String) {
        viewModelScope.launch {
            val progressList = (progressState.value as? DataUiState.Success)?.data.orEmpty()
            val alreadyDone = progressList.any { it.itemType == "lesson" && it.itemKey == lessonId }
            val currentCount = (profileState.value as? DataUiState.Success)?.data?.lessonsCompletedCount ?: 0L
            val newCount = if (alreadyDone) currentCount else currentCount + 1L

            repository.recordLessonCompleted(lessonId, lessonTitle, newCount)
                .onFailure {
                    _syncMessage.value = it.localizedMessage ?: "No se pudo guardar la lección."
                }
        }
    }

    fun recordOpeningLearned(openingId: String, openingName: String) {
        viewModelScope.launch {
            val progressList = (progressState.value as? DataUiState.Success)?.data.orEmpty()
            val alreadyDone = progressList.any { it.itemType == "opening" && it.itemKey == openingId }
            val currentCount = (profileState.value as? DataUiState.Success)?.data?.openingsLearnedCount ?: 0L
            val newCount = if (alreadyDone) currentCount else currentCount + 1L

            repository.recordOpeningLearned(openingId, openingName, newCount)
                .onSuccess {
                    _syncMessage.value = "Apertura '$openingName' añadida a tu repertorio dominado."
                }
                .onFailure {
                    _syncMessage.value = it.localizedMessage ?: "No se pudo guardar la apertura."
                }
        }
    }

    fun recordBotDefeated(botId: String, botName: String, botElo: Int) {
        viewModelScope.launch {
            val progressList = (progressState.value as? DataUiState.Success)?.data.orEmpty()
            val alreadyDone = progressList.any { it.itemType == "bot" && it.itemKey == botId }
            val currentCount = (profileState.value as? DataUiState.Success)?.data?.botsDefeatedCount ?: 0L
            val newCount = if (alreadyDone) currentCount else currentCount + 1L

            repository.recordBotDefeated(botId, botName, botElo, newCount)
                .onFailure {
                    _syncMessage.value = it.localizedMessage ?: "No se pudo registrar la victoria contra el bot."
                }
        }
    }

    fun saveAnalyzedGame(report: GameAnalysisReport) {
        viewModelScope.launch {
            repository.saveAnalyzedGame(report)
                .onSuccess {
                    _syncMessage.value = "Análisis guardado en tu historial."
                }
                .onFailure {
                    _syncMessage.value = it.localizedMessage ?: "No se pudo guardar el análisis."
                }
        }
    }

    fun deleteAnalyzedGame(gameId: String) {
        viewModelScope.launch {
            repository.deleteAnalyzedGame(gameId)
                .onFailure {
                    _syncMessage.value = it.localizedMessage ?: "No se pudo eliminar la partida."
                }
        }
    }

    private companion object {
        const val TAG = "ProfileVM"
    }
}
