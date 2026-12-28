package com.example.data

import com.example.R
import com.example.model.BodyRegion
import com.example.model.CarePhase
import com.example.model.DifficultyLevel
import com.example.model.InjuryHotspot
import com.example.model.MarchLetter
import com.example.model.SeverityLevel
import com.example.model.SimulationDecisionStep
import com.example.model.TacticalCaseScenario
import com.example.model.TacticalEnvironment
import com.example.model.VictimCase
import com.example.model.VictimVitals
import kotlin.random.Random

object CaseGeneratorEngine {

    private val rolePool = listOf(
        "Operador escudo táctico" to "Hombre, 32 años",
        "Oficial de patrulla" to "Mujer, 28 años",
        "Sargento de entrada CQB" to "Hombre, 39 años",
        "Agente K9 / apoyo" to "Hombre, 34 años",
        "Civil evacuado" to "Mujer, 45 años",
        "Conductor blindado" to "Hombre, 41 años"
    )

    private val callsigns = listOf("ALPHA-1", "BRAVO-2", "CHARLIE-3", "DELTA-4", "ECHO-5", "SIERRA-1")

    private val briefingByEnv = mapOf(
        TacticalEnvironment.URBAN_NIGHT to "Durante la progresión en un callejón con escasa iluminación, el equipo recibe disparos desde un segundo piso. Hay lluvia ligera y temperatura de 11 °C.",
        TacticalEnvironment.PATROL_AMBUSH to "Una patrulla es sorprendida por impactos de fusil y esquirlas de vidrio mientras asegura un perímetro. El vehículo quedó inmovilizado junto a un muro.",
        TacticalEnvironment.HOSTAGE_RESCUE to "Tras la brecha en una vivienda, se producen detonaciones y fuego cruzado en el pasillo principal. Varias personas requieren evaluación bajo cobertura.",
        TacticalEnvironment.BUILDING_ENTRY to "En el despeje de una nave industrial oscura, la escuadra sufre impacto por rebote y caída desde escalera metálica.",
        TacticalEnvironment.TRAFFIC_STOP to "En un control nocturno de carretera, un vehículo sospechoso embiste la barrera policial seguido de un intercambio breve de disparos."
    )

    private val tempByEnv = mapOf(
        TacticalEnvironment.URBAN_NIGHT to 11,
        TacticalEnvironment.PATROL_AMBUSH to 18,
        TacticalEnvironment.HOSTAGE_RESCUE to 19,
        TacticalEnvironment.BUILDING_ENTRY to 14,
        TacticalEnvironment.TRAFFIC_STOP to 8
    )

    fun generateScenario(
        environment: TacticalEnvironment,
        carePhase: CarePhase,
        difficulty: DifficultyLevel,
        victimCount: Int,
        seed: Int = Random.nextInt(1000, 9999)
    ): TacticalCaseScenario {
        val rng = Random(seed.toLong() + System.currentTimeMillis())
        val actualCount = victimCount.coerceIn(1, 3)
        val shuffledRoles = rolePool.shuffled(rng)
        val victims = (0 until actualCount).map { idx ->
            buildVictim(
                callsign = callsigns[idx],
                role = shuffledRoles[idx % shuffledRoles.size].first,
                ageSex = shuffledRoles[idx % shuffledRoles.size].second,
                difficulty = difficulty,
                carePhase = carePhase,
                rng = rng,
                isPrimary = idx == 0
            )
        }

        val code = "OP-${environment.name.take(3)}-${seed % 1000}"
        val title = "${environment.label} · ${actualCount} ${if (actualCount == 1) "víctima" else "víctimas"}"
        val threat = when (carePhase) {
            CarePhase.CUF -> "Amenaza ACTIVA · Priorizar cobertura"
            CarePhase.TFC -> "Amenaza contenida · Perímetro vigilado"
            CarePhase.TACEVAC -> "Zona fría · Evacuación en curso"
        }

        return TacticalCaseScenario(
            code = code,
            title = title,
            environment = environment,
            carePhase = carePhase,
            difficulty = difficulty,
            briefing = briefingByEnv[environment].orEmpty(),
            threatStatus = threat,
            ambientTempC = tempByEnv[environment] ?: 16,
            victims = victims
        )
    }

