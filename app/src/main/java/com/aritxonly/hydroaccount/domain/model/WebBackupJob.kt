package com.aritxonly.hydroaccount.domain.model

import java.time.LocalDateTime
import java.util.UUID

/**
 * 远端 WebDAV 备份任务。
 */
class WebBackupJob(
    override val id: UUID = UUID.randomUUID(),
    override var startedAt: LocalDateTime? = null,
    override var finishedAt: LocalDateTime? = null,
    override var status: BackupStatus = BackupStatus.PENDING,
    override var message: String? = null,
    private val ledgerList: List<Ledger>,
    private val webDavConfig: WebDavConfig
) : BackupJob() {

    override fun runBackup(): Boolean {
        // TODO: 将 ledgerList 序列化后上传至 WebDAV
        throw NotImplementedError("WebBackupJob.runBackup() not implemented yet")
    }

    override fun runRestore(): Boolean {
        // TODO: 从 WebDAV 下载数据并恢复为 ledgerList
        throw NotImplementedError("WebBackupJob.runRestore() not implemented yet")
    }
}