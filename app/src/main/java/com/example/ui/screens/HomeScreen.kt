package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AnalyzedGameRecord
import com.example.model.UserProfile
import com.example.ui.components.StatPill
import com.example.ui.theme.ClassBlunder
import com.example.ui.theme.ClassBrilliant
import com.example.ui.theme.ClassInaccuracy
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.DataUiState

@Composable
fun HomeScreen(
    profileState: DataUiState<UserProfile>,
    analyzedGamesState: DataUiState<List<AnalyzedGameRecord>>,
    onNavigatePuzzles: () -> Unit,
    onNavigateLessons: () -> Unit,
    onNavigateOpenings: () -> Unit,
    onNavigateBots: () -> Unit,
    onNavigateAnalysis: () -> Unit,
    onOpenSavedAnalysis: (AnalyzedGameRecord) -> Unit,
    onDeleteSavedAnalysis: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val profile = (profileState as? DataUiState.Success)?.data

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Hola, ${profile?.displayName ?: "Maestro"}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Academia gratuita • Todo desbloqueado",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Cerrar sesión",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onNavigatePuzzles)
                        .testTag("home_hero_card")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_chess_hero),
                        contentDescription = "Entrenamiento táctico Gambito",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xE80E1311),
                                        Color(0x700E1311)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "DESAFÍO DIARIO",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Entrena tu visión táctica",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFFF3EFE6)
                        )
                        Text(
                            text = "Resuelve puzles, sube tu Elo y analiza cada error con IA.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD6D0C5)
                        )
                    }
                }
            }

            // Stats Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatPill(
                        label = "Elo Puzles",
                        value = "${profile?.puzzleElo ?: 800}",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    StatPill(
                        label = "Resueltos",
                        value = "${profile?.puzzlesSolved ?: 0}",
                        accent = EmeraldAccent,
                        modifier = Modifier.weight(1f)
                    )
                    StatPill(
                        label = "Racha",
                        value = "${profile?.puzzleStreak ?: 0}",
                        accent = ClassBrilliant,
                        modifier = Modifier.weight(1f)
                    )
                    StatPill(
                        label = "Lecciones",
                        value = "${profile?.lessonsCompletedCount ?: 0}",
                        accent = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick Modules Grid
            item {
                Text(
                    text = "Modos de Entrenamiento",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickModuleCard(
                            title = "Puzles Tácticos",
                            subtitle = "Mates, horquillas y sacrificios",
                            icon = Icons.Filled.Extension,
                            accent = MaterialTheme.colorScheme.primary,
                            onClick = onNavigatePuzzles,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_puzzles_card")
                        )
                        QuickModuleCard(
                            title = "Lecciones",
                            subtitle = "Principiante a Avanzado",
                            icon = Icons.Filled.School,
                            accent = EmeraldAccent,
                            onClick = onNavigateLessons,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_lessons_card")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickModuleCard(
                            title = "Aperturas Gratis",
                            subtitle = "Todas las líneas sin pagar",
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            accent = ClassBrilliant,
                            onClick = onNavigateOpenings,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_openings_card")
                        )
                        QuickModuleCard(
                            title = "Bots por Elo",
                            subtitle = "Rivales de 450 a 2200 Elo",
                            icon = Icons.Filled.SmartToy,
                            accent = MaterialTheme.colorScheme.tertiary,
                            onClick = onNavigateBots,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_bots_card")
                        )
                    }
                    Card(
                        onClick = onNavigateAnalysis,
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_analysis_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Análisis de Partidas con IA",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Detecta Blunder, Imprecisión, Buena, Excelente, Mejor, Genial y Brillante.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // Recent Saved AI Analyses
            item {
                Text(
                    text = "Historial de Análisis IA",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            when (analyzedGamesState) {
                is DataUiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(26.dp))
                        }
                    }
                }
                is DataUiState.Error -> {
                    item {
                        Text(
                            text = analyzedGamesState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                is DataUiState.Success -> {
                    val games = analyzedGamesState.data
                    if (games.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "Aún no has guardado análisis. Abre la pestaña Análisis o juega contra un bot y toca 'Analizar con IA'.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(games, key = { it.id }) { record ->
                            SavedGameCard(
                                record = record,
                                onOpen = { onOpenSavedAnalysis(record) },
                                onDelete = { onDeleteSavedAnalysis(record.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickModuleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.16f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SavedGameCard(
    record: AnalyzedGameRecord,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = record.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${record.whiteName} (${record.whiteAccuracy}%) vs ${record.blackName} (${record.blackAccuracy}%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "!! ${record.brilliantCount}",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = ClassBrilliant,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = "?! ${record.inaccuracyCount}",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = ClassInaccuracy,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = "?? ${record.blunderCount}",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = ClassBlunder,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Eliminar análisis guardado",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
