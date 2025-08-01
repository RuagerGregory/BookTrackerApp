package com.code.book.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.code.book.data.model.BorrowRecordWithDetails
import com.code.book.data.model.BorrowStatus
import com.code.book.utils.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BorrowRecordCard(
    borrowRecordWithDetails: BorrowRecordWithDetails,
    onStatusUpdate: (BorrowStatus) -> Unit,
    onCardClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showStatusDialog by remember { mutableStateOf(false) }
    var showDropdownMenu by remember { mutableStateOf(false) }
    
    Card(
        onClick = onCardClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // 头部：图书信息和状态
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = borrowRecordWithDetails.book.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "作者: ${borrowRecordWithDetails.book.author}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Box {
                    IconButton(onClick = { showDropdownMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "更多操作")
                    }
                    
                    DropdownMenu(
                        expanded = showDropdownMenu,
                        onDismissRequest = { showDropdownMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("更新状态") },
                            onClick = {
                                showDropdownMenu = false
                                showStatusDialog = true
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 借阅者信息
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "借阅者: ${borrowRecordWithDetails.user.name}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = borrowRecordWithDetails.user.phoneNumber ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 时间信息
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "借阅时间:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = DateUtils.formatDateTime(borrowRecordWithDetails.borrowRecord.borrowDate),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "应还时间:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = DateUtils.formatDateTime(borrowRecordWithDetails.borrowRecord.dueDate),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (DateUtils.isOverdue(borrowRecordWithDetails.borrowRecord.dueDate)) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
                
                borrowRecordWithDetails.borrowRecord.returnDate?.let { returnDate ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "归还时间:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = DateUtils.formatDateTime(returnDate),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 状态标签
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusChip(status = borrowRecordWithDetails.borrowRecord.status)
                
                if (borrowRecordWithDetails.borrowRecord.renewalCount > 0) {
                    Text(
                        text = "续借 ${borrowRecordWithDetails.borrowRecord.renewalCount} 次",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            // 备注
            borrowRecordWithDetails.borrowRecord.notes?.let { notes ->
                if (notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "备注: $notes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 快速操作按钮
            if (borrowRecordWithDetails.borrowRecord.status != BorrowStatus.RETURNED) {
                Spacer(modifier = Modifier.height(12.dp))
                QuickActionButtons(
                    borrowRecord = borrowRecordWithDetails.borrowRecord,
                    onStatusUpdate = onStatusUpdate
                )
            }
        }
    }
    
    // 状态更新对话框
    if (showStatusDialog) {
        StatusUpdateDialog(
            borrowRecord = borrowRecordWithDetails.borrowRecord,
            onStatusSelected = onStatusUpdate,
            onDismiss = { showStatusDialog = false }
        )
    }
}

@Composable
private fun StatusChip(status: BorrowStatus) {
    val (backgroundColor, contentColor) = when (status) {
        BorrowStatus.BORROWED -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
        BorrowStatus.RETURNED -> MaterialTheme.colorScheme.tertiary to MaterialTheme.colorScheme.onTertiary
        BorrowStatus.OVERDUE -> MaterialTheme.colorScheme.error to MaterialTheme.colorScheme.onError
        BorrowStatus.RENEWED -> MaterialTheme.colorScheme.secondary to MaterialTheme.colorScheme.onSecondary
        BorrowStatus.LOST -> Color(0xFFFF6B35) to Color.White
        BorrowStatus.DAMAGED -> Color(0xFFFF8C42) to Color.White
    }
    
    Surface(
        color = backgroundColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.padding(0.dp)
    ) {
        Text(
            text = status.displayName,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}
