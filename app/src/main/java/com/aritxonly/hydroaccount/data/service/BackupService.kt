package com.aritxonly.hydroaccount.data.service

import android.content.Context
import com.aritxonly.hydroaccount.data.db.IDatabase
import com.aritxonly.hydroaccount.data.web.IWebUtils
import com.aritxonly.hydroaccount.domain.model.BackupStatus
import com.aritxonly.hydroaccount.domain.model.Ledger
import com.aritxonly.hydroaccount.domain.model.LocalBackupJob
import com.aritxonly.hydroaccount.domain.model.WebBackupJob
import com.aritxonly.hydroaccount.domain.model.WebDavConfig
import com.aritxonly.hydroaccount.domain.service.IBackupService
import java.io.File
import java.util.UUID

class BackupService(
    private val context: Context,
    private val database: IDatabase,
    private val webUtils: IWebUtils,
    private val webDavConfig: WebDavConfig
) : IBackupService {

    override fun backupAll(): Boolean {
        val ledgers: List<Ledger> = loadAllLedgers()
        val localFile = File(context.filesDir, "backup_${UUID.randomUUID()}.json")

        val localJob = LocalBackupJob(
            ledgerList = ledgers,
            backupFile = localFile,
            status = BackupStatus.PENDING
        )

        if (!localJob.runBackup()) {
            return false
        }

        val webJob = WebBackupJob(
            ledgerList = ledgers,
            webDavConfig = webDavConfig,
            status = BackupStatus.PENDING
        )

        return webJob.runBackup()
    }

    override fun restoreAll(): Boolean {
        // TODO 本地恢复或从远端恢复的策略
        return false
    }

    private fun loadAllLedgers(): List<Ledger> {
        // TODO 从数据库加载所有 Ledger
        return emptyList()
    }
}