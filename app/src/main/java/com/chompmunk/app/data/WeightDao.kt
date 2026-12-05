package com.chompmunk.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightDao {
    @Query("SELECT * FROM weight_entries WHERE deletedAtMillis IS NULL ORDER BY dateEpochDay ASC")
    fun observeAll(): Flow<List<WeightEntry>>

    @Query("SELECT * FROM weight_entries WHERE deletedAtMillis IS NULL ORDER BY dateEpochDay ASC")
    suspend fun getAll(): List<WeightEntry>

    @Query("SELECT * FROM weight_entries ORDER BY dateEpochDay ASC")
    suspend fun getAllIncludingDeleted(): List<WeightEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: WeightEntry)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entries: List<WeightEntry>)

    @Query("UPDATE weight_entries SET deletedAtMillis = :deletedAtMillis, updatedAtMillis = :deletedAtMillis WHERE dateEpochDay = :dateEpochDay")
    suspend fun softDelete(dateEpochDay: Long, deletedAtMillis: Long = System.currentTimeMillis())

    @Delete
    suspend fun delete(entry: WeightEntry)

    @Query("DELETE FROM weight_entries")
    suspend fun deleteAll()
}
