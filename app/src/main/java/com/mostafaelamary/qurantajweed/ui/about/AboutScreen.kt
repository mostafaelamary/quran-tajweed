package com.mostafaelamary.qurantajweed.ui.about

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** حساب التواصل الذي يظهر في تذييل شاشة «عن التطبيق». */
const val TELEGRAM_HANDLE = "@SaSa_C7"
const val TELEGRAM_URL = "https://t.me/SaSa_C7"

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    viewModel: AboutViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // يُفتح في المتصفح أو تطبيق تيليجرام، وليس داخل التطبيق.
    val openExternally: (String) -> Unit = { url ->
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (ignored: ActivityNotFoundException) {
            // لا يوجد تطبيق قادر على فتح الرابط
        }
    }

    AboutContent(
        updateState = state,
        onBack = onBack,
        onCheckForUpdates = viewModel::checkForUpdates,
        onDownloadUpdate = {
            val url = state.apkUrl ?: state.releaseUrl
            if (url != null) openExternally(url)
        },
        onOpenTelegram = { openExternally(TELEGRAM_URL) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutContent(
    updateState: UpdateUiState,
    onBack: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onOpenTelegram: () -> Unit,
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
                title = { Text("عن التطبيق والمصادر") },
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
            AboutCard(title = "تنبيه مهم") {
                Text(
                    text = "التصحيح الآلي للتلاوة مساعد تعليمي، ولا يغني عن المعلّم المختص " +
                        "ولا عن التلقّي والمشافهة. اعرض تلاوتك على معلم مجاز لضبط أحكام التجويد.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            AboutCard(title = "نص المصحف") {
                Text(
                    text = "النص القرآني مأخوذ من مشروع تنزيل (Tanzil Project) بصيغة المصحف " +
                        "العثماني، الإصدار ١٫١، ويُضمَّن في التطبيق كما هو دون أي تعديل على الرسم " +
                        "العثماني، ويعمل بلا إنترنت.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "شروط الاستخدام: يُسمح بنسخ النص وتوزيعه حرفياً، ولا يجوز تغييره، " +
                        "مع الإشارة الواضحة إلى المصدر (Tanzil Project) ورابط tanzil.net.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "المصدر: tanzil.net",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            AboutCard(title = "التلاوات الصوتية") {
                Text(
                    text = "تُبثّ التلاوات من مكتبة EveryAyah (everyayah.com) بصيغة آية لكل ملف. " +
                        "القرّاء المتاحون: مشاري راشد العفاسي، محمود خليل الحصري، " +
                        "عبد الباسط عبد الصمد، عبد الرحمن السديس، ماهر المعيقلي، محمد صديق المنشاوي، " +
                        "سعود الشريم، محمد أيوب.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "ملفات EveryAyah متاحة للتحميل والاستخدام المجاني من موقعهم، " +
                        "ولا ينشر الموقع نصاً صريحاً لرخصة مستقلة عند التحقق (ديسمبر ٢٠٢٦)؛ " +
                        "لذلك يُشار إلى المصدر صراحةً ولا تُعاد التلاوات توزيعها داخل التطبيق.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AboutCard(title = "تفسير الآيات") {
                Text(
                    text = "تفسير الجلالين للمحلّي والسيوطي، مضمَّن داخل التطبيق ويعمل بلا إنترنت، " +
                        "ومأخوذ من بيانات «الموسوعة القرآنية» quranpedia.net (الكتاب رقم ٢٧٢). " +
                        "نصّه من التراث العام لقدم مؤلفيه (توفيا ٨٦٤ و٩١١ هـ)، وتنقيحه الرقمي " +
                        "من عمل فريق الموسوعة، ورخصتها تسمح بالاستخدام داخل التطبيقات.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "تنبيه: التفسير كلام بشري لمفسّرين، وليس كلام التطبيق ولا وحياً. " +
                        "وهو تفسير مختصر يفسّر الآيات في مجموعات، فبعض الآيات تُذكر مع ما قبلها.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AboutCard(title = "الخط") {
                Text(
                    text = "خط أميري قرآن (Amiri Quran) من مشروع Amiri، مرخّص بموجب " +
                        "SIL Open Font License 1.1.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            AboutCard(title = "الخصوصية") {
                Text(
                    text = "لا يجمع التطبيق أي بيانات ولا يرسل شيئاً عن استخدامك. " +
                        "النص القرآني والبحث والحفظ كلها على الجهاز. الاتصال بالشبكة يُستخدم " +
                        "لبثّ التلاوة من EveryAyah وللتحقق من التحديثات فقط. " +
                        "وفي المراحل القادمة ستبقى التسجيلات الصوتية على الجهاز ولا تُرسل إلى أي خادم.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            AboutCard(title = "التحديثات") {
                Text(
                    text = "الإصدار المثبَّت: ${updateState.currentVersion}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                when {
                    updateState.checking -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("جارٍ التحقق…", style = MaterialTheme.typography.bodySmall)
                    }

                    updateState.error != null -> Text(
                        text = updateState.error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )

                    updateState.hasUpdate -> {
                        Text(
                            text = "يتوفر إصدار أحدث: ${updateState.latestVersion}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Button(onClick = onDownloadUpdate) {
                            Icon(Icons.Filled.SystemUpdate, contentDescription = null)
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("تنزيل التحديث")
                        }
                    }

                    updateState.latestVersion != null -> Text(
                        text = "أنت على أحدث إصدار.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(onClick = onCheckForUpdates, enabled = !updateState.checking) {
                    Text("التحقق من التحديثات")
                }
            }

            AboutCard(title = "المراحل") {
                Text(
                    text = "المرحلة 1: المصحف العثماني كاملاً بلا إنترنت، فهرس السور والأجزاء، " +
                        "البحث في الآيات، تشغيل عدة قرّاء مع تكرار الآية وتحديد مقطع وسرعة تشغيل، " +
                        "والوضع الليلي وحجم الخط.\n" +
                        "المرحلة 2: خطة حفظ يومية، مراجعة بالتكرار المتباعد (SM-2)، إحصائيات، " +
                        "وتذكير يومي.\n" +
                        "المرحلة 3: وضع التسميع من شاشة القراءة وحكمك على نفسك يحرّك جدول المراجعة، " +
                        "وتفسير الجلالين لكل آية بضغطة.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(4.dp))

            // تذييل الصفحة: التواصل، يُفتح خارج التطبيق.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenTelegram)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Chat,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = "تواصل: ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    // عزل اتجاهي حتى يظهر المعرّف "@SaSa_C7" كما هو داخل نص عربي
                    text = "\u2066$TELEGRAM_HANDLE\u2069",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun AboutCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            content()
        }
    }
}
