package com.example.eclassrecord.room

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "subject_section_crossref",
    primaryKeys = ["subjectId", "sectionId"],
    foreignKeys = [
        ForeignKey(
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Section::class,
            parentColumns = ["id"],
            childColumns = ["sectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class SubjectSectionCrossRef(
    val subjectId: Long,
    val sectionId: Long
)