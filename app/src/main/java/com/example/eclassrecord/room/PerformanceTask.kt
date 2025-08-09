package com.example.eclassrecord.room

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "performance_tasks",
    foreignKeys = [
        ForeignKey(
            entity = Section::class,
            parentColumns = ["id"],
            childColumns = ["sectionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PerformanceTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sectionId: Long,
    val subjectId: Long,
    val title: String,
    val totalScore: Int,
    val quarter: Int // 1, 2, 3, or 4
)