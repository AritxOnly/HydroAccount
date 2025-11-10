package com.aritxonly.hydroaccount.data.service

import com.aritxonly.hydroaccount.data.db.IDatabase
import com.aritxonly.hydroaccount.domain.model.QuerySpec
import com.aritxonly.hydroaccount.domain.model.Record
import com.aritxonly.hydroaccount.domain.service.IRecordService
import java.util.UUID

/**
 * 组件图里的 RecordService：
 * - 接 ViewModel 的 save/query 调用
 * - 内部委托给 DatabaseHelper
 * - 额外可以加业务校验、日志等
 */
class RecordService(
    private val database: IDatabase
) : IRecordService {

    override suspend fun insertRecord(record: Record): Boolean {
        // TODO: 可以加金额校验、时间校验等业务逻辑
        return database.insertRecord(record)
    }

    override suspend fun deleteRecord(recordId: UUID): Boolean {
        return database.deleteRecord(recordId)
    }

    override suspend fun queryRecords(spec: QuerySpec): List<Record> {
        return database.queryRecords(spec)
    }

    override suspend fun getRecordById(recordId: UUID): Record? {
        return database.getRecordById(recordId)
    }
}