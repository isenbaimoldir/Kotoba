package com.example.kotoba.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.kotoba.R
import com.example.kotoba.ui.components.CategoryChip
import com.example.kotoba.ui.components.EmptyState
import com.example.kotoba.ui.components.WordCard
import com.example.kotoba.ui.theme.KotobaTheme
import com.example.kotoba.ui.theme.Spacing
import com.example.kotoba.ui.viewmodel.VocabularyUiState
import com.example.kotoba.ui.viewmodel.VocabularyViewModel
import com.example.kotoba.util.NotificationHelper
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabularyListScreen(
    onWordClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VocabularyViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        if (isGranted) {
            NotificationHelper.showStudyReminder(context)
            Toast.makeText(context, "Study reminder sent!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Notification permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    val categories = listOf(
        stringResource(R.string.category_all),
        "N5",
        "N4",
        "N3",
        "N2",
        "N1",
    )
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var searchQuery by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Text(
                        text = stringResource(R.string.title_vocabulary_list),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            val triggerReminder = {
                                NotificationHelper.showStudyReminder(context)
                                NotificationHelper.showStudyReminderDelayed(context, 5000L)
                                Toast.makeText(
                                    context,
                                    "Notification sent! Exit app now to test in 5 seconds.",
                                    Toast.LENGTH_LONG,
                                ).show()
                            }

                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val hasPermission = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS,
                                ) == PackageManager.PERMISSION_GRANTED

                                if (hasPermission) {
                                    triggerReminder()
                                } else {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                triggerReminder()
                            }
                        },
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_notification),
                            contentDescription = "Study Reminder Notification",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search English, kanji, or kana...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        TextButton(onClick = { searchQuery = "" }) {
                            Text("Clear")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.medium, vertical = Spacing.small),
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = Spacing.medium, vertical = Spacing.small),
                horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            ) {
                items(categories) { category ->
                    CategoryChip(
                        category = category,
                        isSelected = category == selectedCategory,
                        onClick = { selectedCategory = category },
                    )
                }
            }

            // Exhaustive state handling as specified by architectural pattern
            when (val state = uiState) {
                is VocabularyUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                is VocabularyUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(Spacing.large),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(Spacing.medium))
                        Button(onClick = { viewModel.getItems() }) {
                            Text(text = "Retry")
                        }
                    }
                }
                is VocabularyUiState.Success -> {
                    val filteredWords = remember(selectedCategory, searchQuery, state.words) {
                        val categoryFiltered = if (selectedCategory == categories.first()) {
                            state.words
                        } else {
                            state.words.filter { it.category.equals(selectedCategory, ignoreCase = true) }
                        }

                        val trimmedQuery = searchQuery.trim()
                        if (trimmedQuery.isEmpty()) {
                            categoryFiltered
                        } else {
                            val normalizedQuery = trimmedQuery.katakanaToHiragana().lowercase()
                            categoryFiltered.filter { word ->
                                word.english.contains(trimmedQuery, ignoreCase = true) ||
                                        word.kanji.contains(trimmedQuery, ignoreCase = true) ||
                                        word.kana.katakanaToHiragana().lowercase().contains(normalizedQuery)
                            }
                        }
                    }

                    if (filteredWords.isEmpty()) {
                        EmptyState(
                            title = if (searchQuery.isNotBlank()) "No matching words" else stringResource(R.string.empty_vocabulary_title),
                            message = if (searchQuery.isNotBlank()) "Try searching with a different English meaning, kanji, or reading." else stringResource(R.string.empty_vocabulary_message),
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(Spacing.medium),
                            verticalArrangement = Arrangement.spacedBy(Spacing.small),
                        ) {
                            items(
                                items = filteredWords,
                                key = { it.id },
                            ) { word ->
                                WordCard(
                                    word = word,
                                    onClick = { onWordClick(word.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Converts Katakana characters (ァ–ヶ) to Hiragana (ぁ–ゖ) so reading searches match both scripts.
 */
private fun String.katakanaToHiragana(): String = buildString(length) {
    for (ch in this@katakanaToHiragana) {
        if (ch in '\u30A1'..'\u30F6') {
            append(ch - 0x60)
        } else {
            append(ch)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun VocabularyListScreenLightPreview() {
    KotobaTheme(darkTheme = false) {
        VocabularyListScreen(onWordClick = {})
    }
}

@Preview(showBackground = true)
@Composable
fun VocabularyListScreenDarkPreview() {
    KotobaTheme(darkTheme = true) {
        VocabularyListScreen(onWordClick = {})
    }
}