    private fun buildVictim(
        callsign: String,
        role: String,
        ageSex: String,
        difficulty: DifficultyLevel,
        carePhase: CarePhase,
        rng: Random,
        isPrimary: Boolean
    ): VictimCase {
        val mStep = pickMStep(rng, carePhase)
        val aStep = pickAStep(rng)
        val rStep = pickRStep(rng)
        val cStep = pickCStep(rng)
        val hStep = pickHStep(rng)

        val steps: List<SimulationDecisionStep> = when (difficulty) {
            DifficultyLevel.BASIC -> {
                if (isPrimary) listOf(mStep, rStep) else listOf(aStep, hStep)
            }
            DifficultyLevel.INTERMEDIATE -> {
                if (isPrimary) listOf(mStep, rStep, cStep) else listOf(aStep, rStep, hStep)
            }
            DifficultyLevel.ADVANCED -> {
                listOf(mStep, aStep, rStep, cStep, hStep)
            }
        }

        val hotspots = steps.map { step ->
            InjuryHotspot(
                region = step.region,
                letter = step.letter,
                title = shortTitleFor(step.letter, step.region),
                observableCue = step.clinicalPresentation,
                isCritical = step.isCriticalLifeThreat
            )
        }

        val hr = (88 + steps.count { it.isCriticalLifeThreat } * 12 + rng.nextInt(-5, 10)).coerceIn(85, 148)
        val rr = (18 + steps.count { it.letter == MarchLetter.R } * 10 + rng.nextInt(0, 6)).coerceIn(18, 36)
        val spo2 = (96 - steps.count { it.letter == MarchLetter.R } * 11 - rng.nextInt(0, 3)).coerceIn(79, 97)
        val bp = (118 - steps.count { it.letter == MarchLetter.M || it.letter == MarchLetter.C } * 16 + rng.nextInt(-4, 6)).coerceIn(68, 122)
        val avpu = when {
            steps.any { it.letter == MarchLetter.A && it.region == BodyRegion.NECK } -> "V (Responde a voz)"
            steps.any { it.letter == MarchLetter.H && it.region == BodyRegion.HEAD } -> "P (Responde al dolor)"
            bp < 85 -> "V (Desorientado)"
            else -> "A (Alerta, ansioso)"
        }
        val skin = if (bp < 92) "Fría, pálida y diaforética" else "Fresca, sudoración leve"
        val radial = when {
            bp < 80 -> "Ausente (solo carotídeo)"
            bp < 95 -> "Débil y rápido"
            else -> "Palpable, acelerado"
        }

        val severity = if (steps.any { it.isCriticalLifeThreat }) SeverityLevel.CRITICAL else SeverityLevel.URGENT
        val mechanism = listOf(
            "Impacto de proyectil de arma de fuego",
            "Esquirlas metálicas y caída en escalera",
            "Trauma balístico combinado con cristales",
            "Onda expansiva e impacto contuso"
        ).random(rng)

        val mist = "M: $mechanism | I: ${hotspots.joinToString { "${it.region.label} (${it.letter.code})" }} | S: FC $hr, FR $rr, SpO2 $spo2%, PA $bp | T: Pendiente protocolo MARCH"

        return VictimCase(
            callsign = callsign,
            roleLabel = role,
            ageSex = ageSex,
            triageTag = severity,
            mechanismOfInjury = mechanism,
            summaryCue = hotspots.firstOrNull()?.observableCue ?: "Evaluación primaria pendiente.",
            initialVitals = VictimVitals(
                heartRate = hr,
                respRate = rr,
                spO2 = spo2,
                systolicBP = bp,
                avpu = avpu,
                skinStatus = skin,
                radialPulse = radial
            ),
            hotspots = hotspots,
            decisionSteps = steps,
            idealMistSummary = mist
        )
    }

