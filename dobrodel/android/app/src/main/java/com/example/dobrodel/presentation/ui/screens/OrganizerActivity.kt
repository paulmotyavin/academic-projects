package com.example.dobrodel.presentation.ui.screens

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.dobrodel.presentation.ui.theme.Brilliant
import com.example.dobrodel.presentation.ui.theme.DobroDelTheme
import com.example.dobrodel.presentation.ui.theme.Lavender
import com.example.dobrodel.presentation.ui.theme.VioletBlue
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OrganizerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val projectId = intent.getIntExtra("PROJECT_ID", -1)
        if (projectId != -1) {
            val detailIntent = Intent(this, DetailProjectActivity::class.java).apply {
                putExtra("PROJECT_ID", projectId)
            }
            startActivity(detailIntent)
            intent.removeExtra("PROJECT_ID")
        }

        setContent {
            DobroDelTheme {
                OrganizerScreen()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.getIntExtra("PROJECT_ID", -1)?.let { projectId ->
            if (projectId != -1) {
                val detailIntent = Intent(this, DetailProjectActivity::class.java).apply {
                    putExtra("PROJECT_ID", projectId)
                }
                startActivity(detailIntent)
                intent.removeExtra("PROJECT_ID")
            }
        }
    }
}

@Composable
fun OrganizerScreen() {
    val navController = rememberNavController()
    var selectedTab by remember { mutableStateOf(OrganizerTabs.PROJECTS) }

    LaunchedEffect(selectedTab) {
        navController.navigate(selectedTab.route) {
            popUpTo(navController.graph.startDestinationId)
            launchSingleTop = true
        }
    }

    Scaffold(
        bottomBar = {
            OrganizerBottomNavigationBar(
                selectedTab,
                onTabSelected = { selectedTab = it })
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            NavHost(
                navController = navController,
                startDestination = OrganizerTabs.PROJECTS.route
            ) {
                composable(OrganizerTabs.PROJECTS.route) { ProjectScreen() }
                composable(OrganizerTabs.ANALYTICS.route) { StatisticsScreen() }
                composable(OrganizerTabs.PROFILE.route) { ProfileScreen() }
            }
        }
    }
}

@Composable
private fun OrganizerBottomNavigationBar(
    selectedTab: OrganizerTabs,
    onTabSelected: (OrganizerTabs) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier
            .height(80.dp)
            .border(BorderStroke(width = 1.dp, color = VioletBlue))
            .background(
                color = Color.White,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            ),
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        OrganizerTabs.values().forEach { tab ->
            NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.title,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = tab.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Brilliant,
                    selectedTextColor = Brilliant,
                    unselectedIconColor = VioletBlue.copy(alpha = 0.6f),
                    unselectedTextColor = VioletBlue.copy(alpha = 0.6f),
                    indicatorColor = Lavender.copy(alpha = 0.2f)
                ),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

private enum class OrganizerTabs(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    PROJECTS("projects", "Проекты", Icons.Default.List),
    ANALYTICS("analytics", "Статистика", Icons.Default.Insights),
    PROFILE("profile", "Профиль", Icons.Default.Person)
}


@Composable
private fun AnalyticsScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Аналитика проектов", color = VioletBlue)
    }
}