package com.meetup.mvidesignpattern.presentation.screens.todoList

import com.meetup.mvidesignpattern.domain.model.Todo

sealed class TodoListIntent {
    object LoadTodos : TodoListIntent()
    data class ToggleTodoComplete(val todo: Todo) : TodoListIntent()
    data class DeleteTodo(val todo: Todo) : TodoListIntent()
}