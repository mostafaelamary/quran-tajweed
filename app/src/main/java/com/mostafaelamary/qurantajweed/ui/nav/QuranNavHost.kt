package com.mostafaelamary.qurantajweed.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mostafaelamary.qurantajweed.data.local.QuranSeeder
import com.mostafaelamary.qurantajweed.data.prefs.SettingsRepository
import com.mostafaelamary.qurantajweed.data.prefs.UserSettings
import com.mostafaelamary.qurantajweed.ui.about.AboutScreen
import com.mostafaelamary.qurantajweed.ui.reader.ReaderScreen
import com.mostafaelamary.qurantajweed.ui.search.SearchScreen
import com.mostafaelamary.qurantajweed.ui.settings.SettingsScreen
import com.mostafaelamary.qurantajweed.ui.surah.SurahListScreen
import com.mostafaelamary.qurantajweed.ui.theme.QuranTajweedTheme
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

object Routes {
    const val SURAHS = "surahs"
    const val READER = "reader/{surah}?ayah={ayah}"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val ABOUT = "about"

    fun reader(surah: Int, ayah: Int = 0): String = "reader/$surah?ayah=$ayah"
}

@HiltViewModel
class AppViewModel @Inject constructor(
    private val seeder: QuranSeeder,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val settings = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserSettings(),
    )

    init {
        viewModelScope.launch(Dispatchers.IO) { seeder.seedIfNeeded() }
    }
}

@Composable
fun QuranRoot(viewModel: AppViewModel = hiltViewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    QuranTajweedTheme(themeMode = settings.themeMode) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            QuranNavHost()
        }
    }
}

@Composable
fun QuranNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Routes.SURAHS) {
        composable(Routes.SURAHS) {
            SurahListScreen(
                onOpenSurah = { surah -> navController.navigate(Routes.reader(surah)) },
                onOpenSearch = { navController.navigate(Routes.SEARCH) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(
            route = Routes.READER,
            arguments = listOf(
                navArgument("surah") { type = NavType.IntType },
                navArgument("ayah") {
                    type = NavType.IntType
                    defaultValue = 0
                },
            ),
        ) {
            ReaderScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SEARCH) {
            SearchScreen(
                onBack = { navController.popBackStack() },
                onOpenAyah = { surah, ayah ->
                    navController.navigate(Routes.reader(surah, ayah))
                },
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onOpenAbout = { navController.navigate(Routes.ABOUT) },
            )
        }
        composable(Routes.ABOUT) {
            AboutScreen(onBack = { navController.popBackStack() })
        }
    }
}
