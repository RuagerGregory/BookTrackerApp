package com.code.book.ui.screens.book

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import com.code.book.data.model.Book
import com.code.book.data.model.BookCategory
import com.code.book.ui.components.*
import com.code.book.ui.viewmodel.BookViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBookScreen(
    bookId: String,
    onNavigateBack: () -> Unit,
    onBookUpdated: () -> Unit,
    viewModel: BookViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var isbn by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(BookCategory.OTHER) }
    var publisher by remember { mutableStateOf("") }
    var totalCopies by remember { mutableStateOf("1") }
    var imageUrl by remember { mutableStateOf("") }
    var isInitialized by remember { mutableStateOf(false) }
    
    // 获取图书详情并初始化表单
    LaunchedEffect(bookId) {
        viewModel.loadBookById(bookId)
    }
    
    // 当图书数据加载完成后初始化表单
    LaunchedEffect(uiState.currentBook) {
        uiState.currentBook?.let { book ->
            if (!isInitialized) {
                title = book.title
                author = book.author
                isbn = book.isbn ?: ""
                description = book.description ?: ""
                selectedCategory = BookCategory.values().find { it.displayName == book.category } ?: BookCategory.OTHER
                publisher = book.publisher ?: ""
                totalCopies = book.totalCopies.toString()
                imageUrl = book.imageUrl ?: ""
                isInitialized = true
            }
        }
    }
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 顶部应用栏
        TopAppBar(
            title = { Text("编辑图书") },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                }
            }
        )
        
        when {
            uiState.isLoadingBook -> {
                LoadingIndicator(
                    modifier = Modifier.fillMaxSize(),
                    text = "加载图书信息中..."
                )
            }
            uiState.errorMessage != null -> {
                ErrorState(
                    message = uiState.errorMessage ?: "",
                    modifier = Modifier.fillMaxSize(),
                    onRetry = { viewModel.loadBookById(bookId) }
                )
            }
            uiState.currentBook != null && isInitialized -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 图书信息表单
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "图书信息",
                                style = MaterialTheme.typography.titleMedium
                            )
                            
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("书名 *") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            
                            OutlinedTextField(
                                value = author,
                                onValueChange = { author = it },
                                label = { Text("作者 *") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            
                            OutlinedTextField(
                                value = isbn,
                                onValueChange = { isbn = it },
                                label = { Text("ISBN") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            
                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("简介") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3,
                                maxLines = 5
                            )
                            
                            // 分类选择
                            var expanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = expanded,
                                onExpandedChange = { expanded = !expanded }
                            ) {
                                OutlinedTextField(
                                    value = selectedCategory.displayName,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("分类") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    BookCategory.values().forEach { category ->
                                        DropdownMenuItem(
                                            text = { Text(category.displayName) },
                                            onClick = {
                                                selectedCategory = category
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            
                            OutlinedTextField(
                                value = publisher,
                                onValueChange = { publisher = it },
                                label = { Text("出版社") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            
                            OutlinedTextField(
                                value = totalCopies,
                                onValueChange = { totalCopies = it },
                                label = { Text("总数量 *") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            
                            OutlinedTextField(
                                value = imageUrl,
                                onValueChange = { imageUrl = it },
                                label = { Text("封面图片URL") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                    }
                    
                    // 保存按钮
                    Button(
                        onClick = {
                            if (title.isNotBlank() && author.isNotBlank() && totalCopies.isNotBlank()) {
                                val currentBook = uiState.currentBook!!
                                val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                                val updatedBook = currentBook.copy(
                                    title = title.trim(),
                                    author = author.trim(),
                                    isbn = isbn.trim().takeIf { it.isNotBlank() },
                                    description = description.trim().takeIf { it.isNotBlank() },
                                    category = selectedCategory.displayName,
                                    publisher = publisher.trim().takeIf { it.isNotBlank() },
                                    totalCopies = totalCopies.toIntOrNull() ?: currentBook.totalCopies,
                                    imageUrl = imageUrl.trim().takeIf { it.isNotBlank() },
                                    updatedAt = now
                                )
                                viewModel.updateBook(updatedBook)
                                onBookUpdated()
                            }
                        },
                        enabled = title.isNotBlank() && author.isNotBlank() && totalCopies.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("保存修改")
                    }
                }
            }
        }
    }
}
