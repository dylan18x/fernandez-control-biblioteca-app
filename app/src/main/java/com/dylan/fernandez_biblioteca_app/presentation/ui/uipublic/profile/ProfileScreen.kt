package com.dylan.fernandez_biblioteca_app.presentation.ui.uipublic.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dylan.fernandez_biblioteca_app.presentation.navigation.Screen
import com.dylan.fernandez_biblioteca_app.presentation.viewmodel.AuthViewModel
import com.dylan.fernandez_biblioteca_app.ui.theme.*

@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    onLogout:      () -> Unit,
    onNavigateToAdmin: () -> Unit,
) {
    val user by authViewModel.currentUser.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        // ── Avatar y nombre ───────────────────────────────────
        Column(
            modifier            = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier         = Modifier
                    .size(80.dp)
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(Accent, AccentLight),
                        ),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                val initial = (user?.firstName ?: user?.username ?: "?").firstOrNull()?.uppercaseChar()?.toString() ?: "?"
                Text(
                    text       = initial,
                    fontSize   = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color      = AccentOnDark,
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text       = if (user != null) "${user?.firstName} ${user?.lastName}".trim().ifEmpty { user?.username ?: "—" } else "—",
                style      = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color      = TextPrimary,
            )
            Text(
                text  = user?.email ?: "—",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Spacer(Modifier.height(8.dp))
            if (user?.isStaff == true) {
                Surface(
                    color  = Accent.copy(alpha = 0.15f),
                    shape  = MaterialTheme.shapes.extraSmall,
                ) {
                    Text(
                        text       = "Personal / Staff",
                        color      = Accent,
                        fontSize   = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier   = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        letterSpacing = 0.8.sp,
                    )
                }
            }
        }

        // ── Info del usuario ──────────────────────────────────
        Surface(
            color    = Surface,
            shape    = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text      = "Información de la cuenta",
                    style     = MaterialTheme.typography.labelSmall,
                    color     = TextSecondary,
                    letterSpacing = 0.8.sp,
                    modifier  = Modifier.padding(bottom = 12.dp),
                )

                val infoList = listOf(
                    "ID de usuario" to (user?.id?.toString() ?: "—"),
                    "Usuario"       to (user?.username ?: "—"),
                    "Email"         to (user?.email ?: "—"),
                    "Rol"           to (if (user?.isStaff == true) "Administrador" else "Lector"),
                )

                infoList.forEachIndexed { i, (label, value) ->
                    Row(
                        modifier              = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text  = label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                        Text(
                            text       = value,
                            style      = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color      = TextPrimary,
                        )
                    }
                    if (i < infoList.size - 1) HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── Botón Panel de Administración (Solo Staff) ────────
        if (user?.isStaff == true) {
            Button(
                onClick  = onNavigateToAdmin,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor = Accent,
                    contentColor   = AccentOnDark
                ),
                shape    = MaterialTheme.shapes.medium,
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Panel de Administración", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
        }

        // ── Botón cerrar sesión ───────────────────────────────
        var showConfirm by remember { mutableStateOf(false) }

        OutlinedButton(
            onClick  = { showConfirm = true },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors   = ButtonDefaults.outlinedButtonColors(contentColor = Error),
            border   = ButtonDefaults.outlinedButtonBorder.copy(
                brush = androidx.compose.ui.graphics.SolidColor(Error.copy(alpha = 0.5f)),
            ),
            shape    = MaterialTheme.shapes.medium,
        ) {
            Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Cerrar sesión", fontWeight = FontWeight.SemiBold)
        }

        // Diálogo de confirmación
        if (showConfirm) {
            AlertDialog(
                onDismissRequest = { showConfirm = false },
                title            = { Text("¿Cerrar sesión?", color = TextPrimary) },
                text             = { Text("Tu sesión se cerrará en este dispositivo.", color = TextSecondary) },
                confirmButton    = {
                    TextButton(onClick = {
                        showConfirm = false
                        authViewModel.logout()
                        onLogout()
                    }) {
                        Text("Cerrar sesión", color = Error, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton    = {
                    TextButton(onClick = { showConfirm = false }) {
                        Text("Cancelar", color = TextSecondary)
                    }
                },
                containerColor   = Surface,
                shape            = MaterialTheme.shapes.large,
            )
        }
    }
}
