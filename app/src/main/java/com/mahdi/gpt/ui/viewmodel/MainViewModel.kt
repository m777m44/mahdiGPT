package com.mahdi.gpt.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor() : ViewModel() {

    data class ChatMessage(val text: String, val isUser: Boolean)

    var messages = mutableStateOf<MutableList<ChatMessage>>(mutableListOf(
        ChatMessage("مرحبا! أنا mahdi gpt v3.0 — مساعدك الذكي المتخصص في بناء المشاريع الضخمة وتطبيقات APK.", false)
    ))
    var currentTab = mutableStateOf(0)
    var darkMode = mutableStateOf(true)
    var isTyping = mutableStateOf(false)
    var buildProgress = mutableStateOf(0)

    fun sendMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        
        messages.value = messages.value.toMutableList().apply {
            add(ChatMessage(trimmed, true))
        }
        
        isTyping.value = true
        viewModelScope.launch {
            delay(1000)
            val response = generateResponse(trimmed)
            messages.value = messages.value.toMutableList().apply {
                add(ChatMessage(response, false))
            }
            isTyping.value = false
        }
    }

    private fun generateResponse(input: String): String {
        val lower = input.lowercase()
        return when {
            lower.contains("بناء") || lower.contains("مشروع") || lower.contains("تطبيق") || lower.contains("apk") -> 
                "سأبني لك تطبيق APK كامل. أخبرني بالتفاصيل: الاسم، الفكرة، الألوان، الميزات. انتقل لتبويب 'مشروع'."
            lower.contains("كود") || lower.contains("برمجة") || lower.contains("تطوير") -> 
                "أستطيع كتابة أي كود: Android (Kotlin/Java/Compose)، Backend، Frontend، Databases، APIs. اكتب طلبك بالتفصيل."
            lower.contains("تصميم") || lower.contains("ui") || lower.contains("واجهة") -> 
                "أصمم واجهات عصرية: Material 3، Compose، Animations، Dark/Light، Responsive، Accessibility. صف لي الواجهة."
            lower.contains("github") || lower.contains("مستودع") -> 
                "أعمل مع GitHub: إنشاء repos، CI/CD، بناء APK، Releases، branches/PRs. أخبرني بما تريد."
            lower.contains("مرحبا") || lower.contains("أهل") || lower.contains("سلام") -> 
                "أهلاً بك! كيف يمكنني مساعدتك اليوم في بناء مشروعك القادم؟"
            else -> 
                "فهمت: \"$input\". سأقدم خطة عمل، كود كامل، best practices، APK جاهز. أخبرني بالمزيد."
        }
    }

    fun toggleTheme() {
        darkMode.value = !darkMode.value
    }

    fun startBuild() {
        buildProgress.value = 0
        viewModelScope.launch {
            repeat(100) { i ->
                delay(50)
                buildProgress.value = i + 1
            }
        }
    }
}