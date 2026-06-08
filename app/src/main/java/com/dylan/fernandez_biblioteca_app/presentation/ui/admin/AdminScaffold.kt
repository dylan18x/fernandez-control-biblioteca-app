package com.dylan.fernandez_biblioteca_app.presentation.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dylan.fernandez_biblioteca_app.domain.model.User
import com.dylan.fernandez_biblioteca_app.ui.theme.Accent
import com.dylan.fernandez_biblioteca_app.ui.theme.AccentLight
import com.dylan.fernandez_biblioteca_app.ui.theme.AccentOnDark
import com.dylan.fernandez_biblioteca_app.ui.theme.Background
import com.dylan.fernandez_biblioteca_app.ui.theme.Border
import com.dylan.fernandez_biblioteca_app.ui.theme.Error
import com.dylan.fernandez_biblioteca_app.ui.theme.Surface
import com.dylan.fernandez_biblioteca_app.ui.theme.Surface2
import com.dylan.fernandez_biblioteca_app.ui.theme.TextPrimary
import com.dylan.fernandez_biblioteca_app.ui.theme.TextSecondary
import kotlinx.coroutines.launch

data class AdminNavItem(
    val label:  String,
    val icon:   ImageVector,
    val route:  String,
)

val ADMIN_NAV_ITEMS = listOf(
    AdminNavItem("Dashboard",  Icons.Default.Dashboard,     "admin"),
    AdminNavItem("Categorías", Icons.Default.Category,      "admin/categories"),
    AdminNavItem("Libros",     Icons.Default.LibraryBooks,  "admin/books"),
    AdminNavItem("Lectores",   Icons.Default.People,        "admin/readers"),
    AdminNavItem("Préstamos",  Icons.Default.Assignment,    "admin/loans"),
    AdminNavItem("Usuarios",   Icons.Default.People,        "admin/users"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScaffold(
    currentRoute:  String,
    user:          User?,
    onNavClick:    (String) -> Unit,
    onStoreClick:  () -> Unit,
    onLogout:      () -> Unit,
    title:         String,
    snackbarHost:  @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    actions:       @Composable RowScope.() -> Unit = {},
    content:       @Composable (PaddingValues) -> Unit,
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope       = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState    = drawerState,
        drawerContent  = {
            AdminDrawerContent(
                currentRoute  = currentRoute,
                user          = user,
                onNavClick    = { route ->
                    scope.launch { drawerState.close() }
                    onNavClick(route)
                },
                onStoreClick  = {
                    scope.launch { drawerState.close() }
                    onStoreClick()
                },
                onLogout      = {
                    scope.launch { drawerState.close() }
                    onLogout()
                },
            )
        },
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title   = {
                        Text(
                            text       = title,
                            style      = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color      = TextPrimary,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menú", tint = TextPrimary)
                        }
                    },
                    actions = {
                        actions()
                        TextButton(onClick = onStoreClick) {
                            Text(
                                "← Biblioteca",
                                color = Accent,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Surface),
                )
            },
            snackbarHost = snackbarHost,
            floatingActionButton = floatingActionButton,
            containerColor = Background,
            content        = content,
        )
    }
}

@Composable
private fun AdminDrawerContent(
    currentRoute: String,
    user:         User?,
    onNavClick:   (String) -> Unit,
    onStoreClick: () -> Unit,
    onLogout:     () -> Unit,
) {
    ModalDrawerSheet(
        drawerContainerColor = Surface,
        modifier             = Modifier.width(280.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Surface2)
                .padding(24.dp),
        ) {
            Text(
                text       = "BibliotecaApp",
                fontSize   = 22.sp,
                fontWeight = FontWeight.Bold,
                color      = Accent,
            )
            Text(
                text  = "Panel de administración",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }

        HorizontalDivider(color = Border, thickness = 0.5.dp)

        if (user != null) {
            Row(
                modifier          = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier         = Modifier
                        .size(40.dp)
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(Accent, AccentLight)
                            ),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text       = user.username.firstOrNull()?.uppercaseChar()?.toString() ?: "A",
                        color      = AccentOnDark,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 16.sp,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text       = user.username,
                        style      = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color      = TextPrimary,
                    )
                    Surface(
                        color  = Accent.copy(alpha = 0.15f),
                        shape  = MaterialTheme.shapes.extraSmall,
                    ) {
                        Text(
                            text       = if (user.isStaff) "Staff" else "Usuario",
                            color      = Accent,
                            fontSize   = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier   = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = Border, thickness = 0.5.dp)
        Spacer(Modifier.height(8.dp))

        ADMIN_NAV_ITEMS.forEach { item ->
            val isSelected = currentRoute == item.route || currentRoute.startsWith("${item.route}/")
            NavigationDrawerItem(
                icon     = {
                    Icon(
                        item.icon,
                        contentDescription = item.label,
                        tint = if (isSelected) Accent else TextSecondary,
                    )
                },
                label    = {
                    Text(
                        text       = item.label,
                        color      = if (isSelected) Accent else TextSecondary,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    )
                },
                selected = isSelected,
                onClick  = { onNavClick(item.route) },
                colors   = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor   = Accent.copy(alpha = 0.12f),
                    unselectedContainerColor = Color.Transparent,
                ),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
            )
        }

        Spacer(Modifier.weight(1f))
        HorizontalDivider(color = Border, thickness = 0.5.dp)

        NavigationDrawerItem(
            icon     = { Icon(Icons.Default.Logout, contentDescription = "Salir", tint = Error) },
            label    = {
                Text("Cerrar sesión", color = Error, fontWeight = FontWeight.SemiBold)
            },
            selected = false,
            onClick  = onLogout,
            colors   = NavigationDrawerItemDefaults.colors(
                unselectedContainerColor = Color.Transparent,
            ),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}
