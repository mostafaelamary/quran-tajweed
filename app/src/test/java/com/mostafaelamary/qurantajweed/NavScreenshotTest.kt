package com.mostafaelamary.qurantajweed

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.captureRoboImage
import com.mostafaelamary.qurantajweed.data.prefs.ThemeMode
import com.mostafaelamary.qurantajweed.ui.nav.QuranBottomBar
import com.mostafaelamary.qurantajweed.ui.nav.Routes
import com.mostafaelamary.qurantajweed.ui.theme.QuranTajweedTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** لقطة الشريط السفلي الجديد بزر التسميع في الوسط. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "ar-rSA-w411dp-h140dp-xxhdpi")
class NavScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun bottomBar() {
        composeRule.setContent {
            QuranTajweedTheme(themeMode = ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    QuranBottomBar(
                        currentRoute = Routes.HOME,
                        onNavigate = {},
                        onSelfTest = {},
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        composeRule.onRoot().captureRoboImage("build/screenshots/bottom-nav.png")
    }
}
