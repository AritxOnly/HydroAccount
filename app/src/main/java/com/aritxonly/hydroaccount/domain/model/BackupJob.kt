package com.aritxonly.hydroaccount.domain.model

import java.time.LocalDateTime
import java.util.UUID

/**
 * 抽象备份任务。
 * 后续可以改成挂到 WorkManager 或自己的调度器上。
 */
abstract class BackupJob {

    abstract val id: UUID
    abstract var startedAt: LocalDateTime?
    abstract var finishedAt: LocalDateTime?
    abstract var status: BackupStatus
    abstract var message: String?

    /**
     * 运行备份任务。
     * 返回 true 表示成功，false 表示失败。
     */
    abstract fun runBackup(): Boolean

    /**
     * 运行恢复任务。
     */
    abstract fun runRestore(): Boolean
}