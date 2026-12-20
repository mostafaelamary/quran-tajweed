package com.mostafaelamary.qurantajweed.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        SurahEntity::class,
        AyahEntity::class,
        JuzEntity::class,
        PageEntity::class,
        MemorizationPlanEntity::class,
        ReviewCardEntity::class,
        ReviewLogEntity::class,
    ],
    version = QuranDatabase.VERSION,
    exportSchema = false,
)
abstract class QuranDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
    abstract fun hifzDao(): HifzDao

    companion object {
        const val NAME = "quran-tajweed.db"

        /** 2 = إضافة جداول الحفظ والمراجعة في المرحلة ٢. */
        const val VERSION = 2
    }
}
