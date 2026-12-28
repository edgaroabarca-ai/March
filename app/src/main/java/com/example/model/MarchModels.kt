package com.example.model

import androidx.annotation.DrawableRes
import java.util.UUID

enum class MarchLetter(
    val code: String,
    val title: String,
    val shortTitle: String,
    val englishRef: String,
    val priorityOrder: Int,
    val keyGoal: String
) {
    M(
        code = "M",
        title = "Hemorragia Masiva",
        shortTitle = "Hemorragia",
        englishRef = "Massive Hemorrhage",
        priorityOrder = 1,
        keyGoal = "Detener el sangrado potencialmente mortal en segundos."
    ),
    A(
        code = "A",
        title = "Vía Aérea",
        shortTitle = "Vía Aérea",
        englishRef = "Airway",
        priorityOrder = 2,
        keyGoal = "Asegurar y mantener una vía aérea permeable."
    ),
    R(
        code = "R",
        title = "Respiración",
        shortTitle = "Respiración",
        englishRef = "Respiration",
        priorityOrder = 3,
        keyGoal = "Tratar heridas torácicas y neumotórax a tensión."
    ),
    C(
        code = "C",
        title = "Circulación",
        shortTitle = "Circulación",
        englishRef = "Circulation",
        priorityOrder = 4,
        keyGoal = "Prevenir y revertir el shock hemorrágico."
    ),
    H(
        code = "H",
        title = "Hipotermia / Craneal",
        shortTitle = "Hipotermia",
        englishRef = "Hypothermia / Head Injury",
        priorityOrder = 5,
        keyGoal = "Preservar temperatura corporal y vigilar TCE."
    )
}

enum class CarePhase(
    val code: String,
    val label: String,
    val shortLabel: String,
    val description: String,
    val primaryFocus: String
) {
    CUF(
        code = "CUF",
        label = "Cuidados Bajo Fuego",
        shortLabel = "Bajo Fuego",
        description = "Amenaza activa directa. Prioridad: superioridad de fuego, cobertura y torniquete alto/apretado.",
        primaryFocus = "Autoayuda o torniquete inmediato bajo cobertura."
    ),
    TFC(
        code = "TFC",
        label = "Cuidados en Campo Táctico",
        shortLabel = "Campo Táctico",
        description = "Sin fuego efectivo inmediato pero riesgo táctico persistente. Evaluación MARCH completa.",
        primaryFocus = "Secuencia M-A-R-C-H sistemática y empaquetamiento."
    ),
    TACEVAC(
        code = "TACEVAC",
        label = "Evacuación Táctica",
        shortLabel = "Evacuación",
        description = "Traslado a nivel superior de atención. Monitorización continua, hipotermia, TXA y reporte MIST.",
        primaryFocus = "Reevaluación constante, hipotermia y control de fluidos."
    )
}

enum class DifficultyLevel(val label: String, val subtitle: String, val minIssues: Int, val maxIssues: Int) {
    BASIC("Básico", "1–2 hallazgos críticos focales", 1, 2),
    INTERMEDIATE("Intermedio", "2–3 lesiones combinadas", 2, 3),
    ADVANCED("Avanzado", "Politrauma complejo y distractores", 4, 5)
}

enum class TacticalEnvironment(val label: String, val shortLabel: String, val contextHint: String) {
    URBAN_NIGHT("Asalto urbano nocturno", "Urbano Nocturno", "Baja visibilidad, escaleras estrechas, ruido ambiente."),
    PATROL_AMBUSH("Emboscada a patrulla", "Emboscada", "Impacto balístico sobre vehículo policial, riesgo de incendio."),
    HOSTAGE_RESCUE("Rescate de rehenes", "Rehenes", "Espacio confinado, múltiples afectados, acceso limitado."),
    BUILDING_ENTRY("Entrada en edificio (CQB)", "Interior CQB", "Escombros, cristales, extracción por pasillo."),
    TRAFFIC_STOP("Vía pública / Tráfico", "Vía Pública", "Tráfico activo, exposición térmica y curiosos.")
}

