package com.dylan.fernandez_biblioteca_app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dylan.fernandez_biblioteca_app.domain.model.Book
import com.dylan.fernandez_biblioteca_app.domain.model.LoanPayload
import com.dylan.fernandez_biblioteca_app.domain.repository.LoanRepository
import com.dylan.fernandez_biblioteca_app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoanCartUiState(
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class LoanCartViewModel @Inject constructor(
    private val loanRepository: LoanRepository,
    private val userRepository: UserRepository,
    private val readerRepository: com.dylan.fernandez_biblioteca_app.domain.repository.ReaderRepository
) : ViewModel() {

    private val _books = MutableStateFlow<List<Book>>(emptyList())
    val books: StateFlow<List<Book>> = _books.asStateFlow()

    // Alias para compatibilidad con HomeScreen/CatalogScreen si usan cartItems
    val cartItems: StateFlow<List<Book>> = _books.asStateFlow()

    private val _state = MutableStateFlow(LoanCartUiState())
    val state: StateFlow<LoanCartUiState> = _state.asStateFlow()

    fun addBook(book: Book) {
        if (_books.value.none { it.id == book.id }) {
            _books.update { it + book }
        }
    }

    fun removeBook(bookId: Int) {
        _books.update { list -> list.filter { it.id != bookId } }
    }

    fun checkout() {
        if (_books.value.isEmpty()) return
        _state.update { it.copy(isSubmitting = true, error = null, isSuccess = false) }

        viewModelScope.launch {
            // 1. Buscamos el perfil de lector asociado al usuario autenticado
            readerRepository.getReaders().onSuccess { (readers, _) ->
                userRepository.getCurrentUser().onSuccess { user ->
                    // El backend espera el ID del perfil de Lector (Reader), no el ID del Usuario (User)
                    val readerProfile = readers.find { it.userId == user.id }

                    if (readerProfile == null) {
                        _state.update { it.copy(isSubmitting = false, error = "No tienes un perfil de lector. Contacta al administrador.") }
                        return@onSuccess
                    }

                    // 2. Creamos el préstamo usando el ID del LECTOR
                    val loanPayload = LoanPayload(
                        readerId = readerProfile.id,
                        returnDate = null,
                        status = "PENDING"
                    )

                    loanRepository.createLoan(loanPayload)
                        .onSuccess { loan ->
                            // 3. Creamos un detalle para cada libro en el carrito
                            var allDetailsSuccess = true
                            _books.value.forEach { book ->
                                val detailPayload = com.dylan.fernandez_biblioteca_app.domain.model.LoanDetailPayload(
                                    loanId = loan.id,
                                    bookId = book.id,
                                    deliveryDate = null,
                                    observation = "Préstamo solicitado desde la app móvil"
                                )
                                loanRepository.createLoanDetail(detailPayload).onFailure {
                                    allDetailsSuccess = false
                                }
                            }

                            if (allDetailsSuccess) {
                                _books.value = emptyList()
                                _state.update { it.copy(isSubmitting = false, isSuccess = true) }
                            } else {
                                _state.update { it.copy(isSubmitting = false, error = "El préstamo se creó pero algunos libros no pudieron procesarse") }
                            }
                        }
                        .onFailure { error ->
                            _state.update { it.copy(isSubmitting = false, error = error.message ?: "Error al crear el préstamo") }
                        }
                }.onFailure {
                    _state.update { it.copy(isSubmitting = false, error = "No se pudo identificar al usuario") }
                }
            }.onFailure {
                _state.update { it.copy(isSubmitting = false, error = "Error al verificar perfil de lector") }
            }
        }
    }

    fun clearState() {
        _state.update { LoanCartUiState() }
    }
}