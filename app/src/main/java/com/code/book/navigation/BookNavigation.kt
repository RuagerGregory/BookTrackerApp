package com.code.book.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.code.book.ui.screens.book.BookDetailScreen
import com.code.book.ui.screens.book.BookListScreen
import com.code.book.ui.screens.book.AddBookScreen
import com.code.book.ui.screens.book.EditBookScreen
import com.code.book.ui.screens.borrow.BorrowListScreen
import com.code.book.ui.screens.borrow.BorrowDetailScreen
import com.code.book.ui.screens.borrow.CreateBorrowScreen
import com.code.book.ui.screens.user.UserListScreen
import com.code.book.ui.screens.user.UserDetailScreen
import com.code.book.ui.screens.user.AddUserScreen
import com.code.book.ui.screens.dashboard.DashboardScreen

@Composable
fun BookNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = modifier
    ) {
        // 仪表板
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToBooks = {
                    navController.navigate(Screen.BookList.route)
                },
                onNavigateToUsers = {
                    navController.navigate(Screen.UserList.route)
                },
                onNavigateToBorrows = {
                    navController.navigate(Screen.BorrowList.route)
                }
            )
        }
        
        // 图书相关页面
        composable(Screen.BookList.route) {
            BookListScreen(
                onNavigateToDetail = { bookId ->
                    navController.navigate(Screen.BookDetail.createRoute(bookId))
                },
                onNavigateToAdd = {
                    navController.navigate(Screen.AddBook.route)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.BookDetail.route,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
            BookDetailScreen(
                bookId = bookId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToBorrow = { bookId ->
                    navController.navigate(Screen.CreateBorrow.createRoute(bookId))
                },
                onNavigateToEdit = { bookId ->
                    navController.navigate(Screen.EditBook.createRoute(bookId))
                }
            )
        }
        
        composable(Screen.AddBook.route) {
            AddBookScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onBookAdded = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.EditBook.route,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
            EditBookScreen(
                bookId = bookId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onBookUpdated = {
                    navController.popBackStack()
                }
            )
        }
        
        // 用户相关页面
        composable(Screen.UserList.route) {
            UserListScreen(
                onNavigateToDetail = { userId ->
                    navController.navigate(Screen.UserDetail.createRoute(userId))
                },
                onNavigateToAdd = {
                    navController.navigate(Screen.AddUser.route)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.UserDetail.route,
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            UserDetailScreen(
                userId = userId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.AddUser.route) {
            AddUserScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onUserAdded = {
                    navController.popBackStack()
                }
            )
        }
        
        // 借阅相关页面
        composable(Screen.BorrowList.route) {
            BorrowListScreen(
                onNavigateToDetail = { recordId ->
                    navController.navigate(Screen.BorrowDetail.createRoute(recordId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.BorrowDetail.route,
            arguments = listOf(navArgument("recordId") { type = NavType.StringType })
        ) { backStackEntry ->
            val recordId = backStackEntry.arguments?.getString("recordId") ?: ""
            BorrowDetailScreen(
                recordId = recordId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.CreateBorrow.route,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
            CreateBorrowScreen(
                bookId = bookId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onBorrowCreated = { recordId ->
                    navController.navigate(Screen.BorrowDetail.createRoute(recordId)) {
                        popUpTo(Screen.BookList.route)
                    }
                }
            )
        }
    }
}
