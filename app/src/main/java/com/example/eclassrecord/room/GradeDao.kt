package com.example.eclassrecord.room

import androidx.room.*

@Dao
interface GradeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrade(grade: Grade)

    @Update
    suspend fun updateGrade(grade: Grade)

    @Delete
    suspend fun deleteGrade(grade: Grade)

    @Query("SELECT * FROM grades WHERE studentId = :studentId")
    suspend fun getGradesForStudent(studentId: Long): List<Grade>

    @Query("SELECT * FROM grades WHERE writtenWorkId = :writtenWorkId")
    suspend fun getGradesForWrittenWork(writtenWorkId: Long): List<Grade>
}
