package com.aritxonly.hydroaccount.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import com.aritxonly.hydroaccount.domain.model.BillType
import com.aritxonly.hydroaccount.domain.model.Category
import com.aritxonly.hydroaccount.domain.model.Record
import com.aritxonly.hydroaccount.ui.main.MainViewModel
import java.time.LocalDateTime
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRecordScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val currentLedgerId = uiState.currentLedger?.id ?: UUID(0L, 0L)

    // tab：支出 / 收入
    var currentType by remember { mutableStateOf(BillType.OUTCOME) }

    // 临时分类列表（后续可以从数据库加载）
    val expenseCategories = remember {
        listOf(
            Category(UUID.randomUUID(), "日常支出", BillType.OUTCOME, "#7C4DFF", "ic_daily", 0, true),
            Category(UUID.randomUUID(), "餐饮", BillType.OUTCOME, "#FF9800", "ic_food", 1, false),
            Category(UUID.randomUUID(), "交通", BillType.OUTCOME, "#03A9F4", "ic_traffic", 2, false),
            Category(UUID.randomUUID(), "其它", BillType.OUTCOME, "#9E9E9E", "ic_other", 3, false),
        )
    }
    val incomeCategories = remember {
        listOf(
            Category(UUID.randomUUID(), "工资", BillType.INCOME, "#4CAF50", "ic_salary", 0, true),
            Category(UUID.randomUUID(), "红包", BillType.INCOME, "#F44336", "ic_bonus", 1, false),
            Category(UUID.randomUUID(), "理财", BillType.INCOME, "#009688", "ic_invest", 2, false),
            Category(UUID.randomUUID(), "其它", BillType.INCOME, "#9E9E9E", "ic_other_in", 3, false),
        )
    }

    val categories = when (currentType) {
        BillType.OUTCOME -> expenseCategories
        BillType.INCOME -> incomeCategories
    }

    var selectedCategoryId by remember { mutableStateOf(categories.first().id) }
    var amountText by remember { mutableStateOf("") }
    var amountError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                title = { Text("添加账目") },
                actions = {
                    IconButton(onClick = { /* TODO 更多菜单 */ }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "更多"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            // 顶部 tab：支出 / 收入
            val tabs = listOf(BillType.OUTCOME, BillType.INCOME)
            val selectedIndex = tabs.indexOf(currentType).coerceAtLeast(0)

            TabRow(
                selectedTabIndex = selectedIndex,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, type ->
                    val selected = index == selectedIndex
                    Tab(
                        selected = selected,
                        onClick = {
                            currentType = type
                            selectedCategoryId =
                                when (type) {
                                    BillType.OUTCOME -> expenseCategories.first().id
                                    BillType.INCOME -> incomeCategories.first().id
                                }
                        },
                        text = {
                            Text(
                                text = if (type == BillType.OUTCOME) "支出" else "收入",
                                color = if (selected)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                }
            }

            Divider()

            // 分类圆形按钮行
            Spacer(Modifier.height(24.dp))

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                items(categories, key = { it.id }) { category ->
                    CategoryChip(
                        name = category.name,
                        selected = category.id == selectedCategoryId,
                        onClick = { selectedCategoryId = category.id }
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // 金额输入 + 右侧圆形加号
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            amountText = it
                            amountError = null
                        },
                        label = { Text("金额") },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        isError = amountError != null,
                        singleLine = true
                    )

                    Spacer(Modifier.width(12.dp))

                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable {
                                val amount = amountText.toFloatOrNull()
                                if (amount == null || amount <= 0f) {
                                    amountError = "请输入有效金额"
                                    return@clickable
                                }

                                val category =
                                    categories.firstOrNull { it.id == selectedCategoryId }
                                        ?: categories.first()

                                val now = LocalDateTime.now()
                                val record = Record(
                                    id = UUID.randomUUID(),
                                    ledgerId = currentLedgerId,
                                    amount = amount,
                                    category = category,
                                    time = now,
                                    note = category.name,
                                    createdAt = now,
                                    updatedAt = now
                                )

                                // 写入账单
                                viewModel.onAddRecord(record)
                                onBack()
                            },
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }

                if (amountError != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = amountError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(
    name: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Surface(
            modifier = Modifier.size(56.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = if (selected)
                MaterialTheme.colorScheme.primary
            else
                Color.Transparent,
            tonalElevation = if (selected) 4.dp else 0.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary
                        else Color.Transparent
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = name,
                    tint = if (selected)
                        Color.White
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center
        )
    }
}