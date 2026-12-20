package com.mostafaelamary.qurantajweed.data.local

import android.content.Context
import com.mostafaelamary.qurantajweed.core.ArabicText
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * يملأ قاعدة البيانات من الملفات المضمَّنة عند أول تشغيل، فتعمل قراءة المصحف
 * والبحث بلا إنترنت بعد ذلك.
 */
@Singleton
class QuranSeeder @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: QuranDao,
) {

    private val mutex = Mutex()

    @Volatile
    private var done = false

    suspend fun seedIfNeeded(): Boolean = mutex.withLock {
        if (done || dao.ayahCount() >= EXPECTED_AYAH_COUNT) {
            done = true
            return@withLock false
        }

        withContext(Dispatchers.IO) {
            val metadata = QuranMetadataParser.parse(readAsset(METADATA_ASSET))
            val verses = TanzilTextParser.parse(readAsset(TEXT_ASSET).lineSequence())
            check(verses.size == EXPECTED_AYAH_COUNT) {
                "عدد الآيات في الملف غير متوقع: ${verses.size}"
            }
            check(metadata.suras.size == EXPECTED_SURA_COUNT) {
                "عدد السور في ملف البيانات الوصفية غير متوقع: ${metadata.suras.size}"
            }

            val surahStarts = metadata.suras.associate { it.index to it.start }
            val juzStarts = metadata.juzs.map { QuranIndexer.globalIndex(it.surah, it.ayah, surahStarts) }
            val pageStarts = metadata.pages.map { QuranIndexer.globalIndex(it.surah, it.ayah, surahStarts) }

            val surahs = metadata.suras.map { sura ->
                SurahEntity(
                    index = sura.index,
                    name = sura.name,
                    englishName = sura.englishName,
                    ayahCount = sura.ayahCount,
                    revelationType = sura.revelationType,
                    revelationOrder = sura.revelationOrder,
                )
            }

            val ayahs = verses.map { verse ->
                val globalIndex = QuranIndexer.globalIndex(verse.surah, verse.ayah, surahStarts)
                AyahEntity(
                    surah = verse.surah,
                    ayah = verse.ayah,
                    text = verse.text,
                    normalizedText = ArabicText.normalizeForSearch(verse.text),
                    juz = QuranIndexer.boundaryFor(globalIndex, juzStarts),
                    page = QuranIndexer.boundaryFor(globalIndex, pageStarts),
                    globalIndex = globalIndex,
                )
            }

            val juzs = metadata.juzs.map { JuzEntity(it.index, it.surah, it.ayah) }
            val pages = metadata.pages.map { PageEntity(it.index, it.surah, it.ayah) }

            dao.replaceAll(surahs = surahs, ayahs = ayahs, juzs = juzs, pages = pages)
        }

        done = true
        true
    }

    private fun readAsset(name: String): String =
        context.assets.open(name).bufferedReader(Charsets.UTF_8).use { it.readText() }

    companion object {
        const val TEXT_ASSET = "quran/tanzil-uthmani.txt"
        const val METADATA_ASSET = "quran/quran-metadata.xml"
        const val EXPECTED_AYAH_COUNT = 6236
        const val EXPECTED_SURA_COUNT = 114
    }
}
