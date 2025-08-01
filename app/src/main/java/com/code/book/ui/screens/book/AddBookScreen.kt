package com.code.book.ui.screens.book

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.code.book.data.model.Book
import com.code.book.data.model.BookCategory
import com.code.book.ui.components.*
import com.code.book.ui.viewmodel.BookViewModel
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBookScreen(
    onNavigateBack: () -> Unit,
    onBookAdded: () -> Unit,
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
    var showOnlineSearch by remember { mutableStateOf(true) }
    var onlineSearchQuery by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 顶部应用栏
        TopAppBar(
            title = { Text("添加图书") },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                }
            },
            actions = {
                IconButton(onClick = { showOnlineSearch = !showOnlineSearch }) {
                    Icon(Icons.Default.Search, contentDescription = "在线搜索")
                }
            }
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 在线搜索区域
            if (showOnlineSearch) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "在线搜索图书",
                            style = MaterialTheme.typography.titleMedium
                        )
                        
                        SearchBarWithButton(
                            query = onlineSearchQuery,
                            onQueryChange = { onlineSearchQuery = it },
                            onSearch = {
                                if (it.isNotBlank()) {
                                    viewModel.searchBooksOnline(it)
                                }
                            },
                            placeholder = "输入书名、作者或ISBN搜索...",
                            enabled = !uiState.isOnlineSearching,
                            searchButtonText = "搜索"
                        )
                        
                        if (uiState.isOnlineSearching) {
                            LoadingIndicator(text = "搜索中...")
                        }

                        // 显示错误信息
                        if (uiState.errorMessage != null && !uiState.isOnlineSearching) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Text(
                                    text = uiState.errorMessage ?: "",
                                    modifier = Modifier.padding(16.dp),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        if (uiState.onlineSearchResults.isNotEmpty()) {
                            Text(
                                text = "搜索结果 (点击选择)",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            
                            uiState.onlineSearchResults.take(3).forEach { book ->
                                BookCard(
                                    book = book,
                                    onClick = {
                                        // 填充表单
                                        title = book.title
                                        author = book.author
                                        isbn = book.isbn ?: ""
                                        description = book.description ?: ""
                                        publisher = book.publisher ?: ""
                                        imageUrl = book.imageUrl ?: ""
                                        showOnlineSearch = false
                                        viewModel.clearOnlineSearchResults()
                                    },
                                    showAvailability = false
                                )
                            }
                        }
                    }
                }
            }
            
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
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    
                    OutlinedTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        label = { Text("封面图片URL") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("图书简介") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5
                    )
                }
            }
            
            // 操作按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("取消")
                }
                
                Button(
                    onClick = {
                        if (title.isNotBlank() && author.isNotBlank() && totalCopies.isNotBlank()) {
                            val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                            val book = Book(
                                id = UUID.randomUUID().toString(),
                                title = title.trim(),
                                author = author.trim(),
                                isbn = isbn.trim().takeIf { it.isNotBlank() },
                                description = description.trim().takeIf { it.isNotBlank() },
                                category = selectedCategory.displayName,
                                publisher = publisher.trim().takeIf { it.isNotBlank() },
                                publishedDate = null,
                                totalCopies = totalCopies.toIntOrNull() ?: 1,
                                availableCopies = totalCopies.toIntOrNull() ?: 1,
                                imageUrl = imageUrl.trim().takeIf { it.isNotBlank() },
                                createdAt = now,
                                updatedAt = now
                            )
                            viewModel.addBook(book)
                            onBookAdded()
                        }
                    },
                    enabled = title.isNotBlank() && author.isNotBlank() && totalCopies.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("添加图书")
                }
            }
        }
    }
}
