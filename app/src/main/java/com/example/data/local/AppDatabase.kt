package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.DiaryEntryEntity
import com.example.data.model.EventReminderEntity
import com.example.data.model.TodoTaskEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Database(
    entities = [
        DiaryEntryEntity::class,
        TodoTaskEntity::class,
        EventReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun diaryDao(): DiaryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "daily_diary_database"
                )
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database.diaryDao())
                }
            }
        }

        private suspend fun populateInitialData(dao: DiaryDao) {
            val dateFormat = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
            val now = System.currentTimeMillis()
            val dayMs = 86400000L

            // Initial Diary Entries
            dao.insertDiaryEntry(
                DiaryEntryEntity(
                    title = "A Cozy Beginning ☕",
                    content = "Today marks the first entry in my new digital notebook. The crisp morning breeze and the warm cup of chamomile tea reminded me of simple joys. Took time to write down my thoughts, align my goals, and breathe deeply.",
                    dateMs = now - (dayMs * 2),
                    dateFormatted = dateFormat.format(Date(now - (dayMs * 2))),
                    mood = "Reflective",
                    tagsCsv = "Beginning, Mindfulness, Coffee",
                    isBookmarked = true,
                    paperStyle = "Lined"
                )
            )

            dao.insertDiaryEntry(
                DiaryEntryEntity(
                    title = "Evening Reflections & Starlight 🌟",
                    content = "Spent the afternoon working on creative projects. In the evening, went for a quiet walk under the twilight sky. It felt so grounding to observe the autumn leaves falling gently.",
                    dateMs = now - dayMs,
                    dateFormatted = dateFormat.format(Date(now - dayMs)),
                    mood = "Calm",
                    tagsCsv = "Walk, Nature, Evening",
                    isBookmarked = false,
                    paperStyle = "Lined"
                )
            )

            dao.insertDiaryEntry(
                DiaryEntryEntity(
                    title = "Grateful for Small Wins 🌸",
                    content = "Accomplished all my daily goals before sunset! Tried a new sourdough bread recipe that turned out warm and golden. Remembering to celebrate small daily milestones.",
                    dateMs = now,
                    dateFormatted = dateFormat.format(Date(now)),
                    mood = "Grateful",
                    tagsCsv = "Baking, Gratitude, Milestone",
                    isBookmarked = true,
                    paperStyle = "Lined"
                )
            )

            // Initial To-Do Tasks
            dao.insertTodoTask(
                TodoTaskEntity(
                    text = "Morning journal & 10-minute meditation",
                    isCompleted = true,
                    isWeekly = false,
                    priority = "HIGH",
                    dueDateMs = now
                )
            )
            dao.insertTodoTask(
                TodoTaskEntity(
                    text = "Pick up fresh flowers and sourdough bread",
                    isCompleted = false,
                    isWeekly = false,
                    priority = "MEDIUM",
                    dueDateMs = now
                )
            )
            dao.insertTodoTask(
                TodoTaskEntity(
                    text = "Organize bookshelf & warm reading corner",
                    isCompleted = false,
                    isWeekly = true,
                    priority = "MEDIUM",
                    dueDateMs = now + (dayMs * 3)
                )
            )
            dao.insertTodoTask(
                TodoTaskEntity(
                    text = "Review weekly personal reflections & budget",
                    isCompleted = false,
                    isWeekly = true,
                    priority = "HIGH",
                    dueDateMs = now + (dayMs * 5)
                )
            )

            // Initial Events & Birthdays
            dao.insertEventReminder(
                EventReminderEntity(
                    title = "Sarah's Birthday Party 🎂",
                    dateMs = now + (dayMs * 2),
                    isBirthday = true,
                    personName = "Sarah Jenkins",
                    phoneNum = "+15550198234",
                    notes = "Gifts: Leather journal or hand-poured candle."
                )
            )
            dao.insertEventReminder(
                EventReminderEntity(
                    title = "Book Club Evening Discussion 📚",
                    dateMs = now + (dayMs * 4),
                    isBirthday = false,
                    personName = "Book Club Group",
                    notes = "Discuss Chapters 5-8 of 'The Cozy Life'."
                )
            )
            dao.insertEventReminder(
                EventReminderEntity(
                    title = "Uncle David's Birthday 🎈",
                    dateMs = now + (dayMs * 7),
                    isBirthday = true,
                    personName = "David Miller",
                    phoneNum = "+15550123987",
                    notes = "Send warm family wishes and call in the afternoon!"
                )
            )
        }
    }
}
