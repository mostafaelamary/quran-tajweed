package com.mostafaelamary.qurantajweed.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * ترقية قاعدة البيانات من المرحلة ١ (المصحف فقط) إلى المرحلة ٢ (الحفظ والمراجعة).
 * جداول المرحلة ١ تبقى كما هي، والجديدة تُضاف فقط، فلا يفقد المستخدم شيئاً.
 */
object QuranMigrations {

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `memorization_plan` (" +
                    "`id` INTEGER NOT NULL, " +
                    "`startSurah` INTEGER NOT NULL, " +
                    "`startAyah` INTEGER NOT NULL, " +
                    "`versesPerDay` INTEGER NOT NULL, " +
                    "`cursorSurah` INTEGER NOT NULL, " +
                    "`cursorAyah` INTEGER NOT NULL, " +
                    "`reminderEnabled` INTEGER NOT NULL, " +
                    "`reminderHour` INTEGER NOT NULL, " +
                    "`reminderMinute` INTEGER NOT NULL, " +
                    "`createdAt` INTEGER NOT NULL, " +
                    "`updatedAt` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`id`))"
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `review_cards` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`surah` INTEGER NOT NULL, " +
                    "`ayah` INTEGER NOT NULL, " +
                    "`easeFactor` REAL NOT NULL, " +
                    "`intervalDays` INTEGER NOT NULL, " +
                    "`repetitions` INTEGER NOT NULL, " +
                    "`lapses` INTEGER NOT NULL, " +
                    "`dueEpochDay` INTEGER NOT NULL, " +
                    "`lastReviewedEpochDay` INTEGER, " +
                    "`createdAt` INTEGER NOT NULL)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_review_cards_surah_ayah` " +
                    "ON `review_cards` (`surah`, `ayah`)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_review_cards_dueEpochDay` " +
                    "ON `review_cards` (`dueEpochDay`)"
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `review_logs` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`cardId` INTEGER NOT NULL, " +
                    "`surah` INTEGER NOT NULL, " +
                    "`ayah` INTEGER NOT NULL, " +
                    "`grade` TEXT NOT NULL, " +
                    "`reviewedAtEpochDay` INTEGER NOT NULL, " +
                    "`reviewedAtMillis` INTEGER NOT NULL, " +
                    "`previousInterval` INTEGER NOT NULL, " +
                    "`newInterval` INTEGER NOT NULL)"
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_review_logs_reviewedAtEpochDay` " +
                    "ON `review_logs` (`reviewedAtEpochDay`)"
            )
        }
    }
}
