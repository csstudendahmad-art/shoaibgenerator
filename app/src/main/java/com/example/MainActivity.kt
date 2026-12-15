package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.ui.screens.AiAnalysisScreen
import com.example.ui.screens.AiSeoScreen
import com.example.ui.screens.BatchProcessingScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.safeDrawing
import androidx.lifecycle.viewmodel.compose.viewModel

enum class MainNavTab(val title: String) {
    STUDIO("Studio"),
    TEMPLATES("Templates"),
    BATCH("Batch"),
    SEO("AI SEO"),
    AI_LAB("AI Lab")
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory App Check initialization with launch intent BEFORE setContent or ViewModels/Firebase
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val viewModel: MainViewModel = viewModel()
                MainAppContainer(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppContainer(viewModel: MainViewModel) {
    var currentTab by rememberSaveable { mutableStateOf(MainNavTab.STUDIO) }

    // Predictive back navigation handling: if not on studio, return to Studio
    BackHandler(enabled = currentTab != MainNavTab.STUDIO) {
        currentTab = MainNavTab.STUDIO
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = currentTab == MainNavTab.STUDIO,
                    onClick = { currentTab = MainNavTab.STUDIO },
                    icon = { Icon(Icons.Default.Brush, contentDescription = "Studio") },
                    label = { Text(MainNavTab.STUDIO.title) },
                    modifier = Modifier.testTag("nav_studio"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    )
                )

                NavigationBarItem(
                    selected = currentTab == MainNavTab.TEMPLATES,
                    onClick = { currentTab = MainNavTab.TEMPLATES },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Templates") },
                    label = { Text(MainNavTab.TEMPLATES.title) },
                    modifier = Modifier.testTag("nav_templates"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    )
                )

                NavigationBarItem(
                    selected = currentTab == MainNavTab.BATCH,
                    onClick = { currentTab = MainNavTab.BATCH },
                    icon = { Icon(Icons.Default.DynamicFeed, contentDescription = "Batch") },
                    label = { Text(MainNavTab.BATCH.title) },
                    modifier = Modifier.testTag("nav_batch"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    )
                )

                NavigationBarItem(
                    selected = currentTab == MainNavTab.SEO,
                    onClick = { currentTab = MainNavTab.SEO },
                    icon = { Icon(Icons.Default.TrendingUp, contentDescription = "SEO") },
                    label = { Text(MainNavTab.SEO.title) },
                    modifier = Modifier.testTag("nav_seo"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.tertiary,
                        selectedTextColor = MaterialTheme.colorScheme.tertiary,
                        indicatorColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
                    )
                )

                NavigationBarItem(
                    selected = currentTab == MainNavTab.AI_LAB,
                    onClick = { currentTab = MainNavTab.AI_LAB },
                    icon = { Icon(Icons.Default.Psychology, contentDescription = "AI Lab") },
                    label = { Text(MainNavTab.AI_LAB.title) },
                    modifier = Modifier.testTag("nav_ai_lab"),
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.secondary,
                        selectedTextColor = MaterialTheme.colorScheme.secondary,
                        indicatorColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                MainNavTab.STUDIO -> StudioScreen(
                    viewModel = viewModel,
                    onNavigateToSeo = { currentTab = MainNavTab.SEO }
                )
                MainNavTab.TEMPLATES -> TemplatesScreen(
                    viewModel = viewModel,
                    onTemplateApplied = { currentTab = MainNavTab.STUDIO }
                )
                MainNavTab.BATCH -> BatchProcessingScreen(viewModel = viewModel)
                MainNavTab.SEO -> AiSeoScreen(
                    viewModel = viewModel,
                    onApplyTitleToThumbnail = { currentTab = MainNavTab.STUDIO }
                )
                MainNavTab.AI_LAB -> AiAnalysisScreen(viewModel = viewModel)
            }
        }
    }
}
