package com.dylan.fernandez_biblioteca_app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dylan.fernandez_biblioteca_app.domain.model.Loan
import com.dylan.fernandez_biblioteca_app.domain.repository.LoanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoanListUiState(
    val loans: List<Loan> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val currentPage: Int = 1,
    val hasMorePages: Boolean = true
)

@HiltViewModel
class LoanListViewModel @Inject constructor(
    private val loanRepository: LoanRepository,
    private val userRepository: com.dylan.fernandez_biblioteca_app.domain.repository.UserRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LoanListUiState())
    val state: StateFlow<LoanListUiState> = _state.asStateFlow()

    init {
        loadMyLoans(reset = true)
    }

    fun onSearchQueryChange(query: String) {
        _state.update { it.copy(searchQuery = query) }
        loadMyLoans(reset = true)
    }

    fun loadMyLoans(reset: Boolean = false) {
        if (_state.value.isLoading || _state.value.isLoadingMore) return
        if (!reset && !_state.value.hasMorePages) return

        val pageToLoad = if (reset) 1 else _state.value.currentPage + 1

        _state.update { 
            if (reset) it.copy(isLoading = true, loans = emptyList(), currentPage = 1, hasMorePages = true)
            else it.copy(isLoadingMore = true)
        }

        viewModelScope.launch {
            userRepository.getCurrentUser().onSuccess { user ->
                val search = _state.value.searchQuery.takeIf { it.isNotBlank() }
                
                loanRepository.getLoans(readerId = user.id, search = search, page = pageToLoad)
                    .onSuccess { (loansList, _) ->
                        _state.update { it.copy(
                            loans = if (reset) loansList else it.loans + loansList,
                            isLoading = false,
                            isLoadingMore = false,
                            currentPage = pageToLoad,
                            hasMorePages = loansList.isNotEmpty()
                        ) }
                    }
                    .onFailure { error ->
                        _state.update { it.copy(isLoading = false, isLoadingMore = false, error = error.message) }
                    }
            }.onFailure { error ->
                _state.update { it.copy(isLoading = false, isLoadingMore = false, error = "Sesión no válida") }
            }
        }
    }

    fun refresh() = loadMyLoans(reset = true)
}
