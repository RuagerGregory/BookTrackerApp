package com.code.book.data.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Entity(
    tableName = "borrow_records",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Book::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["userId"]),
        Index(value = ["bookId"]),
        Index(value = ["status"])
    ]
)
data class BorrowRecord(
    @PrimaryKey
    val id: String,
    val userId: String,
    val bookId: String,
    val borrowDate: LocalDateTime,
    val dueDate: LocalDateTime,
    val returnDate: LocalDateTime? = null,
    val status: BorrowStatus,
    val notes: String? = null,
    val renewalCount: Int = 0,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

enum class BorrowStatus(val displayName: String) {
    BORROWED("已借出"),
    RETURNED("已归还"),
    OVERDUE("逾期"),
    RENEWED("已续借"),
    LOST("丢失"),
    DAMAGED("损坏")
}

data class BorrowRecordWithDetails(
    @Embedded val borrowRecord: BorrowRecord,
    @Embedded(prefix = "user_") val user: User,
    @Embedded(prefix = "book_") val book: Book
)
