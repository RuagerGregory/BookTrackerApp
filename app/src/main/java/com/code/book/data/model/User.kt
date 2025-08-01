package com.code.book.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val id: String,
    val name: String,
    val email: String,
    val phoneNumber: String? = null,
    val isAdmin: Boolean = false,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

enum class UserRole {
    ADMIN,
    USER
}
