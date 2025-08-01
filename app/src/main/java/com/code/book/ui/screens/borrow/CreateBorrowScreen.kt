package com.code.book.ui.screens.borrow

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.code.book.ui.components.*
import com.code.book.ui.viewmodel.BookViewModel
import com.code.book.ui.viewmodel.BorrowViewModel
import com.code.book.ui.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateBorrowScreen(
    bookId: String,
    onNavigateBack: () -> Unit,
    onBorrowCreated: (String) -> Unit, // 传递创建的借阅记录ID
    bookViewModel: BookViewModel = hiltViewModel(),
    borrowViewModel: BorrowViewModel = hiltViewModel(),
    userViewModel: UserViewModel = hiltViewModel()
) {
    val bookUiState by bookViewModel.uiState.collectAsStateWithLifecycle()
    val borrowUiState by borrowViewModel.uiState.collectAsStateWithLifecycle()
    val userUiState by userViewModel.uiState.collectAsStateWithLifecycle()
    
    var selectedUserId by remember { mutableStateOf("") }
    var borrowDays by remember { mutableStateOf(30) }
    var notes by remember { mutableStateOf("") }
    var showUserSelector by remember { mutableStateOf(false) }
    
    // 加载图书详情
    LaunchedEffect(bookId) {
        bookViewModel.loadBookById(bookId)
    }
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 顶部应用栏
        TopAppBar(
            title = { Text("创建借阅") },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                }
            }
        )
        
        when {
            bookUiState.isLoadingBook -> {
                LoadingIndicator(
                    modifier = Modifier.fillMaxSize(),
                    text = "加载图书信息中..."
                )
            }
            bookUiState.errorMessage != null -> {
                ErrorState(
                    message = bookUiState.errorMessage ?: "",
                    modifier = Modifier.fillMaxSize(),
                    onRetry = { bookViewModel.loadBookById(bookId) }
                )
            }
            bookUiState.currentBook != null -> {
                val book = bookUiState.currentBook!!
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 图书信息卡片
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "图书信息",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "作者: ${book.author}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "可借数量: ${book.availableCopies}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (book.availableCopies > 0) 
                                    MaterialTheme.colorScheme.primary 
                                else 
                                    MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    
                    // 借阅人选择
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "选择借阅人",
                                style = MaterialTheme.typography.titleMedium
                            )
                            
                            OutlinedButton(
                                onClick = { showUserSelector = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (selectedUserId.isNotEmpty()) {
                                        userUiState.users.find { it.id == selectedUserId }?.name ?: "选择用户"
                                    } else {
                                        "选择用户"
                                    }
                                )
                            }
                        }
                    }
                    
                    // 借阅设置
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "借阅设置",
                                style = MaterialTheme.typography.titleMedium
                            )
                            
                            // 借阅天数
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("借阅天数")
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { if (borrowDays > 1) borrowDays-- }
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "减少")
                                    }
                                    Text(
                                        text = borrowDays.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                    IconButton(
                                        onClick = { if (borrowDays < 90) borrowDays++ }
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "增加")
                                    }
                                }
                            }
                            
                            // 备注
                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("备注（可选）") },
                                modifier = Modifier.fillMaxWidth(),
                                maxLines = 3
                            )
                        }
                    }
                    
                    // 创建按钮
                    Button(
                        onClick = {
                            if (selectedUserId.isNotEmpty()) {
                                borrowViewModel.createBorrowRecord(
                                    bookId = book.id,
                                    userId = selectedUserId,
                                    borrowDays = borrowDays,
                                    notes = notes.takeIf { it.isNotBlank() }
                                )
                            }
                        },
                        enabled = selectedUserId.isNotEmpty() && book.availableCopies > 0,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Book, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("创建借阅")
                    }
                }
            }
            else -> {
                LoadingIndicator(
                    modifier = Modifier.fillMaxSize(),
                    text = "加载图书信息中..."
                )
            }
        }
    }
    
    // 用户选择对话框
    if (showUserSelector) {
        UserSelectorDialog(
            users = userUiState.users,
            onUserSelected = { user ->
                selectedUserId = user.id
                showUserSelector = false
            },
            onDismiss = { showUserSelector = false }
        )
    }
    
    // 监听借阅创建结果
    LaunchedEffect(borrowUiState.errorMessage) {
        borrowUiState.errorMessage?.let { error ->
            // 这里可以显示错误消息
        }
    }

    // 监听借阅创建成功
    LaunchedEffect(borrowUiState.isLoading) {
        if (!borrowUiState.isLoading && borrowUiState.errorMessage == null && selectedUserId.isNotEmpty()) {
            // 借阅创建成功，返回到图书列表
            onNavigateBack()
        }
    }
}
