package com.mostafaelamary.qurantajweed.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SurahEntity::class, AyahEntity::class, JuzEntity::class, PageEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class QuranDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao

    companion object {
        const val NAME = "quran-tajweed.db"
    }
}
