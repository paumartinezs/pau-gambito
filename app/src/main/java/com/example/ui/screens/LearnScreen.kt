package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.Square
import com.example.model.LessonItem
import com.example.model.LessonTier
import com.example.model.OpeningCategory
import com.example.model.OpeningItem
import com.example.model.TrainingProgress
import com.example.ui.components.ChessBoard
import com.example.ui.theme.ClassBrilliant
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.LessonsUiState
import com.example.viewmodel.OpeningsUiState

enum class LearnSubTab(val label: String) {
    LESSONS("Lecciones"),
    OPENINGS("Aperturas Gratis")
}

@Composable
fun LearnScreen(
    selectedTab: LearnSubTab,
    onSelectTab: (LearnSubTab) -> Unit,
    lessonsState: LessonsUiState,
    openingsState: OpeningsUiState,
    progressList: List<TrainingProgress>,
    onSelectTier: (LessonTier) -> Unit,
    onStartLesson: (LessonItem) -> Unit,
    onCloseLesson: () -> Unit,
    onLessonSquareTap: (Square) -> Unit,
    onLessonHint: () -> Unit,
    onLessonNextStep: () -> Unit,
    onSelectOpeningCategory: (OpeningCategory?) -> Unit,
    onOpeningSearch: (String) -> Unit,
    onOpenOpening: (OpeningItem) -> Unit,
    onCloseOpening: () -> Unit,
    onFlipOpeningBoard: () -> Unit,
    onGoToOpeningMove: (Int) -> Unit,
    onStartOpeningDrill: () -> Unit,
    onOpeningDrillSquareTap: (Square) -> Unit
) {
    // Handle system Back inside active lesson or opening detail
    if (selectedTab == LearnSubTab.LESSONS && lessonsState.activeLesson != null) {
        BackHandler(onBack = onCloseLesson)
        ActiveLessonView(
            state = lessonsState,
            onBack = onCloseLesson,
            onSquareTap = onLessonSquareTap,
            onShowHint = onLessonHint,
            onNextStep = onLessonNextStep
        )
        return
    }

    if (selectedTab == LearnSubTab.OPENINGS && openingsState.activeOpening != null) {
        BackHandler(onBack = onCloseOpening)
        ActiveOpeningView(
            state = openingsState,
            onBack = onCloseOpening,
            onFlip = onFlipOpeningBoard,
            onGoToMove = onGoToOpeningMove,
            onStartDrill = onStartOpeningDrill,
            onDrillSquareTap = onOpeningDrillSquareTap
        )
        return
    }

    val completedLessons = progressList.filter { it.itemType == "lesson" }.map { it.itemKey }.toSet()
    val learnedOpenings = progressList.filter { it.itemType == "opening" }.map { it.itemKey }.toSet()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Academia Gratuita",
                    style = MaterialTheme.typography.headlineMedium
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    LearnSubTab.entries.forEachIndexed { idx, tab ->
                        SegmentedButton(
                            selected = selectedTab == tab,
                            onClick = { onSelectTab(tab) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = idx,
                                count = LearnSubTab.entries.size
                            ),
                            modifier = Modifier.testTag("learn_tab_${tab.name.lowercase()}")
                        ) {
                            Text(tab.label)
                        }
                    }
                }
            }

            if (selectedTab == LearnSubTab.LESSONS) {
                LessonsCatalogList(
                    state = lessonsState,
                    completedLessons = completedLessons,
                    onSelectTier = onSelectTier,
                    onStartLesson = onStartLesson
                )
            } else {
                OpeningsCatalogList(
                    state = openingsState,
                    learnedOpenings = learnedOpenings,
                    onSelectCategory = onSelectOpeningCategory,
                    onSearchChange = onOpeningSearch,
                    onOpenOpening = onOpenOpening
                )
            }
        }
    }
}

