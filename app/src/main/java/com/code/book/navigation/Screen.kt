package com.code.book.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.code.book.R

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")

    // 图书相关路由
    object BookList : Screen("book_list")
    object BookDetail : Screen("book_detail/{bookId}") {
        fun createRoute(bookId: String) = "book_detail/$bookId"
    }
    object AddBook : Screen("add_book")
    object EditBook : Screen("edit_book/{bookId}") {
        fun createRoute(bookId: String) = "edit_book/$bookId"
    }

    // 用户相关路由
    object UserList : Screen("user_list")
    object UserDetail : Screen("user_detail/{userId}") {
        fun createRoute(userId: String) = "user_detail/$userId"
    }
    object AddUser : Screen("add_user")

    // 借阅相关路由
    object BorrowList : Screen("borrow_list")
    object BorrowDetail : Screen("borrow_detail/{recordId}") {
        fun createRoute(recordId: String) = "borrow_detail/$recordId"
    }
    object CreateBorrow : Screen("create_borrow/{bookId}") {
        fun createRoute(bookId: String) = "create_borrow/$bookId"
    }
}

// 底部导航项
data class BottomNavItem(
    val route: String,
    val title: String,
    val iconRes: Int
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard.route, "仪表板", R.drawable.ic_dashboard),
    BottomNavItem(Screen.BookList.route, "图书", R.drawable.ic_book),
    BottomNavItem(Screen.UserList.route, "用户", R.drawable.ic_people),
    BottomNavItem(Screen.BorrowList.route, "借阅", R.drawable.ic_assignment)
)
