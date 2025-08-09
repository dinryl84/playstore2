package com.example.eclassrecord.room

import androidx.room.*

@Dao
interface ExamDao {
    @Insert
    suspend fun insert(exam: Exam): Long

    @Update
    suspend fun update(exam: Exam)

    @Delete
    suspend fun delete(exam: Exam)

    @Query("SELECT * FROM exams WHERE sectionId = :sectionId")
    suspend fun getAllBySection(sectionId: Long): List<Exam>

    @Query("SELECT * FROM exams WHERE sectionId = :sectionId AND subjectId = :subjectId")
    suspend fun getBySectionAndSubject(sectionId: Long, subjectId: Long): List<Exam>

    @Query("SELECT * FROM exams WHERE sectionId = :sectionId AND subjectId = :subjectId AND quarter = :quarter")
    suspend fun getBySectionSubjectAndQuarter(sectionId: Long, subjectId: Long, quarter: Int): Exam?

    @Query("SELECT * FROM exams WHERE id = :id")
    suspend fun getById(id: Long): Exam?
}