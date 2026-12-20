package com.mostafaelamary.qurantajweed.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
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
                        "القرّاء المتاحون في هذه المرحلة: مشاري راشد العفاسي، محمود خليل الحصري، " +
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
                        "النص القرآني والبحث يعملان على الجهاز. الاتصال بالشبكة يُستخدم فقط " +
                        "لبثّ التلاوة من EveryAyah. وفي المراحل القادمة ستبقى التسجيلات الصوتية " +
                        "على الجهاز ولا تُرسل إلى أي خادم.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            AboutCard(title = "المرحلة الحالية") {
                Text(
                    text = "المرحلة ١: المصحف العثماني كاملاً بلا إنترنت، فهرس السور والأجزاء، " +
                        "البحث في الآيات، تشغيل عدة قرّاء مع تكرار الآية وتحديد مقطع وسرعة تشغيل " +
                        "وتمييز الآية الجارية، والوضع الليلي والتحكم في حجم الخط.",
                    style = MaterialTheme.typography.bodyMedium,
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
