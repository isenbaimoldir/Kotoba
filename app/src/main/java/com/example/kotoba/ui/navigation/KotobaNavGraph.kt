package com.example.kotoba.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kotoba.R
import com.example.kotoba.domain.model.sampleWords
import com.example.kotoba.ui.screens.DecksScreen
import com.example.kotoba.ui.screens.ProgressScreen
import com.example.kotoba.ui.screens.SignUpScreen
import com.example.kotoba.ui.screens.StudyScreen
import com.example.kotoba.ui.screens.VocabularyListScreen
import com.example.kotoba.ui.screens.WordDetailScreen
import com.example.kotoba.ui.viewmodel.DecksUiState
import com.example.kotoba.ui.viewmodel.DecksViewModel
import com.example.kotoba.ui.viewmodel.VocabularyUiState
import com.example.kotoba.ui.viewmodel.VocabularyViewModel
import com.google.firebase.auth.FirebaseAuth
import org.koin.androidx.compose.koinViewModel

sealed class Screen(
    val route: String,
    val titleResId: Int,
    val iconResId: Int,
) {
    object Vocabulary : Screen("vocabulary", R.string.nav_vocabulary, R.drawable.ic_vocabulary)
    object Progress : Screen("progress", R.string.nav_progress, R.drawable.ic_progress)
    object Auth : Screen("auth", R.string.nav_auth, R.drawable.ic_cat)
    object Notes : Screen("notes", R.string.nav_notes, R.drawable.ic_decks)
    object Detail : Screen("detail/{wordId}", R.string.title_word_detail, R.drawable.ic_vocabulary) {
        fun createRoute(wordId: String): String = "detail/$wordId"
    }
    object Study : Screen("study/{sourceKey}", R.string.title_progress, R.drawable.ic_decks) {
        fun createRoute(sourceKey: String): String = "study/$sourceKey"
    }
}

@Composable
fun KotobaNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    viewModel: VocabularyViewModel = koinViewModel(),
    decksViewModel: DecksViewModel = koinViewModel(),
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val uiState by viewModel.uiState.collectAsState()
    val decksState by decksViewModel.uiState.collectAsState()

    val currentWords = when (val state = uiState) {
        is VocabularyUiState.Success -> state.words
        else -> sampleWords
    }

    val currentDecks = when (val state = decksState) {
        is DecksUiState.Success -> state.decks
        else -> emptyList()
    }

    val firebaseAuth = remember { FirebaseAuth.getInstance() }
    val startDestination = if (firebaseAuth.currentUser != null) Screen.Vocabulary.route else Screen.Auth.route

    val bottomNavItems = listOf(
        Screen.Vocabulary,
        Screen.Progress,
        Screen.Notes,
        Screen.Auth,
    )

    val showBottomBar = bottomNavItems.any { it.route == currentRoute }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    painter = painterResource(id = screen.iconResId),
                                    contentDescription = stringResource(screen.titleResId),
                                )
                            },
                            label = { Text(text = stringResource(screen.titleResId)) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(route = Screen.Vocabulary.route) {
                VocabularyListScreen(
                    onWordClick = { wordId ->
                        navController.navigate(Screen.Detail.createRoute(wordId))
                    },
                    viewModel = viewModel,
                )
            }

            composable(
                route = Screen.Detail.route,
                arguments = listOf(
                    navArgument("wordId") { type = NavType.StringType },
                ),
            ) { backStackEntry ->
                val wordId = backStackEntry.arguments?.getString("wordId") ?: "1"
                WordDetailScreen(
                    wordId = wordId,
                    words = currentWords,
                    onToggleLearned = { id ->
                        viewModel.toggleLearned(id)
                    },
                    onBackClick = {
                        navController.navigateUp()
                    },
                )
            }

            composable(route = Screen.Progress.route) {
                ProgressScreen(
                    words = currentWords,
                    onStudyLevelClick = { level ->
                        navController.navigate(Screen.Study.createRoute("jlpt:$level"))
                    },
                )
            }

            composable(
                route = Screen.Study.route,
                arguments = listOf(
                    navArgument("sourceKey") { type = NavType.StringType },
                ),
            ) { backStackEntry ->
                val sourceKey = backStackEntry.arguments?.getString("sourceKey") ?: "jlpt:N5"

                val (deckTitle, wordsToStudy) = if (sourceKey.startsWith("deck:")) {
                    val deckId = sourceKey.removePrefix("deck:")
                    val deck = currentDecks.find { it.id == deckId }
                    val title = deck?.name ?: "Deck Study"
                    val words = if (deck != null) {
                        currentWords.filter { deck.wordIds.contains(it.id) }
                    } else {
                        emptyList()
                    }
                    title to words
                } else {
                    val level = sourceKey.removePrefix("jlpt:")
                    "JLPT $level Study" to currentWords.filter { it.category.equals(level, ignoreCase = true) }
                }

                StudyScreen(
                    deckTitle = deckTitle,
                    wordsToStudy = wordsToStudy,
                    onSetLearned = { id, learned ->
                        viewModel.setLearned(id, learned)
                    },
                    onBackClick = {
                        navController.navigateUp()
                    },
                )
            }

            composable(route = Screen.Notes.route) {
                DecksScreen(
                    words = currentWords,
                    onWordClick = { wordId ->
                        navController.navigate(Screen.Detail.createRoute(wordId))
                    },
                    onStudyDeckClick = { deckId ->
                        navController.navigate(Screen.Study.createRoute("deck:$deckId"))
                    },
                    decksViewModel = decksViewModel,
                )
            }

            composable(route = Screen.Auth.route) {
                SignUpScreen(
                    onSignUpSuccess = {
                        viewModel.getItems()
                        decksViewModel.observeDecks()
                        navController.navigate(Screen.Vocabulary.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    },
                )
            }
        }
    }
}