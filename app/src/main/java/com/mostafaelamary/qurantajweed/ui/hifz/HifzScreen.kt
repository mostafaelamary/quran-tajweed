package com.mostafaelamary.qurantajweed.ui.hifz

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mostafaelamary.qurantajweed.core.ArabicDigits
import com.mostafaelamary.qurantajweed.data.local.MemorizationPlanEntity
import com.mostafaelamary.qurantajweed.data.repo.HifzOverview
import com.mostafaelamary.qurantajweed.domain.model.Surah
import com.mostafaelamary.qurantajweed.domain.plan.DailyAssignment
import com.mostafaelamary.qurantajweed.notifications.ReminderWorker

@Composable
fun HifzScreen(
    onStartReview: () -> Unit,
    viewModel: HifzViewModel = hiltViewModel(),
) {
    val overview by viewModel.overview.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var notificationsAllowed by remember { mutableStateOf(ReminderWorker.notificationsAllowed(context)) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted -> notificationsAllowed = granted }

    HifzContent(
        overview = overview,
        surahs = surahs,
        message = message,
        notificationsAllowed = notificationsAllowed,
        onRequestNotificationPermission = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                notificationsAllowed = true
            }
        },
        onOpenNotificationSettings = {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        },
        onSavePlan = viewModel::savePlan,
        onUpdateReminder = viewModel::updateReminder,
        onCompleteToday = viewModel::completeToday,
        onStartReview = onStartReview,
        onMessageShown = viewModel::clearMessage,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HifzContent(
    overview: HifzOverview,
    surahs: List<Surah>,
    message: String?,
    notificationsAllowed: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onSavePlan: (surah: Int, versesPerDay: Int, reminderEnabled: Boolean, hour: Int, minute: Int) -> Unit,
    onUpdateReminder: (enabled: Boolean, hour: Int, minute: Int) -> Unit,
    onCompleteToday: () -> Unit,
    onStartReview: () -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val plan = overview.plan
    var editing by remember { mutableStateOf(false) }
    var showSurahPicker by remember { mutableStateOf(false) }

    var versesPerDay by remember(plan?.versesPerDay) { mutableIntStateOf(plan?.versesPerDay ?: 3) }
    var startSurah by remember(plan?.startSurah) { mutableIntStateOf(plan?.startSurah ?: 1) }
    var reminderEnabled by remember(plan?.reminderEnabled) { mutableStateOf(plan?.reminderEnabled ?: true) }
    var reminderHour by remember(plan?.reminderHour) { mutableIntStateOf(plan?.reminderHour ?: 6) }
    var reminderMinute by remember(plan?.reminderMinute) { mutableIntStateOf(plan?.reminderMinute ?: 30) }

    val showSetup = plan == null || editing

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("الحفظ والمراجعة", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "خطة يومية ومراجعة بالتكرار المتباعد",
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
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (message != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onMessageShown) { Text("تم") }
                    }
                }
            }

            if (!showSetup) {
                TodayCard(
                    overview = overview,
                    onCompleteToday = onCompleteToday,
                )
                ReviewCard(dueCount = overview.dueCount, onStartReview = onStartReview)
                PlanSummaryCard(
                    plan = plan,
                    surahName = overview.todaySurahName,
                    onEdit = { editing = true },
                )
            }

            if (showSetup) {
                SetupCard(
                    surahs = surahs,
                    versesPerDay = versesPerDay,
                    startSurah = startSurah,
                    reminderEnabled = reminderEnabled,
                    reminderHour = reminderHour,
                    reminderMinute = reminderMinute,
                    notificationsAllowed = notificationsAllowed,
                    onVersesChange = { versesPerDay = it },
                    onPickSurah = { showSurahPicker = true },
                    onReminderChange = { enabled ->
                        reminderEnabled = enabled
                        if (enabled && !notificationsAllowed) onRequestNotificationPermission()
                    },
                    onHourChange = { reminderHour = it },
                    onMinuteChange = { reminderMinute = it },
                    onRequestNotificationPermission = onRequestNotificationPermission,
                    onOpenNotificationSettings = onOpenNotificationSettings,
                    onSave = {
                        onSavePlan(startSurah, versesPerDay, reminderEnabled, reminderHour, reminderMinute)
                        editing = false
                    },
                    isNew = plan == null,
                )
            }
        }
    }

    if (showSurahPicker) {
        SurahPickerDialog(
            surahs = surahs,
            onPick = {
                startSurah = it
                showSurahPicker = false
            },
            onDismiss = { showSurahPicker = false },
        )
    }
}

