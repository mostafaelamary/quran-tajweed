package com.mostafaelamary.qurantajweed.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mostafaelamary.qurantajweed.core.ArabicDigits
import com.mostafaelamary.qurantajweed.data.prefs.ThemeMode
import com.mostafaelamary.qurantajweed.data.prefs.UserSettings
import com.mostafaelamary.qurantajweed.data.remote.Reciter
import com.mostafaelamary.qurantajweed.ui.theme.quranTextStyle

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenAbout: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val sampleText by viewModel.sampleText.collectAsStateWithLifecycle()
    SettingsContent(
        settings = settings,
        reciters = viewModel.reciters,
        sampleText = sampleText,
        onBack = onBack,
        onThemeChange = viewModel::setThemeMode,
        onFontSizeChange = viewModel::setFontSize,
        onReciterChange = viewModel::setReciter,
        onOpenAbout = onOpenAbout,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    settings: UserSettings,
    reciters: List<Reciter>,
    sampleText: String?,
    onBack: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onReciterChange: (String) -> Unit,
    onOpenAbout: () -> Unit,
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
                title = { Text("الإعدادات") },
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
            SettingsSection(title = "المظهر") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { onThemeChange(mode) },
                            label = { Text(themeLabel(mode)) },
                        )
                    }
                }
            }

            SettingsSection(title = "حجم خط المصحف") {
                Text(
                    text = "${ArabicDigits.toArabic(settings.fontSizeSp)} نقطة",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Slider(
                    value = settings.fontSizeSp.toFloat(),
                    onValueChange = { onFontSizeChange(it.toInt()) },
                    valueRange = UserSettings.MIN_FONT_SIZE.toFloat()..UserSettings.MAX_FONT_SIZE.toFloat(),
                    steps = (UserSettings.MAX_FONT_SIZE - UserSettings.MIN_FONT_SIZE) / 2 - 1,
                )
                if (sampleText != null) {
                    Text(
                        text = sampleText,
                        style = quranTextStyle(settings.fontSizeSp),
                    )
                }
            }

            SettingsSection(title = "القارئ الافتراضي") {
                reciters.forEach { reciter ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onReciterChange(reciter.id) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = settings.reciterId == reciter.id,
                            onClick = { onReciterChange(reciter.id) },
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

            SettingsSection(title = "عن التطبيق") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenAbout)
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "المصادر والتراخيص وتنبيه التصحيح الآلي",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Text("‹", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            content()
        }
    }
}

private fun themeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> "تلقائي"
    ThemeMode.LIGHT -> "نهاري"
    ThemeMode.DARK -> "ليلي"
}
