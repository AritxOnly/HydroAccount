package com.aritxonly.hydroaccount

import com.aritxonly.hydroaccount.data.db.entity.CategoryEntity
import com.aritxonly.hydroaccount.data.db.entity.RecordEntity
import com.aritxonly.hydroaccount.data.db.mapper.toDomain
import com.aritxonly.hydroaccount.data.db.mapper.toEntity
import com.aritxonly.hydroaccount.domain.model.BillType
import com.aritxonly.hydroaccount.domain.model.Category
import com.aritxonly.hydroaccount.domain.model.Record
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.LocalDateTime
import java.util.UUID

class RecordMapperTest {

    private fun sampleCategory(
        id: UUID = UUID.fromString("11111111-1111-1111-1111-111111111111"),
        type: BillType = BillType.OUTCOME
    ) = Category(
        id = id,
        name = "Food",
        type = type,
        color = "0xFF112233",
        icon = "ic_food",
        sortOrder = 3,
        isDefault = true
    )

    private fun sampleRecord(
        id: UUID = UUID.fromString("22222222-2222-2222-2222-222222222222"),
        ledgerId: UUID = UUID.fromString("33333333-3333-3333-3333-333333333333"),
        category: Category = sampleCategory(),
        time: LocalDateTime = LocalDateTime.of(2025, 1, 2, 10, 30, 45),
        createdAt: LocalDateTime = LocalDateTime.of(2025, 1, 1, 0, 0, 0),
        updatedAt: LocalDateTime = LocalDateTime.of(2025, 1, 2, 0, 0, 0),
        amount: Float = 12.34f,
        note: String = "lunch"
    ) = Record(
        id = id,
        ledgerId = ledgerId,
        amount = amount,
        category = category,
        time = time,
        note = note,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    // 1) Category.toEntity 字段映射正确
    @Test fun category_toEntity_mapsAllFields() {
        val c = sampleCategory(type = BillType.INCOME)
        val e = c.toEntity()
        assertThat(e.id).isEqualTo(c.id.toString())
        assertThat(e.name).isEqualTo("Food")
        assertThat(e.type).isEqualTo("INCOME")
        assertThat(e.color).isEqualTo(c.color)
        assertThat(e.icon).isEqualTo(c.icon)
        assertThat(e.sortOrder).isEqualTo(c.sortOrder)
        assertThat(e.isDefault).isEqualTo(c.isDefault)
    }

    // 2) CategoryEntity.toDomain 字段映射正确
    @Test fun categoryEntity_toDomain_mapsAllFields() {
        val e = CategoryEntity(
            id = "11111111-1111-1111-1111-111111111111",
            name = "Traffic",
            type = "OUTCOME",
            color = "0xFF000000",
            icon = "ic_bus",
            sortOrder = 9,
            isDefault = false
        )
        val d = e.toDomain()
        assertThat(d.id).isEqualTo(UUID.fromString(e.id))
        assertThat(d.name).isEqualTo("Traffic")
        assertThat(d.type).isEqualTo(BillType.OUTCOME)
        assertThat(d.color).isEqualTo("0xFF000000")
        assertThat(d.icon).isEqualTo("ic_bus")
        assertThat(d.sortOrder).isEqualTo(9)
        assertThat(d.isDefault).isFalse()
    }

    // 3) Record.toEntity 会写入 categoryId（DB只有categoryId）
    @Test fun record_toEntity_usesCategoryId() {
        val cat = sampleCategory(id = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"))
        val r = sampleRecord(category = cat)
        val e = r.toEntity()
        assertThat(e.categoryId).isEqualTo("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa")
        assertThat(e.ledgerId).isEqualTo(r.ledgerId.toString())
        assertThat(e.amount).isEqualTo(r.amount)
        assertThat(e.note).isEqualTo(r.note)
    }

    // 4) RecordEntity.toDomain 会使用传入的 Category（忽略 entity.categoryId）
    @Test fun recordEntity_toDomain_usesProvidedCategoryInstance() {
        val provided = sampleCategory(id = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"))
        val e = RecordEntity(
            id = "22222222-2222-2222-2222-222222222222",
            ledgerId = "33333333-3333-3333-3333-333333333333",
            amount = 1.0f,
            categoryId = "SHOULD_NOT_BE_USED_HERE",
            time = "2025-01-02T10:30:45",
            note = "x",
            createdAt = "2025-01-01T00:00:00",
            updatedAt = "2025-01-02T00:00:00"
        )
        val d = e.toDomain(provided)
        assertThat(d.category).isSameInstanceAs(provided)
    }

    // 5) RecordEntity.toDomain 时间解析正确
    @Test fun recordEntity_toDomain_parsesLocalDateTime() {
        val cat = sampleCategory()
        val e = RecordEntity(
            id = "22222222-2222-2222-2222-222222222222",
            ledgerId = "33333333-3333-3333-3333-333333333333",
            amount = 9.9f,
            categoryId = cat.id.toString(),
            time = "2025-01-02T10:30:45",
            note = "n",
            createdAt = "2025-01-01T00:00:00",
            updatedAt = "2025-01-02T00:00:00"
        )
        val d = e.toDomain(cat)
        assertThat(d.time).isEqualTo(LocalDateTime.of(2025, 1, 2, 10, 30, 45))
        assertThat(d.createdAt).isEqualTo(LocalDateTime.of(2025, 1, 1, 0, 0, 0))
        assertThat(d.updatedAt).isEqualTo(LocalDateTime.of(2025, 1, 2, 0, 0, 0))
    }

    // 6) Category 往返映射一致
    @Test fun category_roundTrip_domain_entity_domain_equal() {
        val c = sampleCategory(type = BillType.OUTCOME)
        val back = c.toEntity().toDomain()
        assertThat(back).isEqualTo(c)
    }

    // 7) Record 往返映射一致
    @Test fun record_roundTrip_domain_entity_domain_equal() {
        val cat = sampleCategory()
        val r = sampleRecord(category = cat)
        val back = r.toEntity().toDomain(cat)
        assertThat(back).isEqualTo(r)
    }

    // 8) CategoryEntity.toDomain：非法 type 应抛异常
    @Test(expected = IllegalArgumentException::class)
    fun categoryEntity_toDomain_invalidType_throws() {
        val e = CategoryEntity(
            id = "11111111-1111-1111-1111-111111111111",
            name = "X",
            type = "NOT_A_TYPE",
            color = "0x0",
            icon = "i",
            sortOrder = 0,
            isDefault = false
        )
        e.toDomain()
    }

    // 9) CategoryEntity.toDomain：非法 UUID 应抛异常
    @Test(expected = IllegalArgumentException::class)
    fun categoryEntity_toDomain_invalidUuid_throws() {
        val e = CategoryEntity(
            id = "not-a-uuid",
            name = "X",
            type = "OUTCOME",
            color = "0x0",
            icon = "i",
            sortOrder = 0,
            isDefault = false
        )
        e.toDomain()
    }

    // 10) RecordEntity.toDomain：非法时间字符串应抛异常
    @Test(expected = Exception::class)
    fun recordEntity_toDomain_invalidTime_throws() {
        val cat = sampleCategory()
        val e = RecordEntity(
            id = "22222222-2222-2222-2222-222222222222",
            ledgerId = "33333333-3333-3333-3333-333333333333",
            amount = 1.0f,
            categoryId = cat.id.toString(),
            time = "bad-time",
            note = "x",
            createdAt = "2025-01-01T00:00:00",
            updatedAt = "2025-01-02T00:00:00"
        )
        e.toDomain(cat)
    }
}