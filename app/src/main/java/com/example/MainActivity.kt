package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AppLockOverlay
import com.example.ui.components.CustomBottomNavigation
import com.example.ui.components.DiaryTab
import com.example.ui.components.LiquidBackgroundGlow
import com.example.ui.screens.DiaryScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TodoScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: MainViewModel = viewModel()

            val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
            val isLockEnabled by viewModel.isLockEnabled.collectAsStateWithLifecycle()
            val savedPin by viewModel.savedPin.collectAsStateWithLifecycle()
            val isUnlocked by viewModel.isUnlocked.collectAsStateWithLifecycle()

            val diaryEntries by viewModel.allDiaryEntries.collectAsStateWithLifecycle()
            val dailyTasks by viewModel.dailyTasks.collectAsStateWithLifecycle()
            val weeklyTasks by viewModel.weeklyTasks.collectAsStateWithLifecycle()
            val eventReminders by viewModel.allEventReminders.collectAsStateWithLifecycle()

            var selectedTab by remember { mutableStateOf(DiaryTab.DIARY) }

            MyApplicationTheme(darkTheme = isDarkMode) {
                LiquidBackgroundGlow {
                    if (isLockEnabled && !isUnlocked) {
                        AppLockOverlay(
                            savedPin = savedPin,
                            onUnlocked = { viewModel.unlockApp() }
                        )
                    } else {
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            containerColor = androidx.compose.ui.graphics.Color.Transparent,
                            bottomBar = {
                                CustomBottomNavigation(
                                    selectedTab = selectedTab,
                                    onTabSelected = { selectedTab = it }
                                )
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                Crossfade(targetState = selectedTab, label = "TabCrossfade") { tab ->
                                    when (tab) {
                                        DiaryTab.DIARY -> {
                                            DiaryScreen(
                                                entries = diaryEntries,
                                                onAddEntry = { viewModel.addDiaryEntry(it) },
                                                onUpdateEntry = { viewModel.updateDiaryEntry(it) },
                                                onDeleteEntry = { viewModel.deleteDiaryEntry(it) },
                                                isDarkMode = isDarkMode,
                                                onToggleDarkMode = { viewModel.setDarkMode(it) }
                                            )
                                        }
                                        DiaryTab.TODOS -> {
                                            TodoScreen(
                                                dailyTasks = dailyTasks,
                                                weeklyTasks = weeklyTasks,
                                                onAddTask = { viewModel.addTodoTask(it) },
                                                onUpdateTask = { viewModel.updateTodoTask(it) },
                                                onDeleteTask = { viewModel.deleteTodoTask(it) }
                                            )
                                        }
                                        DiaryTab.EVENTS -> {
                                            EventsScreen(
                                                events = eventReminders,
                                                onAddEvent = { viewModel.addEventReminder(it) },
                                                onDeleteEvent = { viewModel.deleteEventReminder(it) }
                                            )
                                        }
                                        DiaryTab.SETTINGS -> {
                                            SettingsScreen(
                                                isDarkMode = isDarkMode,
                                                onToggleDarkMode = { viewModel.setDarkMode(it) },
                                                isLockEnabled = isLockEnabled,
                                                onToggleLockEnabled = { viewModel.setLockEnabled(it) },
                                                pinCode = savedPin,
                                                onSetPinCode = { viewModel.setSavedPin(it) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
