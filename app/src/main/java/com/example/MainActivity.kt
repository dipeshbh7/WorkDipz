package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.InboxScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TimelineScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SereneBackground
import com.example.ui.theme.SereneLevel1Card
import com.example.ui.theme.SereneLevel2Overlay
import com.example.ui.theme.SerenePrimary
import com.example.ui.viewmodel.TaskViewModel

class MainActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge layout
        enableEdgeToEdge()
        
        // Instantiate the single-source ViewModel using factory
        val viewModel: TaskViewModel by viewModels {
            TaskViewModel.Factory(application)
        }
        
        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            MyApplicationTheme(darkTheme = isDarkMode) {
                var currentTab by remember { mutableStateOf(NavigationTab.TIMELINE) }
                
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        SereneBottomBar(
                            selectedTab = currentTab,
                            onTabSelected = { currentTab = it }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                    ) {
                        when (currentTab) {
                            NavigationTab.INBOX -> InboxScreen(viewModel = viewModel)
                            NavigationTab.TIMELINE -> TimelineScreen(viewModel = viewModel)
                            NavigationTab.SETTINGS -> SettingsScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

enum class NavigationTab {
    INBOX,
    TIMELINE,
    SETTINGS
}

@Composable
fun SereneBottomBar(
    selectedTab: NavigationTab,
    onTabSelected: (NavigationTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = MaterialTheme.colorScheme.surface
    val dividerColor = MaterialTheme.colorScheme.surfaceVariant
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(bgColor),
        color = bgColor,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Divider(color = dividerColor, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Inbox Tab
                BottomNavItem(
                    icon = Icons.Default.Inbox,
                    isSelected = selectedTab == NavigationTab.INBOX,
                    onClick = { onTabSelected(NavigationTab.INBOX) },
                    contentDescription = "Inbox tab",
                    modifier = Modifier.testTag("inbox_tab")
                )

                // Timeline Calendar Tab
                BottomNavItem(
                    icon = Icons.Default.CalendarToday,
                    isSelected = selectedTab == NavigationTab.TIMELINE,
                    onClick = { onTabSelected(NavigationTab.TIMELINE) },
                    contentDescription = "Timeline tab",
                    modifier = Modifier.testTag("timeline_tab")
                )

                // Settings Tab
                BottomNavItem(
                    icon = Icons.Default.Settings,
                    isSelected = selectedTab == NavigationTab.SETTINGS,
                    onClick = { onTabSelected(NavigationTab.SETTINGS) },
                    contentDescription = "Settings tab",
                    modifier = Modifier.testTag("settings_tab")
                )
            }
        }
    }
}

@Composable
fun BottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    Box(
        modifier = modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(if (isSelected) primaryColor.copy(alpha = 0.15f) else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isSelected) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
    }
}