    private fun shortTitleFor(letter: MarchLetter, region: BodyRegion): String = when (letter) {
        MarchLetter.M -> "Sangrado crítico · ${region.label}"
        MarchLetter.A -> "Vía aérea · ${region.label}"
        MarchLetter.R -> "Compromiso torácico · ${region.label}"
        MarchLetter.C -> "Shock / Perfusión · ${region.label}"
        MarchLetter.H -> "Hipotermia / TCE · ${region.label}"
    }

    private fun pickMStep(rng: Random, carePhase: CarePhase): SimulationDecisionStep {
        return when (rng.nextInt(3)) {
            0 -> SimulationDecisionStep(
                letter = MarchLetter.M,
                region = if (rng.nextBoolean()) BodyRegion.THIGH_RIGHT else BodyRegion.THIGH_LEFT,
                clinicalPresentation = "Sangrado pulsátil rojo brillante que empapa el pantalón táctico formando un charco creciente en el suelo.",
                diagnosisQuestion = "¿Cuál es el diagnóstico prioritario en M?",
                diagnosisOptions = listOf(
                    "Hemorragia venosa superficial controlable con apósito",
                    "Hemorragia arterial masiva en extremidad inferior",
                    "Fractura cerrada de fémur sin lesión vascular",
                    "Shock neurogénico aislado"
                ),
                correctDiagnosisIndex = 1,
                diagnosisRationale = "El sangrado pulsátil rojo brillante y el charco en expansión confirman lesión arterial aguda de extremidad.",
                interventionQuestion = "¿Qué intervención de primera línea realizas?",
                interventionOptions = listOf(
                    if (carePhase == CarePhase.CUF) "Torniquete CAT alto y apretado sobre el pantalón bajo cobertura" else "Torniquete CAT 5–8 cm proximal a la herida hasta cese total y marcar hora",
                    "Presión directa suave con venda elástica y elevar la pierna",
                    "Colocar primero manta térmica y valorar pupilas",
                    "Aflojar el cinturón táctico y esperar a la ambulancia"
                ),
                correctInterventionIndex = 0,
                interventionRationale = "El torniquete correctamente apretado detiene la hemorragia arterial en segundos y evita la exanguinación.",
                hrDeltaOnFix = -14,
                rrDeltaOnFix = -2,
                spo2DeltaOnFix = 2,
                bpDeltaOnFix = 12,
                isCriticalLifeThreat = true,
                appliesTourniquet = true,
                imageRes = R.drawable.img_dx_mf1_arterial
            )
            1 -> SimulationDecisionStep(
                letter = MarchLetter.M,
                region = if (rng.nextBoolean()) BodyRegion.GROIN_RIGHT else BodyRegion.GROIN_LEFT,
                clinicalPresentation = "Hemorragia profusa continua en el pliegue inguinal derecho, zona donde el torniquete estándar no sella.",
                diagnosisQuestion = "Identifica el tipo de hemorragia:",
                diagnosisOptions = listOf(
                    "Hemorragia de unión inguinal no apta para torniquete estándar",
                    "Sangrado capilar menor por rozadura",
                    "Hematoma contuso sin pérdida activa",
                    "Lesión exclusivamente nerviosa"
                ),
                correctDiagnosisIndex = 0,
                diagnosisRationale = "La ingle es una zona de unión anatómica donde los torniquetes de extremidades no pueden colocarse eficazmente.",
                interventionQuestion = "¿Qué acción detiene el sangrado?",
                interventionOptions = listOf(
                    "Colocar torniquete CAT en la rodilla distal",
                    "Empaquetamiento profundo con gasa hemostática y presión directa firme 3 min",
                    "Cubrir superficialmente con apósito adhesivo estéril",
                    "Elevar ambos brazos y aplicar oxígeno"
                ),
                correctInterventionIndex = 1,
                interventionRationale = "El empaquetamiento hemostático directo sobre el vaso seguido de 3 min de presión firme y vendaje compresivo controla sangrados de unión.",
                hrDeltaOnFix = -12,
                rrDeltaOnFix = -2,
                spo2DeltaOnFix = 1,
                bpDeltaOnFix = 10,
                isCriticalLifeThreat = true,
                imageRes = R.drawable.img_dx_mf2_junctional
            )
            else -> SimulationDecisionStep(
                letter = MarchLetter.M,
                region = BodyRegion.ARM_LEFT,
                clinicalPresentation = "Amputación parcial de antebrazo izquierdo con sangrado activo y muñón expuesto.",
                diagnosisQuestion = "Diagnóstico inmediato de la lesión:",
                diagnosisOptions = listOf(
                    "Luxación simple de codo",
                    "Amputación traumática con alto riesgo de exanguinación",
                    "Quemadura térmica de primer grado",
                    "Hemorragia interna torácica"
                ),
                correctDiagnosisIndex = 1,
                diagnosisRationale = "Toda amputación completa o sub-total conlleva riesgo crítico de exanguinación rápida por retracción vascular.",
                interventionQuestion = "Manejo correcto en campo:",
                interventionOptions = listOf(
                    "Torniquete inmediato proximal al muñón (5–8 cm), apretado y hora registrada",
                    "Limpiar primero con suero salino durante 5 minutos",
                    "Aplicar pomada antibiótica y férula",
                    "No usar torniquete si solo gotea en este momento"
                ),
                correctInterventionIndex = 0,
                interventionRationale = "Coloca siempre torniquete proximal en amputaciones traumáticas y nunca lo aflojes en campo.",
                hrDeltaOnFix = -15,
                rrDeltaOnFix = -2,
                spo2DeltaOnFix = 2,
                bpDeltaOnFix = 14,
                isCriticalLifeThreat = true,
                appliesTourniquet = true,
                imageRes = R.drawable.img_dx_mf3_stump
            )
        }
    }

