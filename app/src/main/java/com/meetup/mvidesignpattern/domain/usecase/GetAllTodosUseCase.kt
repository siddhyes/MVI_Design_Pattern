package com.meetup.mvidesignpattern.domain.usecase

import com.meetup.mvidesignpattern.domain.model.Todo
import com.meetup.mvidesignpattern.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllTodosUseCase @Inject constructor(
    private val repository: TodoRepository
) {
    operator fun invoke(): Flow<List<Todo>> = repository.getAllTodos()
}