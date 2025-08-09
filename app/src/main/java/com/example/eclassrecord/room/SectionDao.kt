package com.example.eclassrecord.room

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SectionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(section: Section): Long

    @Query("SELECT * FROM sections")
    suspend fun getAllSections(): List<Section>

    @Query("SELECT * FROM sections ORDER BY sectionName ASC")
    fun getAllSectionsFlow(): Flow<List<Section>>

    @Query("SELECT * FROM sections WHERE id = :id LIMIT 1")
    suspend fun getSectionById(id: Long): Section?

    @Update
    suspend fun update(section: Section)

    @Delete
    suspend fun delete(section: Section)
}