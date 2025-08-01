package com.meetup.mvidesignpattern.presentation.screens.todoList

import com.meetup.mvidesignpattern.domain.model.Todo

data class TodoListUiState(
    val todos: List<Todo> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)