enum class SeverityLevel(val label: String, val priorityTag: String) {
    CRITICAL("Crítico", "INMEDIATO / ROJO"),
    URGENT("Urgente", "PRIORITARIO / AMARILLO"),
    DELAYED("Diferido", "ESTABLE / VERDE")
}

enum class BodyViewSide(val label: String) {
    FRONT("Anterior"),
    BACK("Posterior")
}

enum class BodyRegion(
    val label: String,
    val side: BodyViewSide,
    val normX: Float,
    val normY: Float
) {
    HEAD("Cabeza / Cráneo", BodyViewSide.FRONT, 0.50f, 0.11f),
    FACE("Rostro / Mandíbula", BodyViewSide.FRONT, 0.50f, 0.15f),
    NECK("Cuello / Tráquea", BodyViewSide.FRONT, 0.50f, 0.21f),
    CHEST_LEFT("Tórax Izquierdo", BodyViewSide.FRONT, 0.59f, 0.30f),
    CHEST_RIGHT("Tórax Derecho", BodyViewSide.FRONT, 0.41f, 0.30f),
    ABDOMEN("Abdomen", BodyViewSide.FRONT, 0.50f, 0.43f),
    PELVIS("Pelvis / Cintura Pélvica", BodyViewSide.FRONT, 0.50f, 0.52f),
    GROIN_LEFT("Ingle / Unión Izq.", BodyViewSide.FRONT, 0.56f, 0.55f),
    GROIN_RIGHT("Ingle / Unión Der.", BodyViewSide.FRONT, 0.44f, 0.55f),
    ARM_LEFT("Brazo Izquierdo", BodyViewSide.FRONT, 0.72f, 0.36f),
    ARM_RIGHT("Brazo Derecho", BodyViewSide.FRONT, 0.28f, 0.36f),
    THIGH_LEFT("Muslo Izquierdo", BodyViewSide.FRONT, 0.58f, 0.67f),
    THIGH_RIGHT("Muslo Derecho", BodyViewSide.FRONT, 0.42f, 0.67f),
    CALF_LEFT("Pierna Izquierda", BodyViewSide.FRONT, 0.58f, 0.84f),
    CALF_RIGHT("Pierna Derecha", BodyViewSide.FRONT, 0.42f, 0.84f),
    UPPER_BACK_LEFT("Espalda Alta Izq.", BodyViewSide.BACK, 0.41f, 0.30f),
    UPPER_BACK_RIGHT("Espalda Alta Der.", BodyViewSide.BACK, 0.59f, 0.30f),
    LOWER_BACK("Región Lumbar", BodyViewSide.BACK, 0.50f, 0.45f),
    AXILLA_RIGHT("Axila Derecha", BodyViewSide.BACK, 0.66f, 0.29f),
    AXILLA_LEFT("Axila Izquierda", BodyViewSide.BACK, 0.34f, 0.29f),
    OCCIPITAL("Occipital / Nuca", BodyViewSide.BACK, 0.50f, 0.12f)
}

data class ProtocolStep(
    val id: String,
    val title: String,
    val instruction: String,
    val detailTip: String,
    val phases: Set<CarePhase>,
    val isCritical: Boolean = false
)

data class DiagnosticFinding(
    val id: String,
    val letter: MarchLetter,
    val signLabel: String,
    val bodyRegionHint: String,
    val probableDiagnosis: String,
    val severity: SeverityLevel,
    val immediateAction: String,
    val secondaryAction: String,
    val contraindication: String,
    @DrawableRes val imageRes: Int? = null
)

data class EquipmentItem(
    val name: String,
    val usageNote: String,
    val placementRule: String
)

data class QuickCheckQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val rationale: String
)

data class MarchProtocolData(
    val letter: MarchLetter,
    val tagline: String,
    val phaseGuidance: Map<CarePhase, String>,
    val steps: List<ProtocolStep>,
    val equipment: List<EquipmentItem>,
    val criticalErrors: List<String>,
    val findings: List<DiagnosticFinding>,
    val quickChecks: List<QuickCheckQuestion>
)

