package com.example.eclassrecord.room

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "students",
    foreignKeys = [
        ForeignKey(
            entity = Section::class,
            parentColumns = ["id"],
            childColumns = ["sectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentName: String,
    val lrn: String,
    val gender: String,
    @ColumnInfo(name = "sectionId")
    val sectionId: Long // This connects the student to a section
)
