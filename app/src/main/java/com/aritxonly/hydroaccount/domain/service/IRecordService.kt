package com.aritxonly.hydroaccount.domain.service

import com.aritxonly.hydroaccount.domain.model.QuerySpec
import com.aritxonly.hydroaccount.domain.model.Record
import java.util.UUID

interface IRecordService {
    suspend fun insertRecord(record: Record): Boolean
    suspend fun deleteRecord(recordId: UUID): Boolean
    suspend fun queryRecords(spec: QuerySpec): List<Record>
    suspend fun getRecordById(recordId: UUID): Record?
}