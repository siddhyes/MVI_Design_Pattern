package com.meetup.mvidesignpattern.presentation.screens.todoEdit

sealed class AddEditTodoIntent {
    data class LoadTodo(val todoId: Long) : AddEditTodoIntent()
    data class UpdateTitle(val title: String) : AddEditTodoIntent()
    data class UpdateDescription(val description: String) : AddEditTodoIntent()
    data class OnTitleFocusChanged(val isFocused: Boolean) : AddEditTodoIntent()
    data class OnDescriptionFocusChanged(val isFocused: Boolean) : AddEditTodoIntent()
    object ValidateForm : AddEditTodoIntent()
    object SaveTodo : AddEditTodoIntent()
}
