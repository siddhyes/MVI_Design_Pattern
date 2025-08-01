package com.meetup.mvidesignpattern.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meetup.mvidesignpattern.domain.usecase.GetTodoByIdUseCase
import com.meetup.mvidesignpattern.domain.usecase.InsertTodoUseCase
import com.meetup.mvidesignpattern.domain.usecase.UpdateTodoUseCase
import com.meetup.mvidesignpattern.presentation.screens.todoEdit.AddEditTodoIntent
import com.meetup.mvidesignpattern.presentation.screens.todoEdit.AddEditTodoUiState
import com.meetup.mvidesignpattern.presentation.screens.todoEdit.NavigationEvent
import com.meetup.mvidesignpattern.presentation.screens.todoList.FormFieldState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddEditTodoViewModel @Inject constructor(
    private val getTodoByIdUseCase: GetTodoByIdUseCase,
    private val insertTodoUseCase: InsertTodoUseCase,
    private val updateTodoUseCase: UpdateTodoUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val todoId: Long = savedStateHandle.get<Long>("todoId") ?: 0L
    
    private val _uiState = MutableStateFlow(AddEditTodoUiState())
    val uiState: StateFlow<AddEditTodoUiState> = _uiState.asStateFlow()
    
    private val _navigationEvents = Channel<NavigationEvent>(Channel.BUFFERED)
    val navigationEvents = _navigationEvents.receiveAsFlow()
    
    init {
        if (todoId != 0L) {
            handleIntent(AddEditTodoIntent.LoadTodo(todoId))
        }
    }
    
    fun handleIntent(intent: AddEditTodoIntent) {
        when (intent) {
            is AddEditTodoIntent.LoadTodo -> {
                loadTodo(intent.todoId)
            }
            is AddEditTodoIntent.UpdateTitle -> {
                updateTitle(intent.title)
            }
            is AddEditTodoIntent.UpdateDescription -> {
                updateDescription(intent.description)
            }
            is AddEditTodoIntent.OnTitleFocusChanged -> {
                onTitleFocusChanged(intent.isFocused)
            }
            is AddEditTodoIntent.OnDescriptionFocusChanged -> {
                onDescriptionFocusChanged(intent.isFocused)
            }
            is AddEditTodoIntent.ValidateForm -> {
                validateForm()
            }
            is AddEditTodoIntent.SaveTodo -> {
                saveTodo()
            }
        }
    }
    
    private fun loadTodo(id: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val todo = getTodoByIdUseCase(id)
                if (todo != null) {
                    _uiState.value = _uiState.value.copy(
                        todo = todo,
                        titleState = FormFieldState(
                            value = todo.title,
                            hasBeenFocused = true
                        ),
                        descriptionState = FormFieldState(
                            value = todo.description,
                            hasBeenFocused = true
                        ),
                        isLoading = false
                    )
                    validateForm()
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    generalError = e.message
                )
            }
        }
    }
    
     fun updateTitle(title: String) {
        val currentState = _uiState.value
        val newTitleState = currentState.titleState.copy(value = title)
        
        _uiState.value = currentState.copy(
            todo = currentState.todo.copy(title = title),
            titleState = if (newTitleState.hasBeenFocused) {
                newTitleState.copy(error = validateTitleField(title))
            } else {
                newTitleState
            }
        )
        
        if (newTitleState.hasBeenFocused) {
            validateForm()
        }
    }
    
    private fun updateDescription(description: String) {
        val currentState = _uiState.value
        val newDescriptionState = currentState.descriptionState.copy(value = description)
        
        _uiState.value = currentState.copy(
            todo = currentState.todo.copy(description = description),
            descriptionState = if (newDescriptionState.hasBeenFocused) {
                newDescriptionState.copy(error = validateDescriptionField(description))
            } else {
                newDescriptionState
            }
        )
        
        if (newDescriptionState.hasBeenFocused) {
            validateForm()
        }
    }
    
    private fun onTitleFocusChanged(isFocused: Boolean) {
        val currentState = _uiState.value
        if (!isFocused && !currentState.titleState.hasBeenFocused) {
            // Field lost focus for the first time
            _uiState.value = currentState.copy(
                titleState = currentState.titleState.copy(
                    hasBeenFocused = true,
                    error = validateTitleField(currentState.titleState.value)
                )
            )
            validateForm()
        }
    }
    
    private fun onDescriptionFocusChanged(isFocused: Boolean) {
        val currentState = _uiState.value
        if (!isFocused && !currentState.descriptionState.hasBeenFocused) {
            // Field lost focus for the first time
            _uiState.value = currentState.copy(
                descriptionState = currentState.descriptionState.copy(
                    hasBeenFocused = true,
                    error = validateDescriptionField(currentState.descriptionState.value)
                )
            )
            validateForm()
        }
    }
    
    private fun validateTitleField(title: String): String? {
        return when {
            title.isBlank() -> "Title is required"
            title.length < 3 -> "Title must be at least 3 characters"
            title.length > 100 -> "Title must be less than 100 characters"
            else -> null
        }
    }
    
    private fun validateDescriptionField(description: String): String? {
        return when {
            description.isBlank() -> "Description is required"
            description.length < 10 -> "Description must be at least 10 characters"
            description.length > 500 -> "Description must be less than 500 characters"
            else -> null
        }
    }
    
    private fun validateForm() {
        val currentState = _uiState.value
        val titleError = validateTitleField(currentState.titleState.value)
        val descriptionError = validateDescriptionField(currentState.descriptionState.value)
        
        val isValid = titleError == null && descriptionError == null
        
        _uiState.value = currentState.copy(
            isFormValid = isValid,
            titleState = currentState.titleState.copy(error = titleError),
            descriptionState = currentState.descriptionState.copy(error = descriptionError)
        )
    }
    
    private fun saveTodo() {
        // Validate all fields before saving
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            titleState = currentState.titleState.copy(
                hasBeenFocused = true,
                error = validateTitleField(currentState.titleState.value)
            ),
            descriptionState = currentState.descriptionState.copy(
                hasBeenFocused = true,
                error = validateDescriptionField(currentState.descriptionState.value)
            )
        )
        
        validateForm()
        
        // Check if form is valid after validation
        if (!_uiState.value.isFormValid) {
            _uiState.value = _uiState.value.copy(
                generalError = "Please fix the errors above before saving"
            )
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                generalError = null
            )
            
            try {
                val currentTodo = _uiState.value.todo
                
                if (todoId == 0L) {
                    insertTodoUseCase(currentTodo)
                } else {
                    updateTodoUseCase(currentTodo)
                }
                
                _uiState.value = _uiState.value.copy(isLoading = false)
                _navigationEvents.send(NavigationEvent.NavigateBack)
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    generalError = e.message ?: "An error occurred while saving"
                )
            }
        }
    }
}
