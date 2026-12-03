package pl.cincior.englishreminder.core.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import pl.cincior.englishreminder.feature.words.domain.model.UserCategory
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun WordListItem(
    wordId: String,
    word: String,
    translation: String,
    memorizeChance: Float,
    onNavigateToWordDetails: (String) -> Unit,
    showTranslation: Boolean = false,
    category: UserCategory? = null,
    showMemorizeChance: Boolean = category?.isLearned != true
) {
    Card(
        onClick = { onNavigateToWordDetails(wordId) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp, pressedElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = word,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (showTranslation) {
                        Text(
                            text = translation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (category != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                            )
                        ) {
                            Text(
                                text = category.displayName,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (showMemorizeChance) {
                    MemorizeChanceIndicator(memorizeChance = memorizeChance)
                }
            }
        }
    }
}

@Composable
fun MemorizeChanceIndicator(
    memorizeChance: Float,
    modifier: Modifier = Modifier
) {
    var hasAnimatedTarget by rememberSaveable { mutableStateOf(false) }
    var lastTarget by rememberSaveable { mutableFloatStateOf(0f) }
    val progress = remember {
        Animatable(if (hasAnimatedTarget) lastTarget else 0f)
    }
    val hasChance = memorizeChance >= 0f
    var showInfoDialog by remember { mutableStateOf(false) }

    val targetProgress = if (!hasChance) {
        0f
    } else if (memorizeChance > 1f) {
        memorizeChance / 100f
    } else {
        memorizeChance
    }.coerceIn(0f, 1f)
    val percentage = (targetProgress * 100).roundToInt()

    LaunchedEffect(targetProgress) {
        delay(1.milliseconds)
        if ((!hasAnimatedTarget || targetProgress != lastTarget) && targetProgress != 0f) {
            lastTarget = targetProgress
            hasAnimatedTarget = true
            progress.animateTo(
                targetProgress,
                animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec
            )
        }
    }

    Box(
        modifier = modifier
            .size(52.dp)
            .then(
                if (!hasChance) {
                    Modifier.clickable { showInfoDialog = true }
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            progress = { progress.value },
            modifier = Modifier.size(52.dp),
            color = if (hasChance) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline
            },
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeWidth = 4.dp
        )
        Text(
            text = if (hasChance) "$percentage%" else "?",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = {
                Text(
                    text = "Szansa zapamiętania",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Szansa obliczona zostanie po co najmniej 2 próbach podania tłumaczenia.")
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}
