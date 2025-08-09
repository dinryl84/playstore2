package com.example.eclassrecord.room

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "grading_weights",
    foreignKeys = [
        ForeignKey(
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [androidx.room.Index("subjectId")]
)
data class GradingWeights(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val writtenWorksWeight: Float,
    val performanceTasksWeight: Float,
    val quarterlyAssessmentWeight: Float,
    )