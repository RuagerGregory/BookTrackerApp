package com.code.book.ui.screens.borrow

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.code.book.data.model.BorrowRecord
import com.code.book.data.model.BorrowRecordWithDetails
import com.code.book.data.model.BorrowStatus
import com.code.book.ui.components.*
import com.code.book.ui.viewmodel.BorrowViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BorrowDetailScreen(
    recordId: String,
    onNavigateBack: () -> Unit,
    viewModel: BorrowViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showReturnDialog by remember { mutableStateOf(false) }
    var showRenewDialog by remember { mutableStateOf(false) }

    // 获取借阅记录详情
    LaunchedEffect(recordId) {
        viewModel.loadBorrowRecordById(recordId)
    }

    // 清理当前记录状态
    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearCurrentRecord()
        }
    }
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 顶部应用栏
        TopAppBar(
            title = { Text("借阅详情") },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                }
            }
        )
        
        when {
            uiState.isLoadingRecord -> {
                LoadingIndicator(
                    modifier = Modifier.fillMaxSize(),
                    text = "加载借阅详情中..."
                )
            }
            uiState.errorMessage != null -> {
                ErrorState(
                    message = uiState.errorMessage ?: "",
                    modifier = Modifier.fillMaxSize(),
                    onRetry = { viewModel.loadBorrowRecordById(recordId) }
                )
            }
            uiState.currentRecord != null -> {
                val recordDetail = uiState.currentRecord!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 状态卡片
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "借阅状态",
                            style = MaterialTheme.typography.titleMedium
                        )
                        StatusChip(status = recordDetail.borrowRecord.status)
                    }
                }
                
                // 图书信息
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "图书信息",
                            style = MaterialTheme.typography.titleMedium
                        )
                        
                        InfoRow(label = "书名", value = recordDetail.book.title)
                        InfoRow(label = "作者", value = recordDetail.book.author)
                        InfoRow(label = "分类", value = recordDetail.book.category)
                        recordDetail.book.isbn?.let { isbn ->
                            InfoRow(label = "ISBN", value = isbn)
                        }
                    }
                }
                
                // 用户信息
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "借阅人信息",
                            style = MaterialTheme.typography.titleMedium
                        )
                        
                        InfoRow(label = "姓名", value = recordDetail.user.name)
                        InfoRow(label = "邮箱", value = recordDetail.user.email)
                        recordDetail.user.phoneNumber?.let { phone ->
                            InfoRow(label = "电话", value = phone)
                        }
                    }
                }
                
                // 借阅信息
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "借阅信息",
                            style = MaterialTheme.typography.titleMedium
                        )
                        
                        InfoRow(label = "借阅时间", value = recordDetail.borrowRecord.borrowDate.toString())
                        InfoRow(label = "应还时间", value = recordDetail.borrowRecord.dueDate.toString())
                        recordDetail.borrowRecord.returnDate?.let { returnDate ->
                            InfoRow(label = "归还时间", value = returnDate.toString())
                        }
                        InfoRow(label = "续借次数", value = recordDetail.borrowRecord.renewalCount.toString())
                        recordDetail.borrowRecord.notes?.let { notes ->
                            InfoRow(label = "备注", value = notes)
                        }
                    }
                }
                
                // 操作按钮
                if (recordDetail.borrowRecord.status == BorrowStatus.BORROWED) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showReturnDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("归还")
                        }
                        
                        OutlinedButton(
                            onClick = { showRenewDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("续借")
                        }
                    }
                }
            }
            }
            else -> {
                LoadingIndicator(
                    modifier = Modifier.fillMaxSize(),
                    text = "加载借阅详情中..."
                )
            }
        }
    }
    
    // 归还确认对话框
    if (showReturnDialog) {
        AlertDialog(
            onDismissRequest = { showReturnDialog = false },
            title = { Text("确认归还") },
            text = { Text("确定要归还这本图书吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        uiState.currentRecord?.let { viewModel.returnBook(it.borrowRecord) }
                        showReturnDialog = false
                    }
                ) {
                    Text("确认")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReturnDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
    
    // 续借确认对话框
    if (showRenewDialog) {
        AlertDialog(
            onDismissRequest = { showRenewDialog = false },
            title = { Text("确认续借") },
            text = { Text("确定要续借这本图书30天吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        uiState.currentRecord?.let { viewModel.renewBook(it.borrowRecord) }
                        showRenewDialog = false
                    }
                ) {
                    Text("确认")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenewDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
fun InfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
