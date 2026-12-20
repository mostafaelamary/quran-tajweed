package com.mostafaelamary.qurantajweed.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** خطة الحفظ: صف واحد فقط (id = 1) يحفظ الموضع الحالي وإعدادات التذكير. */
@Entity(tableName = "memorization_plan")
data class MemorizationPlanEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    val startSurah: Int,
    val startAyah: Int,
    val versesPerDay: Int,
    val cursorSurah: Int,
    val cursorAyah: Int,
    val reminderEnabled: Boolean,
    val reminderHour: Int,
    val reminderMinute: Int,
    val createdAt: Long,
    val updatedAt: Long,
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}

/** بطاقة مراجعة لآية واحدة: حالة SM-2 محفوظة في قاعدة البيانات. */
@Entity(
    tableName = "review_cards",
    indices = [
        Index(value = ["surah", "ayah"], unique = true, name = "index_review_cards_surah_ayah"),
        Index(value = ["dueEpochDay"], name = "index_review_cards_dueEpochDay"),
    ],
)
data class ReviewCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surah: Int,
    val ayah: Int,
    val easeFactor: Double,
    val intervalDays: Int,
    val repetitions: Int,
    val lapses: Int,
    val dueEpochDay: Long,
    val lastReviewedEpochDay: Long?,
    val createdAt: Long,
)

/** سجل كل مراجعة، وهو أساس الإحصائيات وسلسلة الأيام. */
@Entity(
    tableName = "review_logs",
    indices = [Index(value = ["reviewedAtEpochDay"], name = "index_review_logs_reviewedAtEpochDay")],
)
data class ReviewLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cardId: Long,
    val surah: Int,
    val ayah: Int,
    val grade: String,
    val reviewedAtEpochDay: Long,
    val reviewedAtMillis: Long,
    val previousInterval: Int,
    val newInterval: Int,
)
