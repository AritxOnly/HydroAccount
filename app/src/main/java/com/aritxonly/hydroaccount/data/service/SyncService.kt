package com.aritxonly.hydroaccount.data.service

import com.aritxonly.hydroaccount.data.web.IWebUtils
import com.aritxonly.hydroaccount.domain.model.Record
import com.aritxonly.hydroaccount.domain.service.ISyncService
import java.util.UUID

class SyncService(
    private val webUtils: IWebUtils
) : ISyncService {

    override fun onRecordChanged(record: Record) {
        // TODO 节流和批量逻辑, 调用 webUtils 上传变化
    }

    override fun onRecordDeleted(recordId: UUID) {
        // TODO 通知云端删除或全量同步
    }
}