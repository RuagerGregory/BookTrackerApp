package com.code.book.data.repository

import com.code.book.data.database.dao.BookDao
import com.code.book.data.model.Book
import com.code.book.data.network.NetworkResult
import com.code.book.data.network.api.GoogleBooksApi
import com.code.book.data.network.mapper.BookMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

interface BookRepository {
    fun getAllBooks(): Flow<List<Book>>
    fun getAvailableBooks(): Flow<List<Book>>
    fun getBooksByCategory(category: String): Flow<List<Book>>
    fun searchBooks(query: String): Flow<List<Book>>
    fun getAllCategories(): Flow<List<String>>
    suspend fun getBookById(bookId: String): Book?
    suspend fun insertBook(book: Book)
    suspend fun updateBook(book: Book)
    suspend fun deleteBook(book: Book)
    suspend fun searchBooksOnline(query: String): Flow<NetworkResult<List<Book>>>
    suspend fun searchBookByIsbn(isbn: String): Flow<NetworkResult<Book?>>
    suspend fun decreaseAvailableCopies(bookId: String): Boolean
    suspend fun increaseAvailableCopies(bookId: String): Boolean
    suspend fun getBookStatistics(): BookStatistics
}

data class BookStatistics(
    val totalBooks: Int,
    val totalCopies: Int,
    val availableCopies: Int,
    val borrowedCopies: Int
)

@Singleton
class BookRepositoryImpl @Inject constructor(
    private val bookDao: BookDao,
    private val googleBooksApi: GoogleBooksApi
) : BookRepository {
    
    override fun getAllBooks(): Flow<List<Book>> = bookDao.getAllBooks()
    
    override fun getAvailableBooks(): Flow<List<Book>> = bookDao.getAvailableBooks()
    
    override fun getBooksByCategory(category: String): Flow<List<Book>> = 
        bookDao.getBooksByCategory(category)
    
    override fun searchBooks(query: String): Flow<List<Book>> = bookDao.searchBooks(query)
    
    override fun getAllCategories(): Flow<List<String>> = bookDao.getAllCategories()
    
    override suspend fun getBookById(bookId: String): Book? = bookDao.getBookById(bookId)
    
    override suspend fun insertBook(book: Book) = bookDao.insertBook(book)
    
    override suspend fun updateBook(book: Book) = bookDao.updateBook(book)
    
    override suspend fun deleteBook(book: Book) = bookDao.deleteBook(book)
    
    override suspend fun searchBooksOnline(query: String): Flow<NetworkResult<List<Book>>> = flow {
        emit(NetworkResult.Loading())
        try {
            val response = googleBooksApi.searchBooks(query)
            if (response.isSuccessful) {
                val responseBody = response.body()
                if (responseBody != null) {
                    val books = responseBody.items?.map { googleBook ->
                        BookMapper.mapGoogleBookToBook(googleBook)
                    } ?: emptyList()
                    emit(NetworkResult.Success(books))
                } else {
                    emit(NetworkResult.Error("响应数据为空"))
                }
            } else {
                emit(NetworkResult.Error("搜索失败: HTTP ${response.code()} - ${response.message()}"))
            }
        } catch (e: java.net.UnknownHostException) {
            emit(NetworkResult.Error("网络连接失败，请检查网络设置", e))
        } catch (e: java.net.SocketTimeoutException) {
            emit(NetworkResult.Error("网络请求超时，请重试", e))
        } catch (e: Exception) {
            emit(NetworkResult.Error("网络错误: ${e.javaClass.simpleName} - ${e.message}", e))
        }
    }
    
    override suspend fun searchBookByIsbn(isbn: String): Flow<NetworkResult<Book?>> = flow {
        emit(NetworkResult.Loading())
        try {
            val response = googleBooksApi.searchBooksByIsbn("isbn:$isbn")
            if (response.isSuccessful) {
                val book = response.body()?.items?.firstOrNull()?.let { googleBook ->
                    BookMapper.mapGoogleBookToBook(googleBook)
                }
                emit(NetworkResult.Success(book))
            } else {
                emit(NetworkResult.Error("ISBN搜索失败: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(NetworkResult.Error("网络错误: ${e.message}", e))
        }
    }
    
    override suspend fun decreaseAvailableCopies(bookId: String): Boolean {
        return bookDao.decreaseAvailableCopies(bookId) > 0
    }
    
    override suspend fun increaseAvailableCopies(bookId: String): Boolean {
        return bookDao.increaseAvailableCopies(bookId) > 0
    }
    
    override suspend fun getBookStatistics(): BookStatistics {
        val totalBooks = bookDao.getBookCount()
        val totalCopies = bookDao.getTotalCopiesCount()
        val availableCopies = bookDao.getAvailableCopiesCount()
        val borrowedCopies = totalCopies - availableCopies

        return BookStatistics(
            totalBooks = totalBooks,
            totalCopies = totalCopies,
            availableCopies = availableCopies,
            borrowedCopies = borrowedCopies
        )
    }
}
