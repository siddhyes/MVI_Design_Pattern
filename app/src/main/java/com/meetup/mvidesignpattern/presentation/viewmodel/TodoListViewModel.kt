package com.meetup.mvidesignpattern.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meetup.mvidesignpattern.domain.model.Todo
import com.meetup.mvidesignpattern.domain.usecase.DeleteTodoUseCase
import com.meetup.mvidesignpattern.domain.usecase.GetAllTodosUseCase
import com.meetup.mvidesignpattern.domain.usecase.UpdateTodoUseCase
import com.meetup.mvidesignpattern.presentation.screens.todoList.TodoListIntent
import com.meetup.mvidesignpattern.presentation.screens.todoList.TodoListUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TodoListViewModel @Inject constructor(
    private val getAllTodosUseCase: GetAllTodosUseCase,
    private val updateTodoUseCase: UpdateTodoUseCase,
    private val deleteTodoUseCase: DeleteTodoUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(TodoListUiState())
    val uiState: StateFlow<TodoListUiState> = _uiState.asStateFlow()
    
    init {
        handleIntent(TodoListIntent.LoadTodos)
    }
    
    fun handleIntent(intent: TodoListIntent) {
        when (intent) {
            is TodoListIntent.LoadTodos -> {
                loadTodos()
            }
            is TodoListIntent.ToggleTodoComplete -> {
                toggleTodoComplete(intent.todo)
            }
            is TodoListIntent.DeleteTodo -> {
                deleteTodo(intent.todo)
            }
        }
    }
    
    private fun loadTodos() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                getAllTodosUseCase().collect { todos ->
                    _uiState.value = _uiState.value.copy(
                        todos = todos,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
    
    private fun toggleTodoComplete(todo: Todo) {
        viewModelScope.launch {
            try {
                updateTodoUseCase(todo.copy(isCompleted = !todo.isCompleted))
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
    
    private fun deleteTodo(todo: Todo) {
        viewModelScope.launch {
            try {
                deleteTodoUseCase(todo)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
}
