package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.PieceColor
import com.example.chess.Square
import com.example.model.PuzzleItem
import com.example.model.TrainingProgress
import com.example.model.UserProfile
import com.example.ui.components.ChessBoard
import com.example.ui.components.PromotionDialog
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.PuzzleStatus
import com.example.viewmodel.PuzzlesUiState

@Composable
fun PuzzlesScreen(
    uiState: PuzzlesUiState,
    userProfile: UserProfile?,
    completedProgress: List<TrainingProgress>,
    onSelectPuzzle: (Int) -> Unit,
    onSquareTap: (Square) -> Unit,
    onChoosePromotion: (com.example.chess.PieceType) -> Unit,
    onDismissPromotion: () -> Unit,
    onToggleHint: () -> Unit,
    onRetry: () -> Unit,
    onNextPuzzle: () -> Unit
) {
    val puzzle = uiState.currentPuzzle
    val solvedIds = completedProgress.filter { it.itemType == "puzzle" }.map { it.itemKey }.toSet()

    if (uiState.pendingPromotion != null) {
        PromotionDialog(
            color = uiState.playerColor,
            onSelect = onChoosePromotion,
            onDismiss = onDismissPromotion
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with Elo & Streak
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = puzzle.title,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "${puzzle.theme} • Nivel ${puzzle.elo} Elo",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "Elo ${userProfile?.puzzleElo ?: 800}",
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Racha ${userProfile?.puzzleStreak ?: 0}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Puzzle Picker Strip
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                itemsIndexed(uiState.puzzles) { idx, item ->
                    val isDone = item.id in solvedIds
                    FilterChip(
                        selected = idx == uiState.currentIndex,
                        onClick = { onSelectPuzzle(idx) },
                        label = {
                            Text(
                                text = "#${idx + 1} (${item.elo})",
                                fontFamily = MonoFontFamily
                            )
                        },
                        leadingIcon = if (isDone) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Resuelto",
                                    tint = EmeraldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null
                    )
                }
            }

            // Interactive Board
            ChessBoard(
                position = uiState.position,
                flipped = uiState.playerColor == PieceColor.BLACK,
                selectedSquare = uiState.selectedSquare,
                legalTargets = uiState.legalTargets,
                lastMove = uiState.lastMove,
                hintMove = uiState.hintMove,
                interactive = uiState.status != PuzzleStatus.SOLVED && !uiState.isOpponentReplying,
                onSquareTap = onSquareTap
            )

            // Feedback Banner
            val bannerColor = when (uiState.status) {
                PuzzleStatus.SOLVED -> EmeraldAccent.copy(alpha = 0.16f)
                PuzzleStatus.WRONG_MOVE -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                PuzzleStatus.IN_PROGRESS -> MaterialTheme.colorScheme.surfaceVariant
            }
            val bannerTextColor = when (uiState.status) {
                PuzzleStatus.SOLVED -> EmeraldAccent
                PuzzleStatus.WRONG_MOVE -> MaterialTheme.colorScheme.error
                PuzzleStatus.IN_PROGRESS -> MaterialTheme.colorScheme.onSurface
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = bannerColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = when (uiState.status) {
                            PuzzleStatus.SOLVED -> "¡Puzle Resuelto!"
                            PuzzleStatus.WRONG_MOVE -> "Jugada Incorrecta"
                            PuzzleStatus.IN_PROGRESS -> if (uiState.playerColor == PieceColor.WHITE) "Juegan Blancas" else "Juegan Negras"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = bannerTextColor
                    )
                    Text(
                        text = uiState.feedbackMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (uiState.showHintText && uiState.status != PuzzleStatus.SOLVED) {
                        Text(
                            text = "Pista: ${puzzle.hint}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleHint,
                    enabled = uiState.status != PuzzleStatus.SOLVED,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("puzzle_hint_button")
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Pista")
                }
                OutlinedButton(
                    onClick = onRetry,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("puzzle_retry_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Reintentar")
                }
                Button(
                    onClick = onNextPuzzle,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("puzzle_next_button")
                ) {
                    Text("Siguiente")
                    Spacer(Modifier.size(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
