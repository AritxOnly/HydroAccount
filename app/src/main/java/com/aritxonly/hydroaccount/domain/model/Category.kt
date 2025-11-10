package com.aritxonly.hydroaccount.domain.model

import java.util.UUID

data class Category(
    val id: UUID,
    val name: String,
    val type: BillType,
    val color: String,
    val icon: String,
    val sortOrder: Int,
    val isDefault: Boolean
)