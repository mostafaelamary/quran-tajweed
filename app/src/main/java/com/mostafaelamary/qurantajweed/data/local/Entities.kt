package com.mostafaelamary.qurantajweed.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val index: Int,
    val name: String,
    val englishName: String,
    val ayahCount: Int,
    val revelationType: String,
    val revelationOrder: Int,
)

@Entity(
    tableName = "ayahs",
    primaryKeys = ["surah", "ayah"],
    indices = [Index("globalIndex"), Index("juz"), Index("page")],
)
data class AyahEntity(
    val surah: Int,
    val ayah: Int,
    val text: String,
    val normalizedText: String,
    val juz: Int,
    val page: Int,
    val globalIndex: Int,
)

@Entity(tableName = "juzs")
data class JuzEntity(
    @PrimaryKey val index: Int,
    val startSurah: Int,
    val startAyah: Int,
)

@Entity(tableName = "pages")
data class PageEntity(
    @PrimaryKey val index: Int,
    val startSurah: Int,
    val startAyah: Int,
)
