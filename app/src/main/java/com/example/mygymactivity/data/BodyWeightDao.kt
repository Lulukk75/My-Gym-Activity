package com.example.mygymactivity.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BodyWeightDao {
    @Query("SELECT * FROM body_weight ORDER BY timestamp DESC")
    fun getAll(): Flow<List<BodyWeightEntry>>

    @Insert
    suspend fun insert(entry: BodyWeightEntry)

    @Delete
    suspend fun delete(entry: BodyWeightEntry)
}
