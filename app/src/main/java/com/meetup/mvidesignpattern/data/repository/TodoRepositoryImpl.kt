package com.meetup.mvidesignpattern.data.repository

import com.meetup.mvidesignpattern.data.database.dao.TodoDao
import com.meetup.mvidesignpattern.data.mappers.toDomain
import com.meetup.mvidesignpattern.data.mappers.toEntity
import com.meetup.mvidesignpattern.domain.model.Todo
import com.meetup.mvidesignpattern.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TodoRepositoryImpl @Inject constructor(
    private val dao: TodoDao
) : TodoRepository {
    
    override fun getAllTodos(): Flow<List<Todo>> {
        return dao.getAllTodos().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun getTodoById(id: Long): Todo? {
        return dao.getTodoById(id)?.toDomain()
    }
    
    override suspend fun insertTodo(todo: Todo): Long {
        return dao.insertTodo(todo.toEntity())
    }
    
    override suspend fun updateTodo(todo: Todo) {
        dao.updateTodo(todo.toEntity())
    }
    
    override suspend fun deleteTodo(todo: Todo) {
        dao.deleteTodo(todo.toEntity())
    }
}