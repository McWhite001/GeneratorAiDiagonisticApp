package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FieldLogDao {
    @Query("SELECT * FROM field_logs ORDER BY timestamp DESC")
    fun getAllLogsFlow(): Flow<List<FieldLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: FieldLog)

    @Delete
    suspend fun deleteLog(log: FieldLog)

    @Query("DELETE FROM field_logs WHERE id = :logId")
    suspend fun deleteLogById(logId: Int)
}
