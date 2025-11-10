package com.aritxonly.hydroaccount.ui.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import com.aritxonly.hydroaccount.ui.model.LedgerUiModel

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.HorizontalUncontainedCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedgerCarousel(
    ledgers: List<LedgerUiModel>,
    modifier: Modifier = Modifier
) {
    // 没有数据时给一个占位账本，方便先看效果
    val items = if (ledgers.isEmpty()) {
        listOf(
            LedgerUiModel(
                id = java.util.UUID(0L, 0L),
                name = "微信支付",
                expense = 1145f,
                income = 1919f
            )
        )
    } else {
        ledgers
    }

    val carouselState = rememberCarouselState { items.size }

    HorizontalUncontainedCarousel(
        state = carouselState,
        modifier = modifier,
        itemWidth = 280.dp,          // 单个卡片宽度
        itemSpacing = 12.dp,         // 卡片间距
        contentPadding = PaddingValues(horizontal = 0.dp)
    ) { index ->
        val ledger = items[index]
        LedgerCard(
            title = ledger.name,
            expense = ledger.expense,
            income = ledger.income,
            modifier = Modifier
                .fillMaxHeight()
                .padding(vertical = 4.dp)
        )
    }
}

@Composable
private fun LedgerCard(
    title: String,
    expense: Float,
    income: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        tonalElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surfaceVariant,
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 上半部留给图形占位，你后面可以加 shape/icon
                Spacer(Modifier.height(40.dp))

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "本月支出 ￥${expense.toInt()} | 本月收入 ￥${income.toInt()}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}