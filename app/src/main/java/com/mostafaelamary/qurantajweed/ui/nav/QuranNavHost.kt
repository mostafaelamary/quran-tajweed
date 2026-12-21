package com.mostafaelamary.qurantajweed.ui.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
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
import com.mostafaelamary.qurantajweed.ui.home.HomeScreen
import com.mostafaelamary.qurantajweed.ui.reader.ReaderScreen
import com.mostafaelamary.qurantajweed.ui.review.ReviewScreen
import com.mostafaelamary.qurantajweed.ui.search.SearchScreen
import com.mostafaelamary.qurantajweed.ui.session.SessionScreen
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
    const val HOME = "home"
    const val SURAHS = "surahs"
    const val HIFZ = "hifz"
    const val STATS = "stats"
    const val REVIEW = "review"
    const val SESSION = "session?minutes={minutes}"
    const val READER = "reader/{surah}?ayah={ayah}&test={test}"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val ABOUT = "about"

    fun reader(surah: Int, ayah: Int = 0, test: Boolean = false): String =
        "reader/$surah?ayah=$ayah&test=$test"

    fun session(minutes: Int = 10): String = "session?minutes=$minutes"

    val topLevel = setOf(HOME, SURAHS, STATS, SETTINGS)
}

@HiltViewModel
class AppViewModel @Inject constructor(
    private val seeder: QuranSeeder,
    private val hifzRepository: HifzRepository,
    private val reminderScheduler: ReminderScheduler,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val settings = settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserSettings(),
    )

    /** آخر موضع قراءة محفوظ، للمتابعة ولزر التسميع في الشريط السفلي. */
    fun lastPosition(): Pair<Int, Int> {
        val current = settings.value
        return current.lastSurah to current.lastAyah
    }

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
fun QuranNavHost(
    navController: NavHostController = rememberNavController(),
    viewModel: AppViewModel = hiltViewModel(),
) {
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
                            popUpTo(Routes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onSelfTest = {
                        val (surah, ayah) = viewModel.lastPosition()
                        navController.navigate(Routes.reader(surah, ayah, test = true))
                    },
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding),
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onContinueReading = {
                        val (surah, ayah) = viewModel.lastPosition()
                        navController.navigate(Routes.reader(surah, ayah))
                    },
                    onSelfTest = {
                        val (surah, ayah) = viewModel.lastPosition()
                        navController.navigate(Routes.reader(surah, ayah, test = true))
                    },
                    onListen = {
                        val (surah, ayah) = viewModel.lastPosition()
                        navController.navigate(Routes.reader(surah, ayah))
                    },
                    onReview = { navController.navigate(Routes.REVIEW) },
                    onAchievements = { navController.navigate(Routes.STATS) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onOpenMushaf = { navController.navigate(Routes.SURAHS) },
                    onOpenPlan = { navController.navigate(Routes.HIFZ) },
                    onOpenSession = { minutes -> navController.navigate(Routes.session(minutes)) },
                )
            }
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
                route = Routes.SESSION,
                arguments = listOf(
                    navArgument("minutes") {
                        type = NavType.IntType
                        defaultValue = 10
                    },
                ),
            ) { entry ->
                SessionScreen(
                    minutes = entry.arguments?.getInt("minutes") ?: 10,
                    onBack = { navController.popBackStack() },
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
                    navArgument("test") {
                        type = NavType.BoolType
                        defaultValue = false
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
internal fun QuranBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    onSelfTest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val right = listOf(
        TopLevelDestination(Routes.HOME, "الرئيسية", Icons.Filled.Home),
        TopLevelDestination(Routes.SURAHS, "المصحف", Icons.Filled.MenuBook),
    )
    val left = listOf(
        TopLevelDestination(Routes.STATS, "التقدم", Icons.Filled.BarChart),
        TopLevelDestination(Routes.SETTINGS, "الإعدادات", Icons.Filled.Settings),
    )
    Box(modifier = modifier) {
        NavigationBar {
            right.forEach { BottomBarItem(it, currentRoute, onNavigate) }
            Spacer(Modifier.weight(1f))
            left.forEach { BottomBarItem(it, currentRoute, onNavigate) }
        }
        FloatingActionButton(
            onClick = onSelfTest,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-16).dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Icon(
                imageVector = Icons.Filled.Visibility,
                contentDescription = "تسميع",
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun RowScope.BottomBarItem(
    destination: TopLevelDestination,
    currentRoute: String?,
    onNavigate: (String) -> Unit,
) {
    NavigationBarItem(
        selected = currentRoute == destination.route,
        onClick = { onNavigate(destination.route) },
        icon = { Icon(destination.icon, contentDescription = destination.label) },
        label = { Text(destination.label) },
    )
}
