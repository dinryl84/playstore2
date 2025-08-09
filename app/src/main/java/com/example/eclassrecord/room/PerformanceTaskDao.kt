package com.example.eclassrecord.room

import androidx.room.*

@Dao
interface PerformanceTaskDao {
    @Insert
    suspend fun insert(performanceTask: PerformanceTask): Long

    @Update
    suspend fun update(performanceTask: PerformanceTask)

    @Delete
    suspend fun delete(performanceTask: PerformanceTask)

    @Query("SELECT * FROM performance_tasks WHERE sectionId = :sectionId")
    suspend fun getAllBySection(sectionId: Long): List<PerformanceTask>

    @Query("SELECT * FROM performance_tasks WHERE sectionId = :sectionId AND subjectId = :subjectId")
    suspend fun getBySectionAndSubject(sectionId: Long, subjectId: Long): List<PerformanceTask>

    @Query("SELECT * FROM performance_tasks WHERE sectionId = :sectionId AND subjectId = :subjectId AND quarter = :quarter")
    suspend fun getBySectionSubjectAndQuarter(sectionId: Long, subjectId: Long, quarter: Int): List<PerformanceTask>

    @Query("SELECT * FROM performance_tasks WHERE id = :id")
    suspend fun getById(id: Long): PerformanceTask?
}