package com.code.book.ui.screens.user

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.code.book.data.model.User
import com.code.book.ui.components.*
import com.code.book.ui.viewmodel.BorrowViewModel
import com.code.book.ui.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailScreen(
    userId: String,
    onNavigateBack: () -> Unit,
    userViewModel: UserViewModel = hiltViewModel(),
    borrowViewModel: BorrowViewModel = hiltViewModel()
) {
    val userUiState by userViewModel.uiState.collectAsStateWithLifecycle()
    val borrowUiState by borrowViewModel.uiState.collectAsStateWithLifecycle()
    var user by remember { mutableStateOf<User?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    // 获取用户详情和借阅记录
    LaunchedEffect(userId) {
        user = userViewModel.getUserById(userId)
        borrowViewModel.filterByUser(userId)
    }
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 顶部应用栏
        TopAppBar(
            title = { Text("用户详情") },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                }
            },
            actions = {
                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(Icons.Default.Delete, contentDescription = "删除用户")
                }
            }
        )
        
        user?.let { userDetail ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 用户基本信息
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "基本信息",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                UserRoleChip(isAdmin = userDetail.isAdmin)
                            }
                            
                            InfoRow(label = "姓名", value = userDetail.name)
                            InfoRow(label = "邮箱", value = userDetail.email)
                            userDetail.phoneNumber?.let { phone ->
                                InfoRow(label = "电话", value = phone)
                            }
                            InfoRow(label = "创建时间", value = userDetail.createdAt.toString())
                        }
                    }
                }
                
                // 借阅统计
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "借阅统计",
                                style = MaterialTheme.typography.titleMedium
                            )
                            
                            val userBorrowRecords = borrowUiState.borrowRecords.filter { it.user.id == userId }
                            val currentBorrowed = userBorrowRecords.count { it.borrowRecord.status.name == "BORROWED" }
                            val totalBorrowed = userBorrowRecords.size
                            val overdue = userBorrowRecords.count { it.borrowRecord.status.name == "OVERDUE" }
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                StatisticsCard(
                                    title = "当前借阅",
                                    value = currentBorrowed.toString(),
                                    icon = Icons.Default.Book,
                                    modifier = Modifier.weight(1f)
                                )
                                
                                Spacer(modifier = Modifier.width(8.dp))
                                
                                StatisticsCard(
                                    title = "总借阅",
                                    value = totalBorrowed.toString(),
                                    icon = Icons.Default.History,
                                    modifier = Modifier.weight(1f)
                                )
                                
                                Spacer(modifier = Modifier.width(8.dp))
                                
                                StatisticsCard(
                                    title = "逾期",
                                    value = overdue.toString(),
                                    icon = Icons.Default.Warning,
                                    iconColor = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                
                // 借阅记录
                item {
                    Text(
                        text = "借阅记录",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                
                val userBorrowRecords = borrowUiState.borrowRecords.filter { it.user.id == userId }
                if (userBorrowRecords.isEmpty()) {
                    item {
                        EmptyState(
                            message = "暂无借阅记录",
                            modifier = Modifier.height(200.dp)
                        )
                    }
                } else {
                    items(userBorrowRecords) { record ->
                        BorrowRecordCard(
                            record = record,
                            onClick = { /* Navigate to borrow detail */ }
                        )
                    }
                }
            }
        } ?: run {
            LoadingIndicator(
                modifier = Modifier.fillMaxSize(),
                text = "加载用户详情中..."
            )
        }
    }
    
    // 删除确认对话框
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("确认删除") },
            text = { Text("确定要删除这个用户吗？此操作不可撤销。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        user?.let { userViewModel.deleteUser(it) }
                        showDeleteDialog = false
                        onNavigateBack()
                    }
                ) {
                    Text("删除")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BorrowRecordCard(
    record: com.code.book.data.model.BorrowRecordWithDetails,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = record.book.title,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "借阅时间: ${record.borrowRecord.borrowDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "应还时间: ${record.borrowRecord.dueDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            StatusChip(status = record.borrowRecord.status)
        }
    }
}
