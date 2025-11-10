package com.aritxonly.hydroaccount.domain.model

import java.io.File
import java.time.LocalDateTime
import java.util.UUID

/**
 * 本地文件备份任务。
 */
class LocalBackupJob(
    override val id: UUID = UUID.randomUUID(),
    override var startedAt: LocalDateTime? = null,
    override var finishedAt: LocalDateTime? = null,
    override var status: BackupStatus = BackupStatus.PENDING,
    override var message: String? = null,
    private val ledgerList: List<Ledger>,
    private val backupFile: File
) : BackupJob() {

    override fun runBackup(): Boolean {
        // TODO: 将 ledgerList 序列化到 backupFile
        throw NotImplementedError("LocalBackupJob.runBackup() not implemented yet")
    }

    override fun runRestore(): Boolean {
        // TODO: 从 backupFile 读取数据并恢复为 ledgerList
        throw NotImplementedError("LocalBackupJob.runRestore() not implemented yet")
    }
}