package com.meetup.mvidesignpattern.domain.usecase

import com.meetup.mvidesignpattern.domain.model.Todo
import com.meetup.mvidesignpattern.domain.repository.TodoRepository
import javax.inject.Inject

class DeleteTodoUseCase @Inject constructor(
    private val repository: TodoRepository
) {
    suspend operator fun invoke(todo: Todo) = repository.deleteTodo(todo)
}
