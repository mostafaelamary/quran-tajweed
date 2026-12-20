package com.mostafaelamary.qurantajweed

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.captureRoboImage
import com.mostafaelamary.qurantajweed.data.prefs.ThemeMode
import com.mostafaelamary.qurantajweed.ui.about.AboutContent
import com.mostafaelamary.qurantajweed.ui.about.UpdateUiState
import com.mostafaelamary.qurantajweed.ui.theme.QuranTajweedTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * لقطة شاشة «عن التطبيق» بارتفاع كافٍ ليظهر التذييل والتحديثات كاملين.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rSA-w411dp-h1500dp-xxhdpi")
class AboutScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun aboutScreenWithUpdateAvailable() {
        composeRule.setContent {
            QuranTajweedTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    AboutContent(
                        updateState = UpdateUiState(
                            currentVersion = "1.1.2",
                            checking = false,
                            latestVersion = "1.1.3",
                            hasUpdate = true,
                            apkUrl = "https://example.invalid/app-release.apk",
                            releaseUrl = "https://example.invalid/release",
                            error = null,
                        ),
                        onBack = {},
                        onCheckForUpdates = {},
                        onDownloadUpdate = {},
                        onOpenTelegram = {},
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/about.png")
    }
}
