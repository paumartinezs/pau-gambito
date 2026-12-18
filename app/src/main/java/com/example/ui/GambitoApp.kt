package com.example.ui

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ai.ChessAiRepository
import com.example.data.ChessProgressRepository
import com.example.ui.screens.AnalysisScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LearnSubTab
import com.example.ui.screens.PlayBotScreen
import com.example.ui.screens.PuzzlesScreen
import com.example.viewmodel.AnalysisViewModel
import com.example.viewmodel.DataUiState
import com.example.viewmodel.LessonsViewModel
import com.example.viewmodel.OpeningsViewModel
import com.example.viewmodel.PlayBotViewModel
import com.example.viewmodel.ProfileViewModel
import com.example.viewmodel.PuzzlesViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object GambitoRoutes {
    const val HOME = "home"
    const val PUZZLES = "puzzles"
    const val LEARN = "learn"
    const val BOTS = "bots"
    const val ANALYSIS = "analysis"
}

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_ITEMS = listOf(
    NavDestinationItem(GambitoRoutes.HOME, "Inicio", Icons.Filled.Home, Icons.Outlined.Home),
    NavDestinationItem(GambitoRoutes.PUZZLES, "Puzles", Icons.Filled.Extension, Icons.Outlined.Extension),
    NavDestinationItem(GambitoRoutes.LEARN, "Aprender", Icons.Filled.School, Icons.Outlined.School),
    NavDestinationItem(GambitoRoutes.BOTS, "Bots", Icons.Filled.SmartToy, Icons.Outlined.SmartToy),
    NavDestinationItem(GambitoRoutes.ANALYSIS, "Análisis", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome)
)

@Composable
fun GambitoApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedGambitoShell(
                currentUserId = user.uid,
                displayName = user.displayName ?: "Ajedrecista"
            )
        }
    }
}

