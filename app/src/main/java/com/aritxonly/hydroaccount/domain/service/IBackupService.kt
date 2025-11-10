package com.aritxonly.hydroaccount.domain.service

interface IBackupService {
    fun backupAll(): Boolean
    fun restoreAll(): Boolean
}