package com.heroes.gpt.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.heroes.gpt.ui.theme.HeroesTheme
import com.heroes.gpt.ui.viewmodel.HeroesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HeroesTheme(darkMode = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    HeroesApp()
                }
            }
        }
    }
}

@Composable
fun HeroesApp() {
    val viewModel: HeroesViewModel = hiltViewModel()
    val selectedTab by viewModel.selectedTab.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("HEROES AGENTS") },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        HeroesContent(
            selectedTab = selectedTab,
            modifier = Modifier.fillMaxSize().padding(padding)
        )
    }
}

@Composable
fun HeroesContent(selectedTab: Int, modifier: Modifier = Modifier) {
    Text(
        text = "HEROES AGENTS - Unified AI Platform",
        modifier = modifier,
        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    )
}