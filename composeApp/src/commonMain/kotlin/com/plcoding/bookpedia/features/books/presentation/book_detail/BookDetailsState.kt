package com.plcoding.bookpedia.features.books.presentation.book_detail

sealed interface BookDetailsState {
    data object Initial : BookDetailsState
    data object Loading : BookDetailsState
    data class Error(val message: String) : BookDetailsState
    data class Success(val description: String) : BookDetailsState
}