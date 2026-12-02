package com.plcoding.bookpedia.features.books.presentation.book_list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.plcoding.bookpedia.features.books.domain.models.Book
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BookListScreenRoot(
    viewModel: BookListViewModel = koinViewModel(),
    onBookClick: (Book) -> Unit
) {
    val favoriteBooks by viewModel.favoriteBooks.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedTabIndex by viewModel.selectedTabIndex.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isLoading = uiState is BooksListState.Loading
    val books = when (val state = uiState) {
        is BooksListState.Success -> state.books
        else -> emptyList()
    }
    val errorMessage = when (val state = uiState) {
        is BooksListState.Error -> state.message
        else -> null
    }
    BookListScreen(
        books = books,
        favoriteBooks = favoriteBooks,
        isLoading = isLoading,
        errorMessage = errorMessage,
        searchQuery = searchQuery,
        selectedTabIndex = selectedTabIndex,
        onBookClicked = onBookClick,
        onSearch = viewModel::updateSearchQuery,
        onTabChanged = viewModel::updateTabIndex
    )
}