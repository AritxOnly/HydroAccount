package com.aritxonly.hydroaccount

import com.aritxonly.hydroaccount.domain.model.BillType
import com.aritxonly.hydroaccount.domain.model.Category
import com.aritxonly.hydroaccount.domain.model.Ledger
import com.aritxonly.hydroaccount.domain.model.QuerySpec
import com.aritxonly.hydroaccount.domain.model.Record
import com.aritxonly.hydroaccount.domain.model.toUiModel
import com.aritxonly.hydroaccount.domain.model.toUiModels
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.LocalDateTime
import java.util.UUID

class LedgerTest {

    private fun cat(
        id: UUID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"),
        type: BillType
    ) = Category(
        id = id,
        name = "C",
        type = type,
        color = "0xFF000000",
        icon = "i",
        sortOrder = 0,
        isDefault = false
    )

    private fun rec(
        id: UUID,
        ledgerId: UUID,
        amount: Float,
        category: Category,
        time: LocalDateTime,
        note: String = ""
    ) = Record(
        id = id,
        ledgerId = ledgerId,
        amount = amount,
        category = category,
        time = time,
        note = note,
        createdAt = time,
        updatedAt = time
    )

    private fun spec(
        keyword: String = "",
        from: LocalDateTime,
        to: LocalDateTime,
        minAmount: Float = Float.NEGATIVE_INFINITY,
        maxAmount: Float = Float.POSITIVE_INFINITY,
        type: BillType,
        categoryIds: List<UUID> = emptyList(),
        sort: String = "time_desc"
    ) = QuerySpec(
        keyword = keyword,
        from = from,
        to = to,
        minAmount = minAmount,
        maxAmount = maxAmount,
        type = type,
        categoryIds = categoryIds,
        sort = sort
    )

    @Test fun insert_and_getRecords_works() {
        val ledgerId = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val l = Ledger(ledgerId, "L")
        val r = rec(
            id = UUID.fromString("22222222-2222-2222-2222-222222222222"),
            ledgerId = ledgerId,
            amount = 1f,
            category = cat(type = BillType.OUTCOME),
            time = LocalDateTime.of(2025, 1, 1, 0, 0)
        )
        assertThat(l.insertRecord(r)).isTrue()
        assertThat(l.getRecords()).hasSize(1)
        assertThat(l.getRecords()[0]).isEqualTo(r)
    }

    @Test fun delete_existing_record_returnsTrue() {
        val ledgerId = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val l = Ledger(ledgerId, "L")
        val rid = UUID.fromString("22222222-2222-2222-2222-222222222222")
        l.insertRecord(rec(rid, ledgerId, 1f, cat(type = BillType.OUTCOME), LocalDateTime.of(2025, 1, 1, 0, 0)))
        assertThat(l.deleteRecord(rid)).isTrue()
        assertThat(l.getRecords()).isEmpty()
    }

    @Test fun delete_missing_record_returnsFalse() {
        val ledgerId = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val l = Ledger(ledgerId, "L")
        assertThat(l.deleteRecord(UUID.randomUUID())).isFalse()
    }

    @Test fun toUiModel_empty_records_zero() {
        val ledgerId = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val ui = Ledger(ledgerId, "L").toUiModel()
        assertThat(ui.expense).isEqualTo(0f)
        assertThat(ui.income).isEqualTo(0f)
    }

    @Test fun toUiModel_sums_income_and_outcome_separately() {
        val ledgerId = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val l = Ledger(ledgerId, "L")
        l.insertRecord(rec(UUID.randomUUID(), ledgerId, 10f, cat(type = BillType.INCOME), LocalDateTime.of(2025, 1, 1, 0, 0)))
        l.insertRecord(rec(UUID.randomUUID(), ledgerId, 3.5f, cat(type = BillType.OUTCOME), LocalDateTime.of(2025, 1, 1, 1, 0)))
        l.insertRecord(rec(UUID.randomUUID(), ledgerId, 2.5f, cat(type = BillType.OUTCOME), LocalDateTime.of(2025, 1, 1, 2, 0)))

        val ui = l.toUiModel()
        assertThat(ui.income).isEqualTo(10f)
        assertThat(ui.expense).isEqualTo(6f)
    }

