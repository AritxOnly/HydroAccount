package com.aritxonly.hydroaccount.domain.service

import com.aritxonly.hydroaccount.domain.model.Record
import java.util.UUID

interface ISyncService {
    fun onRecordChanged(record: Record)
    fun onRecordDeleted(recordId: UUID)
}