data class VictimVitals(
    val heartRate: Int,         // lpm
    val respRate: Int,          // rpm
    val spO2: Int,              // %
    val systolicBP: Int,        // mmHg
    val avpu: String,           // A, V, P, U
    val skinStatus: String,     // Caliente/seca, Fría/diaforética, Cianótica, etc.
    val radialPulse: String     // Fuerte, Débil, Ausente
) {
    val shockIndex: Float
        get() = if (systolicBP > 0) heartRate.toFloat() / systolicBP.toFloat() else 2.5f
}

data class InjuryHotspot(
    val id: String = UUID.randomUUID().toString(),
    val region: BodyRegion,
    val letter: MarchLetter,
    val title: String,
    val observableCue: String,
    val isCritical: Boolean
)

data class SimulationDecisionStep(
    val id: String = UUID.randomUUID().toString(),
    val letter: MarchLetter,
    val region: BodyRegion,
    val clinicalPresentation: String,
    val diagnosisQuestion: String,
    val diagnosisOptions: List<String>,
    val correctDiagnosisIndex: Int,
    val diagnosisRationale: String,
    val interventionQuestion: String,
    val interventionOptions: List<String>,
    val correctInterventionIndex: Int,
    val interventionRationale: String,
    val hrDeltaOnFix: Int,
    val rrDeltaOnFix: Int,
    val spo2DeltaOnFix: Int,
    val bpDeltaOnFix: Int,
    val isCriticalLifeThreat: Boolean,
    val appliesTourniquet: Boolean = false,
    @DrawableRes val imageRes: Int? = null
)

data class VictimCase(
    val id: String = UUID.randomUUID().toString(),
    val callsign: String,
    val roleLabel: String,
    val ageSex: String,
    val triageTag: SeverityLevel,
    val mechanismOfInjury: String,
    val summaryCue: String,
    val initialVitals: VictimVitals,
    val hotspots: List<InjuryHotspot>,
    val decisionSteps: List<SimulationDecisionStep>,
    val idealMistSummary: String
)

data class TacticalCaseScenario(
    val id: String = UUID.randomUUID().toString(),
    val code: String,
    val title: String,
    val environment: TacticalEnvironment,
    val carePhase: CarePhase,
    val difficulty: DifficultyLevel,
    val briefing: String,
    val threatStatus: String,
    val ambientTempC: Int,
    val victims: List<VictimCase>,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class StepAnswerRecord(
    val victimCallsign: String,
    val stepId: String,
    val letter: MarchLetter,
    val selectedDiagnosisIndex: Int,
    val diagnosisCorrect: Boolean,
    val selectedInterventionIndex: Int,
    val interventionCorrect: Boolean,
    val sequenceViolation: Boolean,
    val timestampSeconds: Int,
    val diagnosisFeedback: String,
    val interventionFeedback: String,
    val expectedDiagnosis: String,
    val expectedIntervention: String
)

data class DebriefRecord(
    val id: String = UUID.randomUUID().toString(),
    val scenarioCode: String,
    val scenarioTitle: String,
    val environmentLabel: String,
    val difficulty: DifficultyLevel,
    val victimCount: Int,
    val overallScore: Int,
    val totalDurationSeconds: Int,
    val timeToHemorrhageControlSeconds: Int?,
    val perLetterAccuracy: Map<MarchLetter, Float>,
    val criticalErrors: List<String>,
    val answerRecords: List<StepAnswerRecord>,
    val mistReportText: String,
    val completedAtMillis: Long = System.currentTimeMillis()
)

data class TourniquetEntry(
    val id: String = UUID.randomUUID().toString(),
    val victimLabel: String,
    val limbLocation: String,
    val appliedAtMillis: Long = System.currentTimeMillis(),
    val isReassessed: Boolean = false,
    val isRemovedByMedical: Boolean = false,
    val note: String = ""
)

data class QuickMatrixItem(
    val id: String,
    val letter: MarchLetter,
    val regionGroup: String,
    val symptom: String,
    val diagnosis: String,
    val action: String,
    val severity: SeverityLevel,
    @DrawableRes val imageRes: Int? = null
)
