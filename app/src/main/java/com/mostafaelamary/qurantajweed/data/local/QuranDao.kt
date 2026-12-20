package com.mostafaelamary.qurantajweed.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class QuranDao {

    @Query("SELECT * FROM surahs ORDER BY `index`")
    abstract fun surahs(): Flow<List<SurahEntity>>

    @Query("SELECT * FROM juzs ORDER BY `index`")
    abstract fun juzs(): Flow<List<JuzEntity>>

    @Query("SELECT * FROM ayahs WHERE surah = :surah ORDER BY ayah")
    abstract fun ayahsOfSurah(surah: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE juz = :juz ORDER BY globalIndex")
    abstract fun ayahsOfJuz(juz: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE page = :page ORDER BY globalIndex")
    abstract fun ayahsOfPage(page: Int): Flow<List<AyahEntity>>

    @Query("SELECT MAX(`index`) FROM pages")
    abstract suspend fun pageCount(): Int

    @Query("SELECT * FROM ayahs WHERE surah = :surah AND ayah = :ayah LIMIT 1")
    abstract suspend fun ayah(surah: Int, ayah: Int): AyahEntity?

    @Query("SELECT * FROM surahs ORDER BY `index`")
    abstract suspend fun surahsOnce(): List<SurahEntity>

    @Query("SELECT * FROM surahs WHERE `index` = :index LIMIT 1")
    abstract suspend fun surah(index: Int): SurahEntity?

    @Query("SELECT COUNT(*) FROM ayahs")
    abstract suspend fun ayahCount(): Int

    @Query("SELECT COUNT(*) FROM surahs")
    abstract suspend fun surahCount(): Int

    @Query(
        "SELECT * FROM ayahs WHERE normalizedText LIKE '%' || :needle || '%' " +
            "ORDER BY globalIndex LIMIT :limit"
    )
    abstract suspend fun search(needle: String, limit: Int = 200): List<AyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertSurahs(items: List<SurahEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAyahs(items: List<AyahEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertJuzs(items: List<JuzEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertPages(items: List<PageEntity>)

    @Transaction
    open suspend fun replaceAll(
        surahs: List<SurahEntity>,
        ayahs: List<AyahEntity>,
        juzs: List<JuzEntity>,
        pages: List<PageEntity>,
    ) {
        insertSurahs(surahs)
        insertJuzs(juzs)
        insertPages(pages)
        ayahs.chunked(500).forEach { insertAyahs(it) }
    }
}
