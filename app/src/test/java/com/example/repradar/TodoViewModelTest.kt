package com.example.repradar.ui

import org.junit.Assert.*
import org.junit.Test



class FakeTodoViewModel {
    val todos = mutableListOf<TodoItem>()

    fun reset() {
        todos.clear()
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
}
