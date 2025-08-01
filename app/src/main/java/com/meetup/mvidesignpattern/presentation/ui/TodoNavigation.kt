package com.meetup.mvidesignpattern.presentation.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.meetup.mvidesignpattern.presentation.screens.todoEdit.AddEditTodoScreen
import com.meetup.mvidesignpattern.presentation.screens.todoList.TodoListScreen

@Composable
fun TodoNavigation() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = "todo_list"
    ) {
        composable("todo_list") {
            TodoListScreen(
                onNavigateToAddTodo = {
                    navController.navigate("add_edit_todo/0")
                },
                onNavigateToEditTodo = { todoId ->
                    navController.navigate("add_edit_todo/$todoId")
                }
            )
        }
        
        composable(
            "add_edit_todo/{todoId}",
            arguments = listOf(navArgument("todoId") { type = NavType.LongType })
        ) { backStackEntry ->
            val todoId = backStackEntry.arguments?.getLong("todoId") ?: 0L
            AddEditTodoScreen(
                todoId = todoId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
