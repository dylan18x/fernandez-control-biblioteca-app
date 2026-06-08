package com.dylan.fernandez_biblioteca_app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dylan.fernandez_biblioteca_app.domain.model.Book
import com.dylan.fernandez_biblioteca_app.domain.model.BookFilters
import com.dylan.fernandez_biblioteca_app.domain.model.CategoryBook
import com.dylan.fernandez_biblioteca_app.domain.repository.BookRepository
import com.dylan.fernandez_biblioteca_app.domain.repository.CategoryBookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CatalogUiState(
    val books: List<Book> = emptyList(),
    val categories: List<CategoryBook> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedCategoryId: Int? = null,
    val currentPage: Int = 1,
    val hasMorePages: Boolean = true
)

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val categoryRepository: CategoryBookRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CatalogUiState())
    val state: StateFlow<CatalogUiState> = _state.asStateFlow()

    private var searchJob: Job? = null
    private var loadJob: Job? = null

    init {
        loadCategories()
        loadBooks(reset = true)
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getCategories().onSuccess { cats ->
                _state.update { it.copy(categories = cats) }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _state.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(500) // Espera a que el usuario deje de escribir
            loadBooks(reset = true)
        }
    }

    fun onCategorySelect(categoryId: Int?) {
        _state.update { it.copy(selectedCategoryId = categoryId) }
        loadBooks(reset = true)
    }

    fun loadBooks(reset: Boolean = false) {
        // Si ya está cargando y no es un reset, ignoramos
        if (!reset && (_state.value.isLoading || _state.value.isLoadingMore || !_state.value.hasMorePages)) return

        // Si es un reset (nueva búsqueda o categoría), cancelamos lo que esté en curso
        if (reset) {
            loadJob?.cancel()
        }

        val pageToLoad = if (reset) 1 else _state.value.currentPage + 1

        _state.update { 
            if (reset) it.copy(isLoading = true, books = emptyList(), currentPage = 1, hasMorePages = true)
            else it.copy(isLoadingMore = true)
        }

        loadJob = viewModelScope.launch {
            val filters = BookFilters(
                search = _state.value.searchQuery.takeIf { it.isNotBlank() },
                categoryId = _state.value.selectedCategoryId,
                page = pageToLoad
            )

            bookRepository.getBooks(filters).onSuccess { (newBooks, _) ->
                _state.update { 
                    it.copy(
                        books = if (reset) newBooks else it.books + newBooks,
                        isLoading = false,
                        isLoadingMore = false,
                        currentPage = pageToLoad,
                        hasMorePages = newBooks.isNotEmpty()
                    )
                }
            }.onFailure { error ->
                _state.update { it.copy(isLoading = false, isLoadingMore = false, error = error.message) }
            }
        }
    }

    fun refresh() = loadBooks(reset = true)
}
