package com.mostafaelamary.qurantajweed.ui.session

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mostafaelamary.qurantajweed.core.ArabicDigits
import com.mostafaelamary.qurantajweed.core.TimeFormat
import com.mostafaelamary.qurantajweed.data.repo.SessionItemView
import com.mostafaelamary.qurantajweed.domain.session.SessionBuilder
import com.mostafaelamary.qurantajweed.domain.session.SessionItemKind
import com.mostafaelamary.qurantajweed.domain.srs.ReviewGrade
import com.mostafaelamary.qurantajweed.ui.theme.quranTextStyle

/** شاشة «عندي ١٠ دقايق»: بناء جلسة على قدر الوقت المتاح ثم تنفيذها عنصراً عنصراً. */
@Composable
fun SessionScreen(
    minutes: Int,
    onBack: () -> Unit,
    viewModel: SessionViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(minutes) { viewModel.start(minutes) }
    SessionContent(
        state = state,
        onBack = onBack,
        onPickMinutes = viewModel::changeMinutes,
        onBegin = viewModel::begin,
        onReveal = viewModel::reveal,
        onGrade = viewModel::grade,
        onMemorize = viewModel::memorize,
        onFinishEarly = viewModel::finishEarly,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionContent(
    state: SessionUiState,
    onBack: () -> Unit,
    onPickMinutes: (Int) -> Unit,
    onBegin: () -> Unit,
    onReveal: () -> Unit,
    onGrade: (ReviewGrade) -> Unit,
    onMemorize: () -> Unit,
    onFinishEarly: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                title = {
                    Column {
                        Text("عندي ١٠ دقايق", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = when (state.phase) {
                                SessionPhase.RUNNING -> "العنصر " +
                                    ArabicDigits.toArabic(state.position) + " من " +
                                    ArabicDigits.toArabic(state.total)
                                SessionPhase.FINISHED -> "انتهت الجلسة"
                                else -> "جلسة على قدر وقتك"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        when (state.phase) {
            SessionPhase.BUILDING -> Box(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            SessionPhase.READY -> ReadyBody(
                state = state,
                modifier = Modifier.padding(padding),
                onPickMinutes = onPickMinutes,
                onBegin = onBegin,
                onBack = onBack,
            )

            SessionPhase.RUNNING -> RunningBody(
                state = state,
                modifier = Modifier.padding(padding),
                onReveal = onReveal,
                onGrade = onGrade,
                onMemorize = onMemorize,
                onFinishEarly = onFinishEarly,
            )

            SessionPhase.FINISHED -> FinishedBody(
                state = state,
                modifier = Modifier.padding(padding),
                onBack = onBack,
            )
        }
    }
}

@Composable
private fun ReadyBody(
    state: SessionUiState,
    onPickMinutes: (Int) -> Unit,
    onBegin: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "جلسة ${ArabicDigits.toArabic(state.minutes)} دقائق",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                if (state.isEmpty) {
                    Text(
                        text = "لا يوجد ما يستحق الآن: لا مراجعة مستحقة ولا مقطع حفظ جديد في الخطة.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                } else {
                    Text(
                        text = "الوقت المقدّر ${TimeFormat.duration(state.plannedSeconds * 1000L)} من " +
                            TimeFormat.duration(state.budgetSeconds * 1000L),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }

        if (!state.isEmpty) {
            BreakdownRow(
                icon = Icons.Filled.Refresh,
                kind = SessionItemKind.OVERDUE_REVIEW,
                count = state.overdueCount,
                secondsEach = SessionBuilder.SECONDS_PER_OVERDUE_REVIEW,
            )
            BreakdownRow(
                icon = Icons.Filled.School,
                kind = SessionItemKind.NEW_MEMORIZATION,
                count = state.newCount,
                secondsEach = SessionBuilder.SECONDS_PER_NEW_VERSE,
            )
            BreakdownRow(
                icon = Icons.Filled.Replay,
                kind = SessionItemKind.EXTRA_REVIEW,
                count = state.extraCount,
                secondsEach = SessionBuilder.SECONDS_PER_EXTRA_REVIEW,
            )
        }

        Text(
            text = "اختر وقتاً آخر",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SessionBuilder.SUPPORTED_MINUTES.forEach { minutes ->
                FilterChip(
                    selected = minutes == state.minutes,
                    onClick = { onPickMinutes(minutes) },
                    label = {
                        Text("${ArabicDigits.toArabic(minutes)} ${if (minutes <= 10) "دقايق" else "دقيقة"}")
                    },
                )
            }
        }

        Text(
            text = "الترتيب: المستحق المتأخر أولاً، ثم الحفظ الجديد، ثم مراجعة إضافية إن بقي وقت. " +
                "كل ما تُتمّه هنا يدخل في نفس جدول SM-2 ونفس الإحصائيات.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (state.isEmpty) {
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("رجوع") }
        } else {
            Button(
                onClick = onBegin,
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) { Text("ابدأ الجلسة") }
        }
    }
}

@Composable
private fun BreakdownRow(
    icon: ImageVector,
    kind: SessionItemKind,
    count: Int,
    secondsEach: Int,
    modifier: Modifier = Modifier,
) {
    val dimmed = count == 0
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(
                    if (dimmed) MaterialTheme.colorScheme.surfaceVariant
                    else MaterialTheme.colorScheme.secondaryContainer
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (dimmed) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = kind.arabicLabel, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "حوالي ${ArabicDigits.toArabic(secondsEach)} ثانية للآية",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = "${ArabicDigits.toArabic(count)} آية",
            style = MaterialTheme.typography.labelLarge,
            color = if (dimmed) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun RunningBody(
    state: SessionUiState,
    onReveal: () -> Unit,
    onGrade: (ReviewGrade) -> Unit,
    onMemorize: () -> Unit,
    onFinishEarly: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val item = state.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (item == null) {
            Text(
                text = "لا توجد عناصر في هذه الجلسة.",
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedButton(onClick = onFinishEarly, modifier = Modifier.fillMaxWidth()) { Text("إنهاء") }
            return@Column
        }

        LinearProgressIndicator(
            progress = { (state.index.toFloat() / state.total).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "يتبقى ${TimeFormat.duration(state.remainingSeconds * 1000L)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "أُنجز ${ArabicDigits.toArabic(state.finishedCount)} من " +
                    ArabicDigits.toArabic(state.total),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        SessionItemCard(item = item, revealed = state.revealed)

        when (item.kind) {
            SessionItemKind.NEW_MEMORIZATION -> {
                Text(
                    text = "اقرأ الآية وردّدها حتى تحفظها، ثم اضغط «حفظت هذه الآية» " +
                        "لتصبح بطاقة مراجعة تُراجع غداً.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = onMemorize,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) { Text("حفظت هذه الآية") }
            }

            else -> {
                if (!state.revealed) {
                    Text(
                        text = "تذكّر الآية قبل أن تُظهرها، ثم قيّم تذكّرك.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(onClick = onReveal, modifier = Modifier.fillMaxWidth()) {
                        Text("إظهار الآية")
                    }
                } else {
                    Text(text = "كيف كان تذكّرك للآية؟", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GradeButton(ReviewGrade.AGAIN, onGrade, Modifier.weight(1f))
                        GradeButton(ReviewGrade.HARD, onGrade, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GradeButton(ReviewGrade.GOOD, onGrade, Modifier.weight(1f))
                        GradeButton(ReviewGrade.EASY, onGrade, Modifier.weight(1f))
                    }
                }
            }
        }

        TextButton(onClick = onFinishEarly, modifier = Modifier.fillMaxWidth()) {
            Text("إنهاء الجلسة")
        }
    }
}

@Composable
private fun GradeButton(
    grade: ReviewGrade,
    onGrade: (ReviewGrade) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(onClick = { onGrade(grade) }, modifier = modifier) {
        Text(grade.arabicLabel)
    }
}

@Composable
private fun SessionItemCard(item: SessionItemView, revealed: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.kind.arabicLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "≈ ${ArabicDigits.toArabic(item.estimatedSeconds)} ثانية",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "${item.surahName} · الآية ${ArabicDigits.toArabic(item.ayah)}",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(2.dp))
            when {
                item.kind == SessionItemKind.NEW_MEMORIZATION || revealed -> Text(
                    text = item.text,
                    style = quranTextStyle(26),
                    textAlign = TextAlign.Justify,
                )

                else -> Text(
                    text = "تذكّر الآية ثم اضغط «إظهار الآية»",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun FinishedBody(
    state: SessionUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp),
        )
        Text(
            text = if (state.finishedCount > 0) "انتهت الجلسة" else "لم تُنجز شيئاً في هذه الجلسة",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = "وقتك المتاح كان ${ArabicDigits.toArabic(state.minutes)} دقائق.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        SummaryRow("مراجعة مستحقة", state.reviewedCount)
        SummaryRow("حفظ جديد", state.memorizedCount)
        SummaryRow("مراجعة إضافية", state.extraReviewedCount)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "سُجّل كل ذلك في جدول SM-2 نفسه وفي نشاط اليوم، فستظهر الآيات في مواعيدها القادمة.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("رجوع") }
        Spacer(modifier = Modifier.width(2.dp))
    }
}

@Composable
private fun SummaryRow(label: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(
            text = "${ArabicDigits.toArabic(count)} آية",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
