package com.dylan.fernandez_biblioteca_app.presentation.ui.admin.readers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dylan.fernandez_biblioteca_app.domain.model.Reader
import com.dylan.fernandez_biblioteca_app.domain.model.ReaderPayload
import com.dylan.fernandez_biblioteca_app.presentation.ui.admin.AdminScaffold
import com.dylan.fernandez_biblioteca_app.presentation.viewmodel.ReaderAdminViewModel
import com.dylan.fernandez_biblioteca_app.ui.theme.*

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState

@Composable
fun ReaderListScreen(
    viewModel: ReaderAdminViewModel = hiltViewModel()
) {
    val state by viewModel.state

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (state.isLoading && state.readers.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Accent)
                }
            } else if (state.readers.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.PeopleOutline, contentDescription = null, Modifier.size(64.dp), tint = TextFaint)
                    Spacer(Modifier.height(16.dp))
                    Text("No hay lectores registrados", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.readers) { reader ->
                        ReaderItem(
                            reader = reader,
                            onEdit = { viewModel.openForm(reader) },
                            onDelete = { viewModel.deleteReader(reader.id) }
                        )
                    }
                }
            }
        }

        if (viewModel.showFormDialog) {
            ReaderFormDialog(
                reader = viewModel.editingReader,
                onDismiss = { viewModel.closeForm() },
                onSave = { payload ->
                    viewModel.saveReader(viewModel.editingReader?.id, payload)
                    viewModel.closeForm()
                }
            )
        }
    }
}

private fun Modifier.size(dp: androidx.compose.ui.unit.Dp): Modifier = this.width(dp).height(dp)

@Composable
fun ReaderItem(
    reader: Reader,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Surface2),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = reader.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "ID Usuario: ${reader.userId ?: "Sin vincular"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (reader.userId != null) Accent else TextSecondary
                )
                Spacer(Modifier.height(4.dp))
                ReaderInfoRow(Icons.Default.Phone, reader.phone)
                ReaderInfoRow(Icons.Default.Email, reader.email)
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = TextSecondary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Error)
                }
            }
        }
    }
}

@Composable
fun ReaderInfoRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = TextSecondary)
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

@Composable
fun ReaderFormDialog(
    reader: Reader?,
    onDismiss: () -> Unit,
    onSave: (ReaderPayload) -> Unit
) {
    var userId by remember { mutableStateOf(reader?.userId?.toString() ?: "") }
    var fullName by remember { mutableStateOf(reader?.fullName ?: "") }
    var phone by remember { mutableStateOf(reader?.phone ?: "") }
    var email by remember { mutableStateOf(reader?.email ?: "") }
    var available by remember { mutableStateOf(reader?.available ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (reader == null) "Nuevo Lector" else "Editar Lector") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = userId,
                    onValueChange = { userId = it },
                    label = { Text("ID de Usuario *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nombre Completo *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Teléfono") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = available, onCheckedChange = { available = it })
                    Text("Disponible")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val uId = userId.toIntOrNull() // Será null si el campo está vacío
                    if (fullName.isNotEmpty()) {
                        onSave(ReaderPayload(uId, fullName, phone, email, available))
                    }
                },
                enabled = fullName.isNotEmpty()
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
