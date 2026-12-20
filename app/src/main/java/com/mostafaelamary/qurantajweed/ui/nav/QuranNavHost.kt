package com.mostafaelamary.qurantajweed.ui.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mostafaelamary.qurantajweed.data.local.QuranSeeder
import com.mostafaelamary.qurantajweed.data.prefs.SettingsRepository
import com.mostafaelamary.qurantajweed.data.prefs.UserSettings
import com.mostafaelamary.qurantajweed.data.repo.HifzRepository
import com.mostafaelamary.qurantajweed.notifications.ReminderScheduler
import com.mostafaelamary.qurantajweed.ui.about.AboutScreen
import com.mostafaelamary.qurantajweed.ui.hifz.HifzScreen
import com.mostafaelamary.qurantajweed.ui.reader.ReaderScreen
import com.mostafaelamary.qurantajweed.ui.review.ReviewScreen
import com.mostafaelamary.qurantajweed.ui.search.SearchScreen
import com.mostafaelamary.qurantajweed.ui.settings.SettingsScreen
import com.mostafaelamary.qurantajweed.ui.stats.StatisticsScreen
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
    const val HIFZ = "hifz"
    const val STATS = "stats"
    const val REVIEW = "review"
    const val READER = "reader/{surah}?ayah={ayah}"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val ABOUT = "about"

    fun reader(surah: Int, ayah: Int = 0): String = "reader/$surah?ayah=$ayah"

    val topLevel = setOf(SURAHS, HIFZ, STATS)
}

@HiltViewModel
class AppViewModel @Inject constructor(
    private val seeder: QuranSeeder,
    private val hifzRepository: HifzRepository,
    private val reminderScheduler: ReminderScheduler,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val settings = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserSettings(),
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            seeder.seedIfNeeded()
            // إعادة جدولة التذكير عند كل تشغيل حتى لو أُعيد تشغيل الجهاز
            val plan = hifzRepository.currentPlan()
            if (plan != null) {
                reminderScheduler.schedule(plan.reminderEnabled, plan.reminderHour, plan.reminderMinute)
            }
        }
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
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in Routes.topLevel

    Scaffold(
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                QuranBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Routes.SURAHS) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SURAHS,
            modifier = Modifier.padding(padding),
        ) {
            composable(Routes.SURAHS) {
                SurahListScreen(
                    onOpenSurah = { surah -> navController.navigate(Routes.reader(surah)) },
                    onOpenSearch = { navController.navigate(Routes.SEARCH) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                )
            }
            composable(Routes.HIFZ) {
                HifzScreen(onStartReview = { navController.navigate(Routes.REVIEW) })
            }
            composable(Routes.STATS) {
                StatisticsScreen()
            }
            composable(Routes.REVIEW) {
                ReviewScreen(onBack = { navController.popBackStack() })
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
}

private data class TopLevelDestination(val route: String, val label: String, val icon: ImageVector)

@Composable
private fun QuranBottomBar(currentRoute: String?, onNavigate: (String) -> Unit) {
    val destinations = listOf(
        TopLevelDestination(Routes.SURAHS, "المصحف", Icons.Filled.MenuBook),
        TopLevelDestination(Routes.HIFZ, "الحفظ", Icons.Filled.School),
        TopLevelDestination(Routes.STATS, "الإحصائيات", Icons.Filled.BarChart),
    )
    NavigationBar {
        destinations.forEach { destination ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = { onNavigate(destination.route) },
                icon = { Icon(destination.icon, contentDescription = destination.label) },
                label = { Text(destination.label) },
            )
        }
    }
}
