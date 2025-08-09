package com.example.eclassrecord.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Student::class,
        Section::class,
        Subject::class,
        WrittenWork::class,
        PerformanceTask::class,
        Exam::class,
        SubjectSectionCrossRef::class,
        Score::class,
        FinalGrade::class,
        TransmutationTable::class
    ],
    version = 2, // Increased from 1 to 2
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Existing DAOs
    abstract fun studentDao(): StudentDao
    abstract fun sectionDao(): SectionDao
    abstract fun subjectDao(): SubjectDao
    abstract fun writtenWorkDao(): WrittenWorkDao

    // New DAOs
    abstract fun performanceTaskDao(): PerformanceTaskDao
    abstract fun examDao(): ExamDao
    abstract fun subjectSectionDao(): SubjectSectionDao
    abstract fun scoreDao(): ScoreDao
    abstract fun finalGradeDao(): FinalGradeDao
    abstract fun transmutationDao(): TransmutationDao

    // REMOVE this line from your current AppDatabase.kt:
    // abstract fun gradeDao(): GradeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "eclassrecord_database.db"
                )
                    .fallbackToDestructiveMigration()
                    .setJournalMode(JournalMode.TRUNCATE)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}