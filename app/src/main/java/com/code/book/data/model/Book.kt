package com.code.book.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

@Entity(tableName = "books")
data class Book(
    @PrimaryKey
    val id: String,
    val title: String,
    val author: String,
    val isbn: String? = null,
    val description: String? = null,
    val category: String,
    val publisher: String? = null,
    val publishedDate: LocalDate? = null,
    val totalCopies: Int,
    val availableCopies: Int,
    val imageUrl: String? = null,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

enum class BookCategory(val displayName: String) {
    FICTION("小说"),
    NON_FICTION("非小说"),
    SCIENCE("科学"),
    TECHNOLOGY("技术"),
    HISTORY("历史"),
    BIOGRAPHY("传记"),
    EDUCATION("教育"),
    CHILDREN("儿童"),
    REFERENCE("参考"),
    OTHER("其他")
}
