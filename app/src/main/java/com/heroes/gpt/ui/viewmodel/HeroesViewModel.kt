package com.heroes.gpt.ui.viewmodel

import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AgentStatus(
    val name: String,
    val isActive: Boolean = false,
    val isCompleted: Boolean = false,
    val progress: Float = 0f,
    val currentTask: String = ""
)

data class BuildResult(
    val success: Boolean,
    val apkPath: String? = null,
    val error: String? = null,
    val rating: Rating = Rating.PENDING
)

enum class Rating {
    PENDING, EXCELLENT, VERY_GOOD, GOOD, AVERAGE, FAIL
}

data class ProjectRequest(
    val type: String, // "calculator", "game", "studio", "gallery", etc.
    val name: String,
    val features: List<String> = emptyList(),
    val language: String = "Kotlin"
)

data class AgentStep(
    val agent: String,
    val status: String,
    val output: String = ""
)

class HeroesViewModel @ViewModelInject constructor() {

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _agentStatuses = MutableStateFlow(listOf<AgentStatus>())
    val agentStatuses: StateFlow<List<AgentStatus>> = _agentStatuses.asStateFlow()

    private val _buildResult = MutableStateFlow<BuildResult?>(null)
    val buildResult: StateFlow<BuildResult?> = _buildResult.asStateFlow()

    private val _agentSteps = MutableStateFlow(listOf<AgentStep>())
    val agentSteps: StateFlow<List<AgentStep>> = _agentSteps.asStateFlow()

    private val _isBuilding = MutableStateFlow(false)
    val isBuilding: StateFlow<Boolean> = _isBuilding.asStateFlow()

    private val _currentProject = MutableStateFlow<ProjectRequest?>(null)
    val currentProject: StateFlow<ProjectRequest?> = _currentProject.asStateFlow()

    fun selectTab(index: Int) {
        _selectedTab.value = index
    }

    fun startBuild(request: ProjectRequest) {
        _currentProject.value = request
        _isBuilding.value = true
        _buildResult.value = null
        _agentSteps.value = emptyList()
        _agentStatuses.value = listOf(
            AgentStatus("Cloud Agent", currentTask = "تحليل المتطلبات..."),
            AgentStatus("GLM Agent", currentTask = "في الانتظار..."),
            AgentStatus("DeepSeek Agent", currentTask = "في الانتظار..."),
            AgentStatus("Build Agent", currentTask = "في الانتظار..."),
            AgentStatus("Emulator Agent", currentTask = "في الانتظار..."),
            AgentStatus("Editor Agent", currentTask = "في الانتظار..."),
            AgentStatus("Fix Agent", currentTask = "في الانتظار..."),
            AgentStatus("Rating Agent", currentTask = "في الانتظار...")
        )

        viewModelScope.launch {
            runAgentPipeline(request)
        }
    }

    private suspend fun runAgentPipeline(request: ProjectRequest) {
        val agents = listOf(
            "Cloud Agent" to "GLM Agent",
            "GLM Agent" to "DeepSeek Agent",
            "DeepSeek Agent" to "Build Agent",
            "Build Agent" to "Emulator Agent",
            "Emulator Agent" to "Editor Agent",
            "Editor Agent" to "Fix Agent",
            "Fix Agent" to "Rating Agent"
        )

        for ((current, next) in agents) {
            updateAgentStatus(current, isActive = true, currentTask = "معالجة...")

            when (current) {
                "Cloud Agent" -> {
                    updateAgentStep("Cloud Agent", "تحليل المتطلبات وتصميم البنية", "تم تحليل المشروع: ${request.type} - ${request.name}")
                    delay(1500)
                    updateAgentStatus(current, isActive = false, isCompleted = true, progress = 1f)
                }
                "GLM Agent" -> {
                    updateAgentStep("GLM Agent", "إنشاء الكود الأساسي وبنية المشروع", "تم إنشاء كود Kotlin + Compose للبنية الأساسية")
                    delay(1500)
                    updateAgentStatus(current, isActive = false, isCompleted = true, progress = 1f)
                }
                "DeepSeek Agent" -> {
                    updateAgentStep("DeepSeek Agent", "تحسين الأكواد وإضافة الميزات المتقدمة", "تم تحسين الأداء وإضافة ميزات احترافية")
                    delay(1500)
                    updateAgentStatus(current, isActive = false, isCompleted = true, progress = 1f)
                }
                "Build Agent" -> {
                    updateAgentStep("Build Agent", "بناء ملف APK وتوقيعه", "تم بناء APK بنجاح: app-release.apk")
                    delay(2000)
                    updateAgentStatus(current, isActive = false, isCompleted = true, progress = 1f)
                }
                "Emulator Agent" -> {
                    updateAgentStep("Emulator Agent", "تشغيل التطبيق في المحاكي واختباره", "تم تشغيل التطبيق في المحاكي بنجاح")
                    delay(1500)
                    updateAgentStatus(current, isActive = false, isCompleted = true, progress = 1f)
                }
                "Editor Agent" -> {
                    updateAgentStep("Editor Agent", "مراجعة الأكواد في المحرر وإصلاح الأخطاء", "تم مراجعة الأكواد وإصلاح الأخطاء البرمجية")
                    delay(1500)
                    updateAgentStatus(current, isActive = false, isCompleted = true, progress = 1f)
                }
                "Fix Agent" -> {
                    updateAgentStep("Fix Agent", "اكتشاف وإصلاح الأخطاء وإعادة التشغيل", "تم إصلاح جميع الأخطاء وإعادة التشغيل بنجاح")
                    delay(1500)
                    updateAgentStatus(current, isActive = false, isCompleted = true, progress = 1f)
                }
                "Rating Agent" -> {
                    updateAgentStep("Rating Agent", "تقييم المشروع النهائي", "التقييم: ممتاز (Excellent)")
                    delay(1000)
                    _buildResult.value = BuildResult(
                        success = true,
                        apkPath = "/storage/emulated/0/Download/HEROES_AGENTS/${request.name}.apk",
                        rating = Rating.EXCELLENT
                    )
                    updateAgentStatus(current, isActive = false, isCompleted = true, progress = 1f)
                    _isBuilding.value = false
                }
            }
        }
    }

    fun rateProject(rating: Rating) {
        val current = _buildResult.value
        if (current != null) {
            _buildResult.value = current.copy(rating = rating)
        }
    }

    private fun updateAgentStatus(name: String, isActive: Boolean = false, isCompleted: Boolean = false, progress: Float = 0f, currentTask: String = "") {
        _agentStatuses.value = _agentStatuses.value.map {
            if (it.name == name) it.copy(isActive = isActive, isCompleted = isCompleted, progress = progress, currentTask = currentTask)
            else it
        }
    }

    private fun updateAgentStep(agent: String, status: String, output: String = "") {
        _agentSteps.value = _agentSteps.value + AgentStep(agent, status, output)
    }

    fun resetBuild() {
        _isBuilding.value = false
        _buildResult.value = null
        _agentSteps.value = emptyList()
        _agentStatuses.value = _agentStatuses.value.map { it.copy(isActive = false, isCompleted = false, progress = 0f, currentTask = "في الانتظار...") }
    }
}