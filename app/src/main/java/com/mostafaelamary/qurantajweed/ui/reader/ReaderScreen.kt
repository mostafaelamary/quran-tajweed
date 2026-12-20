package com.mostafaelamary.qurantajweed.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mostafaelamary.qurantajweed.core.ArabicDigits
import com.mostafaelamary.qurantajweed.data.repo.TafsirRepository
import com.mostafaelamary.qurantajweed.domain.model.Ayah
import com.mostafaelamary.qurantajweed.domain.srs.SelfTestMark
import com.mostafaelamary.qurantajweed.ui.components.PlayerBar
import com.mostafaelamary.qurantajweed.ui.theme.quranTextStyle

/** موضع نص الآية داخل نص الصفحة (لمعرفة الآية المنقور عليها). */
private data class AyahSpan(val surah: Int, val ayah: Int, val start: Int, val end: Int)

@Composable
fun ReaderScreen(
    onBack: () -> Unit,
    viewModel: ReaderViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showReciters by remember { mutableStateOf(false) }

    ReaderContent(
        state = state,
        onBack = onBack,
        onPageChanged = viewModel::onPageChanged,
        onAyahTap = viewModel::onAyahTap,
        onTogglePlay = viewModel::togglePlayPause,
        onPrevious = viewModel::previous,
        onNext = viewModel::next,
        onCycleSpeed = viewModel::cycleSpeed,
        onCycleRepeat = viewModel::cycleRepeat,
        onToggleLoop = viewModel::toggleLoop,
        onIncreaseFont = { viewModel.setFontSize(state.fontSizeSp + 2) },
        onDecreaseFont = { viewModel.setFontSize(state.fontSizeSp - 2) },
        onOpenReciters = { showReciters = true },
        onToggleSelfTest = viewModel::toggleSelfTest,
        onRevealWord = viewModel::revealWord,
        onHintWord = viewModel::hintWord,
        onRevealWholeAyah = viewModel::revealWholeAyah,
        onHideAyah = viewModel::hideAyah,
        onToggleCoverage = viewModel::toggleSelfTestCoverage,
        onMarkAyah = viewModel::markAyah,
        onFinishSelfTest = viewModel::finishSelfTest,
        onOpenTafsir = viewModel::openTafsir,
        onCloseTafsir = viewModel::closeTafsir,
    )

    if (showReciters) {
        ReciterDialog(
            selected = state.reciter,
            onSelect = { reciter ->
                viewModel.selectReciter(reciter)
                showReciters = false
            },
            onDismiss = { showReciters = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderContent(
    state: ReaderUiState,
    onBack: () -> Unit,
    onPageChanged: (Int) -> Unit = {},
    onAyahTap: (Int, Int) -> Unit = { _, _ -> },
    onTogglePlay: () -> Unit = {},
    onPrevious: () -> Unit = {},
    onNext: () -> Unit = {},
    onCycleSpeed: () -> Unit = {},
    onCycleRepeat: () -> Unit = {},
    onToggleLoop: () -> Unit = {},
    onIncreaseFont: () -> Unit = {},
    onDecreaseFont: () -> Unit = {},
    onOpenReciters: () -> Unit = {},
    onToggleSelfTest: () -> Unit = {},
    onRevealWord: (Int, Int, Int) -> Unit = { _, _, _ -> },
    onHintWord: (Int, Int, Int, Boolean) -> Unit = { _, _, _, _ -> },
    onRevealWholeAyah: (Int, Int, Int) -> Unit = { _, _, _ -> },
    onHideAyah: (Int, Int) -> Unit = { _, _ -> },
    onToggleCoverage: () -> Unit = {},
    onMarkAyah: (Int, Int, SelfTestMark) -> Unit = { _, _, _ -> },
    onFinishSelfTest: () -> Unit = {},
    onOpenTafsir: (Int, Int) -> Unit = { _, _ -> },
    onCloseTafsir: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(
        initialPage = (state.pageNumber - 1).coerceAtLeast(0),
        pageCount = { state.pageCount.coerceAtLeast(1) },
    )
    LaunchedEffect(pagerState.currentPage) {
        onPageChanged(pagerState.currentPage + 1)
    }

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
                        Text(text = state.pageTitle, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "الجزء ${ArabicDigits.toArabic(state.juz)} · " +
                                "صفحة ${ArabicDigits.toArabic(state.pageNumber)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onToggleSelfTest) {
                        Icon(
                            imageVector = if (state.selfTest) {
                                Icons.Filled.VisibilityOff
                            } else {
                                Icons.Filled.Visibility
                            },
                            contentDescription = if (state.selfTest) "إيقاف التسميع" else "تسميع",
                            tint = if (state.selfTest) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                    IconButton(onClick = onDecreaseFont) {
                        Icon(Icons.Filled.Remove, contentDescription = "تصغير الخط")
                    }
                    IconButton(onClick = onIncreaseFont) {
                        Icon(Icons.Filled.Add, contentDescription = "تكبير الخط")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        bottomBar = {
            Column {
                if (state.selfTest) {
                    SelfTestBar(
                        state = state,
                        onHint = {
                            val ayah = state.ayahs.firstOrNull { it.ayah == state.player.currentAyah }
                                ?: state.ayahs.firstOrNull()
                            if (ayah != null) {
                                onHintWord(
                                    ayah.surah,
                                    ayah.ayah,
                                    ayah.text.split(' ').count { it.isNotBlank() },
                                    state.alternateWords,
                                )
                            }
                        },
                        onFinish = onFinishSelfTest,
                        onToggleCoverage = onToggleCoverage,
                    )
                } else if (state.player.hasPlan) {
                    PlayerBar(
                        state = state.player,
                        repeatPerAyah = state.repeatPerAyah,
                        reciterName = state.reciter.arabicName,
                        loopRange = state.loopRange,
                        onTogglePlay = onTogglePlay,
                        onPrevious = onPrevious,
                        onNext = onNext,
                        onCycleSpeed = onCycleSpeed,
                        onCycleRepeat = onCycleRepeat,
                        onToggleLoop = onToggleLoop,
                        onOpenReciters = onOpenReciters,
                    )
                }
            }
        },
    ) { padding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.padding(padding).fillMaxSize(),
            beyondViewportPageCount = 1,
        ) { index ->
            val pageAyahs = if (index + 1 == state.pageNumber) state.ayahs else emptyList()
            MushafPage(
                state = state,
                ayahs = pageAyahs,
                pageNumber = index + 1,
                onAyahTap = onAyahTap,
                onRevealWord = onRevealWord,
                onRevealWholeAyah = onRevealWholeAyah,
                onHideAyah = onHideAyah,
                onMarkAyah = onMarkAyah,
                onOpenTafsir = onOpenTafsir,
            )
        }
    }

    val tafsir = state.tafsir
    if (tafsir != null) {
        ModalBottomSheet(
            onDismissRequest = onCloseTafsir,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            TafsirSheet(state = tafsir)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MushafPage(
    state: ReaderUiState,
    ayahs: List<Ayah>,
    pageNumber: Int,
    onAyahTap: (Int, Int) -> Unit,
    onRevealWord: (Int, Int, Int) -> Unit,
    onRevealWholeAyah: (Int, Int, Int) -> Unit,
    onHideAyah: (Int, Int) -> Unit,
    onMarkAyah: (Int, Int, SelfTestMark) -> Unit,
    onOpenTafsir: (Int, Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
        ) {
            if (ayahs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "الجزء ${ArabicDigits.toArabic(ayahs.first().juz)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "صفحة ${ArabicDigits.toArabic(pageNumber)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    state.surahStarts.forEach { surahIndex ->
                        SurahHeader(name = state.surahNames[surahIndex] ?: "")
                    }

                    if (state.selfTest) {
                        SelfTestPage(
                            state = state,
                            ayahs = ayahs,
                            onRevealWord = onRevealWord,
                            onRevealWholeAyah = onRevealWholeAyah,
                            onHideAyah = onHideAyah,
                            onMarkAyah = onMarkAyah,
                            onOpenTafsir = onOpenTafsir,
                        )
                    } else {
                        MushafText(
                            state = state,
                            ayahs = ayahs,
                            onAyahTap = onAyahTap,
                            onOpenTafsir = onOpenTafsir,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahHeader(name: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            text = "سورة $name",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        )
    }
}

/** نص الصفحة كفقرة واحدة متصلة، وأرقام الآيات دوائر داخل النص، بترتيب الآيات. */
internal fun mushafPageString(ayahs: List<Ayah>): String = buildString {
    ayahs.forEachIndexed { index, ayah ->
        if (index > 0) append(' ')
        append(ayah.text)
        append(' ')
        append('\u06DD')
        append(ArabicDigits.toArabic(ayah.ayah))
    }
}

/**
 * تظليل الآية كاملة: شريط رفيع لكل سطر تشغله الآية، بارتفاع يقارب ارتفاع الحرف،
 * لا صندوقاً حول كلمة واحدة في أول السطر.
 */
internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawAyahHighlight(
    layout: TextLayoutResult,
    range: IntRange,
    color: Color,
) {
    val firstLine = layout.getLineForOffset(range.first)
    val lastLine = layout.getLineForOffset(range.last.coerceAtMost(layout.layoutInput.text.length - 1))
    val top = layout.getLineTop(firstLine)
    val bottom = layout.getLineBottom(lastLine)
    val height = (layout.layoutInput.style.fontSize.toPx() * 1.35f).coerceAtMost(bottom - top)
    for (line in firstLine..lastLine) {
        val lineTop = layout.getLineTop(line)
        val lineBottom = layout.getLineBottom(line)
        val lineLeft = layout.getLineLeft(line)
        val lineRight = layout.getLineRight(line)
        val startX = if (line == firstLine) {
            layout.getHorizontalPosition(range.first, usePrimaryDirection = true)
        } else {
            lineRight
        }
        val endX = if (line == lastLine) {
            layout.getHorizontalPosition(range.last + 1, usePrimaryDirection = false)
        } else {
            lineLeft
        }
        val left = minOf(startX, endX).coerceIn(lineLeft, lineRight)
        val right = maxOf(startX, endX).coerceIn(lineLeft, lineRight)
        val rectTop = (lineBottom - height).coerceAtLeast(lineTop)
        drawRoundRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(left, rectTop),
            size = androidx.compose.ui.geometry.Size(right - left, lineBottom - rectTop),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f),
        )
    }
}

@Composable
private fun MushafText(
    state: ReaderUiState,
    ayahs: List<Ayah>,
    onAyahTap: (Int, Int) -> Unit,
    onOpenTafsir: (Int, Int) -> Unit,
) {
    val spans = remember(ayahs) { mutableListOf<AyahSpan>() }
    val pageText = remember(ayahs) { mushafPageString(ayahs) }
    val highlightColor = MaterialTheme.colorScheme.primary
    val firstSurah = ayahs.firstOrNull()?.surah ?: 0

    val currentRange = remember(ayahs, state.currentAyah) {
        spans.clear()
        var cursor = 0
        var range: IntRange? = null
        ayahs.forEachIndexed { index, ayah ->
            if (index > 0) cursor += 1
            val start = cursor
            cursor += ayah.text.length
            if (ayah.ayah == state.currentAyah && ayah.surah == firstSurah) {
                range = start until cursor
            }
            cursor += 1
            cursor += 2 + ArabicDigits.toArabic(ayah.ayah).length
            spans.add(AyahSpan(ayah.surah, ayah.ayah, start, cursor))
        }
        range
    }

    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }

    Text(
        text = pageText,
        style = quranTextStyle(state.fontSizeSp),
        textAlign = TextAlign.Justify,
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                val result = layout ?: return@drawBehind
                val range = currentRange ?: return@drawBehind
                if (range.first < 0 || range.last + 1 > result.layoutInput.text.length) return@drawBehind
                drawAyahHighlight(result, range, highlightColor.copy(alpha = 0.14f))
            }
            .pointerInput(spans, ayahs) {
                detectTapGestures(
                    onTap = { position ->
                        val offset = layout?.getOffsetForPosition(position) ?: return@detectTapGestures
                        val hit = spans.firstOrNull { offset in it.start..it.end } ?: return@detectTapGestures
                        onAyahTap(hit.surah, hit.ayah)
                    },
                    onLongPress = { position ->
                        val offset = layout?.getOffsetForPosition(position) ?: return@detectTapGestures
                        val hit = spans.firstOrNull { offset in it.start..it.end } ?: return@detectTapGestures
                        onOpenTafsir(hit.surah, hit.ayah)
                    },
                )
            },
        onTextLayout = { layout = it },
    )
    Text(
        text = "اضغط آية للتشغيل، واضغط مطوّلاً لفتح تفسيرها.",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 10.dp),
    )
}

/** صفحة في وضع التسميع: كلمات مخفية ككتل تحفظ عرض الكلمة، والنقر يكشفها. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelfTestPage(
    state: ReaderUiState,
    ayahs: List<Ayah>,
    onRevealWord: (Int, Int, Int) -> Unit,
    onRevealWholeAyah: (Int, Int, Int) -> Unit,
    onHideAyah: (Int, Int) -> Unit,
    onMarkAyah: (Int, Int, SelfTestMark) -> Unit,
    onOpenTafsir: (Int, Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ayahs.forEach { ayah ->
            val key = "${ayah.surah}:${ayah.ayah}"
            val words = ayah.text.split(' ').filter { it.isNotBlank() }
            val revealed = state.revealedWords[key].orEmpty()
            val mark = state.marks[key]
            Column {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    words.forEachIndexed { index, word ->
                        val hidden = ReaderViewModel.isHiddenIndex(state.alternateWords, index) &&
                            index !in revealed
                        if (hidden) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .pointerInput(ayah.surah, ayah.ayah, index) {
                                        detectTapGestures {
                                            onRevealWord(ayah.surah, ayah.ayah, index)
                                        }
                                    }
                                    .padding(horizontal = 3.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = word,
                                    style = quranTextStyle(state.fontSizeSp),
                                    color = Color.Transparent,
                                )
                            }
                        } else {
                            Text(text = word, style = quranTextStyle(state.fontSizeSp))
                        }
                    }
                    Text(
                        text = "\u06DD" + ArabicDigits.toArabic(ayah.ayah),
                        style = quranTextStyle(state.fontSizeSp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.pointerInput(ayah.surah, ayah.ayah) {
                            detectTapGestures(
                                onLongPress = { onOpenTafsir(ayah.surah, ayah.ayah) },
                            )
                        },
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp),
                ) {
                    if (mark == null) {
                        TextButton(
                            onClick = {
                                onRevealWholeAyah(ayah.surah, ayah.ayah, words.size)
                            },
                        ) { Text("كشف الآية") }
                        if (revealed.isNotEmpty()) {
                            TextButton(onClick = { onHideAyah(ayah.surah, ayah.ayah) }) {
                                Text("إعادة الحجب")
                            }
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        OutlinedButton(onClick = { onMarkAyah(ayah.surah, ayah.ayah, SelfTestMark.CORRECT) }) {
                            Text("صحيح")
                        }
                        OutlinedButton(onClick = { onMarkAyah(ayah.surah, ayah.ayah, SelfTestMark.WRONG) }) {
                            Text("خطأ")
                        }
                    } else {
                        Text(
                            text = if (mark == SelfTestMark.CORRECT) "صحيح ✓" else "خطأ ✗",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (mark == SelfTestMark.CORRECT) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelfTestBar(
    state: ReaderUiState,
    onHint: () -> Unit,
    onFinish: () -> Unit,
    onToggleCoverage: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 3.dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = onFinish) { Text("إنهاء") }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(onClick = onHint) {
                    Icon(
                        imageVector = Icons.Filled.Lightbulb,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تلميح")
                }
                Spacer(modifier = Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "الآية ${ArabicDigits.toArabic(state.player.currentAyah)} · " +
                            "سجّلت ${ArabicDigits.toArabic(state.markedCount)}",
                        style = MaterialTheme.typography.labelMedium,
                    )
                    Text(
                        text = "صحيح ${ArabicDigits.toArabic(state.correctCount)} · " +
                            "خطأ ${ArabicDigits.toArabic(state.wrongCount)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (state.selfTestMessage != null) {
                Text(
                    text = state.selfTestMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            TextButton(onClick = onToggleCoverage) {
                Text(
                    text = if (state.alternateWords) {
                        "الإخفاء: كلمة ظاهرة وكلمة مخفية — إخفاء الكل"
                    } else {
                        "الإخفاء: كل الكلمات — كلمة من كل كلمتين"
                    },
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

@Composable
internal fun TafsirSheet(state: TafsirUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "تفسير الآية ${ArabicDigits.toArabic(state.surah)}:" +
                ArabicDigits.toArabic(state.ayah),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = "${TafsirRepository.SOURCE_NAME} — ${TafsirRepository.SOURCE_URL}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider()
        when {
            state.loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("جارٍ فتح التفسير…", style = MaterialTheme.typography.bodySmall)
            }

            state.text != null -> Text(
                text = state.text,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Justify,
            )

            else -> Text(
                text = "لا يوجد تفسير لهذه الآية في تفسير الجلالين المضمَّن. " +
                    "هذا التفسير يفسّر الآيات في مجموعات، وبعض الآيات تُذكر مع ما قبلها.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ReciterDialog(
    selected: com.mostafaelamary.qurantajweed.data.remote.Reciter,
    onSelect: (com.mostafaelamary.qurantajweed.data.remote.Reciter) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اختر القارئ") },
        text = {
            Column {
                com.mostafaelamary.qurantajweed.data.remote.ReciterCatalog.ALL.forEach { reciter ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = reciter.id == selected.id,
                            onClick = { onSelect(reciter) },
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text(reciter.arabicName, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = "${reciter.style} · ${reciter.bitrate}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        },
    )
}
