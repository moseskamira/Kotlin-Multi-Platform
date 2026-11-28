package com.plcoding.bookpedia.features.books.presentation.book_list

import com.plcoding.bookpedia.features.books.domain.models.Book

sealed interface BooksListState {
    data object GetBooksInitial : BooksListState
    data object GetBooksLoading : BooksListState
    data class GetBooksError(val message: String) : BooksListState
    data class GetBooksSuccess(val books: List<Book>) : BooksListState
}