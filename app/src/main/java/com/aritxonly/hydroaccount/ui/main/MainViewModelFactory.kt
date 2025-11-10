package com.aritxonly.hydroaccount.ui.main

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.aritxonly.hydroaccount.data.db.AppDatabase
import com.aritxonly.hydroaccount.data.db.DatabaseHelper
import com.aritxonly.hydroaccount.data.db.IDatabase
import com.aritxonly.hydroaccount.data.service.BackupService
import com.aritxonly.hydroaccount.data.service.RecordService
import com.aritxonly.hydroaccount.data.service.SyncService
import com.aritxonly.hydroaccount.data.web.WebUtils
import com.aritxonly.hydroaccount.domain.model.WebDavConfig
import com.aritxonly.hydroaccount.domain.service.IBackupService
import com.aritxonly.hydroaccount.domain.service.IRecordService
import com.aritxonly.hydroaccount.domain.service.ISyncService
import java.time.LocalDateTime
import java.time.LocalTime

class MainViewModelFactory(
    private val appContext: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // 1. 构建 Room DB
        val db = Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            "hydroaccount.db"
        ).build()

        // 2. 封装成 IDatabase
        val recordDao = db.recordDao()
        val database: IDatabase = DatabaseHelper(recordDao)

        // 3. Web/Backup 相关
        val webUtils = WebUtils()
        val webDavConfig = WebDavConfig(
            serverUrl = "",
            username = "",
            passwordEnc = "",
            autoBackupEnabled = false,
            dailyTime = LocalTime.of(3, 0),
            lastTestOkAt = LocalDateTime.MIN
        )

        val recordService: IRecordService = RecordService(database)
        val syncService: ISyncService = SyncService(webUtils)
        val backupService: IBackupService = BackupService(
            context = appContext,
            database = database,
            webUtils = webUtils,
            webDavConfig = webDavConfig
        )

        return MainViewModel(
            recordService = recordService,
            backupService = backupService,
            syncService = syncService,
            database = database
        ) as T
    }
}