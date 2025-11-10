package com.aritxonly.hydroaccount.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aritxonly.hydroaccount.data.db.entity.RecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: RecordEntity)

    @Query("DELETE FROM records WHERE id = :recordId")
    suspend fun deleteById(recordId: String): Int

    @Query(
        """
        SELECT * FROM records
        WHERE ledgerId = :ledgerId
        ORDER BY time DESC
        """
    )
    fun observeRecordsSorted(ledgerId: String): Flow<List<RecordEntity>>

    @Query(
        """
        SELECT * FROM records
        WHERE ledgerId = :ledgerId
        ORDER BY time DESC
        """
    )
    suspend fun getRecordsSorted(ledgerId: String): List<RecordEntity>

    @Query("SELECT * FROM records WHERE id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): RecordEntity?
}