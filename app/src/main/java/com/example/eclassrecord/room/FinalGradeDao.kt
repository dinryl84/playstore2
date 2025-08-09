package com.example.eclassrecord.room

import androidx.room.*

@Dao
interface FinalGradeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinalGrade(finalGrade: FinalGrade)

    @Update
    suspend fun updateFinalGrade(finalGrade: FinalGrade)

    @Delete
    suspend fun deleteFinalGrade(finalGrade: FinalGrade)

    @Query("SELECT * FROM final_grades WHERE studentId = :studentId")
    suspend fun getFinalGradesForStudent(studentId: Long): List<FinalGrade>

    @Query("SELECT * FROM final_grades WHERE studentId = :studentId AND subjectId = :subjectId")
    suspend fun getFinalGradesForStudentAndSubject(studentId: Long, subjectId: Long): List<FinalGrade>

    @Query("SELECT * FROM final_grades WHERE studentId = :studentId AND subjectId = :subjectId AND quarter = :quarter")
    suspend fun getFinalGradeForStudentSubjectAndQuarter(studentId: Long, subjectId: Long, quarter: Int): FinalGrade?

    @Query("SELECT * FROM final_grades WHERE subjectId = :subjectId AND quarter = :quarter")
    suspend fun getFinalGradesForSubjectAndQuarter(subjectId: Long, quarter: Int): List<FinalGrade>
}