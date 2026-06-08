package com.dylan.fernandez_biblioteca_app.presentation.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.dylan.fernandez_biblioteca_app.presentation.components.LoadingScreen
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import com.dylan.fernandez_biblioteca_app.presentation.ui.admin.AdminScaffold
import com.dylan.fernandez_biblioteca_app.presentation.ui.admin.dashboard.DashboardScreen
import com.dylan.fernandez_biblioteca_app.presentation.ui.admin.categories.CategoryListScreen
import com.dylan.fernandez_biblioteca_app.presentation.ui.admin.books.BookListScreen
import com.dylan.fernandez_biblioteca_app.presentation.ui.admin.books.BookFormScreen
import com.dylan.fernandez_biblioteca_app.presentation.ui.admin.loans.LoanAdminScreen
import com.dylan.fernandez_biblioteca_app.presentation.ui.admin.users.UserAdminScreen
import com.dylan.fernandez_biblioteca_app.presentation.ui.admin.readers.ReaderListScreen
import com.dylan.fernandez_biblioteca_app.presentation.viewmodel.BookAdminViewModel
import com.dylan.fernandez_biblioteca_app.presentation.viewmodel.CategoryAdminViewModel
import com.dylan.fernandez_biblioteca_app.presentation.viewmodel.DashboardViewModel
import com.dylan.fernandez_biblioteca_app.presentation.viewmodel.LoanAdminViewModel
import com.dylan.fernandez_biblioteca_app.presentation.viewmodel.UserAdminViewModel
import com.dylan.fernandez_biblioteca_app.presentation.viewmodel.ReaderAdminViewModel
import com.dylan.fernandez_biblioteca_app.presentation.ui.uipublic.LoginScreen
import com.dylan.fernandez_biblioteca_app.presentation.ui.uipublic.RegisterScreen
import com.dylan.fernandez_biblioteca_app.presentation.ui.uipublic.cart.CartScreen
import com.dylan.fernandez_biblioteca_app.presentation.ui.uipublic.catalog.CatalogScreen
import com.dylan.fernandez_biblioteca_app.presentation.ui.uipublic.catalog.BookDetailScreen
import com.dylan.fernandez_biblioteca_app.presentation.ui.uipublic.home.HomeScreen
import com.dylan.fernandez_biblioteca_app.presentation.ui.uipublic.loan.LoanScreen
import com.dylan.fernandez_biblioteca_app.presentation.ui.uipublic.loan.LoanDetailScreen
import com.dylan.fernandez_biblioteca_app.presentation.ui.uipublic.profile.ProfileScreen
import com.dylan.fernandez_biblioteca_app.presentation.viewmodel.AuthViewModel
import com.dylan.fernandez_biblioteca_app.ui.theme.Background
import com.dylan.fernandez_biblioteca_app.ui.theme.TextSecondary

