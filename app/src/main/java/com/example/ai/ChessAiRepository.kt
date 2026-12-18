package com.example.ai

import android.util.Log
import com.example.chess.PgnGame
import com.example.model.AnalyzedMoveDetail
import com.example.model.GameAnalysisReport
import com.example.model.MoveClassification
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ChessAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class ChessAiRepository {

    private val analysisSchema = Schema.obj(
        properties = mapOf(
            "whiteAccuracy" to Schema.integer(description = "Estimated accuracy percentage 0-100 for White"),
            "blackAccuracy" to Schema.integer(description = "Estimated accuracy percentage 0-100 for Black"),
            "summary" to Schema.string(description = "Concise Spanish summary of the game flow and turning points"),
            "keyTakeaway" to Schema.string(description = "Main actionable advice in Spanish for the player"),
            "moves" to Schema.array(
                description = "Move-by-move analysis matching each ply in order",
                items = Schema.obj(
                    properties = mapOf(
                        "ply" to Schema.integer(description = "1-based half-move number"),
                        "san" to Schema.string(description = "Move in Standard Algebraic Notation"),
                        "classification" to Schema.enumeration(
                            values = listOf(
                                "BRILLIANT",
                                "GREAT",
                                "BEST",
                                "EXCELLENT",
                                "GOOD",
                                "INACCURACY",
                                "MISTAKE",
                                "BLUNDER"
                            ),
                            description = "Chess move quality classification"
                        ),
                        "evalText" to Schema.string(description = "Evaluation string like +0.5, -2.3, or #2"),
                        "whiteAdvantageCp" to Schema.integer(description = "Centipawns from White perspective, clamped -1500 to 1500"),
                        "bestAlternative" to Schema.string(description = "Better move in SAN if not BEST/BRILLIANT, else same SAN"),
                        "explanation" to Schema.string(description = "Clear 1-2 sentence coaching explanation in Spanish")
                    )
                )
            )
        )
    )

    private fun createAnalysisConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = analysisSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryAnalysisModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = createAnalysisConfig(ThinkingLevel.LOW),
            systemInstruction = content {
                text(
                    "Eres un Gran Maestro y entrenador profesional de ajedrez que habla español. " +
                        "Analiza cada jugada de la partida con rigor táctico y posicional, clasificando cada movimiento exactamente " +
                        "como BRILLIANT, GREAT, BEST, EXCELLENT, GOOD, INACCURACY, MISTAKE o BLUNDER. " +
                        "Respeta el número de ply y la notación SAN exacta proporcionada."
                )
            }
        )
    }

    private val fallbackAnalysisModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = createAnalysisConfig(ThinkingLevel.MINIMAL),
            systemInstruction = content {
                text(
                    "Eres un Gran Maestro y entrenador profesional de ajedrez que habla español. " +
                        "Analiza cada jugada de la partida con rigor táctico y posicional, clasificando cada movimiento exactamente " +
                        "como BRILLIANT, GREAT, BEST, EXCELLENT, GOOD, INACCURACY, MISTAKE o BLUNDER. " +
                        "Respeta el número de ply y la notación SAN exacta proporcionada."
                )
            }
        )
    }

    private fun createCoachConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryCoachModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = createCoachConfig(ThinkingLevel.LOW),
            systemInstruction = content {
                text(
                    "Eres el entrenador de ajedrez de Gambito. Responde siempre en español claro, directo y práctico " +
                        "explicando planes, amenazas tácticas y mejores jugadas en notación algebraica."
                )
            }
        )
    }

    private val fallbackCoachModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = createCoachConfig(ThinkingLevel.MINIMAL),
            systemInstruction = content {
                text(
                    "Eres el entrenador de ajedrez de Gambito. Responde siempre en español claro, directo y práctico " +
                        "explicando planes, amenazas tácticas y mejores jugadas en notación algebraica."
                )
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun analyzeGame(pgnGame: PgnGame): GameAnalysisReport {
        val movesToAnalyze = pgnGame.moves.take(80)
        val movesPayload = movesToAnalyze.joinToString("\n") { m ->
            val moveNum = (m.ply + 1) / 2
            val side = if (m.ply % 2 == 1) "Blancas" else "Negras"
            val heuristicEval = String.format(java.util.Locale.US, "%+.2f", m.evalCpAfter / 100.0)
            "ply=${m.ply} ($moveNum. $side) san=${m.san} eval_material_aprox=$heuristicEval fen_despues=${m.fenAfter}"
        }

        val prompt = """
Analiza la siguiente partida de ajedrez jugada por jugada en español:
Evento: ${pgnGame.event}
Blancas: ${pgnGame.whiteName}
Negras: ${pgnGame.blackName}
Resultado: ${pgnGame.result}

Lista exacta de jugadas (${movesToAnalyze.size} plies):
$movesPayload

Devuelve exactamente ${movesToAnalyze.size} elementos en "moves" (uno por cada ply del 1 al ${movesToAnalyze.size}).
Usa BRILLIANT para sacrificios ganadores profundos, GREAT para únicas jugadas difíciles, BEST para la mejor jugada, EXCELLENT para jugadas muy fuertes, GOOD para jugadas sólidas, INACCURACY para imprecisiones leves, MISTAKE para errores claros y BLUNDER para errores graves que pierden ventaja decisiva o material.
        """.trimIndent()

        val jsonString = runWithFallback(primaryAnalysisModel, fallbackAnalysisModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("La IA devolvió una respuesta vacía.")
        }

        val root = JSONObject(jsonString)
        val whiteAcc = root.optInt("whiteAccuracy", 78).coerceIn(0, 100)
        val blackAcc = root.optInt("blackAccuracy", 75).coerceIn(0, 100)
        val summary = root.optString("summary", "Partida analizada por la IA de Gambito.")
        val keyTakeaway = root.optString("keyTakeaway", "Revisa las jugadas marcadas como Imprecisión o Blunder.")
        val movesArray = root.optJSONArray("moves")

        val analyzedByPly = mutableMapOf<Int, JSONObject>()
        if (movesArray != null) {
            for (i in 0 until movesArray.length()) {
                val item = movesArray.optJSONObject(i) ?: continue
                val ply = item.optInt("ply", i + 1)
                analyzedByPly[ply] = item
            }
        }

        val details = movesToAnalyze.map { played ->
            val aiObj = analyzedByPly[played.ply]
            val rawClass = aiObj?.optString("classification", "GOOD") ?: "GOOD"
            val classification = MoveClassification.fromRaw(rawClass)
            val fallbackEvalStr = String.format(java.util.Locale.US, "%+.1f", played.evalCpAfter / 100.0)
            val evalText = aiObj?.optString("evalText", fallbackEvalStr)?.ifBlank { fallbackEvalStr } ?: fallbackEvalStr
            val whiteCp = aiObj?.optInt("whiteAdvantageCp", played.evalCpAfter.coerceIn(-1500, 1500))
                ?.coerceIn(-1500, 1500) ?: played.evalCpAfter.coerceIn(-1500, 1500)
            val bestAlt = aiObj?.optString("bestAlternative", played.san)?.ifBlank { played.san } ?: played.san
            val explanation = aiObj?.optString("explanation", "Jugada dentro de los planes habituales de la posición.")
                ?.ifBlank { "Jugada dentro de los planes habituales de la posición." }
                ?: "Jugada dentro de los planes habituales de la posición."

            AnalyzedMoveDetail(
                ply = played.ply,
                san = played.san,
                uci = played.move.toUci(),
                classification = classification,
                evalText = evalText,
                whiteAdvantageCp = whiteCp,
                bestAlternative = bestAlt,
                explanation = explanation,
                fenBefore = played.fenBefore,
                fenAfter = played.fenAfter
            )
        }

        return GameAnalysisReport(
            title = pgnGame.event,
            whiteName = pgnGame.whiteName,
            blackName = pgnGame.blackName,
            pgn = pgnGame.cleanPgn,
            whiteAccuracy = whiteAcc,
            blackAccuracy = blackAcc,
            summary = summary,
            keyTakeaway = keyTakeaway,
            moves = details
        )
    }

    fun askCoachAboutPosition(
        fen: String,
        sanMove: String,
        question: String
    ): Flow<String> = flow {
        val prompt = """
Posición actual (FEN): $fen
Última jugada realizada: $sanMove
Pregunta del alumno: $question

Explica de forma breve, clara y práctica en español qué ocurre en esta posición y qué planes recomiendas.
        """.trimIndent()

        val fullText = runWithFallback(primaryCoachModel, fallbackCoachModel) { model ->
            val acc = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    acc.append(delta)
                    emit(acc.toString())
                }
            }
            acc.toString()
        }
        if (fullText.isBlank()) {
            throw IllegalStateException("El entrenador IA no pudo generar una respuesta.")
        }
    }
}
