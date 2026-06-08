package com.dylan.fernandez_biblioteca_app.presentation.ui.admin.loans

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dylan.fernandez_biblioteca_app.domain.model.Loan
import com.dylan.fernandez_biblioteca_app.presentation.viewmodel.LoanAdminViewModel
import com.dylan.fernandez_biblioteca_app.ui.theme.Error
import com.dylan.fernandez_biblioteca_app.ui.theme.Info
import com.dylan.fernandez_biblioteca_app.ui.theme.Success
import com.dylan.fernandez_biblioteca_app.ui.theme.TextSecondary
import com.dylan.fernandez_biblioteca_app.ui.theme.Warning

@Composable
fun LoanAdminScreen(
    onViewDetail: (Int) -> Unit,
    viewModel: LoanAdminViewModel = hiltViewModel()
) {
    val state = viewModel.state.value

    if (state.isLoading && state.loans.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.loans) { loan ->
                LoanAdminItem(
                    loan = loan,
                    onViewDetail = { onViewDetail(loan.id) },
                    onDelete = { viewModel.deleteLoan(loan.id) }
                )
            }
        }
    }
}

@Composable
fun LoanAdminItem(
    loan: Loan,
    onViewDetail: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Préstamo #${loan.id}", style = MaterialTheme.typography.titleMedium)
                Text(text = "Lector ID: ${loan.readerId}", style = MaterialTheme.typography.bodySmall)
                Text(text = "Fecha solicitud: ${loan.loanDate}", style = MaterialTheme.typography.bodySmall)
                Text(
                    text = loan.status.uppercase(),
                    color = when(loan.status.uppercase()) {
                        "RETURNED" -> Success
                        "ACTIVE" -> Info
                        "PENDING" -> Warning
                        "OVERDUE" -> Error
                        else -> TextSecondary
                    },
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Row {
                IconButton(onClick = onViewDetail) {
                    Icon(Icons.Default.Info, contentDescription = "Detalle", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
