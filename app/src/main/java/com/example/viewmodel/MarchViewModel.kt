package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CaseGeneratorEngine
import com.example.data.MarchProtocolsRepository
import com.example.data.PreferencesRepository
import com.example.data.UserPreferences
import com.example.model.CarePhase
import com.example.model.DebriefRecord
import com.example.model.DifficultyLevel
import com.example.model.MarchLetter
import com.example.model.StepAnswerRecord
import com.example.model.TacticalCaseScenario
import com.example.model.TacticalEnvironment
import com.example.model.TourniquetEntry
import com.example.model.VictimVitals
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RootTab {
    PROTOCOL,
    SIMULATOR,
    TOOLS,
    HISTORY
}

sealed interface AppDestination {
    data object Tabs : AppDestination
    data class LetterDetail(val letter: MarchLetter) : AppDestination
    data object ActiveSimulation : AppDestination
    data class Debrief(val debriefId: String) : AppDestination
}

data class ActiveSimulationState(
    val scenario: TacticalCaseScenario,
    val selectedVictimIndex: Int = 0,
    val victimVitalsMap: Map<String, VictimVitals> = emptyMap(),
    val selectedStepId: String? = null,
    val selectedDiagnosisIndex: Int? = null,
    val selectedInterventionIndex: Int? = null,
    val answeredRecords: Map<String, StepAnswerRecord> = emptyMap(), // key = stepId
    val elapsedSeconds: Int = 0,
    val timeToHemorrhageControlSeconds: Int? = null,
    val lastWarningMessage: String? = null,
    val isFinished: Boolean = false
)

data class GeneratorConfig(
    val environment: TacticalEnvironment = TacticalEnvironment.URBAN_NIGHT,
    val carePhase: CarePhase = CarePhase.TFC,
    val difficulty: DifficultyLevel = DifficultyLevel.INTERMEDIATE,
    val victimCount: Int = 1
)

class MarchViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    private val _selectedTab = MutableStateFlow(RootTab.PROTOCOL)
    val selectedTab: StateFlow<RootTab> = _selectedTab.asStateFlow()

    private val _destination = MutableStateFlow<AppDestination>(AppDestination.Tabs)
    val destination: StateFlow<AppDestination> = _destination.asStateFlow()

    private val _activeCarePhase = MutableStateFlow(CarePhase.TFC)
    val activeCarePhase: StateFlow<CarePhase> = _activeCarePhase.asStateFlow()

    // Track completed interactive checklist steps per letter (in-session practice)
    private val _completedProtocolSteps = MutableStateFlow<Set<String>>(emptySet())
    val completedProtocolSteps: StateFlow<Set<String>> = _completedProtocolSteps.asStateFlow()

    // Track quick check answers in LetterDetail: questionId -> selectedOptionIndex
    private val _quickCheckAnswers = MutableStateFlow<Map<String, Int>>(emptyMap())
    val quickCheckAnswers: StateFlow<Map<String, Int>> = _quickCheckAnswers.asStateFlow()

    // Case Generator configuration
    private val _generatorConfig = MutableStateFlow(GeneratorConfig())
    val generatorConfig: StateFlow<GeneratorConfig> = _generatorConfig.asStateFlow()

    // Live simulation state
    private val _simulationState = MutableStateFlow<ActiveSimulationState?>(null)
    val simulationState: StateFlow<ActiveSimulationState?> = _simulationState.asStateFlow()

    // Completed debrief records (session log)
    private val _debriefHistory = MutableStateFlow<List<DebriefRecord>>(emptyList())
    val debriefHistory: StateFlow<List<DebriefRecord>> = _debriefHistory.asStateFlow()

    // Multi-victim tourniquet timer tool
    private val _tourniquets = MutableStateFlow<List<TourniquetEntry>>(emptyList())
    val tourniquets: StateFlow<List<TourniquetEntry>> = _tourniquets.asStateFlow()

    // Live tick for timers (tourniquets + simulation clock)
    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private var clockJob: Job? = null

    init {
        startTicker()
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                _activeCarePhase.value = prefs.defaultPhase
                _generatorConfig.update {
                    it.copy(carePhase = prefs.defaultPhase, difficulty = prefs.defaultDifficulty)
                }
            }
        }
    }

    private fun startTicker() {
        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _nowMillis.value = System.currentTimeMillis()
                _simulationState.update { sim ->
                    if (sim != null && !sim.isFinished && _destination.value is AppDestination.ActiveSimulation) {
                        sim.copy(elapsedSeconds = sim.elapsedSeconds + 1)
                    } else {
                        sim
                    }
                }
            }
        }
    }

    // Navigation helpers
    fun selectTab(tab: RootTab) {
        _selectedTab.value = tab
        _destination.value = AppDestination.Tabs
    }

    fun openLetter(letter: MarchLetter) {
        _destination.value = AppDestination.LetterDetail(letter)
    }

    fun openDebrief(debriefId: String) {
        _destination.value = AppDestination.Debrief(debriefId)
    }

    fun navigateBack() {
        when (_destination.value) {
            is AppDestination.LetterDetail -> _destination.value = AppDestination.Tabs
            is AppDestination.ActiveSimulation -> _destination.value = AppDestination.Tabs
            is AppDestination.Debrief -> {
                _selectedTab.value = RootTab.HISTORY
                _destination.value = AppDestination.Tabs
            }
            is AppDestination.Tabs -> Unit
        }
    }

    // Preferences
    fun toggleDarkMode() {
        viewModelScope.launch {
            prefsRepo.setDarkMode(!preferences.value.darkMode)
        }
    }

    fun setCarePhase(phase: CarePhase) {
        _activeCarePhase.value = phase
        viewModelScope.launch { prefsRepo.setDefaultPhase(phase) }
    }

    fun setDefaultDifficulty(difficulty: DifficultyLevel) {
        _generatorConfig.update { it.copy(difficulty = difficulty) }
        viewModelScope.launch { prefsRepo.setDefaultDifficulty(difficulty) }
    }

    // Interactive Protocol Checklist
    fun toggleProtocolStep(stepId: String) {
        _completedProtocolSteps.update { current ->
            if (stepId in current) current - stepId else current + stepId
        }
    }

    fun resetLetterChecklist(letter: MarchLetter) {
        val ids = MarchProtocolsRepository.getProtocol(letter).steps.map { it.id }.toSet()
        _completedProtocolSteps.update { it - ids }
    }

    fun answerQuickCheck(questionId: String, optionIndex: Int) {
        _quickCheckAnswers.update { it + (questionId to optionIndex) }
    }

    // Case Generator Controls
    fun updateEnvironment(env: TacticalEnvironment) {
        _generatorConfig.update { it.copy(environment = env) }
    }

    fun updateGeneratorPhase(phase: CarePhase) {
        _generatorConfig.update { it.copy(carePhase = phase) }
    }

    fun updateDifficulty(diff: DifficultyLevel) {
        _generatorConfig.update { it.copy(difficulty = diff) }
    }

    fun updateVictimCount(count: Int) {
        _generatorConfig.update { it.copy(victimCount = count.coerceIn(1, 3)) }
    }

    fun generateAndStartCase() {
        val cfg = _generatorConfig.value
        val scenario = CaseGeneratorEngine.generateScenario(
            environment = cfg.environment,
            carePhase = cfg.carePhase,
            difficulty = cfg.difficulty,
            victimCount = cfg.victimCount
        )
        startScenario(scenario)
    }

    fun startPresetCase(difficulty: DifficultyLevel, victims: Int, env: TacticalEnvironment, phase: CarePhase) {
        val scenario = CaseGeneratorEngine.generateScenario(
            environment = env,
            carePhase = phase,
            difficulty = difficulty,
            victimCount = victims
        )
        startScenario(scenario)
    }

    private fun startScenario(scenario: TacticalCaseScenario) {
        val vitalsMap = scenario.victims.associate { it.id to it.initialVitals }
        val firstStepId = scenario.victims.firstOrNull()?.decisionSteps?.firstOrNull()?.id
        _simulationState.value = ActiveSimulationState(
            scenario = scenario,
            selectedVictimIndex = 0,
            victimVitalsMap = vitalsMap,
            selectedStepId = firstStepId,
            elapsedSeconds = 0
        )
        _destination.value = AppDestination.ActiveSimulation
    }

    fun resumeActiveSimulationIfAny() {
        if (_simulationState.value != null && _simulationState.value?.isFinished == false) {
            _destination.value = AppDestination.ActiveSimulation
        }
    }

    // Simulation interactions
    fun selectVictim(index: Int) {
        _simulationState.update { sim ->
            if (sim == null) return@update null
            val safeIdx = index.coerceIn(0, sim.scenario.victims.lastIndex)
            val victim = sim.scenario.victims[safeIdx]
            val nextUnanswered = victim.decisionSteps.firstOrNull { it.id !in sim.answeredRecords }
                ?: victim.decisionSteps.firstOrNull()
            sim.copy(
                selectedVictimIndex = safeIdx,
                selectedStepId = nextUnanswered?.id,
                selectedDiagnosisIndex = null,
                selectedInterventionIndex = null,
                lastWarningMessage = null
            )
        }
    }

    fun selectSimulationStep(stepId: String) {
        _simulationState.update { sim ->
            if (sim == null) return@update null
            sim.copy(
                selectedStepId = stepId,
                selectedDiagnosisIndex = null,
                selectedInterventionIndex = null,
                lastWarningMessage = null
            )
        }
    }

    fun selectDiagnosisOption(index: Int) {
        _simulationState.update { it?.copy(selectedDiagnosisIndex = index) }
    }

    fun selectInterventionOption(index: Int) {
        _simulationState.update { it?.copy(selectedInterventionIndex = index) }
    }

    fun submitCurrentDecision() {
        val sim = _simulationState.value ?: return
        val victim = sim.scenario.victims.getOrNull(sim.selectedVictimIndex) ?: return
        val step = victim.decisionSteps.find { it.id == sim.selectedStepId } ?: return
        if (step.id in sim.answeredRecords) return
        val diagIdx = sim.selectedDiagnosisIndex ?: return
        val intvIdx = sim.selectedInterventionIndex ?: return

        val diagCorrect = diagIdx == step.correctDiagnosisIndex
        val intvCorrect = intvIdx == step.correctInterventionIndex

        // Check MARCH priority violation: did the trainee answer a later letter while an earlier critical M/A/R step is still unanswered for this victim?
        val earlierPendingCritical = victim.decisionSteps.firstOrNull {
            it.letter.priorityOrder < step.letter.priorityOrder &&
                it.isCriticalLifeThreat &&
                it.id !in sim.answeredRecords
        }
        val sequenceViolation = earlierPendingCritical != null

        val record = StepAnswerRecord(
            victimCallsign = victim.callsign,
            stepId = step.id,
            letter = step.letter,
            selectedDiagnosisIndex = diagIdx,
            diagnosisCorrect = diagCorrect,
            selectedInterventionIndex = intvIdx,
            interventionCorrect = intvCorrect,
            sequenceViolation = sequenceViolation,
            timestampSeconds = sim.elapsedSeconds,
            diagnosisFeedback = step.diagnosisRationale,
            interventionFeedback = step.interventionRationale,
            expectedDiagnosis = step.diagnosisOptions[step.correctDiagnosisIndex],
            expectedIntervention = step.interventionOptions[step.correctInterventionIndex]
        )

        // Update dynamic vitals
        val currentVitals = sim.victimVitalsMap[victim.id] ?: victim.initialVitals
        val newVitals = if (intvCorrect) {
            currentVitals.copy(
                heartRate = (currentVitals.heartRate + step.hrDeltaOnFix).coerceIn(66, 155),
                respRate = (currentVitals.respRate + step.rrDeltaOnFix).coerceIn(12, 40),
                spO2 = (currentVitals.spO2 + step.spo2DeltaOnFix).coerceIn(72, 99),
                systolicBP = (currentVitals.systolicBP + step.bpDeltaOnFix).coerceIn(62, 130),
                radialPulse = if (currentVitals.systolicBP + step.bpDeltaOnFix >= 95) "Fuerte y regular" else "Débil pero palpable"
            )
        } else {
            currentVitals.copy(
                heartRate = (currentVitals.heartRate + 6).coerceIn(68, 160),
                respRate = (currentVitals.respRate + 2).coerceIn(12, 42),
                spO2 = (currentVitals.spO2 - 3).coerceIn(68, 99),
                systolicBP = (currentVitals.systolicBP - 5).coerceIn(58, 130),
                radialPulse = if (currentVitals.systolicBP - 5 < 82) "Ausente (solo carotídeo)" else "Muy débil"
            )
        }

        val updatedMap = sim.victimVitalsMap + (victim.id to newVitals)
        val updatedAnswers = sim.answeredRecords + (step.id to record)

        val newHemorrhageTime = if (sim.timeToHemorrhageControlSeconds == null && step.letter == MarchLetter.M && intvCorrect) {
            sim.elapsedSeconds
        } else {
            sim.timeToHemorrhageControlSeconds
        }

        val warning = if (sequenceViolation && earlierPendingCritical != null) {
            "Alerta de prioridad MARCH: trataste ${step.letter.code} antes de controlar ${earlierPendingCritical.letter.code} (${earlierPendingCritical.letter.shortTitle})."
        } else null

        // Auto-add tourniquet to live field tracker if applied correctly during simulation!
        if (step.appliesTourniquet && intvCorrect) {
            val label = "${victim.callsign} (${sim.scenario.code})"
            if (_tourniquets.value.none { it.victimLabel == label && it.limbLocation == step.region.label }) {
                _tourniquets.update {
                    listOf(
                        TourniquetEntry(
                            victimLabel = label,
                            limbLocation = step.region.label,
                            note = "Aplicado en simulación ${sim.scenario.carePhase.code}"
                        )
                    ) + it
                }
            }
        }

        _simulationState.value = sim.copy(
            victimVitalsMap = updatedMap,
            answeredRecords = updatedAnswers,
            timeToHemorrhageControlSeconds = newHemorrhageTime,
            lastWarningMessage = warning
        )
    }

    fun advanceToNextPendingStepOrFinish() {
        val sim = _simulationState.value ?: return
        val victim = sim.scenario.victims[sim.selectedVictimIndex]
        val nextInVictim = victim.decisionSteps.firstOrNull { it.id !in sim.answeredRecords }
        if (nextInVictim != null) {
            selectSimulationStep(nextInVictim.id)
            return
        }
        // Check other victims
        val nextVictimIdx = sim.scenario.victims.indexOfFirst { v ->
            v.decisionSteps.any { it.id !in sim.answeredRecords }
        }
        if (nextVictimIdx >= 0) {
            selectVictim(nextVictimIdx)
        } else {
            finishSimulation()
        }
    }

    fun finishSimulation() {
        val sim = _simulationState.value ?: return
        val records = sim.answeredRecords.values.toList()
        val totalSteps = sim.scenario.victims.sumOf { it.decisionSteps.size }.coerceAtLeast(1)

        var earnedPoints = 0f
        val maxPoints = totalSteps * 10f
        val criticalErrors = mutableListOf<String>()

        records.forEach { rec ->
            if (rec.diagnosisCorrect) earnedPoints += 4f
            if (rec.interventionCorrect) earnedPoints += 5f
            if (!rec.sequenceViolation) earnedPoints += 1f
            if (!rec.interventionCorrect) {
                criticalErrors.add("${rec.victimCallsign} [${rec.letter.code}]: Intervención incorrecta. Debía aplicarse: ${rec.expectedIntervention}")
            }
            if (rec.sequenceViolation) {
                criticalErrors.add("${rec.victimCallsign} [${rec.letter.code}]: Violación de prioridad secuencial M-A-R-C-H.")
            }
        }

        val score = ((earnedPoints / maxPoints) * 100f).toInt().coerceIn(0, 100)
        val perLetter = MarchLetter.entries.associateWith { letter ->
            val letterRecords = records.filter { it.letter == letter }
            if (letterRecords.isEmpty()) 1f
            else {
                val hits = letterRecords.count { it.diagnosisCorrect && it.interventionCorrect } +
                    letterRecords.count { it.diagnosisCorrect xor it.interventionCorrect } * 0.5f
                (hits / letterRecords.size.toFloat()).coerceIn(0f, 1f)
            }
        }

        val mistBuilder = buildString {
            appendLine("=== REPORTE RADIO MIST · ${sim.scenario.code} ===")
            appendLine("Escenario: ${sim.scenario.environment.label} (${sim.scenario.carePhase.code})")
            appendLine("Duración atención: ${sim.elapsedSeconds} s")
            sim.scenario.victims.forEach { v ->
                val vt = sim.victimVitalsMap[v.id] ?: v.initialVitals
                val treated = records.filter { it.victimCallsign == v.callsign }
                appendLine()
                appendLine("[${v.callsign}] ${v.roleLabel} · ${v.triageTag.priorityTag}")
                appendLine("M: ${v.mechanismOfInjury}")
                appendLine("I: ${v.hotspots.joinToString { "${it.region.label} (${it.letter.code})" }}")
                appendLine("S: FC ${vt.heartRate} | FR ${vt.respRate} | SpO₂ ${vt.spO2}% | PA ${vt.systolicBP} | AVPU ${vt.avpu}")
                appendLine("T: ${treated.joinToString { "${it.letter.code}:${if (it.interventionCorrect) "OK" else "Revisar"}" }}")
            }
        }

        val debrief = DebriefRecord(
            scenarioCode = sim.scenario.code,
            scenarioTitle = sim.scenario.title,
            environmentLabel = sim.scenario.environment.shortLabel,
            difficulty = sim.scenario.difficulty,
            victimCount = sim.scenario.victims.size,
            overallScore = score,
            totalDurationSeconds = sim.elapsedSeconds,
            timeToHemorrhageControlSeconds = sim.timeToHemorrhageControlSeconds,
            perLetterAccuracy = perLetter,
            criticalErrors = criticalErrors,
            answerRecords = records,
            mistReportText = mistBuilder.trim()
        )

        _debriefHistory.update { listOf(debrief) + it }
        _simulationState.value = sim.copy(isFinished = true)
        _destination.value = AppDestination.Debrief(debrief.id)
    }

    // Tourniquet timer actions
    fun addTourniquet(victimLabel: String, limbLocation: String, note: String) {
        val entry = TourniquetEntry(
            victimLabel = victimLabel.ifBlank { "Víctima ${(_tourniquets.value.size + 1)}" },
            limbLocation = limbLocation.ifBlank { "Muslo derecho" },
            note = note.trim()
        )
        _tourniquets.update { listOf(entry) + it }
    }

    fun toggleTourniquetReassessed(id: String) {
        _tourniquets.update { list ->
            list.map { if (it.id == id) it.copy(isReassessed = !it.isReassessed) else it }
        }
    }

    fun markTourniquetRemoved(id: String) {
        _tourniquets.update { list ->
            list.map { if (it.id == id) it.copy(isRemovedByMedical = !it.isRemovedByMedical) else it }
        }
    }

    fun deleteTourniquet(id: String) {
        _tourniquets.update { list -> list.filterNot { it.id == id } }
    }

    fun clearHistory() {
        _debriefHistory.value = emptyList()
    }
}
