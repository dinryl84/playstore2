package com.example.eclassrecord.room

import androidx.room.*

@Dao
interface WrittenWorkDao {
    @Insert
    suspend fun insert(writtenWork: WrittenWork): Long

    @Query("SELECT * FROM written_works WHERE sectionId = :sectionId")
    suspend fun getAllBySection(sectionId: Long): List<WrittenWork>
}
