package com.example.eclassrecord.room

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "written_works",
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
data class WrittenWork(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sectionId: Long,
    val subjectId: Long, // NEW: Now connected to subject
    val title: String,
    val totalScore: Int,
    val quarter: Int // NEW: Track which quarter (1, 2, 3, or 4)
)