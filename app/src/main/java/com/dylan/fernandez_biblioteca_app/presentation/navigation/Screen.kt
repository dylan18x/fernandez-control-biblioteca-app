package com.dylan.fernandez_biblioteca_app.presentation.navigation

sealed class Screen(val route: String) {
    // Auth
    object Login : Screen("login")
    object Register : Screen("register")

    // Public / Client
    object Home : Screen("home")
    object Catalog : Screen("catalog?categoryId={categoryId}") {
        fun passCategoryId(categoryId: Int? = null) = "catalog?categoryId=$categoryId"
    }
    object Cart : Screen("cart")
    object BookDetail : Screen("book/{id}") {
        fun passId(id: Int) = "book/$id"
    }
    object Loans : Screen("my_loans")
    object LoanDetail : Screen("loan_detail/{id}") {
        fun passId(id: Int) = "loan_detail/$id"
    }
    object Profile : Screen("profile")

    // Admin
    object AdminDashboard : Screen("admin")
    object AdminCategories : Screen("admin/categories")
    object AdminBooks : Screen("admin/books")
    object AdminLoans : Screen("admin/loans")
    object AdminUsers : Screen("admin/users")
    object AdminReaders : Screen("admin/readers")

    // Admin Forms
    object BookForm : Screen("book_form?bookId={bookId}") {
        fun passBookId(bookId: Int? = null) = "book_form?bookId=$bookId"
    }
}
