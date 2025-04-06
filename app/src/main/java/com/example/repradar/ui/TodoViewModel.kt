package com.example.repradar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.repradar.ui.TodoItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.google.firebase.Timestamp
import android.util.Log
import java.util.*

class TodoViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    var todos = mutableStateListOf<TodoItem>()
        private set

    init {
        fetchTodos()
    }

    // Standard date normalization function
    fun normalizeDate(timestamp: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun fetchTodos() {
        val userId = auth.currentUser?.uid ?: return
        Log.d("TodoViewModel", "Current UID: $userId")

        db.collection("todos")
//            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    error?.printStackTrace()
                    return@addSnapshotListener
                }

                val items = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(TodoItem::class.java)?.copy(
                        id = doc.id,
                        completedAt = doc.getTimestamp("completedAt") // ✅ Parse from Firestore
                    )
                }

                todos.clear()
                todos.addAll(items)
            }
    }


    fun addTodo(todo: TodoItem) {
        val userId = auth.currentUser?.uid ?: return
        val todoWithUser = todo.copy(userId = userId)

        viewModelScope.launch {
            try {
                val docRef = db.collection("todos").add(todoWithUser).await()
                val todoWithId = todoWithUser.copy(id = docRef.id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    fun markTodoDone(todo: TodoItem) {
        val userId = auth.currentUser?.uid ?: return
        val now = Timestamp.now()

        val query = db.collection("todos")
            .whereEqualTo("userId", userId)
            .whereEqualTo("title", todo.title)
            .whereEqualTo("description", todo.description)
            .whereEqualTo("time", todo.time)

        viewModelScope.launch {
            try {
                val result = query.get().await()
                for (doc in result.documents) {
                    doc.reference.update(
                        mapOf(
                            "done" to true,
                            "completedAt" to now // ✅ Record when the task was marked done
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }



    fun deleteTodo(todo: TodoItem) {
        val userId = auth.currentUser?.uid ?: return
        val query = db.collection("todos")
            .whereEqualTo("userId", userId)
            .whereEqualTo("title", todo.title)
            .whereEqualTo("description", todo.description)
            .whereEqualTo("time", todo.time)

        viewModelScope.launch {
            try {
                val result = query.get().await()
                for (doc in result.documents) {
                    doc.reference.delete()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    fun reset() {
        todos.clear()
    }
}