@Composable
private fun LessonsCatalogList(
    state: LessonsUiState,
    completedLessons: Set<String>,
    onSelectTier: (LessonTier) -> Unit,
    onStartLesson: (LessonItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LessonTier.entries) { tier ->
                    FilterChip(
                        selected = state.selectedTier == tier,
                        onClick = { onSelectTier(tier) },
                        label = { Text(tier.label) },
                        modifier = Modifier.testTag("tier_chip_${tier.name.lowercase()}")
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${state.selectedTier.label} • ${state.selectedTier.badge}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = state.selectedTier.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(state.filteredLessons, key = { it.id }) { lesson ->
            val isDone = lesson.id in completedLessons
            Card(
                onClick = { onStartLesson(lesson) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lesson_card_${lesson.id}")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (isDone) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Lección completada",
                                    tint = EmeraldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = lesson.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${lesson.steps.size} retos interactivos • ${lesson.durationMinutes} min",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Abrir lección",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveLessonView(
    state: LessonsUiState,
    onBack: () -> Unit,
    onSquareTap: (Square) -> Unit,
    onShowHint: () -> Unit,
    onNextStep: () -> Unit
) {
    val lesson = state.activeLesson ?: return
    val step = state.currentStep ?: return
    val progress = (state.stepIndex + if (state.stepCompleted) 1 else 0).toFloat() / lesson.steps.size.toFloat()

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a lecciones")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = lesson.title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${lesson.tier.label} • Paso ${state.stepIndex + 1} de ${lesson.steps.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )

            Text(
                text = step.title,
                style = MaterialTheme.typography.titleMedium
            )

            ChessBoard(
                position = state.boardPosition,
                selectedSquare = state.selectedSquare,
                legalTargets = state.legalTargets,
                lastMove = state.lastMove,
                hintMove = state.hintMove,
                interactive = !state.stepCompleted,
                onSquareTap = onSquareTap
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = when {
                    state.stepCompleted -> EmeraldAccent.copy(alpha = 0.16f)
                    state.isErrorFeedback -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.feedbackText,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onShowHint,
                    enabled = !state.stepCompleted,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Pista")
                }
                if (state.stepCompleted && !state.lessonCompleted) {
                    Button(
                        onClick = onNextStep,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("lesson_next_step_button")
                    ) {
                        Text("Siguiente reto")
                        Spacer(Modifier.size(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                } else if (state.lessonCompleted) {
                    Button(
                        onClick = onBack,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("lesson_finish_button")
                    ) {
                        Text("¡Lección completada!")
                    }
                }
            }
        }
    }
}

@Composable
private fun OpeningsCatalogList(
    state: OpeningsUiState,
    learnedOpenings: Set<String>,
    onSelectCategory: (OpeningCategory?) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenOpening: (OpeningItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Buscar apertura o código ECO (ej. Italiana, C50)...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("Todas") }
                    )
                }
                items(OpeningCategory.entries) { cat ->
                    FilterChip(
                        selected = state.selectedCategory == cat,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat.label) }
                    )
                }
            }
        }

        items(state.filteredOpenings, key = { it.id }) { op ->
            val learned = op.id in learnedOpenings
            Card(
                onClick = { onOpenOpening(op) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("opening_card_${op.id}")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = op.eco,
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(text = op.name, style = MaterialTheme.typography.titleMedium)
                        }
                        if (learned) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Apertura dominada",
                                tint = EmeraldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = op.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Con ${op.side} • ${op.difficulty} • ${op.moves.size} jugadas clave • Gratis",
                        style = MaterialTheme.typography.labelSmall,
                        color = ClassBrilliant
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveOpeningView(
    state: OpeningsUiState,
    onBack: () -> Unit,
    onFlip: () -> Unit,
    onGoToMove: (Int) -> Unit,
    onStartDrill: () -> Unit,
    onDrillSquareTap: (Square) -> Unit
) {
    val opening = state.activeOpening ?: return
    val currentComment = if (state.currentMoveIndex == 0) {
        "Posición inicial. Avanza las jugadas o pulsa 'Practicar línea' para ejecutarla tú mismo."
    } else {
        opening.moves.getOrNull(state.currentMoveIndex - 1)?.comment ?: ""
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a aperturas")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = opening.name, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "ECO ${opening.eco} • Juegan ${opening.side} • ${opening.difficulty}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onFlip) {
                    Icon(Icons.Filled.FlipCameraAndroid, contentDescription = "Voltear tablero")
                }
            }

            ChessBoard(
                position = state.displayedPosition,
                flipped = state.flipped,
                selectedSquare = state.selectedSquare,
                legalTargets = state.legalTargets,
                lastMove = state.displayedLastMove,
                interactive = state.isDrillMode && !state.drillCompleted,
                onSquareTap = onDrillSquareTap
            )

            // Move chips navigator
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(opening.moves) { idx, note ->
                    val ply = idx + 1
                    val label = if (idx % 2 == 0) "${idx / 2 + 1}.${note.san}" else note.san
                    FilterChip(
                        selected = state.currentMoveIndex == ply,
                        onClick = { onGoToMove(ply) },
                        label = {
                            Text(text = label, fontFamily = MonoFontFamily)
                        }
                    )
                }
            }

            // Playback & Practice Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onGoToMove(state.currentMoveIndex - 1) },
                    enabled = state.currentMoveIndex > 0,
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "Jugada anterior")
                }
                OutlinedButton(
                    onClick = { onGoToMove(state.currentMoveIndex + 1) },
                    enabled = state.currentMoveIndex < opening.moves.size,
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "Siguiente jugada")
                }
                Button(
                    onClick = onStartDrill,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("opening_drill_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(4.dp))
                    Text(if (state.isDrillMode) "Reiniciar práctica" else "Practicar línea")
                }
            }

            // Current move commentary / Drill feedback
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (state.drillCompleted) EmeraldAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (state.isDrillMode) state.drillFeedback else currentComment,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp)
                )
            }

            // Key strategic ideas & trap
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Ideas Estratégicas Clave",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    opening.keyIdeas.forEach { idea ->
                        Text(
                            text = "• $idea",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Trampa Común a Vigilar",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = opening.commonTrap,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
