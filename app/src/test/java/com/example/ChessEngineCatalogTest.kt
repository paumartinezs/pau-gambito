package com.example

import com.example.chess.ChessBotEngine
import com.example.chess.ChessEngine
import com.example.chess.PgnParser
import com.example.data.LessonCatalog
import com.example.data.OpeningCatalog
import com.example.data.PuzzleCatalog
import com.example.data.SampleGamesCatalog
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessEngineCatalogTest {

    @Test
    fun allPuzzlesHaveValidLegalSolutionLines() {
        assertTrue(PuzzleCatalog.puzzles.isNotEmpty())
        for (puzzle in PuzzleCatalog.puzzles) {
            var pos = ChessEngine.fromFen(puzzle.fen)
            assertTrue("Puzzle ${puzzle.id} has empty solution", puzzle.solutionUci.isNotEmpty())
            for ((idx, uci) in puzzle.solutionUci.withIndex()) {
                val move = ChessEngine.parseUci(pos, uci)
                assertNotNull("Puzzle ${puzzle.id} step $idx move '$uci' is illegal in FEN '${ChessEngine.toFen(pos)}'", move)
                pos = ChessEngine.makeMove(pos, move!!)
            }
        }
    }

    @Test
    fun allLessonsHaveValidLegalStepMoves() {
        assertTrue(LessonCatalog.lessons.isNotEmpty())
        for (lesson in LessonCatalog.lessons) {
            assertTrue("Lesson ${lesson.id} has no steps", lesson.steps.isNotEmpty())
            for ((idx, step) in lesson.steps.withIndex()) {
                val pos = ChessEngine.fromFen(step.fen)
                val move = ChessEngine.parseUci(pos, step.expectedMoveUci)
                assertNotNull("Lesson ${lesson.id} step $idx move '${step.expectedMoveUci}' is illegal", move)
            }
        }
    }

    @Test
    fun allOpeningsParseCleanlyFromStart() {
        assertTrue(OpeningCatalog.openings.isNotEmpty())
        for (opening in OpeningCatalog.openings) {
            var pos = ChessEngine.initialPosition()
            assertTrue("Opening ${opening.id} has no moves", opening.moves.isNotEmpty())
            for ((idx, note) in opening.moves.withIndex()) {
                val move = ChessEngine.parseSan(pos, note.san)
                assertNotNull("Opening ${opening.id} ply $idx '${note.san}' failed to parse", move)
                pos = ChessEngine.makeMove(pos, move!!)
            }
        }
    }

    @Test
    fun allSampleGamesParseViaPgnParser() {
        for (sample in SampleGamesCatalog.games) {
            val result = PgnParser.parse(sample.pgn)
            assertTrue("Sample ${sample.id} failed PGN parse: ${result.exceptionOrNull()}", result.isSuccess)
            assertTrue(result.getOrThrow().moves.isNotEmpty())
        }
    }

    @Test
    fun botsReturnLegalMovesAcrossEloTiers() {
        val pos = ChessEngine.initialPosition()
        for (elo in listOf(450, 800, 1150, 1500, 1850, 2200)) {
            val move = ChessBotEngine.chooseMove(pos, elo, emptyList())
            assertNotNull("Bot at Elo $elo returned null", move)
            assertTrue("Bot move not legal", move in ChessEngine.legalMoves(pos))
        }
    }
}
