package com.mostafaelamary.qurantajweed.data.repo

import com.mostafaelamary.qurantajweed.core.ArabicText
import com.mostafaelamary.qurantajweed.data.local.AyahEntity
import com.mostafaelamary.qurantajweed.data.local.QuranDao
import com.mostafaelamary.qurantajweed.data.local.SurahEntity
import com.mostafaelamary.qurantajweed.domain.model.Ayah
import com.mostafaelamary.qurantajweed.domain.model.JuzInfo
import com.mostafaelamary.qurantajweed.domain.model.RevelationType
import com.mostafaelamary.qurantajweed.domain.model.Surah
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

@Singleton
class QuranRepository @Inject constructor(
    private val dao: QuranDao,
) {

    fun surahs(): Flow<List<Surah>> = dao.surahs().map { list -> list.map { it.toDomain() } }

    fun juzList(): Flow<List<JuzInfo>> =
        combine(dao.juzs(), dao.surahs()) { juzs, surahs ->
            val names = surahs.associate { it.index to it.name }
            juzs.map { juz ->
                JuzInfo(
                    index = juz.index,
                    startSurah = juz.startSurah,
                    startAyah = juz.startAyah,
                    surahName = names[juz.startSurah] ?: "",
                )
            }
        }

    fun ayahsOfSurah(surah: Int): Flow<List<Ayah>> =
        dao.ayahsOfSurah(surah).map { list -> list.map { it.toDomain() } }

    fun ayahsOfJuz(juz: Int): Flow<List<Ayah>> =
        dao.ayahsOfJuz(juz).map { list -> list.map { it.toDomain() } }

    fun ayahsOfPage(page: Int): Flow<List<Ayah>> =
        dao.ayahsOfPage(page).map { list -> list.map { it.toDomain() } }

    suspend fun pageCount(): Int = dao.pageCount()

    suspend fun surah(index: Int): Surah? = dao.surah(index)?.toDomain()

    suspend fun surahsOnce(): List<Surah> = dao.surahsOnce().map { it.toDomain() }

    suspend fun ayah(surah: Int, ayah: Int): Ayah? = dao.ayah(surah, ayah)?.toDomain()

    /**
     * بحث في نص الآيات بالصيغة المطبَّعة (بلا تشكيل ولا فروق في الألف والهمزة).
     * النتيجة تُعرض بنصها العثماني الأصلي.
     */
    suspend fun search(rawQuery: String): List<Ayah> {
        val needle = ArabicText.normalizeForSearch(rawQuery)
        if (needle.isEmpty()) return emptyList()
        return dao.search(needle).map { it.toDomain() }
    }
}

internal fun SurahEntity.toDomain(): Surah = Surah(
    index = index,
    name = name,
    englishName = englishName,
    ayahCount = ayahCount,
    revelationType = if (revelationType.equals("Medinan", ignoreCase = true)) {
        RevelationType.MEDINAN
    } else {
        RevelationType.MECCAN
    },
    revelationOrder = revelationOrder,
)

internal fun AyahEntity.toDomain(): Ayah = Ayah(
    surah = surah,
    ayah = ayah,
    text = text,
    juz = juz,
    page = page,
    globalIndex = globalIndex,
)
