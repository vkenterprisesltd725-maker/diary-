package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.DiaryEntryEntity
import com.example.data.model.EventReminderEntity
import com.example.data.model.TodoTaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaryDao {

    // --- Diary Entries ---
    @Query("SELECT * FROM diary_entries ORDER BY dateMs DESC")
    fun getAllDiaryEntries(): Flow<List<DiaryEntryEntity>>

    @Query("SELECT * FROM diary_entries WHERE isBookmarked = 1 ORDER BY dateMs DESC")
    fun getBookmarkedEntries(): Flow<List<DiaryEntryEntity>>

    @Query("SELECT * FROM diary_entries WHERE id = :id")
    suspend fun getDiaryEntryById(id: Long): DiaryEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiaryEntry(entry: DiaryEntryEntity): Long

    @Update
    suspend fun updateDiaryEntry(entry: DiaryEntryEntity)

    @Delete
    suspend fun deleteDiaryEntry(entry: DiaryEntryEntity)

    // --- To-Do Tasks ---
    @Query("SELECT * FROM todo_tasks WHERE isWeekly = 0 ORDER BY isCompleted ASC, dueDateMs ASC, id DESC")
    fun getDailyTasks(): Flow<List<TodoTaskEntity>>

    @Query("SELECT * FROM todo_tasks WHERE isWeekly = 1 ORDER BY isCompleted ASC, dueDateMs ASC, id DESC")
    fun getWeeklyTasks(): Flow<List<TodoTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodoTask(task: TodoTaskEntity): Long

    @Update
    suspend fun updateTodoTask(task: TodoTaskEntity)

    @Delete
    suspend fun deleteTodoTask(task: TodoTaskEntity)

    // --- Events & Reminders ---
    @Query("SELECT * FROM event_reminders ORDER BY dateMs ASC")
    fun getAllEventReminders(): Flow<List<EventReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEventReminder(event: EventReminderEntity): Long

    @Update
    suspend fun updateEventReminder(event: EventReminderEntity)

    @Delete
    suspend fun deleteEventReminder(event: EventReminderEntity)
}
