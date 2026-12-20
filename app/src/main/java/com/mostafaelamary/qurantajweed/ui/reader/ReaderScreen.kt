package com.mostafaelamary.qurantajweed.ui.reader

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mostafaelamary.qurantajweed.core.ArabicDigits
import com.mostafaelamary.qurantajweed.data.prefs.UserSettings
import com.mostafaelamary.qurantajweed.data.remote.Reciter
import com.mostafaelamary.qurantajweed.data.remote.ReciterCatalog
import com.mostafaelamary.qurantajweed.data.repo.TafsirRepository
import com.mostafaelamary.qurantajweed.domain.model.Ayah
import com.mostafaelamary.qurantajweed.domain.srs.SelfTestMark
import com.mostafaelamary.qurantajweed.ui.components.PlayerBar
import com.mostafaelamary.qurantajweed.ui.theme.quranTextStyle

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
        onAyahTap = viewModel::onAyahTap,
        onAyahLongPress = viewModel::onAyahLongPress,
        onTogglePlay = viewModel::togglePlayPause,
        onPrevious = viewModel::previous,
        onNext = viewModel::next,
        onCycleSpeed = viewModel::cycleSpeed,
        onCycleRepeat = viewModel::cycleRepeat,
        onToggleLoop = viewModel::toggleLoop,
        onIncreaseFont = { viewModel.setFontSize(state.fontSizeSp + 2) },
        onDecreaseFont = { viewModel.setFontSize(state.fontSizeSp - 2) },
        onOpenReciters = { showReciters = true },
        onClearSelection = viewModel::clearSelection,
        onToggleSelfTest = viewModel::toggleSelfTest,
        onRevealWord = viewModel::revealWord,
        onRevealWholeAyah = viewModel::revealWholeAyah,
        onHideAyah = viewModel::hideAyah,
        onToggleCoverage = viewModel::toggleSelfTestCoverage,
        onMarkAyah = viewModel::markAyah,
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
    onAyahTap: (Int) -> Unit,
    onAyahLongPress: (Int) -> Unit,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onCycleSpeed: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleLoop: () -> Unit,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onOpenReciters: () -> Unit,
    onClearSelection: () -> Unit,
    onToggleSelfTest: () -> Unit = {},
    onRevealWord: (Int, Int) -> Unit = { _, _ -> },
    onRevealWholeAyah: (Int, Int) -> Unit = { _, _ -> },
    onHideAyah: (Int) -> Unit = {},
    onToggleCoverage: () -> Unit = {},
    onMarkAyah: (Int, SelfTestMark) -> Unit = { _, _ -> },
    onOpenTafsir: (Int) -> Unit = {},
    onCloseTafsir: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(state.initialAyah, state.ayahs.size) {
        if (state.initialAyah > 0 && state.ayahs.isNotEmpty()) {
            val index = state.ayahs.indexOfFirst { it.ayah == state.initialAyah }
            if (index >= 0) listState.scrollToItem(index + 1)
        }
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
                        Text(
                            text = state.surah?.name ?: "المصحف",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        val first = state.ayahs.firstOrNull()
                        Text(
                            text = if (first != null) {
                                "الجزء ${ArabicDigits.toArabic(first.juz)} · " +
                                    "الصفحة ${ArabicDigits.toArabic(first.page)}"
                            } else {
                                "المصحف العثماني"
                            },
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
                            contentDescription = if (state.selfTest) {
                                "إيقاف وضع التسميع"
                            } else {
                                "وضع التسميع"
                            },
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
            if (state.player.hasPlan) {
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
        },
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (state.selfTest) {
                item(key = "selftest") {
                    SelfTestBanner(state = state, onToggleCoverage = onToggleCoverage)
                }
            }
            if (state.selectionStart != null) {
                item(key = "selection") {
                    SelectionBanner(state = state, onClear = onClearSelection)
                }
            }
            items(items = state.ayahs, key = { "${it.surah}:${it.ayah}" }) { ayah ->
                AyahRow(
                    ayah = ayah,
                    isCurrent = state.currentAyah == ayah.ayah,
                    isSelected = isInSelection(state, ayah.ayah),
                    fontSizeSp = state.fontSizeSp,
                    selfTest = state.selfTest,
                    revealedWords = state.revealedWords[ayah.ayah].orEmpty(),
                    alternateWords = state.alternateWords,
                    mark = state.marks[ayah.ayah],
                    onTap = { if (!state.selfTest) onAyahTap(ayah.ayah) },
                    onLongPress = { onAyahLongPress(ayah.ayah) },
                    onRevealWord = { index -> onRevealWord(ayah.ayah, index) },
                    onRevealWholeAyah = { count -> onRevealWholeAyah(ayah.ayah, count) },
                    onHideAyah = { onHideAyah(ayah.ayah) },
                    onMark = { mark -> onMarkAyah(ayah.ayah, mark) },
                    onShowTafsir = { onOpenTafsir(ayah.ayah) },
                )
            }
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

private fun isInSelection(state: ReaderUiState, ayah: Int): Boolean {
    val start = state.selectionStart ?: return false
    val end = state.selectionEnd ?: return ayah == start
    return ayah in start..end
}

@Composable
private fun SelfTestBanner(state: ReaderUiState, onToggleCoverage: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = "وضع التسميع",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Text(
                text = state.selfTestMessage
                    ?: "تلو الآية من حفظك: اضغط الكلمة المخفية لتكشفها، أو اكشف الآية كاملة، ثم احكم على نفسك.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (state.alternateWords) {
                        "الإخفاء: كلمة ظاهرة وكلمة مخفية"
                    } else {
                        "الإخفاء: كل الكلمات"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onToggleCoverage) {
                    Text(
                        text = if (state.alternateWords) "إخفاء الكل" else "كلمة من كل كلمتين",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectionBanner(state: ReaderUiState, onClear: () -> Unit) {
    val text = when {
        state.selectionEnd == null ->
            "اختر آخر آية في المقطع (بدأ التحديد من الآية ${ArabicDigits.toArabic(state.selectionStart ?: 0)})"
        else ->
            "المقطع: من الآية ${ArabicDigits.toArabic(state.selectionStart ?: 0)} " +
                "إلى ${ArabicDigits.toArabic(state.selectionEnd)}"
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onClear) {
                Icon(Icons.Filled.Close, contentDescription = "إلغاء التحديد")
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun AyahRow(
    ayah: Ayah,
    isCurrent: Boolean,
    isSelected: Boolean,
    fontSizeSp: Int,
    selfTest: Boolean,
    revealedWords: Set<Int>,
    alternateWords: Boolean,
    mark: SelfTestMark?,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onRevealWord: (Int) -> Unit,
    onRevealWholeAyah: (Int) -> Unit,
    onHideAyah: () -> Unit,
    onMark: (SelfTestMark) -> Unit,
    onShowTafsir: () -> Unit,
) {
    val container = when {
        isCurrent -> MaterialTheme.colorScheme.primaryContainer
        isSelected -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val words = remember(ayah.text) { ayah.text.split(' ').filter { it.isNotBlank() } }
    val hiddenCount = words.indices.count { index -> isWordHidden(selfTest, alternateWords, index) }
    val revealedHidden = words.indices.count { index ->
        isWordHidden(selfTest, alternateWords, index) && index in revealedWords
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onTap, onLongClick = onLongPress),
        colors = CardDefaults.cardColors(containerColor = container),
        border = if (isCurrent) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row {
                if (selfTest) {
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        words.forEachIndexed { index, word ->
                            val hidden = isWordHidden(selfTest, alternateWords, index) &&
                                index !in revealedWords
                            if (hidden) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { onRevealWord(index) }
                                        .padding(horizontal = 3.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = word,
                                        style = quranTextStyle(fontSizeSp),
                                        color = Color.Transparent,
                                    )
                                }
                            } else {
                                Text(text = word, style = quranTextStyle(fontSizeSp))
                            }
                        }
                    }
                } else {
                    Text(
                        text = ayah.text,
                        style = quranTextStyle(fontSizeSp),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Justify,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = ArabicDigits.toArabic(ayah.ayah),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onShowTafsir, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = "تفسير الآية",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            if (selfTest) {
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(6.dp))
                if (mark == null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (revealedHidden < hiddenCount) {
                            TextButton(onClick = { onRevealWholeAyah(words.size) }) {
                                Text("كشف الآية كاملة")
                            }
                        } else if (revealedHidden > 0) {
                            TextButton(onClick = onHideAyah) { Text("إعادة الحجب") }
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        FilledTonalButton(onClick = { onMark(SelfTestMark.CORRECT) }) {
                            Text("صحيح")
                        }
                        OutlinedButton(onClick = { onMark(SelfTestMark.WRONG) }) {
                            Text("خطأ")
                        }
                    }
                } else {
                    Text(
                        text = if (mark == SelfTestMark.CORRECT) {
                            "سُجّل: صحيح ✓ — تحرّك جدول المراجعة"
                        } else {
                            "سُجّل: خطأ ✗ — ستعود الآية غداً"
                        },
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

/** هل الكلمة مخفية في وضع التسميع؟ كل الكلمات، أو كلمة من كل كلمتين. */
internal fun isWordHidden(selfTest: Boolean, alternateWords: Boolean, index: Int): Boolean =
    selfTest && (!alternateWords || index % 2 == 0)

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
    selected: Reciter,
    onSelect: (Reciter) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اختر القارئ") },
        text = {
            Column {
                ReciterCatalog.ALL.forEach { reciter ->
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
