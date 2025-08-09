// SectionRepository.kt
package com.example.eclassrecord.repository

import com.example.eclassrecord.room.Section
import com.example.eclassrecord.room.SectionDao
import javax.inject.Inject

class SectionRepository @Inject constructor(
    private val sectionDao: SectionDao
) {
    suspend fun insertSection(section: Section): Long = sectionDao.insert(section)

    suspend fun getAllSections(): List<Section> = sectionDao.getAllSections()

    suspend fun getSectionById(id: Long): Section? = sectionDao.getSectionById(id)

    suspend fun updateSection(section: Section) = sectionDao.update(section)

    suspend fun deleteSection(section: Section) = sectionDao.delete(section)
}