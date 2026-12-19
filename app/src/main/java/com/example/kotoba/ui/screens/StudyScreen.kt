package com.example.kotoba.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kotoba.R
import com.example.kotoba.domain.model.Word
import com.example.kotoba.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    deckTitle: String,
    wordsToStudy: List<Word>,
    onSetLearned: (wordId: String, isLearned: Boolean) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Prioritize unlearned words first, then learned words if none remain
    val initialQueue = remember(wordsToStudy) {
        val unlearned = wordsToStudy.filter { !it.isLearned }
        (if (unlearned.isNotEmpty()) unlearned else wordsToStudy).shuffled()
    }

    val queue = remember(initialQueue) {
        mutableStateListOf<Word>().apply { addAll(initialQueue) }
    }
    var showAnswer by remember { mutableStateOf(false) }
    var reviewedCount by remember { mutableIntStateOf(0) }

    val currentWord = queue.firstOrNull()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Column {
                        Text(
                            text = deckTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        if (currentWord != null) {
                            Text(
                                text = "${queue.size} remaining • $reviewedCount reviewed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(Spacing.minTouchTarget),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_back),
                            contentDescription = stringResource(R.string.cd_back),
                            tint = MaterialTheme.colorScheme.onSurface,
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
                .padding(innerPadding)
                .padding(Spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            if (currentWord == null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Spacing.medium),
                    ) {
                        Text(
                            text = if (wordsToStudy.isEmpty()) "No words in this deck yet" else "Session Complete!",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = if (wordsToStudy.isEmpty()) {
                                "Add words to this deck from Vocabulary first."
                            } else {
                                "You reviewed $reviewedCount cards in $deckTitle."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(Spacing.small))
                        if (wordsToStudy.isNotEmpty()) {
                            Button(
                                onClick = {
                                    queue.clear()
                                    queue.addAll(wordsToStudy.shuffled())
                                    reviewedCount = 0
                                    showAnswer = false
                                },
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("Study Again")
                            }
                        }
                        Button(
                            onClick = onBackClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            ),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Back")
                        }
                    }
                }
            } else {
                // Flashcard
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = Spacing.medium)
                        .clickable { showAnswer = !showAnswer },
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(Spacing.large),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = currentWord.category,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(Spacing.medium))
                        Text(
                            text = currentWord.kanji,
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )

                        AnimatedVisibility(visible = showAnswer) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(top = Spacing.large),
                            ) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = Spacing.medium))
                                Text(
                                    text = currentWord.kana,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(Spacing.small))
                                Text(
                                    text = currentWord.english,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }

                        if (!showAnswer) {
                            Spacer(modifier = Modifier.height(Spacing.extraLarge))
                            Text(
                                text = "Tap card to show answer",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Bottom action area
                if (!showAnswer) {
                    Button(
                        onClick = { showAnswer = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text(
                            text = "Show Answer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AnkiButton(
                            label = "Again",
                            subLabel = "Now",
                            color = Color(0xFFD32F2F),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val word = queue.removeAt(0)
                                onSetLearned(word.id, false)
                                val reinsertIndex = minOf(2, queue.size)
                                queue.add(reinsertIndex, word.copy(isLearned = false))
                                reviewedCount++
                                showAnswer = false
                            },
                        )
                        AnkiButton(
                            label = "Hard",
                            subLabel = "Soon",
                            color = Color(0xFFED6C02),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val word = queue.removeAt(0)
                                onSetLearned(word.id, false)
                                queue.add(word.copy(isLearned = false))
                                reviewedCount++
                                showAnswer = false
                            },
                        )
                        AnkiButton(
                            label = "Good",
                            subLabel = "Learned",
                            color = Color(0xFF2E7D32),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val word = queue.removeAt(0)
                                onSetLearned(word.id, true)
                                reviewedCount++
                                showAnswer = false
                            },
                        )
                        AnkiButton(
                            label = "Easy",
                            subLabel = "Done",
                            color = Color(0xFF1565C0),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val word = queue.removeAt(0)
                                onSetLearned(word.id, true)
                                reviewedCount++
                                showAnswer = false
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnkiButton(
    label: String,
    subLabel: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.White,
        ),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}