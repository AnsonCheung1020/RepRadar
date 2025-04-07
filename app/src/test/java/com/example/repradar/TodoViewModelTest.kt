package com.example.repradar.ui

import org.junit.Assert.*
import org.junit.Test


//Unit tests for every critical class and function that produce
class FakeTodoViewModel {
    val todos = mutableListOf<TodoItem>()

    fun reset() {
        todos.clear()
    }

    fun addTodo(todo: TodoItem) {
        todos.add(todo)
    }

    fun deleteTodo(todo: TodoItem) {
        todos.remove(todo)
    }

    fun markTodoDone(todo: TodoItem) {
        val index = todos.indexOf(todo)
        if (index != -1) {
            todos[index] = todo.copy(done = true)
        }
    }
}

class TodoViewModelTest {

    @Test
    fun reset_shouldClearTodos() {
        val viewModel = FakeTodoViewModel()
        viewModel.todos.add(TodoItem(title = "Test", description = "Something", time = "10:00"))

        assertTrue(viewModel.todos.isNotEmpty())

        viewModel.reset()

        assertTrue(viewModel.todos.isEmpty())
    }

    @Test
    fun addTodo_shouldAddTodo() {
        val viewModel = FakeTodoViewModel()
        val todo = TodoItem(title = "Test", description = "Something", time = "10:00")

        viewModel.addTodo(todo)

        assertTrue(viewModel.todos.contains(todo))
    }

    @Test
    fun deleteTodo_shouldRemoveTodo() {
        val viewModel = FakeTodoViewModel()
        val todo = TodoItem(title = "Test", description = "Something", time = "10:00")
        viewModel.addTodo(todo)

        viewModel.deleteTodo(todo)

        assertFalse(viewModel.todos.contains(todo))
    }

    @Test
    fun markTodoDone_shouldMarkTodoAsDone() {
        val viewModel = FakeTodoViewModel()
        val todo = TodoItem(title = "Test", description = "Something", time = "10:00")
        viewModel.addTodo(todo)

        viewModel.markTodoDone(todo)

        assertTrue(viewModel.todos.first().done)
    }
}