    private fun pickAStep(rng: Random): SimulationDecisionStep {
        return if (rng.nextBoolean()) {
            SimulationDecisionStep(
                letter = MarchLetter.A,
                region = BodyRegion.FACE,
                clinicalPresentation = "Víctima inconsciente con ronquidos audibles y boca entreabierta; sin sangrado oral profuso ni salida de LCR.",
                diagnosisQuestion = "¿Qué está causando el ruido respiratorio?",
                diagnosisOptions = listOf(
                    "Obstrucción de vía aérea por caída de la base de la lengua",
                    "Asma inducida por esfuerzo",
                    "Neumotórax bilateral masivo",
                    "Hipotermia severa aislada"
                ),
                correctDiagnosisIndex = 0,
                diagnosisRationale = "Los ronquidos en paciente inconsciente indican obstrucción mecánica parcial por relajación lingual.",
                interventionQuestion = "Selecciona la maniobra indicada:",
                interventionOptions = listOf(
                    "Tracción mandibular / frente-mentón e inserción de cánula nasofaríngea (NPA) lubricada",
                    "Dar pequeños sorbos de agua para aclarar garganta",
                    "Mantener la barbilla pegada al pecho",
                    "Aplicar presión fuerte sobre el esternón"
                ),
                correctInterventionIndex = 0,
                interventionRationale = "La apertura manual + NPA lubricada por la fosa nasal derecha asegura permeabilidad incluso con reflejo nauseoso conservado.",
                hrDeltaOnFix = -6,
                rrDeltaOnFix = -3,
                spo2DeltaOnFix = 7,
                bpDeltaOnFix = 4,
                isCriticalLifeThreat = true,
                imageRes = R.drawable.img_dx_af1_npa
            )
        } else {
            SimulationDecisionStep(
                letter = MarchLetter.A,
                region = BodyRegion.FACE,
                clinicalPresentation = "El herido está consciente pero con traumatismo facial inferior y abundante sangre que le impide hablar tendido boca arriba.",
                diagnosisQuestion = "Diagnóstico de vía aérea:",
                diagnosisOptions = listOf(
                    "Compromiso de vía aérea por sangrado y trauma maxilofacial",
                    "Parada cardiorrespiratoria inmediata",
                    "Reacción alérgica aguda",
                    "Vía aérea totalmente segura sin riesgo"
                ),
                correctDiagnosisIndex = 0,
                diagnosisRationale = "La sangre en boca con fractura mandibular obstruye rápidamente si el paciente permanece en decúbito supino.",
                interventionQuestion = "Primera medida práctica:",
                interventionOptions = listOf(
                    "Obligarlo a tumbarse completamente plano con collarín rígido",
                    "Permitir que se siente inclinado hacia delante para drenar sangre por gravedad",
                    "Colocar gasa compacta dentro de la garganta",
                    "Administrar líquido oral para enjuagar"
                ),
                correctInterventionIndex = 1,
                interventionRationale = "La posición sentada inclinada al frente salva la vía aérea de forma segura en víctimas conscientes con trauma facial.",
                hrDeltaOnFix = -4,
                rrDeltaOnFix = -2,
                spo2DeltaOnFix = 6,
                bpDeltaOnFix = 2,
                isCriticalLifeThreat = true,
                imageRes = R.drawable.img_dx_af2_jaw
            )
        }
    }