    @Test fun toUiModels_maps_all_ledgers() {
        val a = Ledger(UUID.randomUUID(), "A")
        val b = Ledger(UUID.randomUUID(), "B")
        val list = listOf(a, b).toUiModels()
        assertThat(list).hasSize(2)
        assertThat(list[0].id).isEqualTo(a.id)
        assertThat(list[1].id).isEqualTo(b.id)
    }

    // 下面 5 个用例会先失败：因为 getRecordsBy 目前 NotImplemented
    @Test fun getRecordsBy_filters_by_time_range() {
        val ledgerId = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val l = Ledger(ledgerId, "L")
        val c = cat(type = BillType.OUTCOME)

        l.insertRecord(rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 1, 1, 0, 0)))
        l.insertRecord(rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 1, 10, 0, 0)))
        l.insertRecord(rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 2, 1, 0, 0)))

        val out = l.getRecordsBy(
            spec(
                from = LocalDateTime.of(2025, 1, 1, 0, 0),
                to = LocalDateTime.of(2025, 1, 31, 23, 59),
                type = BillType.OUTCOME
            )
        )
        assertThat(out).hasSize(2)
    }

    @Test fun getRecordsBy_filters_by_amount_range() {
        val ledgerId = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val l = Ledger(ledgerId, "L")
        val c = cat(type = BillType.OUTCOME)

        l.insertRecord(rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 1, 1, 0, 0)))
        l.insertRecord(rec(UUID.randomUUID(), ledgerId, 5f, c, LocalDateTime.of(2025, 1, 2, 0, 0)))
        l.insertRecord(rec(UUID.randomUUID(), ledgerId, 9f, c, LocalDateTime.of(2025, 1, 3, 0, 0)))

        val out = l.getRecordsBy(
            spec(
                from = LocalDateTime.of(2025, 1, 1, 0, 0),
                to = LocalDateTime.of(2025, 1, 31, 0, 0),
                minAmount = 4f,
                maxAmount = 9f,
                type = BillType.OUTCOME
            )
        )
        assertThat(out.map { it.amount }).containsExactly(5f, 9f)
    }

    @Test fun getRecordsBy_filters_by_category_ids() {
        val ledgerId = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val l = Ledger(ledgerId, "L")

        val c1 = cat(id = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"), type = BillType.OUTCOME)
        val c2 = cat(id = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"), type = BillType.OUTCOME)

        l.insertRecord(rec(UUID.randomUUID(), ledgerId, 1f, c1, LocalDateTime.of(2025, 1, 1, 0, 0)))
        l.insertRecord(rec(UUID.randomUUID(), ledgerId, 2f, c2, LocalDateTime.of(2025, 1, 2, 0, 0)))

        val out = l.getRecordsBy(
            spec(
                from = LocalDateTime.of(2025, 1, 1, 0, 0),
                to = LocalDateTime.of(2025, 1, 31, 0, 0),
                type = BillType.OUTCOME,
                categoryIds = listOf(c2.id)
            )
        )
        assertThat(out).hasSize(1)
        assertThat(out[0].category.id).isEqualTo(c2.id)
    }

    @Test fun getRecordsBy_filters_by_keyword_in_note_case_insensitive() {
        val ledgerId = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val l = Ledger(ledgerId, "L")
        val c = cat(type = BillType.OUTCOME)

        l.insertRecord(rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 1, 1, 0, 0), note = "Coffee"))
        l.insertRecord(rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 1, 2, 0, 0), note = "Lunch"))

        val out = l.getRecordsBy(
            spec(
                keyword = "cof",
                from = LocalDateTime.of(2025, 1, 1, 0, 0),
                to = LocalDateTime.of(2025, 1, 31, 0, 0),
                type = BillType.OUTCOME
            )
        )
        assertThat(out).hasSize(1)
        assertThat(out[0].note).isEqualTo("Coffee")
    }

    @Test fun getRecordsBy_sorts_by_time_desc_default() {
        val ledgerId = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val l = Ledger(ledgerId, "L")
        val c = cat(type = BillType.OUTCOME)

        val r1 = rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 1, 1, 0, 0))
        val r2 = rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 1, 3, 0, 0))
        val r3 = rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 1, 2, 0, 0))
        l.insertRecord(r1); l.insertRecord(r2); l.insertRecord(r3)

        val out = l.getRecordsBy(
            spec(
                from = LocalDateTime.of(2025, 1, 1, 0, 0),
                to = LocalDateTime.of(2025, 1, 31, 0, 0),
                type = BillType.OUTCOME,
                sort = "time_desc"
            )
        )
        assertThat(out.map { it.time }).containsExactly(r2.time, r3.time, r1.time).inOrder()
    }

    @Test fun getRecordsBy_keyword_empty_does_not_filter_note() {
        val ledgerId = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val l = Ledger(ledgerId, "L")
        val c = cat(type = BillType.OUTCOME)

        l.insertRecord(rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 1, 1, 0, 0), note = "ABC"))
        l.insertRecord(rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 1, 2, 0, 0), note = "DEF"))

        val out = l.getRecordsBy(
            spec(
                keyword = "   ",
                from = LocalDateTime.of(2025, 1, 1, 0, 0),
                to = LocalDateTime.of(2025, 1, 31, 0, 0),
                type = BillType.OUTCOME
            )
        )
        assertThat(out).hasSize(2)
    }

    @Test fun getRecordsBy_sort_time_asc() {
        val ledgerId = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val l = Ledger(ledgerId, "L")
        val c = cat(type = BillType.OUTCOME)

        val r1 = rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 1, 3, 0, 0))
        val r2 = rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 1, 1, 0, 0))
        val r3 = rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 1, 2, 0, 0))
        l.insertRecord(r1); l.insertRecord(r2); l.insertRecord(r3)

        val out = l.getRecordsBy(
            spec(
                from = LocalDateTime.of(2025, 1, 1, 0, 0),
                to = LocalDateTime.of(2025, 1, 31, 0, 0),
                type = BillType.OUTCOME,
                sort = "time_asc"
            )
        )
        assertThat(out.map { it.time }).containsExactly(r2.time, r3.time, r1.time).inOrder()
    }

    @Test fun getRecordsBy_sort_amount_desc() {
        val ledgerId = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val l = Ledger(ledgerId, "L")
        val c = cat(type = BillType.OUTCOME)

        val r1 = rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 1, 1, 0, 0))
        val r2 = rec(UUID.randomUUID(), ledgerId, 9f, c, LocalDateTime.of(2025, 1, 2, 0, 0))
        val r3 = rec(UUID.randomUUID(), ledgerId, 5f, c, LocalDateTime.of(2025, 1, 3, 0, 0))
        l.insertRecord(r1); l.insertRecord(r2); l.insertRecord(r3)

        val out = l.getRecordsBy(
            spec(
                from = LocalDateTime.of(2025, 1, 1, 0, 0),
                to = LocalDateTime.of(2025, 1, 31, 0, 0),
                type = BillType.OUTCOME,
                sort = "amount_desc"
            )
        )
        assertThat(out.map { it.amount }).containsExactly(9f, 5f, 1f).inOrder()
    }

    @Test fun getRecordsBy_sort_unknown_defaults_to_time_desc() {
        val ledgerId = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val l = Ledger(ledgerId, "L")
        val c = cat(type = BillType.OUTCOME)

        val r1 = rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 1, 1, 0, 0))
        val r2 = rec(UUID.randomUUID(), ledgerId, 1f, c, LocalDateTime.of(2025, 1, 3, 0, 0))
        l.insertRecord(r1); l.insertRecord(r2)

        val out = l.getRecordsBy(
            spec(
                from = LocalDateTime.of(2025, 1, 1, 0, 0),
                to = LocalDateTime.of(2025, 1, 31, 0, 0),
                type = BillType.OUTCOME,
                sort = "???"
            )
        )
        assertThat(out.map { it.time }).containsExactly(r2.time, r1.time).inOrder()
    }
}