package com.example.eclassrecord.room

import androidx.room.*

@Dao
interface ScoreDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScore(score: Score)

    @Update
    suspend fun updateScore(score: Score)

    @Delete
    suspend fun deleteScore(score: Score)

    @Query("SELECT * FROM scores WHERE studentId = :studentId")
    suspend fun getScoresForStudent(studentId: Long): List<Score>

    @Query("SELECT * FROM scores WHERE studentId = :studentId AND quarter = :quarter")
    suspend fun getScoresForStudentAndQuarter(studentId: Long, quarter: Int): List<Score>

    @Query("SELECT * FROM scores WHERE assessmentId = :assessmentId AND assessmentType = :assessmentType")
    suspend fun getScoresForAssessment(assessmentId: Long, assessmentType: String): List<Score>

    @Query("SELECT * FROM scores WHERE studentId = :studentId AND assessmentId = :assessmentId AND assessmentType = :assessmentType")
    suspend fun getScoreForStudentAndAssessment(studentId: Long, assessmentId: Long, assessmentType: String): Score?

    @Query("SELECT * FROM scores WHERE studentId = :studentId AND assessmentType = :assessmentType AND quarter = :quarter")
    suspend fun getScoresByTypeAndQuarter(studentId: Long, assessmentType: String, quarter: Int): List<Score>
}