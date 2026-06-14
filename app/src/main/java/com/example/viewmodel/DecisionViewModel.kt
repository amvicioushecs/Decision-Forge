package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.data.Decision
import com.example.data.DecisionDatabase
import com.example.data.DecisionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DecisionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: DecisionRepository

    init {
        val database = DecisionDatabase.getDatabase(application)
        repository = DecisionRepository(database.decisionDao())
    }

    // List of all past logged decisions
    val allDecisions: StateFlow<List<Decision>> = repository.allDecisions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Active decision during the forge process
    private val _activeDecision = MutableStateFlow<Decision?>(null)
    val activeDecision: StateFlow<Decision?> = _activeDecision.asStateFlow()

    // Active stage during the forge process (1 to 5)
    private val _currentStage = MutableStateFlow(1)
    val currentStage: StateFlow<Int> = _currentStage.asStateFlow()

    // Quick AI Coach Interaction state
    private val _coachResponse = MutableStateFlow("")
    val coachResponse: StateFlow<String> = _coachResponse.asStateFlow()

    private val _isCoachLoading = MutableStateFlow(false)
    val isCoachLoading: StateFlow<Boolean> = _isCoachLoading.asStateFlow()

    // Stage Analysis State
    private val _stageAnalysis = MutableStateFlow<GeminiClient.StageAnalysisResult?>(null)
    val stageAnalysis: StateFlow<GeminiClient.StageAnalysisResult?> = _stageAnalysis.asStateFlow()

    private val _isStageAnalyzing = MutableStateFlow(false)
    val isStageAnalyzing: StateFlow<Boolean> = _isStageAnalyzing.asStateFlow()

    // Local Nudge settings using SharedPreferences
    private val sharedPrefs = application.getSharedPreferences("decision_forge_prefs", Context.MODE_PRIVATE)
    
    private val _nudgeEnabled = MutableStateFlow(sharedPrefs.getBoolean("nudge_enabled", true))
    val nudgeEnabled: StateFlow<Boolean> = _nudgeEnabled.asStateFlow()

    private val _nudgeTime = MutableStateFlow(sharedPrefs.getString("nudge_time", "09:00") ?: "09:00")
    val nudgeTime: StateFlow<String> = _nudgeTime.asStateFlow()

    fun toggleNudge(enabled: Boolean) {
        sharedPrefs.edit().putBoolean("nudge_enabled", enabled).apply()
        _nudgeEnabled.value = enabled
    }

    fun updateNudgeTime(time: String) {
        sharedPrefs.edit().putString("nudge_time", time).apply()
        _nudgeTime.value = time
    }

    // Business Logic for Decision Forge

    fun startNewDecision(title: String) {
        _activeDecision.value = Decision(title = title, currentStage = 1)
        _currentStage.value = 1
    }

    fun loadExistingDecision(decision: Decision) {
        _activeDecision.value = decision
        _currentStage.value = decision.currentStage
    }

    fun clearActiveDecision() {
        _activeDecision.value = null
        _currentStage.value = 1
    }

    fun setStage(stage: Int) {
        _currentStage.value = stage
        _activeDecision.value = _activeDecision.value?.copy(currentStage = stage)
        clearStageAnalysis()
    }

    fun updateActiveStageData(
        facts: String? = null,
        control: String? = null,
        noControl: String? = null,
        vision: String? = null,
        timeline: String? = null,
        primary: String? = null,
        backup: String? = null,
        actions: String? = null,
        values: String? = null
    ) {
        val current = _activeDecision.value ?: return
        val updated = current.copy(
            stage1Facts = facts ?: current.stage1Facts,
            stage2Control = control ?: current.stage2Control,
            stage2NoControl = noControl ?: current.stage2NoControl,
            stage3VisionScenario = vision ?: current.stage3VisionScenario,
            stage3Timeline = timeline ?: current.stage3Timeline,
            stage4PrimaryOption = primary ?: current.stage4PrimaryOption,
            stage4BackupOption = backup ?: current.stage4BackupOption,
            stage5Actions = actions ?: current.stage5Actions,
            stage5Values = values ?: current.stage5Values
        )
        _activeDecision.value = updated
    }

    fun nextStage() {
        val stageObj = _currentStage.value
        if (stageObj < 5) {
            setStage(stageObj + 1)
        }
    }

    fun prevStage() {
        val stageObj = _currentStage.value
        if (stageObj > 1) {
            setStage(stageObj - 1)
        }
    }

    fun triggerStageAnalysis() {
        val decision = _activeDecision.value ?: return
        val current = _currentStage.value
        val stageName = when (current) {
            1 -> "Awareness"
            2 -> "Ownership"
            3 -> "Vision"
            4 -> "Decision"
            5 -> "Alignment"
            else -> "Unknown"
        }
        val inputs = when (current) {
            1 -> mapOf("Facts" to decision.stage1Facts)
            2 -> mapOf("Control" to decision.stage2Control, "No Control" to decision.stage2NoControl)
            3 -> mapOf("Ideal Outcome" to decision.stage3VisionScenario, "Timeline" to decision.stage3Timeline)
            4 -> mapOf("Primary Option" to decision.stage4PrimaryOption, "Backup Option" to decision.stage4BackupOption)
            5 -> mapOf("Initial Actions" to decision.stage5Actions, "Core Values" to decision.stage5Values)
            else -> emptyMap()
        }

        _isStageAnalyzing.value = true
        _stageAnalysis.value = null

        viewModelScope.launch {
            try {
                val result = GeminiClient.analyzeStageInput(current, stageName, inputs)
                _stageAnalysis.value = result
            } catch (e: Exception) {
                Log.e("DecisionViewModel", "Stage analysis failed", e)
            } finally {
                _isStageAnalyzing.value = false
            }
        }
    }

    fun clearStageAnalysis() {
        _stageAnalysis.value = null
        _isStageAnalyzing.value = false
    }

    fun triggerAiAnalysis(onComplete: (Decision) -> Unit = {}) {
        val decision = _activeDecision.value ?: return
        _activeDecision.value = decision.copy(isAnalyzing = true)

        viewModelScope.launch {
            try {
                val analysis = GeminiClient.analyzeDecision(
                    title = decision.title,
                    facts = decision.stage1Facts,
                    control = decision.stage2Control,
                    noControl = decision.stage2NoControl,
                    vision = decision.stage3VisionScenario,
                    timeline = decision.stage3Timeline,
                    primary = decision.stage4PrimaryOption,
                    backup = decision.stage4BackupOption,
                    actions = decision.stage5Actions,
                    values = decision.stage5Values
                )

                // Format string from analysis list
                val biasText = buildString {
                    analysis.biases.forEach { bias ->
                        append("• **${bias.name}**\n")
                        append("  *Insight*: ${bias.description}\n")
                        append("  *Remedy*: ${bias.remedy}\n\n")
                    }
                }

                val scenarioText = buildString {
                    analysis.scenarios.forEach { scenario ->
                        append("• **Scenario**: ${scenario.danger}\n")
                        append("  *Mitigation*: ${scenario.mitigation}\n\n")
                    }
                }

                val finalDecision = decision.copy(
                    aiBiasCheck = biasText,
                    aiRegretScenarios = scenarioText,
                    regretScore = analysis.regretScore,
                    isCompleted = true,
                    isAnalyzing = false,
                    currentStage = 5
                )

                // Save to local Room DB
                val newId = repository.insert(finalDecision)
                val persisted = finalDecision.copy(id = if (decision.id == 0L) newId else decision.id)
                
                _activeDecision.value = persisted
                onComplete(persisted)
            } catch (e: Exception) {
                Log.e("DecisionViewModel", "API failure", e)
                val fallbackDecision = decision.copy(isAnalyzing = false)
                _activeDecision.value = fallbackDecision
            }
        }
    }

    fun deleteDecision(decision: Decision) {
        viewModelScope.launch {
            repository.delete(decision)
        }
    }

    fun askCoach(query: String) {
        if (query.isBlank()) return
        _isCoachLoading.value = true
        _coachResponse.value = ""
        
        viewModelScope.launch {
            try {
                val resp = GeminiClient.quickCoachInput(query)
                _coachResponse.value = resp
            } catch (e: Exception) {
                _coachResponse.value = "Error: Unresolved network error. Please try again."
            } finally {
                _isCoachLoading.value = false
            }
        }
    }

    fun clearCoach() {
        _coachResponse.value = ""
        _isCoachLoading.value = false
    }
}

class DecisionViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DecisionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DecisionViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
