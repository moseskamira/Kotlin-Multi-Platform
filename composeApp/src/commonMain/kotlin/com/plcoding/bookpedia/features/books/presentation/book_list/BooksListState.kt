package com.plcoding.bookpedia.features.books.presentation.book_list

import com.plcoding.bookpedia.features.books.domain.models.Book

sealed interface BooksListState {
    data object Initial : BooksListState
    data object Loading : BooksListState
    data class Error(val message: String) : BooksListState
    data class Success(val books: List<Book>) : BooksListState
}