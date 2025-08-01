package com.meetup.mvidesignpattern.presentation.screens.todoEdit

import com.meetup.mvidesignpattern.domain.model.Todo
import com.meetup.mvidesignpattern.presentation.screens.todoList.FormFieldState

data class AddEditTodoUiState(
    val todo: Todo = Todo(title = "", description = ""),
    val titleState: FormFieldState = FormFieldState(),
    val descriptionState: FormFieldState = FormFieldState(),
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val isFormValid: Boolean = false,
    val isTitleFocused: Boolean = false,
)   val isChecked: Boolean=false