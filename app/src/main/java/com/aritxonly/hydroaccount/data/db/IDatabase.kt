package com.aritxonly.hydroaccount.data.db

import com.aritxonly.hydroaccount.domain.model.Ledger
import com.aritxonly.hydroaccount.domain.model.QuerySpec
import com.aritxonly.hydroaccount.domain.model.Record
import kotlinx.coroutines.flow.Flow
import java.util.UUID

/**
 * 对 SQLite/Room 的抽象。
 * 对外提供增删改查和变化流。
 */
interface IDatabase {

    /** 监听指定账本下的所有记录，按时间排序（例如 time DESC）。 */
    fun observeRecordsSorted(ledgerId: UUID): Flow<List<Record>>

    /** 插入一条记录。 */
    suspend fun insertRecord(record: Record): Boolean

    /** 删除一条记录。 */
    suspend fun deleteRecord(recordId: UUID): Boolean

    /** 按 QuerySpec 查询排序好的记录。 */
    suspend fun queryRecords(spec: QuerySpec): List<Record>

    /** 通过ID查询记录。 */
    suspend fun getRecordById(recordId: UUID): Record?
}