    private fun pickRStep(rng: Random): SimulationDecisionStep {
        return if (rng.nextBoolean()) {
            SimulationDecisionStep(
                letter = MarchLetter.R,
                region = if (rng.nextBoolean()) BodyRegion.CHEST_LEFT else BodyRegion.CHEST_RIGHT,
                clinicalPresentation = "Orificio penetrante sobre el chaleco en tórax con burbujeo de espuma sanguinolenta al respirar y dificultad creciente.",
                diagnosisQuestion = "Diagnóstico torácico probable:",
                diagnosisOptions = listOf(
                    "Neumotórax abierto (herida torácica aspirante)",
                    "Contusión muscular simple",
                    "Fractura de clavícula aislada",
                    "Hiperventilación por ansiedad"
                ),
                correctDiagnosisIndex = 0,
                diagnosisRationale = "La espuma/burbujeo y el sonido aspirante en una herida torácica confirman comunicación directa con el espacio pleural.",
                interventionQuestion = "¿Qué haces en el tórax?",
                interventionOptions = listOf(
                    "Aplicar sello torácico con válvula (entrada y revisar salida en espalda/axila)",
                    "Empaquetar la gasa dentro del pecho hasta que no entre aire",
                    "Colocar un torniquete en el brazo del mismo lado",
                    "Dar respiraciones boca a boca antes de sellar"
                ),
                correctInterventionIndex = 0,
                interventionRationale = "El sello ventilado bloquea la entrada de aire y permite escapar presión interna. Revisar siempre espalda (360°).",
                hrDeltaOnFix = -8,
                rrDeltaOnFix = -6,
                spo2DeltaOnFix = 9,
                bpDeltaOnFix = 6,
                isCriticalLifeThreat = true,
                imageRes = R.drawable.img_dx_rf1_openpneumo
            )
        } else {
            SimulationDecisionStep(
                letter = MarchLetter.R,
                region = BodyRegion.CHEST_RIGHT,
                clinicalPresentation = "Tras colocar un sello oclusivo previo, la víctima presenta disnea severa, tórax derecho elevado sin moverse, venas del cuello distendidas y SpO₂ 82 %.",
                diagnosisQuestion = "¿Qué complicación mortal sospechas?",
                diagnosisOptions = listOf(
                    "Neumotórax a tensión",
                    "Derrame pleural crónico",
                    "Bronquitis leve",
                    "Hipotermia grado I"
                ),
                correctDiagnosisIndex = 0,
                diagnosisRationale = "La disnea progresiva con asimetría torácica, ingurgitación yugular e hipoxemia tras sellado apunta a neumotórax a tensión.",
                interventionQuestion = "Acción prioritaria CoTCCC/TECC:",
                interventionOptions = listOf(
                    "Apretar aún más el sello oclusivo con cinta",
                    "Levantar un borde del sello ('eructar') y descomprimir con aguja 14G en 4º–5º EIC LAA si persiste",
                    "Colocar bolsa de frío en la frente",
                    "Esperar a realizar radiografía en hospital"
                ),
                correctInterventionIndex = 1,
                interventionRationale = "Liberar el aire atrapado y realizar descompresión con aguja sobre el borde superior de la costilla restaura la ventilación y el retorno venoso.",
                hrDeltaOnFix = -12,
                rrDeltaOnFix = -8,
                spo2DeltaOnFix = 13,
                bpDeltaOnFix = 12,
                isCriticalLifeThreat = true,
                imageRes = R.drawable.img_dx_rf2_tensionpneumo
            )
        }
    }

