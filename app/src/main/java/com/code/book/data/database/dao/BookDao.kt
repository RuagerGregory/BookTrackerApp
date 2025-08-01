package com.code.book.data.database.dao

import androidx.room.*
import com.code.book.data.model.Book
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    
    @Query("SELECT * FROM books ORDER BY title ASC")
    fun getAllBooks(): Flow<List<Book>>
    
    @Query("SELECT * FROM books WHERE id = :bookId")
    suspend fun getBookById(bookId: String): Book?
    
    @Query("SELECT * FROM books WHERE isbn = :isbn")
    suspend fun getBookByIsbn(isbn: String): Book?
    
    @Query("SELECT * FROM books WHERE availableCopies > 0 ORDER BY title ASC")
    fun getAvailableBooks(): Flow<List<Book>>
    
    @Query("SELECT * FROM books WHERE category = :category ORDER BY title ASC")
    fun getBooksByCategory(category: String): Flow<List<Book>>
    
    @Query("""
        SELECT * FROM books 
        WHERE title LIKE '%' || :query || '%' 
        OR author LIKE '%' || :query || '%' 
        OR isbn LIKE '%' || :query || '%'
        ORDER BY title ASC
    """)
    fun searchBooks(query: String): Flow<List<Book>>
    
    @Query("SELECT DISTINCT category FROM books ORDER BY category ASC")
    fun getAllCategories(): Flow<List<String>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: Book)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(books: List<Book>)
    
    @Update
    suspend fun updateBook(book: Book)
    
    @Delete
    suspend fun deleteBook(book: Book)
    
    @Query("DELETE FROM books WHERE id = :bookId")
    suspend fun deleteBookById(bookId: String)
    
    @Query("UPDATE books SET availableCopies = availableCopies - 1 WHERE id = :bookId AND availableCopies > 0")
    suspend fun decreaseAvailableCopies(bookId: String): Int
    
    @Query("UPDATE books SET availableCopies = availableCopies + 1 WHERE id = :bookId")
    suspend fun increaseAvailableCopies(bookId: String): Int
    
    @Query("SELECT COUNT(*) FROM books")
    suspend fun getBookCount(): Int
    
    @Query("SELECT COALESCE(SUM(totalCopies), 0) FROM books")
    suspend fun getTotalCopiesCount(): Int

    @Query("SELECT COALESCE(SUM(availableCopies), 0) FROM books")
    suspend fun getAvailableCopiesCount(): Int
}
