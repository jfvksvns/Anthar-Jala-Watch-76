package com.antharjala.watch.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.antharjala.watch.data.model.BorewellEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface BorewellEntryDao {

    @Insert
    suspend fun insertEntry(entry: BorewellEntry): Long

    @Update
    suspend fun updateEntry(entry: BorewellEntry)

    @Delete
    suspend fun deleteEntry(entry: BorewellEntry)

    @Query("SELECT * FROM borewell_entries ORDER BY createdAt DESC")
    fun getAllEntries(): Flow<List<BorewellEntry>>

    @Query("SELECT * FROM borewell_entries WHERE id = :entryId")
    suspend fun getEntryById(entryId: Int): BorewellEntry?

    @Query("SELECT * FROM borewell_entries WHERE status = :zone ORDER BY createdAt DESC")
    fun getEntriesByZone(zone: String): Flow<List<BorewellEntry>>

    @Query("DELETE FROM borewell_entries")
    suspend fun deleteAllEntries()

    @Query("SELECT COUNT(*) FROM borewell_entries")
    suspend fun getTotalCount(): Int

    @Query("SELECT COUNT(*) FROM borewell_entries WHERE status = 'Safe Zone'")
    suspend fun getSafeZoneCount(): Int

    @Query("SELECT COUNT(*) FROM borewell_entries WHERE status = 'Critical Zone'")
    suspend fun getCriticalZoneCount(): Int
}
