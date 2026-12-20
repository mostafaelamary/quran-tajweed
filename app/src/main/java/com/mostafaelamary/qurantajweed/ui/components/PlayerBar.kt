package com.mostafaelamary.qurantajweed.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mostafaelamary.qurantajweed.core.ArabicDigits
import com.mostafaelamary.qurantajweed.playback.PlayerState

/** شريط التشغيل السفلي: تشغيل، تكرار الآية، تكرار المقطع، السرعة، والقرّاء. */
@Composable
fun PlayerBar(
    state: PlayerState,
    repeatPerAyah: Int,
    reciterName: String,
    loopRange: Boolean,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onCycleSpeed: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleLoop: () -> Unit,
    onOpenReciters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth().navigationBarsPadding(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 3.dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (state.currentAyah > 0) {
                            "الآية ${ArabicDigits.toArabic(state.currentAyah)}"
                        } else {
                            "جاهز للتشغيل"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = reciterName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onPrevious) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "السابق")
                }
                IconButton(onClick = onTogglePlay) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (state.isPlaying) "إيقاف مؤقت" else "تشغيل",
                        modifier = Modifier.size(32.dp),
                    )
                }
                IconButton(onClick = onNext) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "التالي")
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AssistChip(
                    onClick = onCycleSpeed,
                    label = { Text("السرعة ${speedLabel(state.speed)}") },
                    leadingIcon = { Icon(Icons.Filled.Speed, contentDescription = null) },
                )
                AssistChip(
                    onClick = onCycleRepeat,
                    label = { Text("تكرار ${ArabicDigits.toArabic(repeatPerAyah)}×") },
                    leadingIcon = { Icon(Icons.Filled.Repeat, contentDescription = null) },
                )
                AssistChip(
                    onClick = onToggleLoop,
                    label = { Text(if (loopRange) "تكرار المقطع" else "المقطع مرة") },
                    colors = if (loopRange) {
                        AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                        )
                    } else {
                        AssistChipDefaults.assistChipColors()
                    },
                )
                AssistChip(
                    onClick = onOpenReciters,
                    label = { Text("القرّاء") },
                )
            }
        }
    }
}

private fun speedLabel(speed: Float): String = when {
    speed == 0.75f -> "٠٫٧٥×"
    speed == 1.0f -> "١×"
    speed == 1.25f -> "١٫٢٥×"
    speed == 1.5f -> "١٫٥×"
    else -> "${ArabicDigits.toArabic(speed.toString().replace(".", "٫"))}×"
}
