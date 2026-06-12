package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "field_logs")
data class FieldLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val generatorModel: String,
    val generatorType: String,
    val symptoms: String,
    val resolvedAction: String,
    val diagnosticNotes: String,
    val timestamp: Long = System.currentTimeMillis()
)
