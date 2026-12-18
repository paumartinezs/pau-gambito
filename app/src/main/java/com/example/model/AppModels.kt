package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ClassBest
import com.example.ui.theme.ClassBlunder
import com.example.ui.theme.ClassBrilliant
import com.example.ui.theme.ClassExcellent
import com.example.ui.theme.ClassGood
import com.example.ui.theme.ClassGreat
import com.example.ui.theme.ClassInaccuracy
import com.example.ui.theme.ClassMistake
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MoveClassification(
    val spanishLabel: String,
    val englishKey: String,
    val symbol: String,
    val color: Color
) {
    BRILLIANT("Brillante", "BRILLIANT", "!!", ClassBrilliant),
    GREAT("Genial", "GREAT", "!", ClassGreat),
    BEST("Mejor jugada", "BEST", "★", ClassBest),
    EXCELLENT("Excelente", "EXCELLENT", "✓", ClassExcellent),
    GOOD("Buena", "GOOD", "•", ClassGood),
    INACCURACY("Imprecisión", "INACCURACY", "?!", ClassInaccuracy),
    MISTAKE("Error", "MISTAKE", "?", ClassMistake),
    BLUNDER("Blunder", "BLUNDER", "??", ClassBlunder);

    companion object {
        fun fromRaw(raw: String): MoveClassification {
            val normalized = raw.trim().uppercase()
            return entries.firstOrNull {
                it.englishKey == normalized || it.name == normalized
            } ?: GOOD
        }
    }
}

data class PuzzleItem(
    val id: String,
    val title: String,
    val theme: String,
    val elo: Int,
    val fen: String,
    val solutionUci: List<String>,
    val hint: String,
    val explanation: String
)

enum class LessonTier(val label: String, val badge: String, val description: String) {
    BEGINNER("Principiante", "0 – 900 Elo", "Fundamentos, valor de las piezas, mates básicos y desarrollo."),
    INTERMEDIATE("Intermedio", "900 – 1500 Elo", "Táctica combinada, clavadas, ataques dobles y columnas abiertas."),
    ADVANCED("Avanzado", "1500+ Elo", "Sacrificios posicionales, finales críticos, profilaxis y cálculo.")
}

data class LessonStep(
    val title: String,
    val instruction: String,
    val fen: String,
    val expectedMoveUci: String,
    val hintText: String,
    val successFeedback: String
)

data class LessonItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val tier: LessonTier,
    val durationMinutes: Int,
    val steps: List<LessonStep>
)

enum class OpeningCategory(val label: String) {
    OPEN("Abiertas (1.e4 e5)"),
    SEMI_OPEN("Semiabiertas (1.e4 ...)"),
    CLOSED("Cerradas (1.d4 d5)"),
    INDIAN("Indias y Flanco"),
    GAMBIT("Gambitos Agresivos")
}

data class OpeningMoveNote(
    val san: String,
    val comment: String
)

data class OpeningItem(
    val id: String,
    val name: String,
    val eco: String,
    val category: OpeningCategory,
    val side: String,
    val difficulty: String,
    val tagline: String,
    val keyIdeas: List<String>,
    val commonTrap: String,
    val moves: List<OpeningMoveNote>
)

data class BotOpponent(
    val id: String,
    val name: String,
    val elo: Int,
    val title: String,
    val style: String,
    val description: String,
    @DrawableRes val avatarRes: Int
)

data class AnalyzedMoveDetail(
    val ply: Int,
    val san: String,
    val uci: String,
    val classification: MoveClassification,
    val evalText: String,
    val whiteAdvantageCp: Int,
    val bestAlternative: String,
    val explanation: String,
    val fenBefore: String,
    val fenAfter: String
)

data class GameAnalysisReport(
    val title: String,
    val whiteName: String,
    val blackName: String,
    val pgn: String,
    val whiteAccuracy: Int,
    val blackAccuracy: Int,
    val summary: String,
    val keyTakeaway: String,
    val moves: List<AnalyzedMoveDetail>
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Jugador",
    val puzzleElo: Long = 800L,
    val puzzlesSolved: Long = 0L,
    val puzzleStreak: Long = 0L,
    val lessonsCompletedCount: Long = 0L,
    val openingsLearnedCount: Long = 0L,
    val botsDefeatedCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TrainingProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = "puzzle",
    val itemKey: String = "",
    val title: String = "",
    val status: String = "completed",
    val score: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AnalyzedGameRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val whiteName: String = "Blancas",
    val blackName: String = "Negras",
    val pgn: String = "",
    val whiteAccuracy: Long = 0L,
    val blackAccuracy: Long = 0L,
    val summary: String = "",
    val keyTakeaway: String = "",
    val brilliantCount: Long = 0L,
    val greatCount: Long = 0L,
    val bestCount: Long = 0L,
    val excellentCount: Long = 0L,
    val goodCount: Long = 0L,
    val inaccuracyCount: Long = 0L,
    val mistakeCount: Long = 0L,
    val blunderCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
