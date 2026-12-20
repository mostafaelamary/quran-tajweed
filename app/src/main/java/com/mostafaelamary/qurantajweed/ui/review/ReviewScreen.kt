package com.mostafaelamary.qurantajweed.ui.review

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mostafaelamary.qurantajweed.core.ArabicDigits
import com.mostafaelamary.qurantajweed.data.repo.ReviewItem
import com.mostafaelamary.qurantajweed.domain.srs.ReviewGrade
import com.mostafaelamary.qurantajweed.ui.theme.quranTextStyle

@Composable
fun ReviewScreen(
    onBack: () -> Unit,
    viewModel: ReviewViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ReviewContent(
        state = state,
        onBack = onBack,
        onReveal = viewModel::reveal,
        onGrade = viewModel::grade,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewContent(
    state: ReviewUiState,
    onBack: () -> Unit,
    onReveal: () -> Unit,
    onGrade: (ReviewGrade) -> Unit,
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
                        Text("جلسة المراجعة", style = MaterialTheme.typography.titleMedium)
                        if (state.total > 0) {
                            Text(
                                text = "الآية ${ArabicDigits.toArabic(state.position)} من " +
                                    ArabicDigits.toArabic(state.total),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        when {
            state.loading -> Box(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            state.finished -> FinishedCard(
                reviewedCount = state.reviewedCount,
                modifier = Modifier.padding(padding).fillMaxSize(),
                onBack = onBack,
            )

            else -> {
                val current = state.current
                if (current == null) {
                    Box(
                        modifier = Modifier.padding(padding).fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) { Text("لا توجد آيات مستحقة الآن") }
                } else {
                    Column(
                        modifier = Modifier
                            .padding(padding)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        LinearProgressIndicator(
                            progress = {
                                if (state.total == 0) 0f
                                else (state.index.toFloat() / state.total).coerceIn(0f, 1f)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        ReviewCardView(item = current, revealed = state.revealed)
                        if (!state.revealed) {
                            Button(onClick = onReveal, modifier = Modifier.fillMaxWidth()) {
                                Text("إظهار الآية")
                            }
                        } else {
                            Text(
                                text = "كيف كان تذكّرك للآية؟",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GradeButton(ReviewGrade.AGAIN, onGrade, Modifier.weight(1f))
                                GradeButton(ReviewGrade.HARD, onGrade, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GradeButton(ReviewGrade.GOOD, onGrade, Modifier.weight(1f))
                                GradeButton(ReviewGrade.EASY, onGrade, Modifier.weight(1f))
                            }
                            Text(
                                text = "التقييم يحدّد موعد المراجعة القادم بخوارزمية SM-2: " +
                                    "لم أتذكر يعيد الآية غداً، وسهل يباعدها أكثر.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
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
private fun ReviewCardView(item: ReviewItem, revealed: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "${item.surahName} · الآية ${ArabicDigits.toArabic(item.ayah)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = if (item.repetitions == 0) "بطاقة جديدة" else
                    "مراجعة رقم ${ArabicDigits.toArabic(item.repetitions + 1)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (revealed) {
                Text(
                    text = item.text,
                    style = quranTextStyle(26),
                    textAlign = TextAlign.Justify,
                )
            } else {
                Text(
                    text = "تذكّر الآية ثم اضغط «إظهار الآية»",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun FinishedCard(
    reviewedCount: Int,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = if (reviewedCount > 0) "تمت المراجعة" else "لا توجد مراجعات مستحقة",
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (reviewedCount > 0) {
                "راجعت ${ArabicDigits.toArabic(reviewedCount)} آية. ستظهر كل آية في موعدها القادم حسب تقييمك."
            } else {
                "عد غداً، أو احفظ مقطعاً جديداً اليوم."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onBack) { Text("رجوع") }
        Spacer(modifier = Modifier.width(4.dp))
    }
}
