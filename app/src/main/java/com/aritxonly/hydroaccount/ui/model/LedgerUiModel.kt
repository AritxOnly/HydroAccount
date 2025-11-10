package com.aritxonly.hydroaccount.ui.model

import java.util.UUID

data class LedgerUiModel(
    val id: UUID,
    val name: String,
    val expense: Float,
    val income: Float
)