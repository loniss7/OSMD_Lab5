package com.example.osmd_lab5

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.osmd_lab5.data.TodoDao
import com.example.osmd_lab5.data.TodoItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TodoViewModel(
    private val todoDao: TodoDao
) : ViewModel() {
    val tasks: Flow<List<TodoItem>> = todoDao.observeAll()

    fun addItem(title: String, details: String) {
        viewModelScope.launch {
            todoDao.insert(
                TodoItem(
                    title = title,
                    details = details,
                    isChecked = false
                )
            )
        }
    }

    fun toggleChecked(item: TodoItem, checked: Boolean) {
        viewModelScope.launch {
            todoDao.update(item.copy(isChecked = checked))
        }
    }

    fun deleteItem(item: TodoItem) {
        viewModelScope.launch {
            todoDao.delete(item)
        }
    }
}

class TodoViewModelFactory(
    private val todoDao: TodoDao
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TodoViewModel::class.java)) {
            return TodoViewModel(todoDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
