package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diary_entries")
data class DiaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val dateMs: Long = System.currentTimeMillis(),
    val dateFormatted: String,
    val mood: String = "Calm",
    val photoPathsJson: String = "[]",
    val tagsCsv: String = "",
    val isBookmarked: Boolean = false,
    val paperStyle: String = "Lined"
)

@Entity(tableName = "todo_tasks")
data class TodoTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val isCompleted: Boolean = false,
    val isWeekly: Boolean = false,
    val priority: String = "MEDIUM", // HIGH, MEDIUM, LOW
    val dueDateMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "event_reminders")
data class EventReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dateMs: Long,
    val isBirthday: Boolean = false,
    val personName: String = "",
    val phoneNum: String = "",
    val notes: String = ""
)
