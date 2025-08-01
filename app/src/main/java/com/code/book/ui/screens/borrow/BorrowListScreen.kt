package com.code.book.ui.screens.borrow

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.code.book.data.model.BorrowStatus
import com.code.book.ui.components.*
import com.code.book.ui.viewmodel.BorrowViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BorrowListScreen(
    onNavigateToDetail: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: BorrowViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 顶部应用栏
        TopAppBar(
            title = { Text("借阅管理") },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                }
            }
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 借阅统计
            uiState.statistics?.let { stats ->
                BorrowStatisticsCards(
                    currentBorrowed = stats.currentBorrowedCount,
                    overdueCount = stats.overdueCount,
                    totalRecords = stats.totalBorrowRecords
                )
            }
            
            // 状态筛选
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        onClick = { viewModel.filterByStatus(null) },
                        label = { Text("全部") },
                        selected = uiState.selectedStatus == null
                    )
                }
                items(BorrowStatus.values()) { status ->
                    FilterChip(
                        onClick = { viewModel.filterByStatus(status) },
                        label = { Text(status.displayName) },
                        selected = uiState.selectedStatus == status
                    )
                }
            }
            
            // 借阅记录列表
            when {
                uiState.isLoading -> {
                    LoadingIndicator(
                        modifier = Modifier.fillMaxSize(),
                        text = "加载借阅记录中..."
                    )
                }
                uiState.errorMessage != null -> {
                    ErrorState(
                        message = uiState.errorMessage ?: "",
                        modifier = Modifier.fillMaxSize(),
                        onRetry = { viewModel.clearError() }
                    )
                }
                uiState.borrowRecords.isEmpty() -> {
                    EmptyState(
                        message = "暂无借阅记录",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.borrowRecords) { record ->
                            BorrowRecordCard(
                                borrowRecordWithDetails = record,
                                onStatusUpdate = { newStatus ->
                                    viewModel.updateBorrowStatus(record.borrowRecord, newStatus)
                                },
                                onCardClick = { onNavigateToDetail(record.borrowRecord.id) }
                            )
                        }
                    }
                }
            }
        }
    }
    
    // 处理错误消息
    LaunchedEffect(uiState.errorMessage) {
        if (uiState.errorMessage != null) {
            // 可以在这里显示 Snackbar 或其他错误提示
        }
    }
}


