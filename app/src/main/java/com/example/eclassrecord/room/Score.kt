package com.example.eclassrecord.room

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "scores",
    foreignKeys = [
        ForeignKey(
            entity = Student::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Score(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val assessmentId: Long, // Can be WrittenWork, PerformanceTask, or Exam ID
    val assessmentType: String, // "WRITTEN_WORK", "PERFORMANCE_TASK", "EXAM"
    val score: Int,
    val quarter: Int // 1, 2, 3, or 4
)