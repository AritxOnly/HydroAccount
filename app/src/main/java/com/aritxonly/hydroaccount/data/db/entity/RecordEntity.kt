package com.aritxonly.hydroaccount.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "records")
data class RecordEntity(
    @PrimaryKey val id: String,
    val ledgerId: String,
    val amount: Float,
    val categoryId: String,
    val time: String,         // ISO-8601 字符串存 LocalDateTime
    val note: String,
    val createdAt: String,
    val updatedAt: String
)