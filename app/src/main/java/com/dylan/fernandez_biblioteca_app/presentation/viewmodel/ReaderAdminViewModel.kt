package com.dylan.fernandez_biblioteca_app.presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dylan.fernandez_biblioteca_app.domain.model.Reader
import com.dylan.fernandez_biblioteca_app.domain.model.ReaderPayload
import com.dylan.fernandez_biblioteca_app.domain.repository.ReaderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReaderAdminState(
    val readers: List<Reader> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class ReaderAdminViewModel @Inject constructor(
    private val repository: ReaderRepository
) : ViewModel() {

    private val _state = mutableStateOf(ReaderAdminState())
    val state: State<ReaderAdminState> = _state

    var showFormDialog by mutableStateOf(false)
        private set

    var editingReader by mutableStateOf<Reader?>(null)
        private set

    fun openForm(reader: Reader? = null) {
        editingReader = reader
        showFormDialog = true
    }

    fun closeForm() {
        showFormDialog = false
        editingReader = null
    }

    init {
        loadReaders()
    }

    fun loadReaders() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            repository.getReaders()
                .onSuccess { (readers, _) ->
                    _state.value = _state.value.copy(readers = readers, isLoading = false)
                }
                .onFailure {
                    _state.value = _state.value.copy(isLoading = false, error = "Error al cargar lectores")
                }
        }
    }

    fun saveReader(id: Int?, payload: ReaderPayload) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val result = if (id == null) {
                repository.createReader(payload)
            } else {
                repository.updateReader(id, payload)
            }

            if (result.isSuccess) {
                _state.value = _state.value.copy(
                    successMessage = "Lector guardado correctamente",
                    isLoading = false
                )
                loadReaders()
            } else {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "No se pudo guardar el lector"
                )
            }
        }
    }

    fun deleteReader(id: Int) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            repository.deleteReader(id)
                .onSuccess {
                    _state.value = _state.value.copy(
                        successMessage = "Lector eliminado",
                        isLoading = false
                    )
                    loadReaders()
                }
                .onFailure {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = "No se pudo eliminar el lector"
                    )
                }
        }
    }

    fun clearMessages() {
        _state.value = _state.value.copy(error = null, successMessage = null)
    }
}