    private fun pickCStep(rng: Random): SimulationDecisionStep {
        return if (rng.nextBoolean()) {
            SimulationDecisionStep(
                letter = MarchLetter.C,
                region = BodyRegion.PELVIS,
                clinicalPresentation = "Dolor severo en ambas caderas tras impacto lateral con vehículo, piel fría/diaforética, pulso radial muy débil.",
                diagnosisQuestion = "¿Qué sospechas en Circulación?",
                diagnosisOptions = listOf(
                    "Esguince leve de tobillo",
                    "Sospecha de fractura pélvica inestable con shock hemorrágico",
                    "Hipertensión reactiva benigna",
                    "Deshidratación leve"
                ),
                correctDiagnosisIndex = 1,
                diagnosisRationale = "Un traumatismo pélvico de alta energía con signos de hipoperfusión sugiere sangrado interno masivo en pelvis.",
                interventionQuestion = "Intervención correcta:",
                interventionOptions = listOf(
                    "Presionar las crestas ilíacas varias veces para confirmar si crujen",
                    "Colocar faja pélvica sobre los trocánteres mayores y reevaluar sangrados previos",
                    "Poner faja alrededor del abdomen alto",
                    "Sentarlo para aliviar el dolor"
                ),
                correctInterventionIndex = 1,
                interventionRationale = "Estabilizar la pelvis a nivel de trocánteres mayores disminuye el volumen interno y protege coágulos.",
                hrDeltaOnFix = -8,
                rrDeltaOnFix = -2,
                spo2DeltaOnFix = 1,
                bpDeltaOnFix = 8,
                isCriticalLifeThreat = true,
                imageRes = R.drawable.img_dx_cf2_pelvicfx
            )
        } else {
            SimulationDecisionStep(
                letter = MarchLetter.C,
                region = BodyRegion.ABDOMEN,
                clinicalPresentation = "Abdomen tenso y doloroso, taquicardia de 128 lpm, PA sistólica 82 mmHg, paciente confuso con sed intensa.",
                diagnosisQuestion = "Diagnóstico hemodinámico:",
                diagnosisOptions = listOf(
                    "Shock hemorrágico descompensado por posible sangrado interno",
                    "Reacción vasovagal pasajera",
                    "Hipoglucemia aislada",
                    "Estado hemodinámico normal"
                ),
                correctDiagnosisIndex = 0,
                diagnosisRationale = "Índice de shock > 1,2 junto con confusión y abdomen rígido confirman shock hemorrágico descompensado.",
                interventionQuestion = "Manejo correcto en evacuación/TFC:",
                interventionOptions = listOf(
                    "Dar agua tibia abundante para calmar la sed",
                    "Reevaluar torniquetes, preparar evacuación quirúrgica prioritaria, TXA 1 g IV/IO y evitar cristaloides fríos excesivos",
                    "Masajear el abdomen con fuerza",
                    "Colocar al paciente de pie"
                ),
                correctInterventionIndex = 1,
                interventionRationale = "En hemorragia interna no compresible se prioriza cirugía urgente, TXA precoz y control térmico evitando diluir coágulos.",
                hrDeltaOnFix = -6,
                rrDeltaOnFix = -1,
                spo2DeltaOnFix = 1,
                bpDeltaOnFix = 6,
                isCriticalLifeThreat = true,
                imageRes = R.drawable.img_dx_cf1_shockdecomp
            )
        }
    }

