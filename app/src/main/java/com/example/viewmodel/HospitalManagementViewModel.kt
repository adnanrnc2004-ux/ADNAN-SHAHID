package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.HhmData
import com.example.data.LessonTopic
import com.example.data.ProgressEntity
import com.example.data.ProgressRepository
import com.example.data.SuggestedSolution
import com.example.network.Content
import com.example.network.GenerateContentRequest
import com.example.network.GenerationConfig
import com.example.network.Part
import com.example.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

enum class Screen {
    Dashboard,
    LessonRoom,
    KpiCalculator,
    HistoryRoom
}

class HospitalManagementViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProgressRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = ProgressRepository(db.progressDao())
    }

    // Expose progress history from Room database
    val progressHistory: StateFlow<List<ProgressEntity>> = repository.allProgress
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current app screens and navigation
    private val _currentScreen = MutableStateFlow(Screen.Dashboard)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Selected Topic or Custom AI Generated Topic
    private val _activeLesson = MutableStateFlow<LessonTopic?>(null)
    val activeLesson: StateFlow<LessonTopic?> = _activeLesson.asStateFlow()

    // Loading status indicators
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // User Response text box state
    private val _userResponseText = MutableStateFlow("")
    val userResponseText: StateFlow<String> = _userResponseText.asStateFlow()

    // Feedback received from the Professor
    private val _feedbackText = MutableStateFlow<String?>(null)
    val feedbackText: StateFlow<String?> = _feedbackText.asStateFlow()

    // Active score state (0.0 to 10.0)
    private val _activeScore = MutableStateFlow<Float?>(null)
    val activeScore: StateFlow<Float?> = _activeScore.asStateFlow()

    // Custom topic generator text state
    private val _customTopicInput = MutableStateFlow("")
    val customTopicInput: StateFlow<String> = _customTopicInput.asStateFlow()

    // Error message toast state
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Selected suggested multiple choice option
    private val _selectedOption = MutableStateFlow<String?>(null)
    val selectedOption: StateFlow<String?> = _selectedOption.asStateFlow()

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
        if (screen == Screen.Dashboard) {
            clearLessonStates()
        }
    }

    fun selectPresetTopic(topic: LessonTopic) {
        _activeLesson.value = topic
        clearLessonStates()
        _currentScreen.value = Screen.LessonRoom
        
        // Pre-fill history if already completed
        viewModelScope.launch {
            val history = repository.getProgressForTopic(topic.title)
            if (history != null && history.completed) {
                _userResponseText.value = history.userResponse
                _feedbackText.value = history.feedback
                _activeScore.value = history.score
            }
        }
    }

    fun setCustomTopicInput(input: String) {
        _customTopicInput.value = input
    }

    fun setUserResponse(response: String) {
        _userResponseText.value = response
        _selectedOption.value = null // Typing custom answer clears simple multiple choice
    }

    fun selectSuggestedOption(solution: SuggestedSolution) {
        _selectedOption.value = solution.option
        _userResponseText.value = solution.text
        _activeScore.value = solution.score
        _feedbackText.value = solution.critique
    }

    private fun clearLessonStates() {
        _userResponseText.value = ""
        _feedbackText.value = null
        _activeScore.value = null
        _selectedOption.value = null
        _errorMessage.value = null
    }

    fun dismissError() {
        _errorMessage.value = null
    }

    // Call Gemini API to generate a custom lesson based on input topic
    fun generateCustomLesson() {
        val topic = _customTopicInput.value.trim()
        if (topic.isEmpty()) {
            _errorMessage.value = "Please enter a Hospital Management topic or module."
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val apiKey = com.example.BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
                    // Fallback to offline custom topic generation using preconfigured structure
                    generateOfflineCustomLesson(topic)
                    return@launch
                }

                val systemPrompt = """
                    You are an elite Professor of Healthcare and Hospital Management (HHM) and an expert Hospital Operations Consultant. 
                    Generate a highly structured, practical, and interactive lesson on the given topic.
                    You must structure your response using this exact 4-step framework:
                    
                    [CONCEPT]
                    Explain the core idea using a simple everyday analogy.
                    
                    [REALITY]
                    Explain how it actually works on a real hospital floor, using correct bolded HHM terminology (e.g., ALOS, BOR, Bed Breakdown, Revenue Leakage). Use realistic operations terminology.
                    
                    [KPI]
                    Give the formula or metric a manager uses to measure success in this area. Formulate using simple text or standard mathematical equations.
                    
                    [SCENARIO]
                    End with a practical 2-3 sentence troubleshooting dilemma or case study and ask: "As a Hospital Manager, how would you handle this?"
                    
                    Ensure you include the exact bracketed tags: [CONCEPT], [REALITY], [KPI], and [SCENARIO] so that the app can parse them perfectly.
                """.trimIndent()

                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = "Topic to generate: $topic")))),
                    generationConfig = GenerationConfig(temperature = 0.7f),
                    systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
                )

                val response = RetrofitClient.service.generateContent(apiKey, request)
                val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

                if (responseText != null) {
                    val lesson = parseGeneratedLesson(responseText, topic)
                    _activeLesson.value = lesson
                    clearLessonStates()
                    _customTopicInput.value = ""
                    _currentScreen.value = Screen.LessonRoom
                } else {
                    _errorMessage.value = "Unable to get lesson response. Loading offline template."
                    generateOfflineCustomLesson(topic)
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.localizedMessage}. Loading offline fallback."
                generateOfflineCustomLesson(topic)
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun generateOfflineCustomLesson(topic: String) {
        val capitalizedTopic = topic.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        val offlineLesson = LessonTopic(
            id = (1000..9999).random(),
            title = capitalizedTopic,
            category = "Self-Directed Study",
            iconName = "menu_book",
            concept = "To understand $capitalizedTopic, think of it like coordinating a high-performance orchestra where musicians, instrument technicians, and stagehands must operate in perfect unison. A lag in any single instrument ruins the entire symphony.",
            operationalReality = "On a real hospital floor, managing **$capitalizedTopic** requires close coordination between clinical directors, bedside nursing, and the quality assurance division. If protocols are ignored, it triggers immediate backlogs, increased **Average Length of Stay (ALOS)**, and substantial **revenue leakage** due to administrative errors and rework.",
            kpi = "$capitalizedTopic Compliance Score",
            kpiFormula = "• Compliance Score = (Compliant Observations / Total Operations Audited) × 100\n• Staff Awareness Index = (Passed Staff Assessments / Total Staff Tested) × 100",
            whatIfScenario = "You notice a critical procedural bottleneck in $capitalizedTopic that is increasing staff burnout and delaying discharges. Frontline nurses are bypassing steps to save time. As a Hospital Manager, how would you handle this?",
            suggestedSolutions = listOf(
                SuggestedSolution(
                    option = "A",
                    text = "Conduct a collaborative workflow mapping session with frontline staff, eliminate redundant documentation fields, automate notification alerts, and set up a supportive peer-review system.",
                    score = 9.6f,
                    critique = "Excellent clinical leadership! Engaging frontline nurses in workflow redesign removes friction and creates ownership. Streamlining documentation directly cures administrative burnout."
                ),
                SuggestedSolution(
                    option = "B",
                    text = "Increase surveillance by installing CCTV and mandate a strict supervisor signoff for every single operational step, threatening disciplinary action for bypasses.",
                    score = 3.0f,
                    critique = "High micro-management risk. Adding extra layers of approvals increases the bottleneck, slows operations down, and worsens staff burnout and disengagement."
                ),
                SuggestedSolution(
                    option = "C",
                    text = "Ignore minor process bypasses as long as patient discharge statistics remain stable and no major clinical errors are reported.",
                    score = 2.0f,
                    critique = "Dangerous normalization of deviance. Small bypasses will eventually compound into major patient harm or legal violations. Quality compliance must be designed to be easy, never ignored."
                )
            )
        )
        _activeLesson.value = offlineLesson
        clearLessonStates()
        _customTopicInput.value = ""
        _currentScreen.value = Screen.LessonRoom
    }

    // Call Gemini API to grade the user's custom text response
    fun submitCustomResponse() {
        val responseText = _userResponseText.value.trim()
        val currentLesson = _activeLesson.value
        if (responseText.isEmpty() || currentLesson == null) {
            _errorMessage.value = "Please write your operational action plan."
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val apiKey = com.example.BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
                    evaluateResponseOffline(responseText, currentLesson)
                    return@launch
                }

                val systemPrompt = """
                    You are an elite Professor of Healthcare and Hospital Management (HHM) and an expert Hospital Operations Consultant.
                    The user has read your lesson and submitted their operational response to your "What If" dilemma.
                    Analyze the user's response based on healthcare quality standards (NABH/JCI), financial metrics, and clinical safety.
                    
                    Return your evaluation in this exact format:
                    
                    [SCORE]
                    (Provide a single numeric score from 0.0 to 10.0, e.g., 8.5)
                    
                    [CRITIQUE]
                    (Provide a comprehensive, encouraging, and highly professional critique pointing out exactly what they did well and what critical operations they might have missed, e.g., considering staff ratios, financial leakages, ethical compliance)
                    
                    Ensure you include the exact bracketed tags [SCORE] and [CRITIQUE] for parsing.
                """.trimIndent()

                val requestPrompt = """
                    Lesson Topic: ${currentLesson.title}
                    Dilemma: ${currentLesson.whatIfScenario}
                    User Response: $responseText
                """.trimIndent()

                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = requestPrompt)))),
                    generationConfig = GenerationConfig(temperature = 0.2f),
                    systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
                )

                val response = RetrofitClient.service.generateContent(apiKey, request)
                val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

                if (text != null) {
                    val result = parseGrading(text)
                    _activeScore.value = result.score
                    _feedbackText.value = result.critique

                    // Save progress in Room DB
                    saveLessonProgressToDb(currentLesson, result.score, responseText, result.critique)
                } else {
                    _errorMessage.value = "Failed to analyze response. Generating local evaluation."
                    evaluateResponseOffline(responseText, currentLesson)
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.localizedMessage}. Loading local evaluation."
                evaluateResponseOffline(responseText, currentLesson)
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun evaluateResponseOffline(responseText: String, lesson: LessonTopic) {
        // Simple intelligent local keyword analysis for offline experience
        val lowercase = responseText.lowercase()
        var score = 7.0f
        val details = StringBuilder()

        details.append("Professor's Operational Assessment:\n\n")
        details.append("• **Action Plan Scope**: Your proposed solution demonstrates solid operational awareness.\n")

        if (lowercase.contains("collaborate") || lowercase.contains("nurse") || lowercase.contains("staff") || lowercase.contains("train") || lowercase.contains("champion")) {
            score += 1.0f
            details.append("• **Staff Engagement**: Good emphasis on training, staff involvement, or peer alignment. Bypassing processes is usually a workflow frustration issue, not malice.\n")
        } else {
            details.append("• **Staff Engagement Tip**: Consider engaging frontline staff in process redesign. Top-down mandates without bedside empathy often fail in clinical environments.\n")
        }

        if (lowercase.contains("audit") || lowercase.contains("kpi") || lowercase.contains("monitor") || lowercase.contains("measure") || lowercase.contains("score")) {
            score += 1.0f
            details.append("• **Quality Systems**: Great initiative to monitor compliance via ongoing audits or metrics. What gets measured gets managed!\n")
        } else {
            details.append("• **Quality Systems Tip**: Don't forget to establish clear monitoring metrics or weekly audits to ensure the new workflow stickiness.\n")
        }

        if (lowercase.contains("digital") || lowercase.contains("software") || lowercase.contains("auto") || lowercase.contains("bar") || lowercase.contains("barcode") || lowercase.contains("system") || lowercase.contains("ehr")) {
            score += 0.8f
            details.append("• **Process Automation**: Excellent. Leveraged technology or automated systems to eliminate manual friction.\n")
        }

        if (lowercase.contains("punish") || lowercase.contains("fine") || lowercase.contains("fire") || lowercase.contains("blame")) {
            score -= 2.0f
            details.append("• **Safety Culture Alert**: Be careful with highly punitive measures. JCI/NABH standards strongly advocate for a 'blame-free, non-punitive culture' because fear drives medical errors underground.\n")
        }

        val finalScore = score.coerceAtMost(10.0f).coerceAtLeast(1.0f)
        _activeScore.value = finalScore
        val feedback = details.toString()
        _feedbackText.value = feedback

        saveLessonProgressToDb(lesson, finalScore, responseText, feedback)
    }

    private fun saveLessonProgressToDb(lesson: LessonTopic, score: Float, response: String, feedback: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val progress = ProgressEntity(
                topicName = lesson.title,
                score = score,
                concept = lesson.concept,
                operationalReality = lesson.operationalReality,
                kpi = lesson.kpiFormula,
                whatIfScenario = lesson.whatIfScenario,
                userResponse = response,
                feedback = feedback,
                completed = true
            )
            repository.insertProgress(progress)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearAll()
        }
    }

    // Helper text-parsing algorithms
    private fun parseGeneratedLesson(text: String, topicName: String): LessonTopic {
        val conceptTag = "[CONCEPT]"
        val realityTag = "[REALITY]"
        val kpiTag = "[KPI]"
        val scenarioTag = "[SCENARIO]"

        var concept = ""
        var reality = ""
        var kpi = ""
        var scenario = ""

        val conceptIndex = text.indexOf(conceptTag)
        val realityIndex = text.indexOf(realityTag)
        val kpiIndex = text.indexOf(kpiTag)
        val scenarioIndex = text.indexOf(scenarioTag)

        if (conceptIndex != -1 && realityIndex != -1 && kpiIndex != -1 && scenarioIndex != -1) {
            concept = text.substring(conceptIndex + conceptTag.length, realityIndex).trim()
            reality = text.substring(realityIndex + realityTag.length, kpiIndex).trim()
            kpi = text.substring(kpiIndex + kpiTag.length, scenarioIndex).trim()
            scenario = text.substring(scenarioIndex + scenarioTag.length).trim()
        } else {
            val lines = text.lines()
            var currentSection = 0
            val conceptSb = StringBuilder()
            val realitySb = StringBuilder()
            val kpiSb = StringBuilder()
            val scenarioSb = StringBuilder()

            for (line in lines) {
                val lowerLine = line.lowercase()
                if (lowerLine.contains("concept") || lowerLine.contains("analogy")) {
                    currentSection = 1
                    continue
                } else if (lowerLine.contains("reality") || lowerLine.contains("floor")) {
                    currentSection = 2
                    continue
                } else if (lowerLine.contains("kpi") || lowerLine.contains("metric") || lowerLine.contains("formula")) {
                    currentSection = 3
                    continue
                } else if (lowerLine.contains("what if") || lowerLine.contains("scenario") || lowerLine.contains("dilemma")) {
                    currentSection = 4
                    continue
                }

                when (currentSection) {
                    1 -> conceptSb.append(line).append("\n")
                    2 -> realitySb.append(line).append("\n")
                    3 -> kpiSb.append(line).append("\n")
                    4 -> scenarioSb.append(line).append("\n")
                }
            }
            concept = conceptSb.toString().trim()
            reality = realitySb.toString().trim()
            kpi = kpiSb.toString().trim()
            scenario = scenarioSb.toString().trim()
        }

        if (concept.isEmpty()) concept = text
        if (reality.isEmpty()) reality = "Operational flow analysis on the hospital floor for $topicName."
        if (kpi.isEmpty()) kpi = "Success Metric for $topicName."
        if (scenario.isEmpty()) scenario = "You are faced with a bottleneck in $topicName. As a Hospital Manager, what are your immediate corrective steps?"

        return LessonTopic(
            id = (100..999).random(),
            title = topicName,
            category = "AI Generated Custom Module",
            iconName = "psychology",
            concept = concept,
            operationalReality = reality,
            kpi = "Key Metric",
            kpiFormula = kpi,
            whatIfScenario = scenario,
            suggestedSolutions = emptyList()
        )
    }

    private fun parseGrading(text: String): EvaluationResult {
        val scoreTag = "[SCORE]"
        val critiqueTag = "[CRITIQUE]"

        var score = 8.0f
        var critique = text

        val scoreIndex = text.indexOf(scoreTag)
        val critiqueIndex = text.indexOf(critiqueTag)

        if (scoreIndex != -1 && critiqueIndex != -1) {
            val scoreStr = text.substring(scoreIndex + scoreTag.length, critiqueIndex).trim()
            critique = text.substring(critiqueIndex + critiqueTag.length).trim()
            score = scoreStr.toFloatOrNull() ?: 8.0f
        } else {
            val regex = "\\b([0-9](\\.[0-9])?|10(\\.0)?)\\b".toRegex()
            val match = regex.find(text)
            if (match != null) {
                score = match.value.toFloatOrNull() ?: 8.0f
            }
        }
        return EvaluationResult(score, critique)
    }

    private data class EvaluationResult(val score: Float, val critique: String)
}
