package com.aritxonly.hydroaccount.domain.model

import com.aritxonly.hydroaccount.ui.model.RecordUiModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

data class Record(
    val id: UUID,
    val ledgerId: UUID,
    val amount: Float,
    val category: Category,
    val time: LocalDateTime,
    val note: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

fun Record.toUiModel(): RecordUiModel {
    val dateFormatter = DateTimeFormatter.ofPattern("M月d日", Locale.CHINA)
    return RecordUiModel(
        id = id,
        title = if (note.isNotBlank()) note else category.name,
        dateText = time.format(dateFormatter),
        amount = amount,
        avatarText = category.name.firstOrNull()?.uppercaseChar()?.toString() ?: "A"
    )
}

fun List<Record>.toUiModels(): List<RecordUiModel> = map { it.toUiModel() }