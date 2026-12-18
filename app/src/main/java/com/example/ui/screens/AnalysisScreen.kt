package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SampleGamesCatalog
import com.example.model.GameAnalysisReport
import com.example.model.MoveClassification
import com.example.ui.components.ChessBoard
import com.example.ui.components.ClassificationBadgeChip
import com.example.ui.components.EvaluationBar
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.AnalysisScreenState
import com.example.viewmodel.AnalysisUiState
import com.example.viewmodel.CoachUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnalysisScreen(
    uiState: AnalysisScreenState,
    onPgnChange: (String) -> Unit,
    onAnalyzeClick: () -> Unit,
    onSelectSamplePgn: (String) -> Unit,
    onResetToInput: () -> Unit,
    onStepToPly: (Int) -> Unit,
    onToggleFlip: () -> Unit,
    onSaveReport: (GameAnalysisReport) -> Unit,
    onCoachInputChange: (String) -> Unit,
    onAskCoach: (String?) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        when (val status = uiState.analysisState) {
            is AnalysisUiState.Idle, is AnalysisUiState.Error -> {
                Column(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Análisis de Partidas con IA",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Pega el PGN de tu partida o elige una partida clásica para clasificar cada jugada: Brillante, Genial, Mejor, Excelente, Buena, Imprecisión, Error o Blunder.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (status is AnalysisUiState.Error) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = status.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    Text(
                        text = "Partidas de Ejemplo Listas",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SampleGamesCatalog.games.forEach { sample ->
                            Card(
                                onClick = { onSelectSamplePgn(sample.pgn) },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(sample.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        sample.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = uiState.pgnInput,
                        onValueChange = onPgnChange,
                        label = { Text("PGN de la partida") },
                        minLines = 5,
                        maxLines = 9,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("analysis_pgn_input")
                    )

                    Button(
                        onClick = onAnalyzeClick,
                        enabled = uiState.pgnInput.isNotBlank(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("run_ai_analysis_button")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text("Analizar Partida con IA", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            is AnalysisUiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Evaluando cada jugada con IA...",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Buscando jugadas brillantes, imprecisiones y blunders tácticos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            is AnalysisUiState.Success -> {
                val report = status.report
                val currentDetail = uiState.currentMoveDetail
                val counts = report.moves.groupingBy { it.classification }.eachCount()
                val badgeOnSquare = if (currentDetail != null && uiState.lastMoveSquares != null) {
                    uiState.lastMoveSquares!!.second to currentDetail.classification
                } else null

                Column(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = onResetToInput) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nuevo análisis")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = report.title, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "${report.whiteName} (${report.whiteAccuracy}%) vs ${report.blackName} (${report.blackAccuracy}%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = onToggleFlip) {
                            Icon(Icons.Filled.FlipCameraAndroid, contentDescription = "Voltear tablero")
                        }
                        IconButton(
                            onClick = { onSaveReport(report) },
                            enabled = !uiState.hasSavedCurrent,
                            modifier = Modifier.testTag("save_analysis_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BookmarkAdd,
                                contentDescription = "Guardar análisis",
                                tint = if (uiState.hasSavedCurrent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Evaluation Bar
                    EvaluationBar(
                        whiteAdvantageCp = currentDetail?.whiteAdvantageCp ?: 15,
                        evalText = currentDetail?.evalText ?: "0.0"
                    )

                    // Chessboard with classification badge
                    ChessBoard(
                        position = uiState.displayedPosition,
                        flipped = uiState.flipped,
                        lastMove = uiState.lastMoveSquares,
                        classificationBadge = badgeOnSquare,
                        interactive = false
                    )

                    // Playback Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { onStepToPly(uiState.currentPly - 1) },
                            enabled = uiState.currentPly > 0,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Filled.SkipPrevious, contentDescription = "Anterior")
                            Text("Anterior")
                        }
                        OutlinedButton(
                            onClick = { onStepToPly(uiState.currentPly + 1) },
                            enabled = uiState.currentPly < report.moves.size,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Siguiente")
                            Icon(Icons.Filled.SkipNext, contentDescription = "Siguiente")
                        }
                    }

                    // Move List Strip with classification colors
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(report.moves) { move ->
                            val selected = uiState.currentPly == move.ply
                            val label = if (move.ply % 2 == 1) "${(move.ply + 1) / 2}.${move.san}" else move.san
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) move.classification.color.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = if (selected) androidx.compose.foundation.BorderStroke(1.5.dp, move.classification.color) else null,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onStepToPly(move.ply) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(move.classification.color),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = move.classification.symbol,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Current Move Detail Card
                    if (currentDetail != null) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val movePrefix = if (currentDetail.ply % 2 == 1) {
                                        "${(currentDetail.ply + 1) / 2}. ${currentDetail.san}"
                                    } else {
                                        "${(currentDetail.ply + 1) / 2}... ${currentDetail.san}"
                                    }
                                    Text(
                                        text = movePrefix,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    ClassificationBadgeChip(classification = currentDetail.classification)
                                }
                                Text(
                                    text = currentDetail.explanation,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (currentDetail.bestAlternative.isNotBlank() &&
                                    currentDetail.bestAlternative != currentDetail.san &&
                                    currentDetail.classification in listOf(
                                        MoveClassification.INACCURACY,
                                        MoveClassification.MISTAKE,
                                        MoveClassification.BLUNDER
                                    )
                                ) {
                                    Text(
                                        text = "Mejor alternativa recomendada: ${currentDetail.bestAlternative}",
                                        fontFamily = MonoFontFamily,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }

                    // Full Classification Summary Chips
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Resumen de Precisión de la Partida",
                                style = MaterialTheme.typography.titleMedium
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MoveClassification.entries.forEach { cls ->
                                    ClassificationBadgeChip(
                                        classification = cls,
                                        count = counts[cls] ?: 0
                                    )
                                }
                            }
                            Text(
                                text = report.summary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Consejo clave: ${report.keyTakeaway}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Ask AI Coach about current board position
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Preguntar al Entrenador IA sobre esta posición",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = uiState.coachInput,
                                    onValueChange = onCoachInputChange,
                                    placeholder = { Text("¿Por qué fue buena o mala esta jugada?") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onAskCoach(null) },
                                    enabled = uiState.coachInput.isNotBlank() && uiState.coachState !is CoachUiState.Loading
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar pregunta al entrenador")
                                }
                            }

                            when (val cState = uiState.coachState) {
                                is CoachUiState.Idle -> Unit
                                is CoachUiState.Loading -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                        Text("Pensando...", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                is CoachUiState.Streaming -> {
                                    Text(text = cState.text, style = MaterialTheme.typography.bodyMedium)
                                }
                                is CoachUiState.Success -> {
                                    Text(text = cState.text, style = MaterialTheme.typography.bodyMedium)
                                }
                                is CoachUiState.Error -> {
                                    Text(
                                        text = cState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
