package com.example.eclassrecord.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transmutation_table")
data class TransmutationTable(
    @PrimaryKey val rawGrade: Int, // 0-100
    val transmutedGrade: Int // DepEd grade 75-100
)