package com.code.book.data.database

import androidx.room.TypeConverter
import com.code.book.data.model.BorrowStatus
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

class Converters {

    @TypeConverter
    fun fromLocalDateTime(value: LocalDateTime?): String? {
        return value?.toString()
    }

    @TypeConverter
    fun toLocalDateTime(value: String?): LocalDateTime? {
        return value?.let { LocalDateTime.parse(it) }
    }

    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? {
        return value?.toString()
    }

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? {
        return value?.let { LocalDate.parse(it) }
    }

    @TypeConverter
    fun fromBorrowStatus(value: BorrowStatus?): String? {
        return value?.name
    }

    @TypeConverter
    fun toBorrowStatus(value: String?): BorrowStatus? {
        return value?.let { BorrowStatus.valueOf(it) }
    }
}
