package com.code.book.ui.screens.book

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.code.book.data.model.Book
import com.code.book.ui.components.*
import com.code.book.ui.viewmodel.BookViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    bookId: String,
    onNavigateBack: () -> Unit,
    onNavigateToBorrow: (String) -> Unit,
    onNavigateToEdit: (String) -> Unit,
    viewModel: BookViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    // 获取图书详情
    LaunchedEffect(bookId) {
        viewModel.loadBookById(bookId)
    }

    // 清理当前图书状态
    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearCurrentBook()
        }
    }
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 顶部应用栏
        TopAppBar(
            title = { Text("图书详情") },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                }
            },
            actions = {
                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(Icons.Default.Delete, contentDescription = "删除")
                }
            }
        )
        
        when {
            uiState.isLoadingBook -> {
                LoadingIndicator(
                    modifier = Modifier.fillMaxSize(),
                    text = "加载图书详情中..."
                )
            }
            uiState.errorMessage != null -> {
                ErrorState(
                    message = uiState.errorMessage ?: "",
                    modifier = Modifier.fillMaxSize(),
                    onRetry = { viewModel.loadBookById(bookId) }
                )
            }
            uiState.currentBook != null -> {
                val bookDetail = uiState.currentBook!!
                Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 图书封面和基本信息
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 封面图片
                        AsyncImage(
                            model = bookDetail.imageUrl,
                            contentDescription = "图书封面",
                            modifier = Modifier
                                .size(120.dp, 180.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        
                        // 基本信息
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = bookDetail.title,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            
                            Text(
                                text = "作者: ${bookDetail.author}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            
                            bookDetail.publisher?.let { publisher ->
                                Text(
                                    text = "出版社: $publisher",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            
                            Text(
                                text = "分类: ${bookDetail.category}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            bookDetail.isbn?.let { isbn ->
                                Text(
                                    text = "ISBN: $isbn",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                
                // 库存信息
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "库存信息",
                            style = MaterialTheme.typography.titleMedium
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatisticsCard(
                                title = "总数量",
                                value = bookDetail.totalCopies.toString(),
                                icon = Icons.Default.Book,
                                modifier = Modifier.weight(1f)
                            )
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            StatisticsCard(
                                title = "可借阅",
                                value = bookDetail.availableCopies.toString(),
                                icon = Icons.Default.CheckCircle,
                                iconColor = if (bookDetail.availableCopies > 0) 
                                    MaterialTheme.colorScheme.primary 
                                else 
                                    MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                
                // 图书描述
                bookDetail.description?.let { description ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "图书简介",
                                style = MaterialTheme.typography.titleMedium
                            )
                            
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Justify
                            )
                        }
                    }
                }
                
                // 操作按钮
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onNavigateToBorrow(bookDetail.id) },
                        enabled = bookDetail.availableCopies > 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Book, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("借阅图书")
                    }
                    
                    OutlinedButton(
                        onClick = { onNavigateToEdit(bookDetail.id) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("编辑")
                    }
                }
            }
            }
            else -> {
                LoadingIndicator(
                    modifier = Modifier.fillMaxSize(),
                    text = "加载图书详情中..."
                )
            }
        }
    }
    
    // 删除确认对话框
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("确认删除") },
            text = { Text("确定要删除这本图书吗？此操作不可撤销。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        uiState.currentBook?.let { viewModel.deleteBook(it) }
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
