package com.chompmunk.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CalorieDao {
    @Query("SELECT * FROM calorie_entries WHERE dateEpochDay = :epochDay AND deletedAtMillis IS NULL ORDER BY createdAtMillis DESC")
    fun observeEntriesForDay(epochDay: Long): Flow<List<CalorieEntry>>

    @Query(
        """
        SELECT dateEpochDay, COALESCE(SUM(calories), 0) AS totalCalories
        FROM calorie_entries
        WHERE dateEpochDay BETWEEN :startEpochDay AND :endEpochDay AND deletedAtMillis IS NULL
        GROUP BY dateEpochDay
        """
    )
    fun observeDailyTotals(startEpochDay: Long, endEpochDay: Long): Flow<List<DailyTotal>>

    @Query("SELECT * FROM calorie_entries WHERE deletedAtMillis IS NULL ORDER BY dateEpochDay ASC, createdAtMillis ASC")
    suspend fun getAll(): List<CalorieEntry>

    @Query("SELECT * FROM calorie_entries ORDER BY dateEpochDay ASC, createdAtMillis ASC")
    suspend fun getAllIncludingDeleted(): List<CalorieEntry>

    @Query("SELECT * FROM calorie_entries WHERE syncId = :syncId LIMIT 1")
    suspend fun getBySyncId(syncId: String): CalorieEntry?

    @Insert
    suspend fun insertAll(entries: List<CalorieEntry>)

    @Insert
    suspend fun insert(entry: CalorieEntry)

    @Update
    suspend fun update(entry: CalorieEntry)

    @Query("UPDATE calorie_entries SET deletedAtMillis = :deletedAtMillis, updatedAtMillis = :deletedAtMillis WHERE id = :id")
    suspend fun softDelete(id: Long, deletedAtMillis: Long = System.currentTimeMillis())

    @Delete
    suspend fun delete(entry: CalorieEntry)

    @Query("DELETE FROM calorie_entries")
    suspend fun deleteAll()
}
