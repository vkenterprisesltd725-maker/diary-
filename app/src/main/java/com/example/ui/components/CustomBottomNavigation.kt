package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SunnyOrange
import com.example.ui.theme.SunnyYellow

enum class DiaryTab(
    val title: String,
    val icon: ImageVector,
    val tag: String
) {
    DIARY("Diary", Icons.Outlined.Book, "nav_diary_tab"),
    TODOS("Todos", Icons.Outlined.Checklist, "nav_todos_tab"),
    EVENTS("Events", Icons.Outlined.Event, "nav_events_tab"),
    SETTINGS("Settings", Icons.Outlined.Settings, "nav_settings_tab")
}

@Composable
fun CustomBottomNavigation(
    selectedTab: DiaryTab,
    onTabSelected: (DiaryTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f

    val glassContainerColor = if (isDark) {
        Color(0xFA27201A)
    } else {
        Color(0xFAFFFFFF)
    }

    val glassBorder = BorderStroke(
        width = 1.5.dp,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.8f),
                SunnyYellow.copy(alpha = 0.5f),
                SunnyOrange.copy(alpha = 0.3f)
            )
        )
    )

    Surface(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = SunnyOrange.copy(alpha = 0.2f),
                spotColor = SunnyYellow.copy(alpha = 0.3f)
            ),
        shape = RoundedCornerShape(28.dp),
        color = glassContainerColor,
        border = glassBorder
    ) {
        NavigationBar(
            modifier = Modifier.clip(RoundedCornerShape(28.dp)),
            containerColor = Color.Transparent,
            tonalElevation = 0.dp
        ) {
            DiaryTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab

                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.12f else 1.0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "TabScale"
                )

                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onTabSelected(tab) },
                    icon = {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.title,
                            modifier = Modifier
                                .size(24.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                        )
                    },
                    label = {
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = SunnyOrange,
                        indicatorColor = SunnyOrange,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier.testTag(tab.tag)
                )
            }
        }
    }
}

