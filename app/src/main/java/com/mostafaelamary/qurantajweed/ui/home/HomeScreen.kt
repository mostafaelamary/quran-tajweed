package com.mostafaelamary.qurantajweed.ui.home

import androidx.compose.foundation.background
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mostafaelamary.qurantajweed.core.ArabicDigits
import com.mostafaelamary.qurantajweed.domain.session.SessionBuilder
import com.mostafaelamary.qurantajweed.ui.reader.QuranTextBlock
import com.mostafaelamary.qurantajweed.ui.theme.quranTextStyle

@Composable
fun HomeScreen(
    onContinueReading: () -> Unit,
    onSelfTest: () -> Unit,
    onListen: () -> Unit,
    onReview: () -> Unit,
    onAchievements: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMushaf: () -> Unit,
    onOpenPlan: () -> Unit,
    onOpenSession: (Int) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeContent(
        state = state,
        onContinueReading = onContinueReading,
        onSelfTest = onSelfTest,
        onListen = onListen,
        onReview = onReview,
        onAchievements = onAchievements,
        onOpenSettings = onOpenSettings,
        onOpenMushaf = onOpenMushaf,
        onOpenPlan = onOpenPlan,
        onOpenSession = onOpenSession,
    )
}

@Composable
fun HomeContent(
    state: HomeUiState,
    onContinueReading: () -> Unit,
    onSelfTest: () -> Unit,
    onListen: () -> Unit,
    onReview: () -> Unit,
    onAchievements: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMushaf: () -> Unit,
    onOpenPlan: () -> Unit = {},
    onOpenSession: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.greeting,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = state.hijriDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Filled.Settings, contentDescription = "الإعدادات")
            }
        }

        LastPositionCard(state = state.lastPosition, onContinue = onContinueReading)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuickTile(
                label = "تسميع",
                caption = "سمّع ما حفظت",
                icon = Icons.Filled.Visibility,
                onClick = onSelfTest,
                modifier = Modifier.weight(1f),
            )
            QuickTile(
                label = "استماع",
                caption = "من حيث توقفت",
                icon = Icons.Filled.PlayArrow,
                onClick = onListen,
                modifier = Modifier.weight(1f),
            )
            QuickTile(
                label = "مراجعة",
                caption = "الآيات المحفوظة",
                icon = Icons.Filled.Refresh,
                onClick = onReview,
                modifier = Modifier.weight(1f),
            )
            QuickTile(
                label = "إنجازات",
                caption = "تقدمك",
                icon = Icons.Filled.EmojiEvents,
                onClick = onAchievements,
                modifier = Modifier.weight(1f),
            )
        }

        TimeBudgetCard(onPickMinutes = onOpenSession)

        DailyWirdCard(state = state, onStartSelfTest = onSelfTest)

        Text(
            text = "خطة الحفظ",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Surface(
            onClick = onOpenPlan,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "خطة الحفظ والتذكير اليومي",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "تعديل",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        Text(
            text = "المصحف",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Surface(
            onClick = onOpenMushaf,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "افتح فهرس السور والأجزاء",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${ArabicDigits.toArabic(state.memorizedVerses)} آية محفوظة",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun LastPositionCard(state: LastPositionUi, onContinue: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "آخر موضع قراءة",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "الجزء ${ArabicDigits.toArabic(state.juz)} · " +
                        "صفحة ${ArabicDigits.toArabic(state.page)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                )
            }
            Text(
                text = if (state.surahName.isNotEmpty()) "سورة ${state.surahName}" else "سورة",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            PreviewText(text = state.text, wordIndex = state.wordIndex)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "آية ${ArabicDigits.toArabic(state.ayah)} من ${ArabicDigits.toArabic(state.ayahCount)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "إتمام السورة ${ArabicDigits.toArabic(state.surahPercent)}٪",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            LinearProgressIndicator(
                progress = { state.surahPercent / 100f },
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text("تابع القراءة")
            }
        }
    }
}

/** يُبرز الكلمة الجارية داخل نص المعاينة. */
internal fun wordRange(text: String, index: Int?): IntRange? {
    if (text.isEmpty() || index == null) return null
    var cursor = 0
    var current = 0
    text.split(' ').forEach { word ->
        if (word.isNotEmpty()) {
            if (current == index) return cursor until (cursor + word.length)
            current++
        }
        cursor += word.length + 1
    }
    return null
}

/**
 * معاينة الآية في الرئيسية: نص واحد كما هو، بنفس نمط القارئ (خط أمير القرآن)،
 * وإبراز الكلمة الجارية يُرسم خلف النص اعتماداً على تخطيطه، فلا يتغيّر تشكيل الحروف.
 */
@Composable
private fun PreviewText(text: String, wordIndex: Int?) {
    QuranTextBlock(
        text = text,
        fontSizeSp = 26,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        highlightRange = remember(text, wordIndex) { wordRange(text, wordIndex) },
        textAlign = TextAlign.Start,
    )
}

@Composable
private fun QuickTile(
    label: String,
    caption: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(text = label, style = MaterialTheme.typography.labelMedium)
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun DailyWirdCard(state: HomeUiState, onStartSelfTest: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "ورد اليوم",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.tertiaryContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${ArabicDigits.toArabic(state.streakDays)} يوم",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
            }
            Text(
                text = "الهدف اليومي: ${ArabicDigits.toArabic(state.goalVerses)} آية",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { state.goalPercent / 100f },
                        modifier = Modifier.size(74.dp),
                        strokeWidth = 8.dp,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    Text(
                        text = "${ArabicDigits.toArabic(state.goalPercent)}٪",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${ArabicDigits.toArabic(state.versesToday)} من " +
                            "${ArabicDigits.toArabic(state.goalVerses)} آيات",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = "مستحق للمراجعة: ${ArabicDigits.toArabic(state.dueCount)} آية",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Button(
                onClick = onStartSelfTest,
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text("ابدأ التسميع")
            }
        }
    }
}

/**
 * مدخل «عندي ١٠ دقايق»: المستخدم يختار الوقت المتاح فتُبنى جلسة على قدره
 * من المستحق ثم الجديد ثم الإضافي.
 */
@Composable
private fun TimeBudgetCard(onPickMinutes: (Int) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "عندي ١٠ دقايق",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "جلسة على قدر وقتك: مراجعة مستحقة، ثم حفظ جديد، ثم مراجعة إضافية",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SessionBuilder.SUPPORTED_MINUTES.forEach { minutes ->
                    FilterChip(
                        selected = false,
                        onClick = { onPickMinutes(minutes) },
                        label = {
                            Text(
                                "${ArabicDigits.toArabic(minutes)} " +
                                    if (minutes <= 10) "دقايق" else "دقيقة"
                            )
                        },
                    )
                }
            }
        }
    }
}
