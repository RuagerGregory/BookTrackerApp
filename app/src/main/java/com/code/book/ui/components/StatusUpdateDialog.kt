package com.code.book.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.code.book.data.model.BorrowRecord
import com.code.book.data.model.BorrowStatus

@Composable
fun StatusUpdateDialog(
    borrowRecord: BorrowRecord,
    onStatusSelected: (BorrowStatus) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedStatus by remember { mutableStateOf(borrowRecord.status) }
    
    // 根据当前状态确定可选的状态
    val availableStatuses = getAvailableStatuses(borrowRecord.status)
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("更新借阅状态")
        },
        text = {
            Column {
                Text(
                    text = "当前状态: ${borrowRecord.status.displayName}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                LazyColumn {
                    items(availableStatuses) { status ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = selectedStatus == status,
                                    onClick = { selectedStatus = status },
                                    role = Role.RadioButton
                                )
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedStatus == status,
                                onClick = { selectedStatus = status }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = status.displayName,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = getStatusDescription(status),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onStatusSelected(selectedStatus)
                    onDismiss()
                },
                enabled = selectedStatus != borrowRecord.status
            ) {
                Text("确认")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

/**
 * 根据当前状态获取可选的状态列表
 */
private fun getAvailableStatuses(currentStatus: BorrowStatus): List<BorrowStatus> {
    return when (currentStatus) {
        BorrowStatus.BORROWED -> listOf(
            BorrowStatus.RETURNED,
            BorrowStatus.OVERDUE,
            BorrowStatus.LOST,
            BorrowStatus.DAMAGED
        )
        BorrowStatus.OVERDUE -> listOf(
            BorrowStatus.RETURNED,
            BorrowStatus.RENEWED,
            BorrowStatus.LOST,
            BorrowStatus.DAMAGED
        )
        BorrowStatus.RENEWED -> listOf(
            BorrowStatus.RETURNED,
            BorrowStatus.OVERDUE,
            BorrowStatus.LOST,
            BorrowStatus.DAMAGED
        )
        BorrowStatus.RETURNED -> listOf(
            BorrowStatus.BORROWED // 允许重新借出
        )
        BorrowStatus.LOST -> listOf(
            BorrowStatus.RETURNED, // 找回了
            BorrowStatus.DAMAGED
        )
        BorrowStatus.DAMAGED -> listOf(
            BorrowStatus.RETURNED, // 修复了
            BorrowStatus.LOST
        )
    }
}

/**
 * 获取状态描述
 */
private fun getStatusDescription(status: BorrowStatus): String {
    return when (status) {
        BorrowStatus.BORROWED -> "图书正常借出中"
        BorrowStatus.RETURNED -> "图书已归还，增加可用数量"
        BorrowStatus.OVERDUE -> "图书已逾期，需要催还"
        BorrowStatus.RENEWED -> "图书已续借，延长归还期限"
        BorrowStatus.LOST -> "图书丢失，需要赔偿"
        BorrowStatus.DAMAGED -> "图书损坏，需要维修或赔偿"
    }
}
