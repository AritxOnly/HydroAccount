package com.aritxonly.hydroaccount.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Divider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aritxonly.hydroaccount.ui.composable.LedgerCarousel
import com.aritxonly.hydroaccount.ui.composable.RecordList
import com.aritxonly.hydroaccount.ui.composable.TopSearchBar
import com.aritxonly.hydroaccount.ui.main.MainUiEvent
import com.aritxonly.hydroaccount.ui.main.MainViewModel
import kotlinx.coroutines.launch

@Composable
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
fun MainScreen(
    viewModel: MainViewModel,
    onAddClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // 处理一次性事件
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is MainUiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                is MainUiEvent.BackupFailed -> snackbarHostState.showSnackbar(event.reason)
                MainUiEvent.BackupSuccess -> snackbarHostState.showSnackbar("备份成功")
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                shape = FloatingActionButtonDefaults.shape,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                elevation = FloatingActionButtonDefaults.elevation(6.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "新增记账")
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // 顶部搜索栏
            TopSearchBar(
                query = uiState.searchQuery,
                onQueryChange = { /* TODO: viewModel.onSearchQueryChange(it) */ },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            // Carousel 区域（账本卡片）
            LedgerCarousel(
                ledgers = uiState.ledgers,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            )

            Spacer(Modifier.height(16.dp))

            Divider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
            )

            Spacer(Modifier.height(8.dp))

            // 流水列表
            RecordList(
                records = uiState.records,
                modifier = Modifier
                    .fillMaxSize(),
                onDelete = { uiRecord ->
                    scope.launch {
                        viewModel.onDeleteRecord(uiRecord.id)

                        val result = snackbarHostState.showSnackbar(
                            message = "已删除一条记录",
                            actionLabel = "撤销"
                        )

                        if (result == SnackbarResult.ActionPerformed) {
                            viewModel.onUndoDelete()
                        }
                    }
                }
            )
        }
    }
}