@Composable
private fun AuthenticatedGambitoShell(
    currentUserId: String,
    displayName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profileVm: ProfileViewModel = viewModel(
        key = "profile_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                ProfileViewModel(ChessProgressRepository(db), currentUserId, displayName)
            }
        }
    )
    val puzzlesVm: PuzzlesViewModel = viewModel(key = "puzzles_$currentUserId") { PuzzlesViewModel() }
    val lessonsVm: LessonsViewModel = viewModel(key = "lessons_$currentUserId") { LessonsViewModel() }
    val openingsVm: OpeningsViewModel = viewModel(key = "openings_$currentUserId") { OpeningsViewModel() }
    val playBotVm: PlayBotViewModel = viewModel(key = "bots_$currentUserId") { PlayBotViewModel() }
    val analysisVm: AnalysisViewModel = viewModel(
        key = "analysis_$currentUserId",
        factory = viewModelFactory {
            initializer { AnalysisViewModel(ChessAiRepository()) }
        }
    )

    val profileState by profileVm.profileState.collectAsStateWithLifecycle()
    val progressState by profileVm.progressState.collectAsStateWithLifecycle()
    val analyzedGamesState by profileVm.analyzedGamesState.collectAsStateWithLifecycle()
    val syncMessage by profileVm.syncMessage.collectAsStateWithLifecycle()

    val puzzlesState by puzzlesVm.uiState.collectAsStateWithLifecycle()
    val lessonsState by lessonsVm.uiState.collectAsStateWithLifecycle()
    val openingsState by openingsVm.uiState.collectAsStateWithLifecycle()
    val playBotState by playBotVm.uiState.collectAsStateWithLifecycle()
    val analysisState by analysisVm.uiState.collectAsStateWithLifecycle()

    val profile = (profileState as? DataUiState.Success)?.data
    val progressList = (progressState as? DataUiState.Success)?.data.orEmpty()

    var learnTab by remember { mutableStateOf(LearnSubTab.LESSONS) }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(syncMessage) {
        val msg = syncMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            profileVm.clearSyncMessage()
        }
    }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun handleSignOut() {
        scope.launch {
            withContext(NonCancellable) {
                try {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Exception) {
                    Log.w("Auth", "Failed clearing credential state: ${e.message}")
                } finally {
                    Firebase.auth.signOut()
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        NAV_ITEMS.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = GambitoRoutes.HOME
                    ) {
                        composable(GambitoRoutes.HOME) {
                            HomeScreen(
                                profileState = profileState,
                                analyzedGamesState = analyzedGamesState,
                                onNavigatePuzzles = { navigateTo(GambitoRoutes.PUZZLES) },
                                onNavigateLessons = {
                                    learnTab = LearnSubTab.LESSONS
                                    navigateTo(GambitoRoutes.LEARN)
                                },
                                onNavigateOpenings = {
                                    learnTab = LearnSubTab.OPENINGS
                                    navigateTo(GambitoRoutes.LEARN)
                                },
                                onNavigateBots = { navigateTo(GambitoRoutes.BOTS) },
                                onNavigateAnalysis = { navigateTo(GambitoRoutes.ANALYSIS) },
                                onOpenSavedAnalysis = { record ->
                                    analysisVm.analyzePgn(record.pgn)
                                    navigateTo(GambitoRoutes.ANALYSIS)
                                },
                                onDeleteSavedAnalysis = { id -> profileVm.deleteAnalyzedGame(id) },
                                onSignOut = ::handleSignOut
                            )
                        }

                        composable(GambitoRoutes.PUZZLES) {
                            PuzzlesScreen(
                                uiState = puzzlesState,
                                userProfile = profile,
                                completedProgress = progressList,
                                onSelectPuzzle = puzzlesVm::selectPuzzle,
                                onSquareTap = { sq ->
                                    puzzlesVm.onSquareTap(sq) { puzzle, solved ->
                                        profileVm.recordPuzzleOutcome(puzzle.id, puzzle.title, puzzle.elo, solved)
                                    }
                                },
                                onChoosePromotion = { pt ->
                                    puzzlesVm.choosePromotion(pt) { puzzle, solved ->
                                        profileVm.recordPuzzleOutcome(puzzle.id, puzzle.title, puzzle.elo, solved)
                                    }
                                },
                                onDismissPromotion = puzzlesVm::dismissPromotion,
                                onToggleHint = puzzlesVm::toggleHint,
                                onRetry = puzzlesVm::retryCurrent,
                                onNextPuzzle = puzzlesVm::nextPuzzle
                            )
                        }

                        composable(GambitoRoutes.LEARN) {
                            LearnScreen(
                                selectedTab = learnTab,
                                onSelectTab = { learnTab = it },
                                lessonsState = lessonsState,
                                openingsState = openingsState,
                                progressList = progressList,
                                onSelectTier = lessonsVm::selectTier,
                                onStartLesson = lessonsVm::startLesson,
                                onCloseLesson = lessonsVm::closeLesson,
                                onLessonSquareTap = { sq ->
                                    lessonsVm.onSquareTap(sq) { lesson ->
                                        profileVm.recordLessonCompleted(lesson.id, lesson.title)
                                    }
                                },
                                onLessonHint = lessonsVm::showHint,
                                onLessonNextStep = lessonsVm::nextStep,
                                onSelectOpeningCategory = openingsVm::setCategory,
                                onOpeningSearch = openingsVm::setSearchQuery,
                                onOpenOpening = openingsVm::openOpening,
                                onCloseOpening = openingsVm::closeOpening,
                                onFlipOpeningBoard = openingsVm::toggleFlip,
                                onGoToOpeningMove = openingsVm::goToMove,
                                onStartOpeningDrill = {
                                    openingsVm.startDrill { opening ->
                                        profileVm.recordOpeningLearned(opening.id, opening.name)
                                    }
                                },
                                onOpeningDrillSquareTap = { sq ->
                                    openingsVm.onDrillSquareTap(sq) { opening ->
                                        profileVm.recordOpeningLearned(opening.id, opening.name)
                                    }
                                }
                            )
                        }

                        composable(GambitoRoutes.BOTS) {
                            PlayBotScreen(
                                uiState = playBotState,
                                progressList = progressList,
                                onStartMatch = { bot, color ->
                                    playBotVm.startMatch(bot, color) { defeated ->
                                        profileVm.recordBotDefeated(defeated.id, defeated.name, defeated.elo)
                                    }
                                },
                                onExitMatch = playBotVm::exitMatch,
                                onSquareTap = { sq ->
                                    playBotVm.onSquareTap(sq) { defeated ->
                                        profileVm.recordBotDefeated(defeated.id, defeated.name, defeated.elo)
                                    }
                                },
                                onChoosePromotion = { pt ->
                                    playBotVm.choosePromotion(pt) { defeated ->
                                        profileVm.recordBotDefeated(defeated.id, defeated.name, defeated.elo)
                                    }
                                },
                                onDismissPromotion = playBotVm::dismissPromotion,
                                onUndo = playBotVm::undoLastTurn,
                                onAnalyzeGame = {
                                    val pgn = playBotVm.buildPgn(displayName)
                                    analysisVm.analyzePgn(pgn)
                                    navigateTo(GambitoRoutes.ANALYSIS)
                                }
                            )
                        }

                        composable(GambitoRoutes.ANALYSIS) {
                            AnalysisScreen(
                                uiState = analysisState,
                                onPgnChange = analysisVm::setPgnInput,
                                onAnalyzeClick = { analysisVm.analyzePgn() },
                                onSelectSamplePgn = { pgn ->
                                    analysisVm.setPgnInput(pgn)
                                    analysisVm.analyzePgn(pgn)
                                },
                                onResetToInput = analysisVm::resetToInput,
                                onStepToPly = analysisVm::stepToPly,
                                onToggleFlip = analysisVm::toggleFlip,
                                onSaveReport = { report ->
                                    analysisVm.markSaved()
                                    profileVm.saveAnalyzedGame(report)
                                },
                                onCoachInputChange = analysisVm::setCoachInput,
                                onAskCoach = analysisVm::askCoach
                            )
                        }
                    }
                }
            }
        }
    }
}
