package com.aritxonly.hydroaccount.data.db.mapper

import com.aritxonly.hydroaccount.data.db.entity.CategoryEntity
import com.aritxonly.hydroaccount.data.db.entity.RecordEntity
import com.aritxonly.hydroaccount.domain.model.BillType
import com.aritxonly.hydroaccount.domain.model.Category
import com.aritxonly.hydroaccount.domain.model.Record
import java.time.LocalDateTime
import java.util.UUID

private const val DATE_TIME_PATTERN = "yyyy-MM-dd'T'HH:mm:ss"

/** 时间转 String。 */
private fun LocalDateTime.toDbString(): String =
    this.toString()

private fun String.toLocalDateTime(): LocalDateTime =
    LocalDateTime.parse(this)

/** Category 映射。 */
fun Category.toEntity(): CategoryEntity =
    CategoryEntity(
        id = id.toString(),
        name = name,
        type = type.name,
        color = color,
        icon = icon,
        sortOrder = sortOrder,
        isDefault = isDefault
    )

fun CategoryEntity.toDomain(): Category =
    Category(
        id = UUID.fromString(id),
        name = name,
        type = BillType.valueOf(type),
        color = color,
        icon = icon,
        sortOrder = sortOrder,
        isDefault = isDefault
    )

/** Record 映射（需要传入 Category，因为 DB 里只有 categoryId）。 */
fun Record.toEntity(): RecordEntity =
    RecordEntity(
        id = id.toString(),
        ledgerId = ledgerId.toString(),
        amount = amount,
        categoryId = category.id.toString(),
        time = time.toDbString(),
        note = note,
        createdAt = createdAt.toDbString(),
        updatedAt = updatedAt.toDbString()
    )

fun RecordEntity.toDomain(category: Category): Record =
    Record(
        id = UUID.fromString(id),
        ledgerId = UUID.fromString(ledgerId),
        amount = amount,
        category = category,
        time = time.toLocalDateTime(),
        note = note,
        createdAt = createdAt.toLocalDateTime(),
        updatedAt = updatedAt.toLocalDateTime()
    )