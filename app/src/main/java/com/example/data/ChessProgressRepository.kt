package com.example.data

import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.AnalyzedGameRecord
import com.example.model.GameAnalysisReport
import com.example.model.MoveClassification
import com.example.model.TrainingProgress
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ChessProgressRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Debes iniciar sesión con Google para guardar tu progreso.")
    }

    suspend fun ensureUserProfile(displayName: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Sin sesión activa"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "Ajedrecista" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "puzzleElo" to 800L,
                    "puzzlesSolved" to 0L,
                    "puzzleStreak" to 0L,
                    "lessonsCompletedCount" to 0L,
                    "openingsLearnedCount" to 0L,
                    "botsDefeatedCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "El ID de usuario no puede estar vacío." }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeTrainingProgress(userId: String): Flow<List<TrainingProgress>> = flow {
        require(userId.isNotBlank()) { "El ID de usuario no puede estar vacío." }
        val path = "users/$userId/progress"
        emitAll(
            db.collection("users").document(userId).collection("progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TrainingProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAnalyzedGames(userId: String): Flow<List<AnalyzedGameRecord>> = flow {
        require(userId.isNotBlank()) { "El ID de usuario no puede estar vacío." }
        val path = "users/$userId/analyzed_games"
        emitAll(
            db.collection("users").document(userId).collection("analyzed_games")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AnalyzedGameRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun recordPuzzleResult(
        puzzleId: String,
        puzzleTitle: String,
        solved: Boolean,
        newElo: Long,
        newStreak: Long,
        newSolvedCount: Long
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("No autenticado"))
        val profilePath = "users/$uid"
        return try {
            requireUserId()
            // Update profile stats
            db.collection("users").document(uid).update(
                mapOf(
                    "puzzleElo" to newElo.coerceIn(0L, 4000L),
                    "puzzlesSolved" to newSolvedCount.coerceIn(0L, 100000L),
                    "puzzleStreak" to newStreak.coerceIn(0L, 10000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (solved) {
                upsertProgress(
                    uid = uid,
                    itemType = "puzzle",
                    itemKey = puzzleId,
                    title = puzzleTitle,
                    status = "completed",
                    score = newElo.coerceIn(0L, 4000L)
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, profilePath)
            Result.failure(e)
        }
    }

    suspend fun recordLessonCompleted(
        lessonId: String,
        lessonTitle: String,
        totalLessonsCompleted: Long
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("No autenticado"))
        return try {
            requireUserId()
            upsertProgress(
                uid = uid,
                itemType = "lesson",
                itemKey = lessonId,
                title = lessonTitle,
                status = "completed",
                score = 100L
            )
            db.collection("users").document(uid).update(
                mapOf(
                    "lessonsCompletedCount" to totalLessonsCompleted.coerceIn(0L, 1000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/progress/$lessonId")
            Result.failure(e)
        }
    }

    suspend fun recordOpeningLearned(
        openingId: String,
        openingName: String,
        totalOpeningsLearned: Long
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("No autenticado"))
        return try {
            requireUserId()
            upsertProgress(
                uid = uid,
                itemType = "opening",
                itemKey = openingId,
                title = openingName,
                status = "mastered",
                score = 100L
            )
            db.collection("users").document(uid).update(
                mapOf(
                    "openingsLearnedCount" to totalOpeningsLearned.coerceIn(0L, 1000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/progress/$openingId")
            Result.failure(e)
        }
    }

    suspend fun recordBotDefeated(
        botId: String,
        botName: String,
        botElo: Int,
        totalBotsDefeated: Long
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("No autenticado"))
        return try {
            requireUserId()
            upsertProgress(
                uid = uid,
                itemType = "bot",
                itemKey = botId,
                title = "$botName ($botElo Elo)",
                status = "completed",
                score = botElo.toLong().coerceIn(0L, 4000L)
            )
            db.collection("users").document(uid).update(
                mapOf(
                    "botsDefeatedCount" to totalBotsDefeated.coerceIn(0L, 1000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/progress/$botId")
            Result.failure(e)
        }
    }

    suspend fun saveAnalyzedGame(report: GameAnalysisReport): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("No autenticado"))
        var docPath = "users/$uid/analyzed_games"
        return try {
            requireUserId()
            val docRef = db.collection("users").document(uid).collection("analyzed_games").document()
            docPath = docRef.path

            val counts = report.moves.groupingBy { it.classification }.eachCount()
            val payload = mapOf(
                "userId" to uid,
                "title" to report.title.trim().ifBlank { "Partida Analizada" }.take(140),
                "whiteName" to report.whiteName.trim().ifBlank { "Blancas" }.take(80),
                "blackName" to report.blackName.trim().ifBlank { "Negras" }.take(80),
                "pgn" to report.pgn.trim().ifBlank { "1. e4" }.take(12000),
                "whiteAccuracy" to report.whiteAccuracy.toLong().coerceIn(0L, 100L),
                "blackAccuracy" to report.blackAccuracy.toLong().coerceIn(0L, 100L),
                "summary" to report.summary.trim().ifBlank { "Análisis completado." }.take(2500),
                "keyTakeaway" to report.keyTakeaway.trim().ifBlank { "Revisa las imprecisiones tácticas." }.take(1000),
                "brilliantCount" to (counts[MoveClassification.BRILLIANT] ?: 0).toLong(),
                "greatCount" to (counts[MoveClassification.GREAT] ?: 0).toLong(),
                "bestCount" to (counts[MoveClassification.BEST] ?: 0).toLong(),
                "excellentCount" to (counts[MoveClassification.EXCELLENT] ?: 0).toLong(),
                "goodCount" to (counts[MoveClassification.GOOD] ?: 0).toLong(),
                "inaccuracyCount" to (counts[MoveClassification.INACCURACY] ?: 0).toLong(),
                "mistakeCount" to (counts[MoveClassification.MISTAKE] ?: 0).toLong(),
                "blunderCount" to (counts[MoveClassification.BLUNDER] ?: 0).toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAnalyzedGame(gameId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("No autenticado"))
        val path = "users/$uid/analyzed_games/$gameId"
        return try {
            requireUserId()
            require(gameId.isNotBlank()) { "El ID de partida no puede estar vacío." }
            db.collection("users").document(uid).collection("analyzed_games").document(gameId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private suspend fun upsertProgress(
        uid: String,
        itemType: String,
        itemKey: String,
        title: String,
        status: String,
        score: Long
    ) {
        val docId = "${itemType}_$itemKey".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
        val docRef = db.collection("users").document(uid).collection("progress").document(docId)
        val snap = docRef.get().await()
        val safeTitle = title.trim().ifBlank { itemKey }.take(140)
        if (snap.exists()) {
            docRef.update(
                mapOf(
                    "title" to safeTitle,
                    "status" to status,
                    "score" to score.coerceIn(0L, 4000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "itemType" to itemType,
                    "itemKey" to itemKey.take(100),
                    "title" to safeTitle,
                    "status" to status,
                    "score" to score.coerceIn(0L, 4000L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }
}
