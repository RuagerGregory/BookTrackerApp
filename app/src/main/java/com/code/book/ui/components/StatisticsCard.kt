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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun StatisticsCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(32.dp),
                tint = iconColor
            )
            
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun StatisticsRow(
    statistics: List<StatisticItem>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        statistics.forEach { statistic ->
            StatisticsCard(
                title = statistic.title,
                value = statistic.value,
                icon = statistic.icon,
                iconColor = statistic.iconColor,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

data class StatisticItem(
    val title: String,
    val value: String,
    val icon: ImageVector,
    val iconColor: Color
)

@Composable
fun BookStatisticsCards(
    totalBooks: Int,
    availableCopies: Int,
    borrowedCopies: Int,
    modifier: Modifier = Modifier
) {
    val statistics = listOf(
        StatisticItem(
            title = "总图书",
            value = totalBooks.toString(),
            icon = Icons.Default.Book,
            iconColor = MaterialTheme.colorScheme.primary
        ),
        StatisticItem(
            title = "可借阅",
            value = availableCopies.toString(),
            icon = Icons.Default.CheckCircle,
            iconColor = Color(0xFF4CAF50)
        ),
        StatisticItem(
            title = "已借出",
            value = borrowedCopies.toString(),
            icon = Icons.Default.Schedule,
            iconColor = Color(0xFFFF9800)
        )
    )
    
    StatisticsRow(
        statistics = statistics,
        modifier = modifier
    )
}

@Composable
fun UserStatisticsCards(
    totalUsers: Int,
    adminCount: Int,
    regularUserCount: Int,
    modifier: Modifier = Modifier
) {
    val statistics = listOf(
        StatisticItem(
            title = "总用户",
            value = totalUsers.toString(),
            icon = Icons.Default.People,
            iconColor = MaterialTheme.colorScheme.primary
        ),
        StatisticItem(
            title = "管理员",
            value = adminCount.toString(),
            icon = Icons.Default.AdminPanelSettings,
            iconColor = Color(0xFF9C27B0)
        ),
        StatisticItem(
            title = "普通用户",
            value = regularUserCount.toString(),
            icon = Icons.Default.Person,
            iconColor = Color(0xFF2196F3)
        )
    )
    
    StatisticsRow(
        statistics = statistics,
        modifier = modifier
    )
}

@Composable
fun BorrowStatisticsCards(
    currentBorrowed: Int,
    overdueCount: Int,
    totalRecords: Int,
    modifier: Modifier = Modifier
) {
    val statistics = listOf(
        StatisticItem(
            title = "当前借阅",
            value = currentBorrowed.toString(),
            icon = Icons.Default.Book,
            iconColor = Color(0xFF2196F3)
        ),
        StatisticItem(
            title = "逾期图书",
            value = overdueCount.toString(),
            icon = Icons.Default.Warning,
            iconColor = Color(0xFFF44336)
        ),
        StatisticItem(
            title = "总记录",
            value = totalRecords.toString(),
            icon = Icons.Default.History,
            iconColor = MaterialTheme.colorScheme.primary
        )
    )
    
    StatisticsRow(
        statistics = statistics,
        modifier = modifier
    )
}
