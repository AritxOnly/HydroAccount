package com.aritxonly.hydroaccount.ui.main

import com.aritxonly.hydroaccount.domain.model.Ledger
import com.aritxonly.hydroaccount.domain.model.Record
import com.aritxonly.hydroaccount.ui.model.LedgerUiModel
import com.aritxonly.hydroaccount.ui.model.RecordUiModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharedFlow
import java.util.UUID

interface IViewModelOutput {
    val uiState: StateFlow<MainUiState>
    val events: SharedFlow<MainUiEvent>
}

interface IViewModelInput {
    fun onSelectLedger(ledgerId: UUID)
    fun onAddRecord(record: Record)
    fun onDeleteRecord(recordId: UUID)
    fun onRequestBackup()
    fun onRequestRestore()
}

data class MainUiState(
    val currentLedger: Ledger? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val ledgers: List<LedgerUiModel> = emptyList(),
    val records: List<RecordUiModel> = emptyList(),
)

sealed class MainUiEvent {
    data class ShowMessage(val message: String) : MainUiEvent()
    object BackupSuccess : MainUiEvent()
    data class BackupFailed(val reason: String) : MainUiEvent()
}