@Composable
fun NavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val isCheckingSession by authViewModel.isCheckingSession.collectAsState()
    val isAuthenticated   by authViewModel.isAuthenticated.collectAsState()
    val isStaff           by authViewModel.isStaff.collectAsState()
    val currentUser       by authViewModel.currentUser.collectAsState()

    if (isCheckingSession) {
        LoadingScreen()
        return
    }

    val startDestination = when {
        !isAuthenticated -> Screen.Login.route
        else             -> Screen.Home.route
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute      = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Catalog.route,
        Screen.Loans.route,
        Screen.Profile.route,
    )

    // Compartir el LoanCartViewModel entre pantallas para que el carrito sea global
    val cartViewModel: com.dylan.fernandez_biblioteca_app.presentation.viewmodel.LoanCartViewModel = hiltViewModel()
    val dashboardViewModel: DashboardViewModel = hiltViewModel()

    Scaffold(
        containerColor = Background,
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(navController = navController)
            }
        },
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = startDestination,
            modifier         = Modifier.padding(innerPadding),
        ) {

            composable(Screen.Login.route) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onLoginSuccess = { 
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    authViewModel = authViewModel,
                    onRegisterSuccess = { 
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }

            // --- CLIENTE / PÚBLICO ---
            composable(Screen.Home.route) {
                HomeScreen(
                    onBookClick = { id -> navController.navigate(Screen.BookDetail.passId(id)) },
                    onCatalogClick = { navController.navigate(Screen.Catalog.route) },
                    onCartClick = { navController.navigate(Screen.Cart.route) },
                    cartViewModel = cartViewModel
                )
            }

            composable(Screen.Catalog.route) {
                CatalogScreen(
                    onBookClick = { id -> navController.navigate(Screen.BookDetail.passId(id)) },
                    onCartClick = { navController.navigate(Screen.Cart.route) },
                    cartViewModel = cartViewModel
                )
            }

            composable(Screen.Cart.route) {
                if (!isAuthenticated) {
                    LaunchedEffect(Unit) { navController.navigate(Screen.Login.route) }
                } else {
                    CartScreen(
                        onBack = { navController.popBackStack() },
                        onCheckoutSuccess = {
                            navController.navigate(Screen.Loans.route) {
                                popUpTo(Screen.Home.route)
                            }
                        },
                        viewModel = cartViewModel
                    )
                }
            }

            composable(
                route = Screen.BookDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: return@composable
                BookDetailScreen(
                    bookId = id,
                    onBack = { navController.popBackStack() },
                    onNavigateToCart = { navController.navigate(Screen.Cart.route) },
                    cartViewModel = cartViewModel
                )
            }

            composable(Screen.Loans.route) {
                if (!isAuthenticated) {
                    LaunchedEffect(Unit) { navController.navigate(Screen.Login.route) }
                } else {
                    LoanScreen(
                        onLoanClick = { id -> navController.navigate(Screen.LoanDetail.passId(id)) }
                    )
                }
            }
            
            composable(
                route = Screen.LoanDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: return@composable
                LoanDetailScreen(loanId = id, onBack = { navController.popBackStack() })
            }

            composable(Screen.Profile.route) {
                if (!isAuthenticated) {
                    LaunchedEffect(Unit) { navController.navigate(Screen.Login.route) }
                } else {
                    ProfileScreen(
                        authViewModel = authViewModel,
                        onLogout = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onNavigateToAdmin = {
                            navController.navigate(Screen.AdminDashboard.route)
                        }
                    )
                }
            }

            // --- ADMINISTRACIÓN ---
            
            composable(Screen.AdminDashboard.route) {
                if (!isStaff) {
                    LaunchedEffect(Unit) { navController.navigate(Screen.Home.route) { popUpTo(0) } }
                    return@composable
                }

                AdminScaffold(
                    currentRoute = Screen.AdminDashboard.route,
                    user         = currentUser,
                    title        = "Dashboard",
                    actions      = {
                        IconButton(onClick = { dashboardViewModel.load() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Actualizar", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    onNavClick   = { route -> navController.navigate(route) { launchSingleTop = true } },
                    onStoreClick = { navController.navigate(Screen.Home.route) },
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
                    },
                ) { padding ->
                    Box(modifier = Modifier.padding(padding)) {
                        DashboardScreen(onNavigate = { route -> navController.navigate(route) }, viewModel = dashboardViewModel)
                    }
                }
            }

            composable(Screen.AdminCategories.route) {
                val viewModel: CategoryAdminViewModel = hiltViewModel()
                val state = viewModel.state.value
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(state.error, state.successMessage) {
                    state.error?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
                    state.successMessage?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
                }

                AdminScaffoldWrapper(
                    route = Screen.AdminCategories.route,
                    title = "Categorías",
                    authViewModel = authViewModel,
                    navController = navController,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    actions = {
                        IconButton(onClick = { viewModel.loadCategories() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refrescar", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                ) { CategoryListScreen(viewModel = viewModel) }
            }

            composable(Screen.AdminBooks.route) {
                val viewModel: BookAdminViewModel = hiltViewModel()
                val state = viewModel.state.value
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(state.error, state.successMessage) {
                    state.error?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
                    state.successMessage?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
                }

                AdminScaffoldWrapper(
                    route = Screen.AdminBooks.route,
                    title = "Libros",
                    authViewModel = authViewModel,
                    navController = navController,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    floatingActionButton = {
                        FloatingActionButton(onClick = { navController.navigate(Screen.BookForm.passBookId(null)) }) {
                            Icon(Icons.Default.Add, contentDescription = "Agregar Libro")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.loadInitialData() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refrescar", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                ) {
                    BookListScreen(
                        viewModel = viewModel,
                        onEditBook = { id -> navController.navigate(Screen.BookForm.passBookId(id)) }
                    )
                }
            }
            
            composable(
                route = Screen.BookForm.route,
                arguments = listOf(navArgument("bookId") {
                    type = NavType.StringType; nullable = true; defaultValue = null
                })
            ) {
                BookFormScreen(onBack = { navController.popBackStack() })
            }

            composable(Screen.AdminLoans.route) {
                val viewModel: LoanAdminViewModel = hiltViewModel()
                val state = viewModel.state.value
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(state.error, state.successMessage) {
                    state.error?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
                    state.successMessage?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
                }

                AdminScaffoldWrapper(
                    route = Screen.AdminLoans.route,
                    title = "Préstamos",
                    authViewModel = authViewModel,
                    navController = navController,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    actions = {
                        IconButton(onClick = { viewModel.loadLoans() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refrescar", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                ) { 
                    LoanAdminScreen(
                        viewModel = viewModel,
                        onViewDetail = { id -> navController.navigate(Screen.LoanDetail.passId(id)) }
                    )
                }
            }

            composable(Screen.AdminUsers.route) {
                val viewModel: UserAdminViewModel = hiltViewModel()
                val state = viewModel.state.value
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(state.error, state.successMessage) {
                    state.error?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
                    state.successMessage?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
                }

                AdminScaffoldWrapper(
                    route = Screen.AdminUsers.route,
                    title = "Usuarios",
                    authViewModel = authViewModel,
                    navController = navController,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    actions = {
                        IconButton(onClick = { viewModel.loadUsers() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refrescar", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                ) { UserAdminScreen(viewModel = viewModel) }
            }

            composable(Screen.AdminReaders.route) {
                val viewModel: ReaderAdminViewModel = hiltViewModel()
                val state = viewModel.state.value
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(state.error, state.successMessage) {
                    state.error?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
                    state.successMessage?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessages() }
                }

                AdminScaffoldWrapper(
                    route = Screen.AdminReaders.route,
                    title = "Lectores",
                    authViewModel = authViewModel,
                    navController = navController,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    floatingActionButton = {
                        FloatingActionButton(
                            onClick = { viewModel.openForm() },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Nuevo Lector")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.loadReaders() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refrescar", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                ) { ReaderListScreen(viewModel = viewModel) }
            }
        }
    }
}

@Composable
fun AdminScaffoldWrapper(
    route: String,
    title: String,
    authViewModel: AuthViewModel,
    navController: NavHostController,
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable () -> Unit
) {
    val isStaff by authViewModel.isStaff.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    if (!isStaff) {
        LaunchedEffect(Unit) { navController.navigate(Screen.Home.route) { popUpTo(0) } }
        return
    }

    AdminScaffold(
        currentRoute = route,
        user         = currentUser,
        title        = title,
        snackbarHost = snackbarHost,
        floatingActionButton = floatingActionButton,
        actions      = actions,
        onNavClick   = { r -> navController.navigate(r) { launchSingleTop = true } },
        onStoreClick = { navController.navigate(Screen.Home.route) },
        onLogout     = {
            authViewModel.logout()
            navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            content()
        }
    }
}
