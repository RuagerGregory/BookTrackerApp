package com.code.book.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code.book.data.model.BorrowRecord
import com.code.book.data.model.BorrowRecordWithDetails
import com.code.book.data.model.BorrowStatus
import com.code.book.data.repository.BookRepository
import com.code.book.data.repository.BorrowRepository
import com.code.book.data.repository.BorrowStatistics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import java.util.UUID
import javax.inject.Inject

data class BorrowUiState(
    val borrowRecords: List<BorrowRecordWithDetails> = emptyList(),
    val currentBorrowedBooks: List<BorrowRecordWithDetails> = emptyList(),
    val overdueBooks: List<BorrowRecordWithDetails> = emptyList(),
    val selectedStatus: BorrowStatus? = null,
    val selectedUserId: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val statistics: BorrowStatistics? = null,
    val currentRecord: BorrowRecordWithDetails? = null,
    val isLoadingRecord: Boolean = false
)

@HiltViewModel
class BorrowViewModel @Inject constructor(
    private val borrowRepository: BorrowRepository,
    private val bookRepository: BookRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(BorrowUiState())
    val uiState: StateFlow<BorrowUiState> = _uiState.asStateFlow()
    
    private val _selectedStatus = MutableStateFlow<BorrowStatus?>(null)
    private val _selectedUserId = MutableStateFlow<String?>(null)
    
    init {
        loadBorrowRecords()
        loadCurrentBorrowedBooks()
        loadOverdueBooks()
        loadStatistics()
    }
    
    private fun loadBorrowRecords() {
        viewModelScope.launch {
            combine(
                _selectedStatus,
                _selectedUserId
            ) { status, userId ->
                Pair(status, userId)
            }.flatMapLatest { (status, userId) ->
                when {
                    status != null -> borrowRepository.getBorrowRecordsWithDetailsByStatus(status)
                    userId != null -> borrowRepository.getBorrowRecordsWithDetailsByUser(userId)
                    else -> borrowRepository.getBorrowRecordsWithDetails()
                }
            }.catch { exception ->
                _uiState.update { it.copy(errorMessage = exception.message) }
            }.collect { records ->
                _uiState.update { it.copy(borrowRecords = records, isLoading = false) }
            }
        }
    }
    
    private fun loadCurrentBorrowedBooks() {
        viewModelScope.launch {
            borrowRepository.getBorrowRecordsWithDetailsByStatus(BorrowStatus.BORROWED)
                .catch { exception ->
                    _uiState.update { it.copy(errorMessage = exception.message) }
                }
                .collect { records ->
                    _uiState.update { it.copy(currentBorrowedBooks = records) }
                }
        }
    }
    
    private fun loadOverdueBooks() {
        viewModelScope.launch {
            borrowRepository.getBorrowRecordsWithDetailsByStatus(BorrowStatus.OVERDUE)
                .catch { exception ->
                    _uiState.update { it.copy(errorMessage = exception.message) }
                }
                .collect { records ->
                    _uiState.update { it.copy(overdueBooks = records) }
                }
        }
    }
    
    private fun loadStatistics() {
        viewModelScope.launch {
            try {
                val statistics = borrowRepository.getBorrowStatistics()
                _uiState.update { it.copy(statistics = statistics) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }
    
    fun filterByStatus(status: BorrowStatus?) {
        _selectedStatus.value = status
        _uiState.update { it.copy(selectedStatus = status) }
    }
    
    fun filterByUser(userId: String?) {
        _selectedUserId.value = userId
        _uiState.update { it.copy(selectedUserId = userId) }
    }
    
    fun borrowBook(userId: String, bookId: String, borrowDays: Int = 30) {
        viewModelScope.launch {
            try {
                // 检查图书是否可借
                val success = bookRepository.decreaseAvailableCopies(bookId)
                if (!success) {
                    _uiState.update { it.copy(errorMessage = "图书库存不足，无法借阅") }
                    return@launch
                }
                
                val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                val dueDate = now.date.plus(DatePeriod(days = borrowDays)).atTime(LocalTime(23, 59, 59))
                
                val borrowRecord = BorrowRecord(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    bookId = bookId,
                    borrowDate = now,
                    dueDate = dueDate,
                    status = BorrowStatus.BORROWED,
                    createdAt = now,
                    updatedAt = now
                )
                
                borrowRepository.insertBorrowRecord(borrowRecord)
                loadStatistics()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }
    
    fun returnBook(borrowRecord: BorrowRecord) {
        viewModelScope.launch {
            try {
                val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                val updatedRecord = borrowRecord.copy(
                    returnDate = now,
                    status = BorrowStatus.RETURNED,
                    updatedAt = now
                )
                
                borrowRepository.updateBorrowRecord(updatedRecord)
                bookRepository.increaseAvailableCopies(borrowRecord.bookId)
                loadStatistics()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }
    
    fun renewBook(borrowRecord: BorrowRecord, additionalDays: Int = 30) {
        viewModelScope.launch {
            try {
                val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                val newDueDate = borrowRecord.dueDate.date.plus(DatePeriod(days = additionalDays)).atTime(LocalTime(23, 59, 59))
                
                val updatedRecord = borrowRecord.copy(
                    dueDate = newDueDate,
                    status = BorrowStatus.RENEWED,
                    renewalCount = borrowRecord.renewalCount + 1,
                    updatedAt = now
                )
                
                borrowRepository.updateBorrowRecord(updatedRecord)
                loadStatistics()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }
    
    fun markAsOverdue(borrowRecord: BorrowRecord) {
        viewModelScope.launch {
            try {
                val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                val updatedRecord = borrowRecord.copy(
                    status = BorrowStatus.OVERDUE,
                    updatedAt = now
                )

                borrowRepository.updateBorrowRecord(updatedRecord)
                loadStatistics()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    /**
     * 更新借阅记录状态
     */
    fun updateBorrowStatus(borrowRecord: BorrowRecord, newStatus: BorrowStatus) {
        viewModelScope.launch {
            try {
                val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                val updatedRecord = borrowRecord.copy(
                    status = newStatus,
                    returnDate = if (newStatus == BorrowStatus.RETURNED) now else borrowRecord.returnDate,
                    updatedAt = now
                )

                borrowRepository.updateBorrowRecord(updatedRecord)

                // 如果是归还图书，需要增加可用数量
                if (newStatus == BorrowStatus.RETURNED && borrowRecord.status != BorrowStatus.RETURNED) {
                    bookRepository.increaseAvailableCopies(borrowRecord.bookId)
                }

                loadStatistics()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    /**
     * 标记为已归还
     */
    fun markAsReturned(borrowRecord: BorrowRecord) {
        updateBorrowStatus(borrowRecord, BorrowStatus.RETURNED)
    }

    /**
     * 标记为丢失
     */
    fun markAsLost(borrowRecord: BorrowRecord) {
        updateBorrowStatus(borrowRecord, BorrowStatus.LOST)
    }

    /**
     * 标记为损坏
     */
    fun markAsDamaged(borrowRecord: BorrowRecord) {
        updateBorrowStatus(borrowRecord, BorrowStatus.DAMAGED)
    }

    /**
     * 重新借出（从丢失或损坏状态恢复）
     */
    fun markAsBorrowed(borrowRecord: BorrowRecord) {
        updateBorrowStatus(borrowRecord, BorrowStatus.BORROWED)
    }

    fun loadBorrowRecordById(recordId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingRecord = true) }
            try {
                val record = borrowRepository.getBorrowRecordWithDetailsById(recordId)
                _uiState.update {
                    it.copy(
                        currentRecord = record,
                        isLoadingRecord = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = e.message,
                        isLoadingRecord = false
                    )
                }
            }
        }
    }

    fun createBorrowRecord(
        bookId: String,
        userId: String,
        borrowDays: Int,
        notes: String? = null
    ) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }

                val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                val dueDate = now.date.plus(DatePeriod(days = borrowDays)).atTime(LocalTime(23, 59, 59))

                val borrowRecord = BorrowRecord(
                    id = UUID.randomUUID().toString(),
                    bookId = bookId,
                    userId = userId,
                    borrowDate = now,
                    dueDate = dueDate,
                    returnDate = null,
                    status = BorrowStatus.BORROWED,
                    renewalCount = 0,
                    notes = notes,
                    createdAt = now,
                    updatedAt = now
                )

                borrowRepository.insertBorrowRecord(borrowRecord)

                // 减少图书可用数量
                bookRepository.decreaseAvailableCopies(bookId)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null
                    )
                }

                loadStatistics()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = e.message,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun clearCurrentRecord() {
        _uiState.update { it.copy(currentRecord = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
