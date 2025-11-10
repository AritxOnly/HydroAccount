package com.aritxonly.hydroaccount.ui.model

import java.util.UUID


data class RecordUiModel(
    val id: UUID,
    val title: String,
    val dateText: String,
    val amount: Float,
    val avatarText: String = "A"
)