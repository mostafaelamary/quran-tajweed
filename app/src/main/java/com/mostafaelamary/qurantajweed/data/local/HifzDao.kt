package com.mostafaelamary.qurantajweed.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HifzDao {

    @Query("SELECT * FROM memorization_plan WHERE id = 1 LIMIT 1")
    fun plan(): Flow<MemorizationPlanEntity?>

    @Query("SELECT * FROM memorization_plan WHERE id = 1 LIMIT 1")
    suspend fun planOnce(): MemorizationPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePlan(plan: MemorizationPlanEntity)

    @Query("SELECT * FROM review_cards WHERE surah = :surah AND ayah = :ayah LIMIT 1")
    suspend fun card(surah: Int, ayah: Int): ReviewCardEntity?

    @Query("SELECT * FROM review_cards WHERE dueEpochDay <= :day ORDER BY dueEpochDay, surah, ayah")
    suspend fun dueCards(day: Long): List<ReviewCardEntity>

    /** بطاقات غير مستحقة بعد، الأقرب استحقاقاً أولاً: مرشحو المراجعة الإضافية. */
    @Query("SELECT * FROM review_cards WHERE dueEpochDay > :day ORDER BY dueEpochDay, surah, ayah LIMIT :limit")
    suspend fun upcomingCards(day: Long, limit: Int): List<ReviewCardEntity>

    @Query("SELECT COUNT(*) FROM review_cards WHERE dueEpochDay <= :day")
    fun dueCount(day: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM review_cards WHERE dueEpochDay <= :day")
    suspend fun dueCountOnce(day: Long): Int

    @Query("SELECT COUNT(*) FROM review_cards")
    fun memorizedCount(): Flow<Int>

    @Query("SELECT intervalDays FROM review_cards")
    fun intervals(): Flow<List<Int>>

    @Query("SELECT reviewedAtEpochDay FROM review_logs")
    fun reviewDays(): Flow<List<Long>>

    @Query("SELECT COUNT(*) FROM review_logs WHERE reviewedAtEpochDay = :day")
    fun reviewsOn(day: Long): Flow<Int>

    @Query("SELECT COUNT(DISTINCT surah || ':' || ayah) FROM review_logs WHERE reviewedAtEpochDay = :day")
    fun versesOn(day: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCard(card: ReviewCardEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCards(cards: List<ReviewCardEntity>)

    @Update
    suspend fun updateCard(card: ReviewCardEntity)

    @Insert
    suspend fun insertLog(log: ReviewLogEntity)
}
