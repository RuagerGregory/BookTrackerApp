package com.code.book.data.database

import com.code.book.data.model.BorrowStatus
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.junit.Test
import org.junit.Assert.*

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun `LocalDateTime conversion should work correctly`() {
        val dateTime = LocalDateTime(2023, 1, 1, 12, 30, 45)
        val string = converters.fromLocalDateTime(dateTime)
        val convertedBack = converters.toLocalDateTime(string)
        
        assertEquals(dateTime, convertedBack)
    }

    @Test
    fun `LocalDate conversion should work correctly`() {
        val date = LocalDate(2023, 1, 1)
        val string = converters.fromLocalDate(date)
        val convertedBack = converters.toLocalDate(string)
        
        assertEquals(date, convertedBack)
    }

    @Test
    fun `BorrowStatus conversion should work correctly`() {
        val status = BorrowStatus.BORROWED
        val string = converters.fromBorrowStatus(status)
        val convertedBack = converters.toBorrowStatus(string)
        
        assertEquals(status, convertedBack)
        assertEquals("BORROWED", string)
    }

    @Test
    fun `null values should be handled correctly`() {
        assertNull(converters.fromLocalDateTime(null))
        assertNull(converters.toLocalDateTime(null))
        assertNull(converters.fromLocalDate(null))
        assertNull(converters.toLocalDate(null))
        assertNull(converters.fromBorrowStatus(null))
        assertNull(converters.toBorrowStatus(null))
    }
}
