package com.example.eclassrecord.room

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "final_grades",
    foreignKeys = [
        ForeignKey(
            entity = Student::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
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
data class FinalGrade(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val subjectId: Long,
    val quarter: Int, // 1, 2, 3, or 4
    val writtenWorkAverage: Double,
    val performanceTaskAverage: Double,
    val examScore: Double,
    val weightedGrade: Double, // Computed: WW(25%) + PT(50%) + Exam(25%)
    val transmutedGrade: Int // DepEd grade (75-100)
)