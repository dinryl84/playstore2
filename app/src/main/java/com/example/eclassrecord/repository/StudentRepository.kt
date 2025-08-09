package com.example.eclassrecord.repository

import com.example.eclassrecord.room.*
import kotlinx.coroutines.flow.Flow

class StudentRepository(
    private val studentDao: StudentDao,
    private val db: AppDatabase
) {

    // ================== STUDENT METHODS ==================
    suspend fun insert(student: Student) {
        studentDao.insertStudent(student)
        db.query("PRAGMA wal_checkpoint(FULL)", null)
    }

    fun getAllStudents(): Flow<List<Student>> = studentDao.getAllStudents()

    fun getStudentsBySection(sectionId: Long): Flow<List<Student>> =
        studentDao.getStudentsBySection(sectionId)

    suspend fun deleteStudent(student: Student) = studentDao.deleteStudent(student)

    // ================== SECTION METHODS ==================
    fun getAllSections(): Flow<List<Section>> = db.sectionDao().getAllSectionsFlow()

    suspend fun insertSection(section: Section): Long {
        val sectionId = db.sectionDao().insert(section)
        db.query("PRAGMA wal_checkpoint(FULL)", null)
        return sectionId
    }

    suspend fun deleteSection(section: Section) {
        db.sectionDao().delete(section)
        db.query("PRAGMA wal_checkpoint(FULL)", null)
    }

    // ================== SUBJECT METHODS ==================
    fun getAllSubjects(): Flow<List<Subject>> = db.subjectDao().getAllSubjectsFlow()

    suspend fun insertSubject(subject: Subject): Long {
        val subjectId = db.subjectDao().insert(subject)
        db.query("PRAGMA wal_checkpoint(FULL)", null)
        return subjectId
    }

    suspend fun deleteSubject(subject: Subject) {
        db.subjectDao().delete(subject)
        db.query("PRAGMA wal_checkpoint(FULL)", null)
    }

    // ================== SUBJECT-SECTION RELATIONSHIP ==================
    suspend fun assignSubjectToSection(subjectId: Long, sectionId: Long) {
        db.subjectSectionDao().insert(SubjectSectionCrossRef(subjectId, sectionId))
        db.query("PRAGMA wal_checkpoint(FULL)", null)
    }

    suspend fun getSubjectsForSection(sectionId: Long): List<Subject> {
        return db.subjectSectionDao().getSubjectsForSection(sectionId)
    }

    suspend fun getSectionsForSubject(subjectId: Long): List<Section> {
        return db.subjectSectionDao().getSectionsForSubject(subjectId)
    }

    fun getAllAssignments(): Flow<List<SectionSubjectAssignment>> =
        db.subjectSectionDao().getAllAssignmentsFlow()

    suspend fun isSubjectAssignedToSection(sectionId: Long, subjectId: Long): Boolean =
        db.subjectSectionDao().isSubjectAssignedToSection(subjectId, sectionId) > 0

    // ================== WRITTEN WORK METHODS ==================
    suspend fun insertWrittenWork(writtenWork: WrittenWork): Long {
        val id = db.writtenWorkDao().insert(writtenWork)
        db.query("PRAGMA wal_checkpoint(FULL)", null)
        return id
    }

    suspend fun getWrittenWorksBySection(sectionId: Long): List<WrittenWork> {
        return db.writtenWorkDao().getAllBySection(sectionId)
    }

    // ================== PERFORMANCE TASK METHODS ==================
    suspend fun insertPerformanceTask(performanceTask: PerformanceTask): Long {
        val id = db.performanceTaskDao().insert(performanceTask)
        db.query("PRAGMA wal_checkpoint(FULL)", null)
        return id
    }

    suspend fun getPerformanceTasksBySectionAndSubject(sectionId: Long, subjectId: Long): List<PerformanceTask> {
        return db.performanceTaskDao().getBySectionAndSubject(sectionId, subjectId)
    }

    suspend fun getPerformanceTasksBySectionSubjectAndQuarter(sectionId: Long, subjectId: Long, quarter: Int): List<PerformanceTask> {
        return db.performanceTaskDao().getBySectionSubjectAndQuarter(sectionId, subjectId, quarter)
    }

    // ================== EXAM METHODS ==================
    suspend fun insertExam(exam: Exam): Long {
        val id = db.examDao().insert(exam)
        db.query("PRAGMA wal_checkpoint(FULL)", null)
        return id
    }

    suspend fun getExamsBySectionAndSubject(sectionId: Long, subjectId: Long): List<Exam> {
        return db.examDao().getBySectionAndSubject(sectionId, subjectId)
    }

    suspend fun getExamBySectionSubjectAndQuarter(sectionId: Long, subjectId: Long, quarter: Int): Exam? {
        return db.examDao().getBySectionSubjectAndQuarter(sectionId, subjectId, quarter)
    }

    // ================== SCORE METHODS ==================
    suspend fun insertScore(score: Score) {
        db.scoreDao().insertScore(score)
        db.query("PRAGMA wal_checkpoint(FULL)", null)
    }

    suspend fun getScoresForStudent(studentId: Long): List<Score> {
        return db.scoreDao().getScoresForStudent(studentId)
    }

    suspend fun getScoresForStudentAndQuarter(studentId: Long, quarter: Int): List<Score> {
        return db.scoreDao().getScoresForStudentAndQuarter(studentId, quarter)
    }

    suspend fun getScoreForStudentAndAssessment(studentId: Long, assessmentId: Long, assessmentType: String): Score? {
        return db.scoreDao().getScoreForStudentAndAssessment(studentId, assessmentId, assessmentType)
    }

    // ================== FINAL GRADE METHODS ==================
    suspend fun insertFinalGrade(finalGrade: FinalGrade) {
        db.finalGradeDao().insertFinalGrade(finalGrade)
        db.query("PRAGMA wal_checkpoint(FULL)", null)
    }

    suspend fun getFinalGradeForStudentSubjectAndQuarter(studentId: Long, subjectId: Long, quarter: Int): FinalGrade? {
        return db.finalGradeDao().getFinalGradeForStudentSubjectAndQuarter(studentId, subjectId, quarter)
    }

    suspend fun getFinalGradesForStudent(studentId: Long): List<FinalGrade> {
        return db.finalGradeDao().getFinalGradesForStudent(studentId)
    }

    // ================== TRANSMUTATION METHODS ==================
    suspend fun initializeTransmutationTable() {
        // Initialize with standard DepEd transmutation table
        val transmutations = createStandardDepEdTransmutation()
        db.transmutationDao().insertAllTransmutations(transmutations)
        db.query("PRAGMA wal_checkpoint(FULL)", null)
    }

    suspend fun getTransmutedGrade(rawGrade: Int): Int {
        return db.transmutationDao().getTransmutedGradeForRange(rawGrade) ?: 75
    }

    // Helper function to create standard DepEd transmutation table
    private fun createStandardDepEdTransmutation(): List<TransmutationTable> {
        val transmutations = mutableListOf<TransmutationTable>()

        // Standard DepEd transmutation (simplified version)
        for (raw in 0..100) {
            val transmuted = when {
                raw >= 97 -> 100
                raw >= 94 -> 99
                raw >= 91 -> 98
                raw >= 88 -> 97
                raw >= 85 -> 96
                raw >= 82 -> 95
                raw >= 79 -> 94
                raw >= 76 -> 93
                raw >= 73 -> 92
                raw >= 70 -> 91
                raw >= 67 -> 90
                raw >= 64 -> 89
                raw >= 61 -> 88
                raw >= 58 -> 87
                raw >= 55 -> 86
                raw >= 52 -> 85
                raw >= 49 -> 84
                raw >= 46 -> 83
                raw >= 43 -> 82
                raw >= 40 -> 81
                raw >= 37 -> 80
                raw >= 34 -> 79
                raw >= 31 -> 78
                raw >= 28 -> 77
                raw >= 25 -> 76
                else -> 75
            }
            transmutations.add(TransmutationTable(raw, transmuted))
        }

        return transmutations
    }
}