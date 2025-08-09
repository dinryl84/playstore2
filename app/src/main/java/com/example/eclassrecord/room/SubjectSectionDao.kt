package com.example.eclassrecord.room

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectSectionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(subjectSectionCrossRef: SubjectSectionCrossRef)

    @Delete
    suspend fun delete(subjectSectionCrossRef: SubjectSectionCrossRef)

    @Query("SELECT * FROM subjects INNER JOIN subject_section_crossref ON subjects.id = subject_section_crossref.subjectId WHERE subject_section_crossref.sectionId = :sectionId")
    suspend fun getSubjectsForSection(sectionId: Long): List<Subject>

    @Query("SELECT * FROM sections INNER JOIN subject_section_crossref ON sections.id = subject_section_crossref.sectionId WHERE subject_section_crossref.subjectId = :subjectId")
    suspend fun getSectionsForSubject(subjectId: Long): List<Section>

    @Query("SELECT * FROM subject_section_crossref WHERE subjectId = :subjectId AND sectionId = :sectionId")
    suspend fun getSubjectSectionLink(subjectId: Long, sectionId: Long): SubjectSectionCrossRef?

    @Query("""
        SELECT s.sectionName, sub.subjectName 
        FROM sections s
        INNER JOIN subject_section_crossref ss ON s.id = ss.sectionId
        INNER JOIN subjects sub ON sub.id = ss.subjectId
        ORDER BY s.sectionName ASC, sub.subjectName ASC
    """)
    fun getAllAssignmentsFlow(): Flow<List<SectionSubjectAssignment>>

    @Query("""
        SELECT COUNT(*) FROM subject_section_crossref 
        WHERE subjectId = :subjectId AND sectionId = :sectionId
    """)
    suspend fun isSubjectAssignedToSection(subjectId: Long, sectionId: Long): Int
}

data class SectionSubjectAssignment(
    val sectionName: String,
    val subjectName: String
)