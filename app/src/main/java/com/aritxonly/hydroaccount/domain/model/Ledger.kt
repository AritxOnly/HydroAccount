package com.aritxonly.hydroaccount.domain.model

import com.aritxonly.hydroaccount.ui.model.LedgerUiModel
import java.io.File
import java.util.UUID

/**
 * 账本聚合根。
 * 这里先用内存中的 records，后续可以换成 Repository。
 */
data class Ledger(
    val id: UUID,
    val name: String,
    private var bannerUri: String? = null,
    private val records: MutableList<Record> = mutableListOf()
) {

    fun insertRecord(record: Record): Boolean {
        // TODO: 校验逻辑（去重 / 业务规则）
        return records.add(record)
    }

    fun deleteRecord(id: UUID): Boolean {
        // TODO: 根据业务决定是否物理删除或软删除
        return records.removeIf { it.id == id }
    }

    fun getRecords(): List<Record> {
        // 返回不可变视图
        return records.toList()
    }

    fun getRecordsBy(spec: QuerySpec): List<Record> {
        val kw = spec.keyword.trim()
        val kwLower = kw.lowercase()

        val filtered = records.asSequence()
            .filter { it.time >= spec.from && it.time <= spec.to }
            .filter { it.amount >= spec.minAmount && it.amount <= spec.maxAmount }
            .filter { it.category.type == spec.type }
            .filter { spec.categoryIds.isEmpty() || spec.categoryIds.contains(it.category.id) }
            .filter {
                if (kwLower.isEmpty()) true
                else (it.note ?: "").lowercase().contains(kwLower)
            }
            .toList()

        val comparator = when (spec.sort.lowercase()) {
            "time_asc" -> compareBy<Record> { it.time }
            "amount_asc" -> compareBy<Record> { it.amount }
            "amount_desc" -> compareByDescending<Record> { it.amount }
            "time_desc" -> compareByDescending<Record> { it.time }
            else -> compareByDescending<Record> { it.time } // 默认 time_desc
        }

        return filtered.sortedWith(comparator)
    }

    fun uploadBanner(image: File) {
        // TODO: 存储图片并更新 bannerUri
        throw NotImplementedError("uploadBanner(File) not implemented yet")
    }

    fun getBanner(): File? {
        // TODO: 根据 bannerUri 解析出 File
        throw NotImplementedError("getBanner() not implemented yet")
    }
}

fun Ledger.toUiModel(): LedgerUiModel {
    val expense = getRecords()
        .filter { it.category.type == BillType.OUTCOME }
        .sumOf { it.amount.toDouble() }
        .toFloat()

    val income = getRecords()
        .filter { it.category.type == BillType.INCOME }
        .sumOf { it.amount.toDouble() }
        .toFloat()

    return LedgerUiModel(
        id = id,
        name = name,
        expense = expense,
        income = income
    )
}

fun List<Ledger>.toUiModels(): List<LedgerUiModel> = map { it.toUiModel() }