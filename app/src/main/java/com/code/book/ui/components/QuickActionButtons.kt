package com.code.book.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.code.book.data.model.BorrowRecord
import com.code.book.data.model.BorrowStatus

@Composable
fun QuickActionButtons(
    borrowRecord: BorrowRecord,
    onStatusUpdate: (BorrowStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when (borrowRecord.status) {
            BorrowStatus.BORROWED -> {
                QuickActionButton(
                    text = "归还",
                    icon = Icons.Default.CheckCircle,
                    onClick = { onStatusUpdate(BorrowStatus.RETURNED) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    text = "续借",
                    icon = Icons.Default.Refresh,
                    onClick = { onStatusUpdate(BorrowStatus.RENEWED) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    text = "逾期",
                    icon = Icons.Default.Warning,
                    onClick = { onStatusUpdate(BorrowStatus.OVERDUE) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                )
            }
            BorrowStatus.OVERDUE -> {
                QuickActionButton(
                    text = "归还",
                    icon = Icons.Default.CheckCircle,
                    onClick = { onStatusUpdate(BorrowStatus.RETURNED) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    text = "续借",
                    icon = Icons.Default.Refresh,
                    onClick = { onStatusUpdate(BorrowStatus.RENEWED) },
                    modifier = Modifier.weight(1f)
                )
            }
            BorrowStatus.RENEWED -> {
                QuickActionButton(
                    text = "归还",
                    icon = Icons.Default.CheckCircle,
                    onClick = { onStatusUpdate(BorrowStatus.RETURNED) },
                    modifier = Modifier.weight(1f)
                )
            }
            BorrowStatus.RETURNED -> {
                QuickActionButton(
                    text = "重新借出",
                    icon = Icons.Default.Refresh,
                    onClick = { onStatusUpdate(BorrowStatus.BORROWED) },
                    modifier = Modifier.weight(1f)
                )
            }
            BorrowStatus.LOST -> {
                QuickActionButton(
                    text = "找回",
                    icon = Icons.Default.CheckCircle,
                    onClick = { onStatusUpdate(BorrowStatus.RETURNED) },
                    modifier = Modifier.weight(1f)
                )
            }
            BorrowStatus.DAMAGED -> {
                QuickActionButton(
                    text = "修复完成",
                    icon = Icons.Default.CheckCircle,
                    onClick = { onStatusUpdate(BorrowStatus.RETURNED) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors()
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        colors = colors,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium
        )
    }
}
