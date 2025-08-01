package com.code.book.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.code.book.data.model.Book
import com.code.book.data.network.NetworkResult
import com.code.book.data.repository.BookRepository
import com.code.book.data.repository.BookStatistics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BookUiState(
    val books: List<Book> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val onlineSearchResults: List<Book> = emptyList(),
    val isOnlineSearching: Boolean = false,
    val statistics: BookStatistics? = null,
    val currentBook: Book? = null,
    val isLoadingBook: Boolean = false
)

@HiltViewModel
class BookViewModel @Inject constructor(
    private val bookRepository: BookRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(BookUiState())
    val uiState: StateFlow<BookUiState> = _uiState.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<String?>(null)
    
    init {
        loadBooks()
        loadCategories()
        loadStatistics()
    }
    
    private fun loadBooks() {
        viewModelScope.launch {
            combine(
                _searchQuery,
                _selectedCategory
            ) { query, category ->
                Pair(query, category)
            }.flatMapLatest { (query, category) ->
                when {
                    query.isNotBlank() -> bookRepository.searchBooks(query)
                    category != null -> bookRepository.getBooksByCategory(category)
                    else -> bookRepository.getAllBooks()
                }
            }.catch { exception ->
                _uiState.update { it.copy(errorMessage = exception.message) }
            }.collect { books ->
                _uiState.update { it.copy(books = books, isLoading = false) }
            }
        }
    }
    
    private fun loadCategories() {
        viewModelScope.launch {
            bookRepository.getAllCategories()
                .catch { exception ->
                    _uiState.update { it.copy(errorMessage = exception.message) }
                }
                .collect { categories ->
                    _uiState.update { it.copy(categories = categories) }
                }
        }
    }
    
    private fun loadStatistics() {
        viewModelScope.launch {
            try {
                val statistics = bookRepository.getBookStatistics()
                _uiState.update { it.copy(statistics = statistics) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }
    
    fun searchBooks(query: String) {
        _searchQuery.value = query
        _uiState.update { it.copy(searchQuery = query) }
    }
    
    fun selectCategory(category: String?) {
        _selectedCategory.value = category
        _uiState.update { it.copy(selectedCategory = category) }
    }
    
    fun searchBooksOnline(query: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isOnlineSearching = true, errorMessage = null) }

            try {
                bookRepository.searchBooksOnline(query)
                    .collect { result ->
                        when (result) {
                            is NetworkResult.Loading -> {
                                _uiState.update { it.copy(isOnlineSearching = true) }
                            }
                            is NetworkResult.Success -> {
                                _uiState.update {
                                    it.copy(
                                        onlineSearchResults = result.data,
                                        isOnlineSearching = false,
                                        errorMessage = null
                                    )
                                }
                            }
                            is NetworkResult.Error -> {
                                _uiState.update {
                                    it.copy(
                                        errorMessage = result.message,
                                        isOnlineSearching = false,
                                        onlineSearchResults = emptyList()
                                    )
                                }
                            }
                        }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = "搜索异常: ${e.message}",
                        isOnlineSearching = false,
                        onlineSearchResults = emptyList()
                    )
                }
            }
        }
    }
    
    fun addBook(book: Book) {
        viewModelScope.launch {
            try {
                bookRepository.insertBook(book)
                loadStatistics() // 重新加载统计信息
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }
    
    fun updateBook(book: Book) {
        viewModelScope.launch {
            try {
                bookRepository.updateBook(book)
                loadStatistics()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }
    
    fun deleteBook(book: Book) {
        viewModelScope.launch {
            try {
                bookRepository.deleteBook(book)
                loadStatistics()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }
    
    fun loadBookById(bookId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingBook = true) }
            try {
                val book = bookRepository.getBookById(bookId)
                _uiState.update {
                    it.copy(
                        currentBook = book,
                        isLoadingBook = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = e.message,
                        isLoadingBook = false
                    )
                }
            }
        }
    }

    fun clearCurrentBook() {
        _uiState.update { it.copy(currentBook = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearOnlineSearchResults() {
        _uiState.update { it.copy(onlineSearchResults = emptyList()) }
    }
}
