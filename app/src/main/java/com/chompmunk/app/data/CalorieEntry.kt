package com.chompmunk.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "calorie_entries",
    indices = [
        Index(value = ["dateEpochDay"]),
        Index(value = ["syncId"], unique = true)
    ]
)
data class CalorieEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val name: String,
    val portion: String,
    val calories: Int,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val syncId: String = UUID.randomUUID().toString(),
    val updatedAtMillis: Long = createdAtMillis,
    val deletedAtMillis: Long? = null
)

data class DailyTotal(
    val dateEpochDay: Long,
    val totalCalories: Int
)
