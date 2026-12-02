package com.plcoding.bookpedia.features.books.presentation.book_detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plcoding.bookpedia.features.books.domain.models.Book
import com.plcoding.bookpedia.features.books.domain.repositories.BookRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BookDetailViewModel(
    private val bookRepository: BookRepository
) : ViewModel() {
    private var bookId: String? = null
    private val _selectedBook = MutableStateFlow<Book?>(null)
    private val _bookToFavorite = MutableStateFlow<Book?>(null)
    private val _uiState = MutableStateFlow<BookDetailsState>(BookDetailsState.Initial)
    private val _isFavorite = MutableStateFlow(false)
    val selectedBook = _selectedBook.asStateFlow()
    val uiState = _uiState.asStateFlow()
    val isFavorite = _isFavorite.asStateFlow()

    fun onSelectBook(book: Book?) {
        bookId = book?.id
        _selectedBook.value = book
        if (book?.description.isNullOrBlank()) {
            fetchBookDescription()
        }
        observeFavoriteStatus()
    }

    fun onFavoriteClick(book: Book) {
        viewModelScope.launch {
            _bookToFavorite.value = book
            val id = bookId ?: return@launch
            if (isFavorite.value) {
                bookRepository.deleteFromFavorites(id)
            } else {
                _bookToFavorite.value?.let { book ->
                    bookRepository.markAsFavorite(book)
                }
            }
        }

    }

    private fun observeFavoriteStatus() {
        val id = bookId ?: return
        bookRepository
            .isBookFavorite(id)
            .onEach { isFavorite ->
                if (bookId == id) {
                    _isFavorite.value = isFavorite
                }
            }
            .launchIn(viewModelScope)
    }

    private fun fetchBookDescription() {
        val id = bookId ?: return
        _uiState.value = BookDetailsState.Loading
        viewModelScope.launch {
            try {
                val description = bookRepository.getBookDescription(id)
                if (bookId == id) {
                    _uiState.value = BookDetailsState.Success(description = description);
                    _selectedBook.update { book ->
                        book?.copy(
                            description = description
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (bookId == id) {
                    _uiState.value = BookDetailsState.Error(message = e.toString())
                }
            }
        }
    }
}
