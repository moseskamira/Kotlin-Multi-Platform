package com.plcoding.bookpedia.features.books.presentation.book_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plcoding.bookpedia.features.books.data.network.AppNetworkResponse
import com.plcoding.bookpedia.features.books.domain.models.Book
import com.plcoding.bookpedia.features.books.domain.repositories.BookRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class BookListViewModel(
    private val bookRepository: BookRepository
) : ViewModel() {
    private var cachedBooks = emptyList<Book>()
    private val _favoriteBooks = MutableStateFlow<List<Book>>(emptyList())
    val favoriteBooks = _favoriteBooks.asStateFlow()
    private val _uiState = MutableStateFlow<BooksListState>(BooksListState.GetBooksInitial)
    val uiState = _uiState.asStateFlow()
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _searchQuery = MutableStateFlow("Kotlin")
    val searchQuery = _searchQuery.asStateFlow()
    private val _selectedTabIndex = MutableStateFlow(0)
    val selectedTabIndex = _selectedTabIndex.asStateFlow()

    init {
        observeFavoriteBooks()
        observeSearchQuery()
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateTabIndex(index: Int) {
        _selectedTabIndex.value = index
    }

    private fun observeFavoriteBooks() {
        viewModelScope.launch {
            bookRepository.getFavoriteBooks()
                .catch { e ->
                    _errorMessage.value =
                        e.message ?: "Failed to load favorite books"
                }
                .collectLatest {
                    _favoriteBooks.value = it
                }
        }
    }

    @OptIn(FlowPreview::class)
    private fun observeSearchQuery() {
        viewModelScope.launch {
            _searchQuery
                .debounce(500L)
                .distinctUntilChanged()
                .collectLatest { query ->
                    when {
                        query.isBlank() -> {
                            _uiState.value = BooksListState.GetBooksSuccess(books = cachedBooks)
                        }
                        query.length >= 2 -> {
                            searchBooks(query)
                        }

                        else -> {
                            _uiState.value = BooksListState.GetBooksSuccess(books = emptyList())
                        }
                    }
                }
        }
    }

    private suspend fun searchBooks(query: String) {
        _uiState.value = BooksListState.GetBooksLoading
        _errorMessage.value = null
        when (val response = bookRepository.searchBooks(query)) {
            is AppNetworkResponse.Success -> {
                cachedBooks = response.data
                _uiState.value = BooksListState.GetBooksSuccess(books = response.data)
            }

            is AppNetworkResponse.Error -> {
                _uiState.value = BooksListState.GetBooksError(message = response.message)
            }
        }
    }
}
