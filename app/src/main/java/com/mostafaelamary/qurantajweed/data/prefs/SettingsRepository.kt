package com.mostafaelamary.qurantajweed.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mostafaelamary.qurantajweed.data.remote.ReciterCatalog
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fontSizeSp: Int = DEFAULT_FONT_SIZE,
    val reciterId: String = ReciterCatalog.DEFAULT.id,
    val repeatPerAyah: Int = 1,
    val playbackSpeed: Float = 1.0f,
    /** في وضع التسميع: إخفاء كلمة من كل كلمتين بدل إخفاء كل الكلمات. */
    val selfTestAlternateWords: Boolean = false,
    /** آخر موضع قراءة، لبطاقة «آخر موضع قراءة» في الرئيسية. */
    val lastSurah: Int = 1,
    val lastAyah: Int = 1,
    /** هدف الورد اليومي بالآيات حين لا توجد خطة حفظ. */
    val dailyGoalVerses: Int = 12,
) {
    companion object {
        const val MIN_FONT_SIZE = 18
        const val MAX_FONT_SIZE = 44
        const val DEFAULT_FONT_SIZE = 26
    }
}

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "user-settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val themeKey = stringPreferencesKey("theme_mode")
    private val fontSizeKey = intPreferencesKey("font_size_sp")
    private val reciterKey = stringPreferencesKey("reciter_id")
    private val repeatKey = intPreferencesKey("repeat_per_ayah")
    private val speedKey = floatPreferencesKey("playback_speed")
    private val selfTestAlternateKey = booleanPreferencesKey("self_test_alternate_words")
    private val lastSurahKey = intPreferencesKey("last_surah")
    private val lastAyahKey = intPreferencesKey("last_ayah")
    private val dailyGoalKey = intPreferencesKey("daily_goal_verses")

    val settings: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        UserSettings(
            themeMode = runCatching { ThemeMode.valueOf(prefs[themeKey] ?: ThemeMode.SYSTEM.name) }
                .getOrDefault(ThemeMode.SYSTEM),
            fontSizeSp = (prefs[fontSizeKey] ?: UserSettings.DEFAULT_FONT_SIZE)
                .coerceIn(UserSettings.MIN_FONT_SIZE, UserSettings.MAX_FONT_SIZE),
            reciterId = prefs[reciterKey] ?: ReciterCatalog.DEFAULT.id,
            repeatPerAyah = (prefs[repeatKey] ?: 1).coerceIn(1, 10),
            playbackSpeed = (prefs[speedKey] ?: 1.0f).coerceIn(0.5f, 2.0f),
            selfTestAlternateWords = prefs[selfTestAlternateKey] ?: false,
            lastSurah = (prefs[lastSurahKey] ?: 1).coerceIn(1, 114),
            lastAyah = (prefs[lastAyahKey] ?: 1).coerceAtLeast(1),
            dailyGoalVerses = (prefs[dailyGoalKey] ?: 12).coerceIn(1, 100),
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[themeKey] = mode.name }
    }

    suspend fun setFontSize(sp: Int) {
        val value = sp.coerceIn(UserSettings.MIN_FONT_SIZE, UserSettings.MAX_FONT_SIZE)
        context.settingsDataStore.edit { it[fontSizeKey] = value }
    }

    suspend fun setReciter(reciterId: String) {
        context.settingsDataStore.edit { it[reciterKey] = reciterId }
    }

    suspend fun setRepeatPerAyah(count: Int) {
        context.settingsDataStore.edit { it[repeatKey] = count.coerceIn(1, 10) }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.settingsDataStore.edit { it[speedKey] = speed.coerceIn(0.5f, 2.0f) }
    }

    suspend fun setSelfTestAlternateWords(alternate: Boolean) {
        context.settingsDataStore.edit { it[selfTestAlternateKey] = alternate }
    }

    /** يحفظ آخر موضع قراءة لعرضه في الرئيسية وللمتابعة من حيث توقف. */
    suspend fun setLastPosition(surah: Int, ayah: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[lastSurahKey] = surah.coerceIn(1, 114)
            prefs[lastAyahKey] = ayah.coerceAtLeast(1)
        }
    }

    suspend fun setDailyGoalVerses(verses: Int) {
        context.settingsDataStore.edit { it[dailyGoalKey] = verses.coerceIn(1, 100) }
    }
}
