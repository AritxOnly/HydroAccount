package com.aritxonly.hydroaccount.domain.model

import java.time.LocalDateTime
import java.util.UUID

/**
 * 记录查询条件。
 * 可以视情况把字段改为可空 + 默认值，这里先按 UML 设计全部必填。
 */
data class QuerySpec(
    val keyword: String,
    val from: LocalDateTime,
    val to: LocalDateTime,
    val minAmount: Float,
    val maxAmount: Float,
    val type: BillType,
    val categoryIds: List<UUID>,
    val sort: String
)