package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.ChessBotEngine
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.ChessPosition
import com.example.chess.GameStatus
import com.example.chess.PgnParser
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.PlayedMove
import com.example.chess.Square
import com.example.data.BotCatalog
import com.example.model.BotOpponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PlayBotUiState(
    val bots: List<BotOpponent> = BotCatalog.bots,
    val selectedBot: BotOpponent? = null,
    val playerColor: PieceColor = PieceColor.WHITE,
    val position: ChessPosition = ChessEngine.initialPosition(),
    val moveHistory: List<PlayedMove> = emptyList(),
    val positionSnapshots: List<ChessPosition> = listOf(ChessEngine.initialPosition()),
    val selectedSquare: Square? = null,
    val legalTargets: Set<Square> = emptySet(),
    val lastMove: Pair<Square, Square>? = null,
    val gameStatus: GameStatus = GameStatus.ONGOING,
    val isBotThinking: Boolean = false,
    val pendingPromotion: Pair<Square, Square>? = null,
    val resultBanner: String? = null
)

class PlayBotViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PlayBotUiState())
    val uiState: StateFlow<PlayBotUiState> = _uiState.asStateFlow()

    fun startMatch(
        bot: BotOpponent,
        playerColor: PieceColor = PieceColor.WHITE,
        onBotVictory: (BotOpponent) -> Unit = {}
    ) {
        val initPos = ChessEngine.initialPosition()
        _uiState.value = PlayBotUiState(
            selectedBot = bot,
            playerColor = playerColor,
            position = initPos,
            positionSnapshots = listOf(initPos)
        )
        if (playerColor == PieceColor.BLACK) {
            triggerBotMove(onBotVictory)
        }
    }

    fun exitMatch() {
        _uiState.update { it.copy(selectedBot = null, isBotThinking = false) }
    }

    fun undoLastTurn() {
        val state = _uiState.value
        if (state.isBotThinking || state.moveHistory.isEmpty()) return
        val stepsBack = if (state.position.turn == state.playerColor && state.moveHistory.size >= 2) 2 else 1
        val newHistory = state.moveHistory.dropLast(stepsBack)
        val newSnapshots = state.positionSnapshots.dropLast(stepsBack)
        val restoredPos = newSnapshots.lastOrNull() ?: ChessEngine.initialPosition()
        val last = newHistory.lastOrNull()?.let { it.move.from to it.move.to }
        _uiState.update {
            it.copy(
                position = restoredPos,
                moveHistory = newHistory,
                positionSnapshots = newSnapshots,
                lastMove = last,
                selectedSquare = null,
                legalTargets = emptySet(),
                gameStatus = ChessEngine.gameStatus(restoredPos),
                resultBanner = null
            )
        }
    }

    fun buildPgn(playerName: String): String {
        val state = _uiState.value
        val bot = state.selectedBot
        val white = if (state.playerColor == PieceColor.WHITE) playerName else "${bot?.name ?: "Bot"} (${bot?.elo ?: 1000})"
        val black = if (state.playerColor == PieceColor.BLACK) playerName else "${bot?.name ?: "Bot"} (${bot?.elo ?: 1000})"
        val resultTag = when (state.gameStatus) {
            GameStatus.CHECKMATE -> if (state.position.turn == PieceColor.BLACK) "1-0" else "0-1"
            GameStatus.STALEMATE, GameStatus.DRAW_FIFTY_MOVE, GameStatus.DRAW_INSUFFICIENT -> "1/2-1/2"
            else -> "*"
        }
        val movetext = PgnParser.formatMoveList(state.moveHistory)
        return """
[Event "Práctica contra ${bot?.name ?: "Bot"}"]
[White "$white"]
[Black "$black"]
[Result "$resultTag"]

$movetext $resultTag
        """.trimIndent()
    }

    fun onSquareTap(
        square: Square,
        onBotVictory: (BotOpponent) -> Unit
    ) {
        val state = _uiState.value
        if (state.selectedBot == null || state.isBotThinking) return
        if (state.gameStatus != GameStatus.ONGOING && state.gameStatus != GameStatus.CHECK) return
        if (state.position.turn != state.playerColor) return

        val selected = state.selectedSquare
        if (selected != null && square in state.legalTargets) {
            val matching = ChessEngine.legalMovesFrom(state.position, selected).filter { it.to == square }
            if (matching.any { it.promotion != null }) {
                _uiState.update { it.copy(pendingPromotion = selected to square) }
                return
            }
            val move = matching.firstOrNull() ?: return
            applyHumanMove(move, onBotVictory)
            return
        }

        val piece = state.position.pieceAt(square)
        if (piece != null && piece.color == state.playerColor) {
            val targets = ChessEngine.legalMovesFrom(state.position, square).map { it.to }.toSet()
            _uiState.update { it.copy(selectedSquare = square, legalTargets = targets) }
        } else {
            _uiState.update { it.copy(selectedSquare = null, legalTargets = emptySet()) }
        }
    }

    fun choosePromotion(
        type: PieceType,
        onBotVictory: (BotOpponent) -> Unit
    ) {
        val state = _uiState.value
        val (from, to) = state.pendingPromotion ?: return
        val move = ChessEngine.legalMovesFrom(state.position, from)
            .firstOrNull { it.to == to && it.promotion == type }
            ?: return
        _uiState.update { it.copy(pendingPromotion = null) }
        applyHumanMove(move, onBotVictory)
    }

    fun dismissPromotion() {
        _uiState.update { it.copy(pendingPromotion = null, selectedSquare = null, legalTargets = emptySet()) }
    }

    private fun applyHumanMove(
        move: ChessMove,
        onBotVictory: (BotOpponent) -> Unit
    ) {
        val state = _uiState.value
        val bot = state.selectedBot ?: return
        val fenBefore = ChessEngine.toFen(state.position)
        val san = ChessEngine.toSan(state.position, move)
        val nextPos = ChessEngine.makeMove(state.position, move)
        val fenAfter = ChessEngine.toFen(nextPos)
        val status = ChessEngine.gameStatus(nextPos)

        val played = PlayedMove(
            ply = state.moveHistory.size + 1,
            san = san,
            move = move,
            fenBefore = fenBefore,
            fenAfter = fenAfter,
            evalCpAfter = ChessEngine.evaluateStatic(nextPos)
        )

        val banner = statusBanner(status, nextPos.turn, state.playerColor, bot)
        if (status == GameStatus.CHECKMATE && nextPos.turn != state.playerColor) {
            onBotVictory(bot)
        }

        _uiState.update {
            it.copy(
                position = nextPos,
                moveHistory = it.moveHistory + played,
                positionSnapshots = it.positionSnapshots + nextPos,
                selectedSquare = null,
                legalTargets = emptySet(),
                lastMove = move.from to move.to,
                gameStatus = status,
                resultBanner = banner
            )
        }

        if (status == GameStatus.ONGOING || status == GameStatus.CHECK) {
            triggerBotMove(onBotVictory)
        }
    }

    private fun triggerBotMove(onBotVictory: (BotOpponent) -> Unit) {
        val state = _uiState.value
        val bot = state.selectedBot ?: return
        _uiState.update { it.copy(isBotThinking = true) }

        viewModelScope.launch {
            val currentPos = _uiState.value.position
            val historySans = _uiState.value.moveHistory.map { it.san }
            val botMove = withContext(Dispatchers.Default) {
                ChessBotEngine.chooseMove(currentPos, bot.elo, historySans)
            }
            delay(320)
            if (botMove == null) {
                _uiState.update { it.copy(isBotThinking = false) }
                return@launch
            }
            val fenBefore = ChessEngine.toFen(currentPos)
            val san = ChessEngine.toSan(currentPos, botMove)
            val nextPos = ChessEngine.makeMove(currentPos, botMove)
            val fenAfter = ChessEngine.toFen(nextPos)
            val status = ChessEngine.gameStatus(nextPos)

            val played = PlayedMove(
                ply = _uiState.value.moveHistory.size + 1,
                san = san,
                move = botMove,
                fenBefore = fenBefore,
                fenAfter = fenAfter,
                evalCpAfter = ChessEngine.evaluateStatic(nextPos)
            )
            val banner = statusBanner(status, nextPos.turn, _uiState.value.playerColor, bot)
            _uiState.update {
                it.copy(
                    position = nextPos,
                    moveHistory = it.moveHistory + played,
                    positionSnapshots = it.positionSnapshots + nextPos,
                    lastMove = botMove.from to botMove.to,
                    gameStatus = status,
                    isBotThinking = false,
                    resultBanner = banner
                )
            }
        }
    }

    private fun statusBanner(
        status: GameStatus,
        turnAfter: PieceColor,
        playerColor: PieceColor,
        bot: BotOpponent
    ): String? = when (status) {
        GameStatus.CHECKMATE -> if (turnAfter != playerColor) {
            "¡Jaque mate! Has vencido a ${bot.name} (${bot.elo} Elo)."
        } else {
            "${bot.name} te dio jaque mate. ¡Analiza la partida para ver tus errores!"
        }
        GameStatus.STALEMATE -> "Tablas por rey ahogado."
        GameStatus.DRAW_FIFTY_MOVE -> "Tablas por regla de 50 jugadas."
        GameStatus.DRAW_INSUFFICIENT -> "Tablas por material insuficiente."
        else -> null
    }
}
