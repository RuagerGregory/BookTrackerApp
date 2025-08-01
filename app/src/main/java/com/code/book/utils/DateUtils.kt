package com.code.book.utils

import kotlinx.datetime.*
import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    
    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val dateTimeFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    
    fun formatDate(localDate: LocalDate): String {
        return localDate.toString()
    }
    
    fun formatDateTime(localDateTime: LocalDateTime): String {
        return localDateTime.toString().replace("T", " ").substring(0, 16)
    }
    
    fun formatDateTimeForDisplay(localDateTime: LocalDateTime): String {
        return formatDateTime(localDateTime)
    }
    
    fun isOverdue(dueDate: LocalDateTime): Boolean {
        val now = Clock.System.now().toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault())
        return dueDate < now
    }

    fun getDaysUntilDue(dueDate: LocalDateTime): Int {
        val now = Clock.System.now().toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault())
        val nowDate = now.date
        val dueDateOnly = dueDate.date

        return (dueDateOnly.toEpochDays() - nowDate.toEpochDays()).toInt()
    }
    
    fun getDaysOverdue(dueDate: LocalDateTime): Int {
        val daysUntil = getDaysUntilDue(dueDate)
        return if (daysUntil < 0) -daysUntil else 0
    }
    
    fun addDays(localDateTime: LocalDateTime, days: Int): LocalDateTime {
        return localDateTime.date.plus(DatePeriod(days = days)).atTime(localDateTime.time)
    }
    
    fun getCurrentDateTime(): LocalDateTime {
        return Clock.System.now().toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault())
    }

    fun getCurrentDate(): LocalDate {
        return Clock.System.now().toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault()).date
    }
}