    private fun pickHStep(rng: Random): SimulationDecisionStep {
        return if (rng.nextBoolean()) {
            SimulationDecisionStep(
                letter = MarchLetter.H,
                region = BodyRegion.HEAD,
                clinicalPresentation = "Trauma craneal contuso por caída; al revisar con linterna notas pupila izquierda más dilatada (anisocoria) y tendencia al sueño.",
                diagnosisQuestion = "¿Qué alerta indica la anisocoria progresiva?",
                diagnosisOptions = listOf(
                    "Migraña leve sin importancia",
                    "TCE grave con posible hipertensión intracraneal / herniación",
                    "Efecto normal de la adrenalina",
                    "Infección ocular antigua"
                ),
                correctDiagnosisIndex = 1,
                diagnosisRationale = "Una pupila dilatada unilateral con deterioro de conciencia es signo crítico de aumento de presión intracraneal.",
                interventionQuestion = "Plan inmediato de protección cerebral:",
                interventionOptions = listOf(
                    "Evitar hipoxia (SpO₂ ≥ 92 %), mantener PA sistólica ≥ 110 mmHg, cabecera 30° si estable y evacuación neuroquirúrgica",
                    "Bajar intencionalmente la PA a 70 mmHg",
                    "Colocar bolsa caliente sobre la frente",
                    "Dejar al herido sin monitorizar hasta llegar al hospital"
                ),
                correctInterventionIndex = 0,
                interventionRationale = "Prevenir la hipoxia y la hipotensión es crucial para reducir daño cerebral secundario en el TCE.",
                hrDeltaOnFix = -4,
                rrDeltaOnFix = -1,
                spo2DeltaOnFix = 2,
                bpDeltaOnFix = 4,
                isCriticalLifeThreat = true,
                imageRes = R.drawable.img_dx_hf2_anisocoria
            )
        } else {
            SimulationDecisionStep(
                letter = MarchLetter.H,
                region = BodyRegion.LOWER_BACK,
                clinicalPresentation = "Herido tendido sobre asfalto húmedo y frío con uniforme empapado y escalofríos tras pérdida sanguínea importante.",
                diagnosisQuestion = "¿Cuál es el riesgo inmediato en H?",
                diagnosisOptions = listOf(
                    "Hipotermia traumática agravando la coagulopatía (tríada letal)",
                    "Solo molestia estética",
                    "Golpe de calor agudo",
                    "Ningún riesgo si no nieva"
                ),
                correctDiagnosisIndex = 0,
                diagnosisRationale = "La hipotermia post-trauma inhibe la coagulación y multiplica el sangrado incluso en climas templados.",
                interventionQuestion = "Acción térmica adecuada:",
                interventionOptions = listOf(
                    "Dejarlo sobre el suelo mojado para no moverlo",
                    "Aislarlo del suelo, retirar ropa húmeda y envolver con manta térmica/HPMK cubriendo cabeza",
                    "Colocar compresas calientes directamente sobre piel desnuda",
                    "Rociar agua tibia sobre la herida"
                ),
                correctInterventionIndex = 1,
                interventionRationale = "Cortar la pérdida de calor por conducción y radiación con aislamiento + HPMK protege la coagulación del paciente.",
                hrDeltaOnFix = -4,
                rrDeltaOnFix = -1,
                spo2DeltaOnFix = 1,
                bpDeltaOnFix = 4,
                isCriticalLifeThreat = false,
                imageRes = R.drawable.img_dx_hf1_hypothermia
            )
        }
    }
}
