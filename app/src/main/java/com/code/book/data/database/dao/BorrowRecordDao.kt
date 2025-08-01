package com.code.book.data.database.dao

import androidx.room.*
import com.code.book.data.model.BorrowRecord
import com.code.book.data.model.BorrowRecordWithDetails
import com.code.book.data.model.BorrowStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface BorrowRecordDao {
    
    @Query("SELECT * FROM borrow_records ORDER BY borrowDate DESC")
    fun getAllBorrowRecords(): Flow<List<BorrowRecord>>
    
    @Query("SELECT * FROM borrow_records WHERE id = :recordId")
    suspend fun getBorrowRecordById(recordId: String): BorrowRecord?
    
    @Query("SELECT * FROM borrow_records WHERE userId = :userId ORDER BY borrowDate DESC")
    fun getBorrowRecordsByUser(userId: String): Flow<List<BorrowRecord>>
    
    @Query("SELECT * FROM borrow_records WHERE bookId = :bookId ORDER BY borrowDate DESC")
    fun getBorrowRecordsByBook(bookId: String): Flow<List<BorrowRecord>>
    
    @Query("SELECT * FROM borrow_records WHERE status = :status ORDER BY borrowDate DESC")
    fun getBorrowRecordsByStatus(status: BorrowStatus): Flow<List<BorrowRecord>>
    
    @Query("SELECT * FROM borrow_records WHERE status = 'BORROWED' ORDER BY dueDate ASC")
    fun getCurrentBorrowedBooks(): Flow<List<BorrowRecord>>
    
    @Query("SELECT * FROM borrow_records WHERE status = 'OVERDUE' ORDER BY dueDate ASC")
    fun getOverdueBooks(): Flow<List<BorrowRecord>>
    
    @Transaction
    @Query("""
        SELECT br.*,
               u.id as user_id, u.name as user_name, u.email as user_email,
               u.phoneNumber as user_phoneNumber, u.isAdmin as user_isAdmin,
               u.createdAt as user_createdAt, u.updatedAt as user_updatedAt,
               b.id as book_id, b.title as book_title, b.author as book_author,
               b.isbn as book_isbn, b.description as book_description, b.category as book_category,
               b.publisher as book_publisher, b.publishedDate as book_publishedDate,
               b.totalCopies as book_totalCopies, b.availableCopies as book_availableCopies,
               b.imageUrl as book_imageUrl, b.createdAt as book_createdAt, b.updatedAt as book_updatedAt
        FROM borrow_records br
        INNER JOIN users u ON br.userId = u.id
        INNER JOIN books b ON br.bookId = b.id
        ORDER BY br.borrowDate DESC
    """)
    fun getBorrowRecordsWithDetails(): Flow<List<BorrowRecordWithDetails>>
    
    @Transaction
    @Query("""
        SELECT br.*,
               u.id as user_id, u.name as user_name, u.email as user_email,
               u.phoneNumber as user_phoneNumber, u.isAdmin as user_isAdmin,
               u.createdAt as user_createdAt, u.updatedAt as user_updatedAt,
               b.id as book_id, b.title as book_title, b.author as book_author,
               b.isbn as book_isbn, b.description as book_description, b.category as book_category,
               b.publisher as book_publisher, b.publishedDate as book_publishedDate,
               b.totalCopies as book_totalCopies, b.availableCopies as book_availableCopies,
               b.imageUrl as book_imageUrl, b.createdAt as book_createdAt, b.updatedAt as book_updatedAt
        FROM borrow_records br
        INNER JOIN users u ON br.userId = u.id
        INNER JOIN books b ON br.bookId = b.id
        WHERE br.userId = :userId
        ORDER BY br.borrowDate DESC
    """)
    fun getBorrowRecordsWithDetailsByUser(userId: String): Flow<List<BorrowRecordWithDetails>>
    
    @Transaction
    @Query("""
        SELECT br.*,
               u.id as user_id, u.name as user_name, u.email as user_email,
               u.phoneNumber as user_phoneNumber, u.isAdmin as user_isAdmin,
               u.createdAt as user_createdAt, u.updatedAt as user_updatedAt,
               b.id as book_id, b.title as book_title, b.author as book_author,
               b.isbn as book_isbn, b.description as book_description, b.category as book_category,
               b.publisher as book_publisher, b.publishedDate as book_publishedDate,
               b.totalCopies as book_totalCopies, b.availableCopies as book_availableCopies,
               b.imageUrl as book_imageUrl, b.createdAt as book_createdAt, b.updatedAt as book_updatedAt
        FROM borrow_records br
        INNER JOIN users u ON br.userId = u.id
        INNER JOIN books b ON br.bookId = b.id
        WHERE br.status = :status
        ORDER BY br.borrowDate DESC
    """)
    fun getBorrowRecordsWithDetailsByStatus(status: BorrowStatus): Flow<List<BorrowRecordWithDetails>>

    @Transaction
    @Query("""
        SELECT br.*,
               u.id as user_id, u.name as user_name, u.email as user_email,
               u.phoneNumber as user_phoneNumber, u.isAdmin as user_isAdmin,
               u.createdAt as user_createdAt, u.updatedAt as user_updatedAt,
               b.id as book_id, b.title as book_title, b.author as book_author,
               b.isbn as book_isbn, b.description as book_description, b.category as book_category,
               b.publisher as book_publisher, b.publishedDate as book_publishedDate,
               b.totalCopies as book_totalCopies, b.availableCopies as book_availableCopies,
               b.imageUrl as book_imageUrl, b.createdAt as book_createdAt, b.updatedAt as book_updatedAt
        FROM borrow_records br
        INNER JOIN users u ON br.userId = u.id
        INNER JOIN books b ON br.bookId = b.id
        WHERE br.id = :recordId
    """)
    suspend fun getBorrowRecordWithDetailsById(recordId: String): BorrowRecordWithDetails?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBorrowRecord(borrowRecord: BorrowRecord)
    
    @Update
    suspend fun updateBorrowRecord(borrowRecord: BorrowRecord)
    
    @Delete
    suspend fun deleteBorrowRecord(borrowRecord: BorrowRecord)
    
    @Query("DELETE FROM borrow_records WHERE id = :recordId")
    suspend fun deleteBorrowRecordById(recordId: String)
    
    @Query("SELECT COUNT(*) FROM borrow_records WHERE status = 'BORROWED'")
    suspend fun getCurrentBorrowedCount(): Int
    
    @Query("SELECT COUNT(*) FROM borrow_records WHERE status = 'OVERDUE'")
    suspend fun getOverdueCount(): Int
    
    @Query("SELECT COUNT(*) FROM borrow_records WHERE userId = :userId AND status = 'BORROWED'")
    suspend fun getUserCurrentBorrowedCount(userId: String): Int
}
