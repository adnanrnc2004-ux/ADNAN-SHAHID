package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lesson_progress")
data class ProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val topicName: String,
    val score: Float = 0.0f,
    val concept: String = "",
    val operationalReality: String = "",
    val kpi: String = "",
    val whatIfScenario: String = "",
    val userResponse: String = "",
    val feedback: String = "",
    val completed: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
