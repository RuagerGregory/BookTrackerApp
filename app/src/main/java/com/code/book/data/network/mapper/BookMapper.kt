package com.code.book.data.network.mapper

import com.code.book.data.model.Book
import com.code.book.data.network.model.GoogleBookItem
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.util.UUID

object BookMapper {
    
    fun mapGoogleBookToBook(googleBook: GoogleBookItem, totalCopies: Int = 1): Book {
        val volumeInfo = googleBook.volumeInfo
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        
        return Book(
            id = UUID.randomUUID().toString(),
            title = volumeInfo.title,
            author = volumeInfo.authors?.joinToString(", ") ?: "未知作者",
            isbn = extractIsbn(volumeInfo.industryIdentifiers),
            description = volumeInfo.description,
            category = volumeInfo.categories?.firstOrNull() ?: "其他",
            publisher = volumeInfo.publisher,
            publishedDate = parsePublishedDate(volumeInfo.publishedDate),
            totalCopies = totalCopies,
            availableCopies = totalCopies,
            imageUrl = volumeInfo.imageLinks?.thumbnail?.replace("http://", "https://"),
            createdAt = now,
            updatedAt = now
        )
    }
    
    private fun extractIsbn(identifiers: List<com.code.book.data.network.model.IndustryIdentifier>?): String? {
        return identifiers?.find { 
            it.type == "ISBN_13" || it.type == "ISBN_10" 
        }?.identifier
    }
    
    private fun parsePublishedDate(dateString: String?): LocalDate? {
        if (dateString.isNullOrBlank()) return null
        
        return try {
            when {
                dateString.length == 4 -> LocalDate.parse("$dateString-01-01")
                dateString.length == 7 -> LocalDate.parse("$dateString-01")
                dateString.length >= 10 -> LocalDate.parse(dateString.substring(0, 10))
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }
}
