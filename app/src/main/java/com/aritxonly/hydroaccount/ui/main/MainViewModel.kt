package com.aritxonly.hydroaccount.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aritxonly.hydroaccount.data.db.IDatabase
import com.aritxonly.hydroaccount.domain.model.Ledger
import com.aritxonly.hydroaccount.domain.model.Record
import com.aritxonly.hydroaccount.domain.model.toUiModels
import com.aritxonly.hydroaccount.domain.service.IBackupService
import com.aritxonly.hydroaccount.domain.service.IRecordService
import com.aritxonly.hydroaccount.domain.service.ISyncService
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

class MainViewModel(
    private val recordService: IRecordService,
    private val backupService: IBackupService,
    private val syncService: ISyncService,
    private val database: IDatabase
) : ViewModel(), IViewModelInput, IViewModelOutput {

    private var lastDeletedRecord: Record? = null

    private val _uiState = MutableStateFlow(MainUiState())
    override val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<MainUiEvent>()
    override val events = _events.asSharedFlow()

    private val defaultLedgerId: UUID = UUID(0L, 0L)

    init {
        // 默认选中一个“主账本”，先不落库，后面再接 Ledger DAO
        val defaultLedger = Ledger(
            id = defaultLedgerId,
            name = "默认账本",
            bannerUri = null,
            records = mutableListOf()
        )
        _uiState.value = _uiState.value.copy(currentLedger = defaultLedger)
        subscribeLedgerFlow(defaultLedgerId)
    }

    override fun onSelectLedger(ledgerId: UUID) {
        val ledger = _uiState.value.currentLedger?.copy(id = ledgerId)
            ?: Ledger(ledgerId, "账本", null, mutableListOf())
        _uiState.value = _uiState.value.copy(currentLedger = ledger)
        subscribeLedgerFlow(ledgerId)
    }

    private fun subscribeLedgerFlow(ledgerId: UUID) {
        viewModelScope.launch {
            database.observeRecordsSorted(ledgerId).collectLatest { records ->
                _uiState.value = _uiState.value.copy(
                    records = records.toUiModels(),
                    isLoading = false,
                    errorMessage = null
                )
            }
        }
    }

    override fun onAddRecord(record: Record) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val ok = recordService.insertRecord(record)
            _uiState.value = _uiState.value.copy(isLoading = false)
            if (!ok) {
                _events.emit(MainUiEvent.ShowMessage("新增流水失败"))
            } else {
                syncService.onRecordChanged(record)
            }
        }
    }

    override fun onDeleteRecord(recordId: UUID) {
        viewModelScope.launch {
            val record = recordService.getRecordById(recordId)
            if (record == null) {
                _events.emit(MainUiEvent.ShowMessage("记录不存在"))
                return@launch
            }
            val ok = recordService.deleteRecord(recordId)
            if (!ok) {
                _events.emit(MainUiEvent.ShowMessage("删除失败"))
                return@launch
            }
            lastDeletedRecord = record
        }
    }

    override fun onRequestBackup() {
        viewModelScope.launch {
            val ok = backupService.backupAll()
            if (ok) {
                _events.emit(MainUiEvent.BackupSuccess)
            } else {
                _events.emit(MainUiEvent.BackupFailed("备份失败"))
            }
        }
    }

    override fun onRequestRestore() {
        viewModelScope.launch {
            val ok = backupService.restoreAll()
            if (!ok) {
                _events.emit(MainUiEvent.ShowMessage("恢复失败"))
            }
        }
    }

    fun onUndoDelete() {
        val record = lastDeletedRecord ?: return
        viewModelScope.launch {
            val ok = recordService.insertRecord(record)
            if (!ok) {
                _events.emit(MainUiEvent.ShowMessage("撤销失败"))
            } else {
                lastDeletedRecord = null
            }
        }
    }
}