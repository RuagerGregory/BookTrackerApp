package com.code.book.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.code.book.data.model.BorrowStatus
import com.code.book.ui.theme.*

@Composable
fun StatusChip(
    status: BorrowStatus,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, contentColor, icon) = when (status) {
        BorrowStatus.BORROWED -> Triple(
            BorrowedColor.copy(alpha = 0.1f),
            BorrowedColor,
            Icons.Default.Book
        )
        BorrowStatus.RETURNED -> Triple(
            Success.copy(alpha = 0.1f),
            Success,
            Icons.Default.CheckCircle
        )
        BorrowStatus.OVERDUE -> Triple(
            OverdueColor.copy(alpha = 0.1f),
            OverdueColor,
            Icons.Default.Warning
        )
        BorrowStatus.RENEWED -> Triple(
            RenewedColor.copy(alpha = 0.1f),
            RenewedColor,
            Icons.Default.Refresh
        )
        BorrowStatus.LOST -> Triple(
            LostColor.copy(alpha = 0.1f),
            LostColor,
            Icons.Default.Error
        )
        BorrowStatus.DAMAGED -> Triple(
            DamagedColor.copy(alpha = 0.1f),
            DamagedColor,
            Icons.Default.BrokenImage
        )
    }
    
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = status.displayName,
                modifier = Modifier.size(16.dp),
                tint = contentColor
            )
            Text(
                text = status.displayName,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor
            )
        }
    }
}

@Composable
fun UserRoleChip(
    isAdmin: Boolean,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, contentColor, text, icon) = if (isAdmin) {
        Quadruple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            "管理员",
            Icons.Default.AdminPanelSettings
        )
    } else {
        Quadruple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            "用户",
            Icons.Default.Person
        )
    }
    
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                modifier = Modifier.size(16.dp),
                tint = contentColor
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor
            )
        }
    }
}

@Composable
fun CategoryChip(
    category: String,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        onClick = onClick,
        label = {
            Text(
                text = category,
                style = MaterialTheme.typography.labelMedium
            )
        },
        selected = isSelected,
        modifier = modifier
    )
}

// 辅助数据类
private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
