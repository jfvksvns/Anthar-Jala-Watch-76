package com.antharjala.watch.data.repository

import com.antharjala.watch.data.db.BorewellEntryDao
import com.antharjala.watch.data.model.BorewellEntry
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BorewellRepository @Inject constructor(
    private val dao: BorewellEntryDao
) {
    fun getAllEntries(): Flow<List<BorewellEntry>> = dao.getAllEntries()

    fun getEntriesByZone(zone: String): Flow<List<BorewellEntry>> = dao.getEntriesByZone(zone)

    suspend fun insertEntry(entry: BorewellEntry): Long = dao.insertEntry(entry)

    suspend fun updateEntry(entry: BorewellEntry) = dao.updateEntry(entry)

    suspend fun deleteEntry(entry: BorewellEntry) = dao.deleteEntry(entry)

    suspend fun getEntryById(id: Int): BorewellEntry? = dao.getEntryById(id)

    suspend fun deleteAllEntries() = dao.deleteAllEntries()

    suspend fun getTotalCount(): Int = dao.getTotalCount()

    suspend fun getSafeZoneCount(): Int = dao.getSafeZoneCount()

    suspend fun getCriticalZoneCount(): Int = dao.getCriticalZoneCount()
}