@Composable
private fun TodayCard(overview: HifzOverview, onCompleteToday: () -> Unit) {
    val assignment = overview.todayAssignment
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "مقطع اليوم",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            if (overview.finishedMushaf || assignment == null) {
                Text(
                    text = "أتممت خطة المصحف كاملاً. بارك الله فيك.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            } else {
                Text(
                    text = "${overview.todaySurahName} · الآية ${ArabicDigits.toArabic(assignment.fromAyah)}" +
                        " إلى ${ArabicDigits.toArabic(assignment.toAyah)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = "${ArabicDigits.toArabic(assignment.verseCount)} آيات",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Button(onClick = onCompleteToday) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("أنهيت حفظ اليوم")
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(dueCount: Int, onStartReview: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "المراجعة المستحقة",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = if (dueCount == 0) {
                    "لا توجد آيات مستحقة اليوم"
                } else {
                    "${ArabicDigits.toArabic(dueCount)} آية جاهزة للمراجعة"
                },
                style = MaterialTheme.typography.bodyLarge,
            )
            OutlinedButton(onClick = onStartReview, enabled = dueCount > 0) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("ابدأ المراجعة")
            }
        }
    }
}

@Composable
private fun PlanSummaryCard(plan: MemorizationPlanEntity, surahName: String, onEdit: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "خطتي",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "البداية: سورة ${surahName} · ${ArabicDigits.toArabic(plan.versesPerDay)} آيات يومياً",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "التذكير: " + if (plan.reminderEnabled) {
                    "${ArabicDigits.toArabic(plan.reminderHour)}:" +
                        (if (plan.reminderMinute < 10) "٠" else "") +
                        ArabicDigits.toArabic(plan.reminderMinute)
                } else {
                    "متوقف"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onEdit) { Text("تعديل الخطة") }
        }
    }
}

@Composable
private fun SetupCard(
    surahs: List<Surah>,
    versesPerDay: Int,
    startSurah: Int,
    reminderEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
    notificationsAllowed: Boolean,
    onVersesChange: (Int) -> Unit,
    onPickSurah: () -> Unit,
    onReminderChange: (Boolean) -> Unit,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onSave: () -> Unit,
    isNew: Boolean,
) {
    val surahName = surahs.firstOrNull { it.index == startSurah }?.name ?: ArabicDigits.toArabic(startSurah)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = if (isNew) "أنشئ خطة حفظ" else "تعديل الخطة",
                style = MaterialTheme.typography.titleMedium,
            )

            Text("عدد الآيات في اليوم", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(1, 2, 3, 5, 7, 10).forEach { count ->
                    FilterChip(
                        selected = versesPerDay == count,
                        onClick = { onVersesChange(count) },
                        label = { Text(ArabicDigits.toArabic(count)) },
                    )
                }
            }

            Text("تبدأ من سورة", style = MaterialTheme.typography.labelLarge)
            OutlinedButton(onClick = onPickSurah) { Text(surahName) }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Alarm, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("تذكير يومي", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = if (reminderEnabled) {
                            "${ArabicDigits.toArabic(reminderHour)}:" +
                                (if (reminderMinute < 10) "٠" else "") +
                                ArabicDigits.toArabic(reminderMinute)
                        } else {
                            "متوقف"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = reminderEnabled, onCheckedChange = onReminderChange)
            }

            if (reminderEnabled) {
                Text(
                    text = "الساعة: ${ArabicDigits.toArabic(reminderHour)}",
                    style = MaterialTheme.typography.bodySmall,
                )
                Slider(
                    value = reminderHour.toFloat(),
                    onValueChange = { onHourChange(it.toInt()) },
                    valueRange = 0f..23f,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0, 15, 30, 45).forEach { minute ->
                        FilterChip(
                            selected = reminderMinute == minute,
                            onClick = { onMinuteChange(minute) },
                            label = { Text((if (minute < 10) "٠" else "") + ArabicDigits.toArabic(minute)) },
                        )
                    }
                }
                if (!notificationsAllowed) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                        ),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "إذن الإشعارات غير ممنوح، لذلك لن يظهر التذكير. " +
                                    "يمكنك منحه الآن أو من إعدادات النظام.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = onRequestNotificationPermission) {
                                    Text("منح الإذن")
                                }
                                TextButton(onClick = onOpenNotificationSettings) {
                                    Text("إعدادات الإشعارات")
                                }
                            }
                        }
                    }
                }
            }

            Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                Text(if (isNew) "احفظ الخطة" else "حفظ التعديلات")
            }
        }
    }
}

@Composable
private fun SurahPickerDialog(
    surahs: List<Surah>,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اختر سورة البداية") },
        text = {
            LazyColumn(modifier = Modifier.height(360.dp)) {
                items(items = surahs, key = { it.index }) { surah ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = ArabicDigits.toArabic(surah.index),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        TextButton(onClick = { onPick(surah.index) }) { Text(surah.name) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } },
    )
}

/** يُستخدم في لقطات الشاشة لتثبيت الحالة. */
internal fun sampleOverview(due: Int, memorized: Int): HifzOverview = HifzOverview(
    plan = MemorizationPlanEntity(
        startSurah = 2,
        startAyah = 1,
        versesPerDay = 5,
        cursorSurah = 2,
        cursorAyah = 1,
        reminderEnabled = true,
        reminderHour = 6,
        reminderMinute = 30,
        createdAt = 0L,
        updatedAt = 0L,
    ),
    todayAssignment = DailyAssignment(surah = 2, fromAyah = 1, toAyah = 5),
    todaySurahName = "البقرة",
    dueCount = due,
    memorizedVerses = memorized,
    finishedMushaf = false,
)
