package com.example.repradar

import com.example.repradar.ui.TodoItem
import com.example.repradar.ui.TodoViewModel
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class DatabaseTest {

    private lateinit var viewModel: TodoViewModel

    @Before
    fun setup() {
        viewModel = TodoViewModel()
    }

    @Test
    fun testAddTodo() {
        val todo = TodoItem(title = "Test", description = "Test description", time = "10:00")
        viewModel.addTodo(todo)
        assertTrue(viewModel.todos.contains(todo))
    }

    @Test
    fun testDeleteTodo() {
        val todo = TodoItem(title = "Test", description = "Test description", time = "10:00")
        viewModel.addTodo(todo)
        viewModel.deleteTodo(todo)
        assertFalse(viewModel.todos.contains(todo))
    }

    @Test
    fun testMarkTodoDone() {
        val todo = TodoItem(title = "Test", description = "Test description", time = "10:00")
        viewModel.addTodo(todo)
        viewModel.markTodoDone(todo)
        assertTrue(viewModel.todos.first { it.title == "Test" }.done)
    }

    @Test
    fun testReset() {
        val todo = TodoItem(title = "Test", description = "Test description", time = "10:00")
        viewModel.addTodo(todo)
        viewModel.reset()
        assertTrue(viewModel.todos.isEmpty())
    }
}