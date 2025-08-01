package com.meetup.mvidesignpattern.presentation.screens.todoList

data class FormFieldState(
    val value: String = "",
    val error: String? = null,
    val hasBeenFocused: Boolean = false
)