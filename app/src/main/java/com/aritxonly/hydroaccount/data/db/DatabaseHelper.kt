package com.aritxonly.hydroaccount.data.db

import com.aritxonly.hydroaccount.data.db.dao.RecordDao
import com.aritxonly.hydroaccount.data.db.mapper.toDomain
import com.aritxonly.hydroaccount.data.db.mapper.toEntity
import com.aritxonly.hydroaccount.domain.model.BillType
import com.aritxonly.hydroaccount.domain.model.Category
import com.aritxonly.hydroaccount.domain.model.QuerySpec
import com.aritxonly.hydroaccount.domain.model.Record
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

/**
 * 组件图里的 DatabaseHelper：
 * - 统一封装 DAO/SQL 访问
 * - 暴露 Flow 给 ViewModel
 * - 负责导出/导入（备份相关后面补）
 */
class DatabaseHelper(
    private val recordDao: RecordDao
) : IDatabase {

    override fun observeRecordsSorted(ledgerId: UUID): Flow<List<Record>> {
        return recordDao
            .observeRecordsSorted(ledgerId.toString())
            .map { entities ->
                // 简化：这里直接用“假数据 Category”，后面用真实 CategoryDao 替换
                entities.map { entity ->
                    val fakeCategory = Category(
                        id = UUID.fromString(entity.categoryId),
                        name = "默认分类",
                        type = com.aritxonly.hydroaccount.domain.model.BillType.OUTCOME,
                        color = "#FF0000",
                        icon = "ic_default",
                        sortOrder = 0,
                        isDefault = true
                    )
                    entity.toDomain(fakeCategory)
                }
            }
    }

    override suspend fun insertRecord(record: Record): Boolean {
        recordDao.insert(record.toEntity())
        return true
    }

    override suspend fun deleteRecord(recordId: UUID): Boolean {
        val rows = recordDao.deleteById(recordId.toString())
        return rows > 0
    }

    override suspend fun queryRecords(spec: QuerySpec): List<Record> {
        // 暂时只按 ledger + 时间排序，忽略其他条件
        // 真实实现：拼 SQL（amount 范围、categoryIds、关键字等）
        val entities = recordDao.getRecordsSorted(spec.categoryIds.firstOrNull()?.toString() ?: "")
        return entities.map { entity ->
            val fakeCategory = Category(
                id = UUID.fromString(entity.categoryId),
                name = "默认分类",
                type = com.aritxonly.hydroaccount.domain.model.BillType.OUTCOME,
                color = "#FF0000",
                icon = "ic_default",
                sortOrder = 0,
                isDefault = true
            )
            entity.toDomain(fakeCategory)
        }
    }

    override suspend fun getRecordById(recordId: UUID): Record? {
        val entity = recordDao.getById(recordId.toString()) ?: return null

        // 这里先用占位 Category，后面你有 CategoryDao 再替换
        val fakeCategory = Category(
            id = UUID.fromString(entity.categoryId),
            name = "默认分类",
            type = BillType.OUTCOME,
            color = "#FF0000",
            icon = "ic_default",
            sortOrder = 0,
            isDefault = true
        )

        return entity.toDomain(fakeCategory)
    }
}