package com.code.book.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
fun DashboardScreen(
    onNavigateToBooks: () -> Unit,
    onNavigateToUsers: () -> Unit,
    onNavigateToBorrows: () -> Unit,
    bookViewModel: BookViewModel = hiltViewModel(),
    userViewModel: UserViewModel = hiltViewModel(),
    borrowViewModel: BorrowViewModel = hiltViewModel()
) {
    val bookUiState by bookViewModel.uiState.collectAsStateWithLifecycle()
    val userUiState by userViewModel.uiState.collectAsStateWithLifecycle()
    val borrowUiState by borrowViewModel.uiState.collectAsStateWithLifecycle()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 标题
        Text(
            text = "图书管理系统",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 图书统计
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "图书统计",
                                style = MaterialTheme.typography.titleLarge
                            )
                            TextButton(onClick = onNavigateToBooks) {
                                Text("查看全部")
                            }
                        }
                        
                        bookUiState.statistics?.let { stats ->
                            BookStatisticsCards(
                                totalBooks = stats.totalBooks,
                                availableCopies = stats.availableCopies,
                                borrowedCopies = stats.borrowedCopies
                            )
                        }
                    }
                }
            }
            
            // 用户统计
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "用户统计",
                                style = MaterialTheme.typography.titleLarge
                            )
                            TextButton(onClick = onNavigateToUsers) {
                                Text("查看全部")
                            }
                        }
                        
                        userUiState.statistics?.let { stats ->
                            UserStatisticsCards(
                                totalUsers = stats.totalUsers,
                                adminCount = stats.adminCount,
                                regularUserCount = stats.regularUserCount
                            )
                        }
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "借阅统计",
                                style = MaterialTheme.typography.titleLarge
                            )
                            TextButton(onClick = onNavigateToBorrows) {
                                Text("查看全部")
                            }
                        }
                        
                        borrowUiState.statistics?.let { stats ->
                            BorrowStatisticsCards(
                                currentBorrowed = stats.currentBorrowedCount,
                                overdueCount = stats.overdueCount,
                                totalRecords = stats.totalBorrowRecords
                            )
                        }
                    }
                }
            }
            
            // 最近借阅的图书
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
                            text = "最近借阅",
                            style = MaterialTheme.typography.titleLarge
                        )
                        
                        if (borrowUiState.currentBorrowedBooks.isNotEmpty()) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(borrowUiState.currentBorrowedBooks.take(5)) { record ->
                                    BookCard(
                                        book = record.book,
                                        onClick = { /* Navigate to book detail */ },
                                        modifier = Modifier.width(200.dp),
                                        showAvailability = false
                                    )
                                }
                            }
                        } else {
                            EmptyState(
                                message = "暂无借阅记录",
                                modifier = Modifier.height(120.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
