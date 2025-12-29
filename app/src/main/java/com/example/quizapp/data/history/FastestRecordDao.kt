package com.example.quizapp.data.history

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FastestRecordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(fastestRecord: FastestRecord)

    @Query("SELECT * FROM FastestRecord WHERE topic = :topic AND difficulty = :difficulty")
    suspend fun getFastestRecord(topic: String, difficulty: String): FastestRecord?

    @Query("SELECT * FROM FastestRecord")
    fun getAllFastestRecords(): Flow<List<FastestRecord>>
}
