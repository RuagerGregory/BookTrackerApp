package com.code.book.data.repository

import com.code.book.data.database.dao.BorrowRecordDao
import com.code.book.data.model.BorrowRecord
import com.code.book.data.model.BorrowRecordWithDetails
import com.code.book.data.model.BorrowStatus
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface BorrowRepository {
    fun getAllBorrowRecords(): Flow<List<BorrowRecord>>
    fun getBorrowRecordsByUser(userId: String): Flow<List<BorrowRecord>>
    fun getBorrowRecordsByBook(bookId: String): Flow<List<BorrowRecord>>
    fun getBorrowRecordsByStatus(status: BorrowStatus): Flow<List<BorrowRecord>>
    fun getCurrentBorrowedBooks(): Flow<List<BorrowRecord>>
    fun getOverdueBooks(): Flow<List<BorrowRecord>>
    fun getBorrowRecordsWithDetails(): Flow<List<BorrowRecordWithDetails>>
    fun getBorrowRecordsWithDetailsByUser(userId: String): Flow<List<BorrowRecordWithDetails>>
    fun getBorrowRecordsWithDetailsByStatus(status: BorrowStatus): Flow<List<BorrowRecordWithDetails>>
    suspend fun getBorrowRecordById(recordId: String): BorrowRecord?
    suspend fun getBorrowRecordWithDetailsById(recordId: String): BorrowRecordWithDetails?
    suspend fun insertBorrowRecord(borrowRecord: BorrowRecord)
    suspend fun updateBorrowRecord(borrowRecord: BorrowRecord)
    suspend fun deleteBorrowRecord(borrowRecord: BorrowRecord)
    suspend fun getBorrowStatistics(): BorrowStatistics
    suspend fun getUserCurrentBorrowedCount(userId: String): Int
}

data class BorrowStatistics(
    val currentBorrowedCount: Int,
    val overdueCount: Int,
    val totalBorrowRecords: Int
)

@Singleton
class BorrowRepositoryImpl @Inject constructor(
    private val borrowRecordDao: BorrowRecordDao
) : BorrowRepository {
    
    override fun getAllBorrowRecords(): Flow<List<BorrowRecord>> = 
        borrowRecordDao.getAllBorrowRecords()
    
    override fun getBorrowRecordsByUser(userId: String): Flow<List<BorrowRecord>> = 
        borrowRecordDao.getBorrowRecordsByUser(userId)
    
    override fun getBorrowRecordsByBook(bookId: String): Flow<List<BorrowRecord>> = 
        borrowRecordDao.getBorrowRecordsByBook(bookId)
    
    override fun getBorrowRecordsByStatus(status: BorrowStatus): Flow<List<BorrowRecord>> = 
        borrowRecordDao.getBorrowRecordsByStatus(status)
    
    override fun getCurrentBorrowedBooks(): Flow<List<BorrowRecord>> = 
        borrowRecordDao.getCurrentBorrowedBooks()
    
    override fun getOverdueBooks(): Flow<List<BorrowRecord>> = 
        borrowRecordDao.getOverdueBooks()
    
    override fun getBorrowRecordsWithDetails(): Flow<List<BorrowRecordWithDetails>> = 
        borrowRecordDao.getBorrowRecordsWithDetails()
    
    override fun getBorrowRecordsWithDetailsByUser(userId: String): Flow<List<BorrowRecordWithDetails>> = 
        borrowRecordDao.getBorrowRecordsWithDetailsByUser(userId)
    
    override fun getBorrowRecordsWithDetailsByStatus(status: BorrowStatus): Flow<List<BorrowRecordWithDetails>> = 
        borrowRecordDao.getBorrowRecordsWithDetailsByStatus(status)
    
    override suspend fun getBorrowRecordById(recordId: String): BorrowRecord? =
        borrowRecordDao.getBorrowRecordById(recordId)

    override suspend fun getBorrowRecordWithDetailsById(recordId: String): BorrowRecordWithDetails? =
        borrowRecordDao.getBorrowRecordWithDetailsById(recordId)

    override suspend fun insertBorrowRecord(borrowRecord: BorrowRecord) =
        borrowRecordDao.insertBorrowRecord(borrowRecord)
    
    override suspend fun updateBorrowRecord(borrowRecord: BorrowRecord) = 
        borrowRecordDao.updateBorrowRecord(borrowRecord)
    
    override suspend fun deleteBorrowRecord(borrowRecord: BorrowRecord) = 
        borrowRecordDao.deleteBorrowRecord(borrowRecord)
    
    override suspend fun getBorrowStatistics(): BorrowStatistics {
        val currentBorrowedCount = borrowRecordDao.getCurrentBorrowedCount()
        val overdueCount = borrowRecordDao.getOverdueCount()
        val totalBorrowRecords = currentBorrowedCount + overdueCount // 简化统计
        
        return BorrowStatistics(
            currentBorrowedCount = currentBorrowedCount,
            overdueCount = overdueCount,
            totalBorrowRecords = totalBorrowRecords
        )
    }
    
    override suspend fun getUserCurrentBorrowedCount(userId: String): Int = 
        borrowRecordDao.getUserCurrentBorrowedCount(userId)
}
