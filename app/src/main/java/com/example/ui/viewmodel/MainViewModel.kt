package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.DiaryEntryEntity
import com.example.data.model.EventReminderEntity
import com.example.data.model.TodoTaskEntity
import com.example.data.repository.DiaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DiaryRepository

    val allDiaryEntries: StateFlow<List<DiaryEntryEntity>>
    val dailyTasks: StateFlow<List<TodoTaskEntity>>
    val weeklyTasks: StateFlow<List<TodoTaskEntity>>
    val allEventReminders: StateFlow<List<EventReminderEntity>>

    // Local Preferences state
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _isLockEnabled = MutableStateFlow(false)
    val isLockEnabled: StateFlow<Boolean> = _isLockEnabled.asStateFlow()

    private val _savedPin = MutableStateFlow("1234")
    val savedPin: StateFlow<String> = _savedPin.asStateFlow()

    private val _isUnlocked = MutableStateFlow(true)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = DiaryRepository(database.diaryDao())

        allDiaryEntries = repository.allDiaryEntries
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        dailyTasks = repository.dailyTasks
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        weeklyTasks = repository.weeklyTasks
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allEventReminders = repository.allEventReminders
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    // --- Actions: Diary Entries ---
    fun addDiaryEntry(entry: DiaryEntryEntity) {
        viewModelScope.launch {
            repository.insertDiaryEntry(entry)
        }
    }

    fun updateDiaryEntry(entry: DiaryEntryEntity) {
        viewModelScope.launch {
            repository.updateDiaryEntry(entry)
        }
    }

    fun deleteDiaryEntry(entry: DiaryEntryEntity) {
        viewModelScope.launch {
            repository.deleteDiaryEntry(entry)
        }
    }

    // --- Actions: To-Do Tasks ---
    fun addTodoTask(task: TodoTaskEntity) {
        viewModelScope.launch {
            repository.insertTodoTask(task)
        }
    }

    fun updateTodoTask(task: TodoTaskEntity) {
        viewModelScope.launch {
            repository.updateTodoTask(task)
        }
    }

    fun deleteTodoTask(task: TodoTaskEntity) {
        viewModelScope.launch {
            repository.deleteTodoTask(task)
        }
    }

    // --- Actions: Events & Reminders ---
    fun addEventReminder(event: EventReminderEntity) {
        viewModelScope.launch {
            repository.insertEventReminder(event)
        }
    }

    fun updateEventReminder(event: EventReminderEntity) {
        viewModelScope.launch {
            repository.updateEventReminder(event)
        }
    }

    fun deleteEventReminder(event: EventReminderEntity) {
        viewModelScope.launch {
            repository.deleteEventReminder(event)
        }
    }

    // --- Settings Actions ---
    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    fun setLockEnabled(enabled: Boolean) {
        _isLockEnabled.value = enabled
        if (enabled) {
            _isUnlocked.value = false
        } else {
            _isUnlocked.value = true
        }
    }

    fun setSavedPin(newPin: String) {
        _savedPin.value = newPin
    }

    fun unlockApp() {
        _isUnlocked.value = true
    }

    fun lockApp() {
        if (_isLockEnabled.value) {
            _isUnlocked.value = false
        }
    }
}
