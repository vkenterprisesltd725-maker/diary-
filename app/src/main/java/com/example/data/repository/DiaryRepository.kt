package com.example.data.repository

import com.example.data.local.DiaryDao
import com.example.data.model.DiaryEntryEntity
import com.example.data.model.EventReminderEntity
import com.example.data.model.TodoTaskEntity
import kotlinx.coroutines.flow.Flow

class DiaryRepository(private val diaryDao: DiaryDao) {

    // --- Entries ---
    val allDiaryEntries: Flow<List<DiaryEntryEntity>> = diaryDao.getAllDiaryEntries()
    val bookmarkedEntries: Flow<List<DiaryEntryEntity>> = diaryDao.getBookmarkedEntries()

    suspend fun getDiaryEntryById(id: Long): DiaryEntryEntity? = diaryDao.getDiaryEntryById(id)

    suspend fun insertDiaryEntry(entry: DiaryEntryEntity): Long = diaryDao.insertDiaryEntry(entry)

    suspend fun updateDiaryEntry(entry: DiaryEntryEntity) = diaryDao.updateDiaryEntry(entry)

    suspend fun deleteDiaryEntry(entry: DiaryEntryEntity) = diaryDao.deleteDiaryEntry(entry)

    // --- Tasks ---
    val dailyTasks: Flow<List<TodoTaskEntity>> = diaryDao.getDailyTasks()
    val weeklyTasks: Flow<List<TodoTaskEntity>> = diaryDao.getWeeklyTasks()

    suspend fun insertTodoTask(task: TodoTaskEntity): Long = diaryDao.insertTodoTask(task)

    suspend fun updateTodoTask(task: TodoTaskEntity) = diaryDao.updateTodoTask(task)

    suspend fun deleteTodoTask(task: TodoTaskEntity) = diaryDao.deleteTodoTask(task)

    // --- Events ---
    val allEventReminders: Flow<List<EventReminderEntity>> = diaryDao.getAllEventReminders()

    suspend fun insertEventReminder(event: EventReminderEntity): Long = diaryDao.insertEventReminder(event)

    suspend fun updateEventReminder(event: EventReminderEntity) = diaryDao.updateEventReminder(event)

    suspend fun deleteEventReminder(event: EventReminderEntity) = diaryDao.deleteEventReminder(event)
}
