package com.example.eclassrecord.room

import androidx.room.Embedded
import androidx.room.Relation

data class StudentWithSection(
    @Embedded val student: Student,

    @Relation(
        parentColumn = "sectionId",
        entityColumn = "id"
    )
    val section: Section
)
