package com.example.eclassrecord.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")  // ✅ corrected table name
data class Subject(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectName: String
)
