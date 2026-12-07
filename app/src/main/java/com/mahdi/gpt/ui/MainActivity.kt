package com.mahdi.gpt.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.icons.Icons
import androidx.compose.material3.icons.filled.Chat
import androidx.compose.material3.icons.filled.Code
import androidx.compose.material3.icons.filled.Construction
import androidx.compose.material3.icons.filled.Delete
import androidx.compose.material3.icons.filled.Edit
import androidx.compose.material3.icons.filled.Folder
import androidx.compose.material3.icons.filled.Keyboard
import androidx.compose.material3.icons.filled.Mic
import androidx.compose.material3.icons.filled.Send
import androidx.compose.material3.icons.filled.Settings
import androidx.compose.material3.icons.filled.Terminal
import androidx.compose.runtime.Composable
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.mahdi.gpt.R
import com.mahdi.gpt.ui.theme.Theme
import com.mahdi.gpt.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by hiltViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Theme {
                Scaffold(
                    topBar = { MainTopAppBar(viewModel) },
                    bottomBar = { MainBottomBar(viewModel) }
                ) { padding ->
                    MainScreen(viewModel, padding)
                }
            }
        }
    }
}

@Composable
fun MainTopAppBar(viewModel: MainViewModel) {
    TopAppBar(
        title = { Text("mahdi gpt", fontWeight = FontWeight.Bold) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        actions = {
            IconButton(onClick = { viewModel.toggleTheme() }) {
                Icon(
                    imageVector = if (viewModel.darkMode.value) Icons.Default.WbSunny else Icons.Default.DarkMode,
                    contentDescription = "Toggle theme"
                )
            }
        }
    )
}

@Composable
fun MainBottomBar(viewModel: MainViewModel) {
    NavigationBar {
        val tabs = listOf(
            TabItem("محادثة", Icons.Default.Chat, 0),
            TabItem("مشروع", Icons.Default.Folder, 1),
            TabItem("بناء", Icons.Default.Construction, 2),
            TabItem("محرر", Icons.Default.Code, 3),
            TabItem("Terminal", Icons.Default.Terminal, 4),
            TabItem("Snippets", Icons.Default.Edit, 5),
            TabItem("إعدادات", Icons.Default.Settings, 6)
        )
        tabs.forEach { tab ->
            NavigationBarItem(
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label, fontSize = 10.sp) },
                selected = viewModel.currentTab.value == tab.index,
                onClick = { viewModel.currentTab.value = tab.index }
            )
        }
    }
}

data class TabItem(val label: String, val icon: ImageVector, val index: Int)

@Composable
fun MainScreen(viewModel: MainViewModel, padding: androidx.compose.ui.unit.WindowInsets) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp)
    ) {
        when (viewModel.currentTab.value) {
            0 -> ChatScreen(viewModel)
            1 -> ProjectScreen(viewModel)
            2 -> BuildScreen(viewModel)
            3 -> CodeEditorScreen(viewModel)
            4 -> TerminalScreen(viewModel)
            5 -> SnippetsScreen(viewModel)
            6 -> SettingsScreen(viewModel)
        }
    }
}

@Composable
fun ChatScreen(viewModel: MainViewModel) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick actions
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("بناء APK", "توليد كود", "تصميم UI", "إصلاح خطأ", "شرح كود", "تحسين أداء").forEach { action ->
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                ) {
                    Text(
                        text = action,
                        modifier = Modifier.padding(16.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Chat messages
        viewModel.messages.value.forEach { msg ->
            ChatBubble(message = msg.text, isUser = msg.isUser)
        }

        // Typing indicator
        if (viewModel.isTyping.value) {
            ChatBubble(message = "mahdi gpt يكتب...", isUser = false)
        }
    }
}

@Composable
fun ChatBubble(message: String, isUser: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest
        )
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(16.dp),
            color = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            fontSize = 14.sp
        )
    }
}

@Composable
fun ProjectScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("🚀 بناء مشروع جديد", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        
        // Form fields would go here
        Text("Project form - use the Java version for full functionality", fontSize = 14.sp)
    }
}

@Composable
fun BuildScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("🔨 بناء APK / AAB", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        
        CircularProgressIndicator(
            progress = viewModel.buildProgress.value / 100f,
            modifier = Modifier.fillMaxWidth()
        )
        
        Text("Progress: ${viewModel.buildProgress.value}%", fontSize = 14.sp)
        
        Button(onClick = { viewModel.startBuild() }) {
            Text("بدء البناء", fontSize = 16.sp)
        }
    }
}

@Composable
fun CodeEditorScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("📝 محرر الكود", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Code editor - use the Java version for full functionality", fontSize = 14.sp)
    }
}

@Composable
fun TerminalScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("$ Terminal", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Terminal - use the Java version for full functionality", fontSize = 14.sp)
    }
}

@Composable
fun SnippetsScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("📚 مكتبة Snippets", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Snippets library - use the Java version for full functionality", fontSize = 14.sp)
    }
}

@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("⚙️ الإعدادات", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Settings - use the Java version for full functionality", fontSize = 14.sp)
    }
}