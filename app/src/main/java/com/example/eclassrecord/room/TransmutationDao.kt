package com.example.eclassrecord.room

import androidx.room.*

@Dao
interface TransmutationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransmutation(transmutation: TransmutationTable)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTransmutations(transmutations: List<TransmutationTable>)

    @Query("SELECT * FROM transmutation_table")
    suspend fun getAllTransmutations(): List<TransmutationTable>

    @Query("SELECT transmutedGrade FROM transmutation_table WHERE rawGrade = :rawGrade")
    suspend fun getTransmutedGrade(rawGrade: Int): Int?

    @Query("SELECT transmutedGrade FROM transmutation_table WHERE rawGrade <= :rawGrade ORDER BY rawGrade DESC LIMIT 1")
    suspend fun getTransmutedGradeForRange(rawGrade: Int): Int?

    @Query("DELETE FROM transmutation_table")
    suspend fun clearTransmutationTable()
}