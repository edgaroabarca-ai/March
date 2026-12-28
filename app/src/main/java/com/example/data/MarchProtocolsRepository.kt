package com.example.data

import com.example.R
import com.example.model.CarePhase
import com.example.model.DiagnosticFinding
import com.example.model.EquipmentItem
import com.example.model.MarchLetter
import com.example.model.MarchProtocolData
import com.example.model.ProtocolStep
import com.example.model.QuickCheckQuestion
import com.example.model.QuickMatrixItem
import com.example.model.SeverityLevel

object MarchProtocolsRepository {

    val allProtocols: List<MarchProtocolData> = listOf(
        // ==================== M — HEMORRAGIA MASIVA ====================
        MarchProtocolData(
            letter = MarchLetter.M,
            tagline = "Detener el sangrado que mata en menos de 3 minutos.",
            phaseGuidance = mapOf(
                CarePhase.CUF to "Bajo fuego directo: prioriza cobertura y fuego de supresión. Aplica torniquete «alto y apretado» sobre la ropa si hay sangrado arterial en extremidad.",
                CarePhase.TFC to "En campo táctico: expón la herida (corte de uniforme), reevalúa torniquete colocado en CUF, aplica segundo torniquete si continúa el sangrado o empaqueta heridas de unión.",
                CarePhase.TACEVAC to "En evacuación: registra hora exacta del torniquete en la frente ('T') y cinta del CAT. Revisa por posible re-sangrado tras movimiento o reanimación."
            ),
            steps = listOf(
                ProtocolStep(
                    id = "m_1",
                    title = "Identificación rápida de sangrado masivo",
                    instruction = "Busca sangre pulsátil rojo brillante, charco en rápida expansión, ropa empapada o amputación traumática.",
                    detailTip = "Si la víctima está en shock con extremidades lesionadas, asume hemorragia oculta y realiza barrido de sangre bajo espalda y pelvis.",
                    phases = setOf(CarePhase.CUF, CarePhase.TFC, CarePhase.TACEVAC),
                    isCritical = true
                ),
                ProtocolStep(
                    id = "m_2",
                    title = "Torniquete en extremidades (CAT / SOF-T)",
                    instruction = "En CUF coloca «alto y apretado» sobre el uniforme. En TFC coloca 5–8 cm proximal a la herida, directamente sobre la piel y evita articulaciones.",
                    detailTip = "Aprieta el molinete hasta que cese TODO sangrado y desaparezca el pulso distal. Asegura la barra y marca la hora exacta.",
                    phases = setOf(CarePhase.CUF, CarePhase.TFC, CarePhase.TACEVAC),
                    isCritical = true
                ),
                ProtocolStep(
                    id = "m_3",
                    title = "Segundo torniquete adyacente si falla el primero",
                    instruction = "Si persiste sangrado rojo brillante tras el primer torniquete apretado al máximo, coloca un segundo torniquete justo proximal y lado a lado.",
                    detailTip = "Nunca aflojes el primer torniquete para colocar el segundo. Común en muslo musculoso.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC),
                    isCritical = true
                ),
                ProtocolStep(
                    id = "m_4",
                    title = "Empaquetamiento de heridas de unión",
                    instruction = "Para axila, ingle o cuello (donde no cabe torniquete estándar), introduce gasa hemostática directamente hasta el fondo del vaso sangrante.",
                    detailTip = "Aplica presión directa firme durante al menos 3 minutos con gasa hemostática (10 min si es gasa normal) y fija con vendaje compresivo.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC),
                    isCritical = true
                ),
                ProtocolStep(
                    id = "m_5",
                    title = "Marcaje horario y reevaluación",
                    instruction = "Escribe 'T' + hora exacta (formato 24 h) en lugar visible. No cubras el torniquete con mantas ni vendajes.",
                    detailTip = "Objetivo de conversión (<2 h) solo por personal entrenado en TFC/TACEVAC si el paciente NO está en shock ni es amputación.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC)
                )
            ),
            equipment = listOf(
                EquipmentItem(
                    name = "Torniquete CAT Gen 7 / SOF-T",
                    usageNote = "Primera línea para sangrado masivo en extremidades.",
                    placementRule = "CUF: alto y apretado. TFC: 5–8 cm sobre la herida, sin cruzar articulación."
                ),
                EquipmentItem(
                    name = "Gasa hemostática (QuikClot / Celox)",
                    usageNote = "Empaquetamiento profundo en ingle, axila o base del cuello.",
                    placementRule = "Rellenar la cavidad a presión y sostener mínimo 3 minutos continuos."
                ),
                EquipmentItem(
                    name = "Vendaje compresivo israelí (ETD)",
                    usageNote = "Sella y mantiene la presión tras empaquetamiento.",
                    placementRule = "Asegurar firme sin comprometer ventilación en cuello o tórax."
                )
            ),
            criticalErrors = listOf(
                "Apretar el torniquete de forma insuficiente (empeora el sangrado venoso sin cerrar la arteria).",
                "Colocar torniquete directamente sobre bolsillos llenos, fundas o articulaciones (rodilla/codo).",
                "Aflojar periódicamente el torniquete en campo para «dejar pasar sangre».",
                "Ignorar sangrado arterial en ingle o axila por no saber empaquetar."
            ),
            findings = listOf(
                DiagnosticFinding(
                    id = "mf_1",
                    letter = MarchLetter.M,
                    signLabel = "Sangrado pulsátil en muslo o brazo",
                    bodyRegionHint = "Extremidad",
                    probableDiagnosis = "Hemorragia arterial periférica masiva",
                    severity = SeverityLevel.CRITICAL,
                    immediateAction = "Colocar torniquete CAT alto/apretado (CUF) o 5–8 cm proximal (TFC) hasta cese de sangrado.",
                    secondaryAction = "Marcar hora exacta ('T HH:MM'), reevaluar pulso distal y evaluar si requiere 2º torniquete.",
                    contraindication = "No perder tiempo con presión suave ni vendajes simples en hemorragia pulsátil.",
                    imageRes = R.drawable.img_dx_mf1_arterial
                ),
                DiagnosticFinding(
                    id = "mf_2",
                    letter = MarchLetter.M,
                    signLabel = "Hemorragia profusa en ingle o axila",
                    bodyRegionHint = "Zona de unión",
                    probableDiagnosis = "Hemorragia de unión (no susceptible de torniquete estándar)",
                    severity = SeverityLevel.CRITICAL,
                    immediateAction = "Empaquetamiento profundo inmediato con gasa hemostática y presión directa sostenida 3 minutos.",
                    secondaryAction = "Aplicar vendaje compresivo o dispositivo de unión pélvica/inguinal si está disponible.",
                    contraindication = "No colocar torniquete estándar en la cadera ni retirar el tapón si empapa; añadir presión.",
                    imageRes = R.drawable.img_dx_mf2_junctional
                ),
                DiagnosticFinding(
                    id = "mf_3",
                    letter = MarchLetter.M,
                    signLabel = "Amputación traumática de extremidad",
                    bodyRegionHint = "Extremidad",
                    probableDiagnosis = "Amputación completa o sub-total con riesgo de exanguinación",
                    severity = SeverityLevel.CRITICAL,
                    immediateAction = "Torniquete inmediato 5–8 cm sobre el muñón aunque en ese segundo parezca sangrar poco.",
                    secondaryAction = "Cubrir el muñón con apósito estéril húmedo/seco y prevenir shock e hipotermia.",
                    contraindication = "Nunca intentar retirar ni reevaluar para aflojar un torniquete colocado en una amputación.",
                    imageRes = R.drawable.img_dx_mf3_stump
                ),
                DiagnosticFinding(
                    id = "mf_4",
                    letter = MarchLetter.M,
                    signLabel = "Múltiples impactos en abdomen / pelvis",
                    bodyRegionHint = "Tronco / Pelvis",
                    probableDiagnosis = "Sospecha de hemorragia interna no compresible",
                    severity = SeverityLevel.CRITICAL,
                    immediateAction = "Inmovilización pélvica con faja a nivel de trocánteres mayores y evacuación urgente.",
                    secondaryAction = "Control de hipotermia, considerar TXA 1 g IV/IO y priorizar transporte quirúrgico.",
                    contraindication = "No realizar compresión repetida del libro abierto pélvico (rompe coágulos).",
                    imageRes = R.drawable.img_dx_mf4_pelvis
                )
            ),
            quickChecks = listOf(
                QuickCheckQuestion(
                    id = "mq_1",
                    prompt = "Durante un asalto nocturno, un agente presenta sangrado pulsátil en tercio distal del muslo izquierdo. En CUF, ¿qué haces primero?",
                    options = listOf(
                        "Cortar el pantalón, limpiar la herida y colocar vendaje israelí",
                        "Aplicar torniquete alto y apretado sobre el pantalón bajo cobertura",
                        "Empaquetar la herida con gasa hemostática durante 3 minutos",
                        "Valorar primero vía aérea y frecuencia respiratoria"
                    ),
                    correctIndex = 1,
                    rationale = "En Cuidados Bajo Fuego (CUF) la prioridad es neutralizar la amenaza y aplicar un torniquete alto y apretado sobre la ropa sin exponerse."
                ),
                QuickCheckQuestion(
                    id = "mq_2",
                    prompt = "Ya apretaste al máximo un torniquete en el muslo derecho y la herida sigue sangrando a chorro rojo brillante. Acción correcta:",
                    options = listOf(
                        "Aflojarlo y volverlo a poner más abajo",
                        "Colocar un segundo torniquete justo proximal y lado a lado",
                        "Dejarlo así y pasar a la letra A (Vía Aérea)",
                        "Poner solo hielo local"
                    ),
                    correctIndex = 1,
                    rationale = "Si un torniquete correctamente ajustado no detiene la hemorragia en muslo grueso, añade un segundo torniquete adyacente proximal sin retirar el primero."
                )
            )
        ),

        // ==================== A — VÍA AÉREA ====================
        MarchProtocolData(
            letter = MarchLetter.A,
            tagline = "Garantizar el paso libre de oxígeno antes de evaluar la ventilación.",
            phaseGuidance = mapOf(
                CarePhase.CUF to "No realices intervenciones avanzadas de vía aérea bajo fuego. Si el herido está inconsciente, colócalo brevemente en posición de seguridad al moverlo a cobertura.",
                CarePhase.TFC to "Consciente: déjalo adoptar posición cómoda (inclinado hacia delante si trauma facial). Inconsciente: maniobra frente-mentón o tracción mandibular + cánula nasofaríngea.",
                CarePhase.TACEVAC to "Vigila permeabilidad en todo movimiento. Considera dispositivo supraglótico o cricotiroidotomía solo si la obstrucción es total y estás certificado."
            ),
            steps = listOf(
                ProtocolStep(
                    id = "a_1",
                    title = "Evaluación rápida de conciencia y habla",
                    instruction = "Pregunta al herido su nombre y qué pasó. Si habla con voz clara, su vía aérea está permeable en ese instante.",
                    detailTip = "Voz ronca, estridor, gorgoteo o quemaduras faciales alertan de obstrucción inminente.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC),
                    isCritical = true
                ),
                ProtocolStep(
                    id = "a_2",
                    title = "Apertura manual de vía aérea",
                    instruction = "Si está inconsciente, realiza maniobra frente-mentón o tracción mandibular si sospechas lesión cervical de alto impacto.",
                    detailTip = "Retira cuerpos extraños visibles con barrido digital cuidadoso solo si están sueltos en boca.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC),
                    isCritical = true
                ),
                ProtocolStep(
                    id = "a_3",
                    title = "Cánula nasofaríngea (NPA)",
                    instruction = "Mide desde la punta de la nariz hasta el lóbulo de la oreja. Lubrica con agua/gel e introduce suavemente por la fosa nasal derecha con el bisel hacia el tabique.",
                    detailTip = "La NPA se tolera mucho mejor que la cánula orofaríngea en pacientes semiinconscientes con reflejo nauseoso.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC),
                    isCritical = true
                ),
                ProtocolStep(
                    id = "a_4",
                    title = "Posición de seguridad o sentado hacia adelante",
                    instruction = "Paciente inconsciente que respira: decúbito lateral de seguridad para drenar sangre o vómito. Trauma facial severo consciente: sentado inclinado al frente.",
                    detailTip = "La gravedad ayuda a mantener libre la vía aérea cuando hay sangrado bucal o fractura mandibular.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC)
                )
            ),
            equipment = listOf(
                EquipmentItem(
                    name = "Cánula Nasofaríngea (NPA 28–30 Fr)",
                    usageNote = "Primera herramienta táctica para lengua caída en paciente inconsciente.",
                    placementRule = "Lubricada, fosa nasal derecha, avanzar recto paralelo al paladar (nunca hacia arriba)."
                ),
                EquipmentItem(
                    name = "Aspirador manual / succión táctica",
                    usageNote = "Limpieza de sangre, secreciones o vómito en vía aérea.",
                    placementRule = "Aspirar solo al retirar la sonda en intervalos cortos."
                ),
                EquipmentItem(
                    name = "Vía aérea supraglótica / Cricotiroidotomía",
                    usageNote = "Solo personal certificado cuando falla maniobra básica y NPA.",
                    placementRule = "Último recurso ante trauma maxilofacial obstructivo."
                )
            ),
            criticalErrors = listOf(
                "Forzar una NPA hacia arriba si hay sospecha de fractura de base de cráneo (salida de LCR, ojos de mapache).",
                "Tumbar boca arriba a un herido consciente con sangrado facial grave (se ahoga con su propia sangre).",
                "Perder tiempo colocando collarín cervical rígido en heridas penetrantes aisladas sin déficit neurológico.",
                "Meter dedos a ciegas en la garganta pudiendo empujar un objeto más profundo."
            ),
            findings = listOf(
                DiagnosticFinding(
                    id = "af_1",
                    letter = MarchLetter.A,
                    signLabel = "Ronquidos o respiración obstruida (inconsciente)",
                    bodyRegionHint = "Boca / Faringe",
                    probableDiagnosis = "Caída de la base de la lengua sobre la faringe",
                    severity = SeverityLevel.CRITICAL,
                    immediateAction = "Tracción mandibular / frente-mentón e inserción de cánula nasofaríngea lubricada.",
                    secondaryAction = "Colocar en posición lateral de seguridad si no hay lesión incompatible.",
                    contraindication = "Evitar cánula orofaríngea si conserva reflejo nauseoso.",
                    imageRes = R.drawable.img_dx_af1_npa
                ),
                DiagnosticFinding(
                    id = "af_2",
                    letter = MarchLetter.A,
                    signLabel = "Trauma maxilofacial severo con sangre en boca",
                    bodyRegionHint = "Rostro / Mandíbula",
                    probableDiagnosis = "Compromiso de vía aérea por hemorragia oral / fractura mandibular",
                    severity = SeverityLevel.CRITICAL,
                    immediateAction = "Permitir que el herido consciente se siente inclinado hacia delante para escupir sangre.",
                    secondaryAction = "Aspirar suavemente y monitorizar saturación; preparar vía aérea avanzada si pierde conciencia.",
                    contraindication = "Nunca obligarlo a acostarse en decúbito supino.",
                    imageRes = R.drawable.img_dx_af2_jaw
                ),
                DiagnosticFinding(
                    id = "af_3",
                    letter = MarchLetter.A,
                    signLabel = "Estridor, disfonía y quemaduras en nariz/labios",
                    bodyRegionHint = "Cuello / Vía superior",
                    probableDiagnosis = "Edema térmico / lesión inhalatoria de vía aérea superior",
                    severity = SeverityLevel.CRITICAL,
                    immediateAction = "Administrar oxígeno si está disponible y priorizar evacuación inmediata para aseguramiento definitivo.",
                    secondaryAction = "Mantener sentado erguido y reevaluar cada minuto por cierre súbito.",
                    contraindication = "No retrasar evacuación intentando maniobras innecesarias si aún ventila.",
                    imageRes = R.drawable.img_dx_af3_edema
                ),
                DiagnosticFinding(
                    id = "af_4",
                    letter = MarchLetter.A,
                    signLabel = "Salida de líquido claro por nariz/oído + trauma craneal",
                    bodyRegionHint = "Cráneo / Nariz",
                    probableDiagnosis = "Sospecha de fractura de base de cráneo / lámina cribosa",
                    severity = SeverityLevel.URGENT,
                    immediateAction = "Usar tracción mandibular y posición de seguridad sin insertar NPA en la fosa comprometida.",
                    secondaryAction = "Cubrir drenaje con gasa floja sin taponar para evitar aumento de presión intracraneal.",
                    contraindication = "Contraindicación relativa/alta de inserción forzada de NPA nasal.",
                    imageRes = R.drawable.img_dx_af4_skullbase
                )
            ),
            quickChecks = listOf(
                QuickCheckQuestion(
                    id = "aq_1",
                    prompt = "Un civil herido en un tiroteo está consciente, sentado, con fractura mandibular y escupiendo sangre abundante. ¿Cuál es la postura adecuada?",
                    options = listOf(
                        "Tumbarlo boca arriba con collarín rígido",
                        "Dejarlo sentado inclinado ligeramente hacia adelante",
                        "Colocar cánula orofaríngea de inmediato",
                        "Elevarle las piernas en Trendelenburg"
                    ),
                    correctIndex = 1,
                    rationale = "Un paciente consciente con trauma facial debe adoptar posición de confort inclinado hacia adelante para drenar sangre y mantener permeable la vía aérea."
                )
            )
        ),

        // ==================== R — RESPIRACIÓN ====================
        MarchProtocolData(
            letter = MarchLetter.R,
            tagline = "Sellar heridas abiertas de tórax y descomprimir la tensión.",
            phaseGuidance = mapOf(
                CarePhase.CUF to "No realices descompresión torácica bajo fuego activo. Retira al herido hacia cobertura tan pronto sea seguro.",
                CarePhase.TFC to "Expón y palpa tórax anterior, posterior y axilas (360°). Sella toda herida penetrante con sello torácico ventilado. Vigila signos de neumotórax a tensión.",
                CarePhase.TACEVAC to "Vuelve a revisar sellos torácicos (pueden obstruirse con coágulos). Si empeora la disnea o sube el shock, 'eructa' el sello o descomprime con aguja."
            ),
            steps = listOf(
                ProtocolStep(
                    id = "r_1",
                    title = "Inspección y palpación torácica 360°",
                    instruction = "Corta ropa/chaleco lateralmente. Revisa entrada y salida en tórax anterior, lateral (axilas) y espalda completa.",
                    detailTip = "Busca 'herida soplante', espuma sanguinolenta, asimetría en la elevación del pecho o enfisema subcutáneo.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC),
                    isCritical = true
                ),
                ProtocolStep(
                    id = "r_2",
                    title = "Sello torácico con válvula (Vented Chest Seal)",
                    instruction = "Limpia sangre y sudor alrededor de la herida. Coloca el sello ventilado sobre la herida al final de una espiración (idealmente).",
                    detailTip = "Sella SIEMPRE entrada y salida. Si no hay sello ventilado, usa oclusivo pero vigila muy de cerca la aparición de tensión.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC),
                    isCritical = true
                ),
                ProtocolStep(
                    id = "r_3",
                    title = "Descompresión con aguja (NCD) — Neumotórax a tensión",
                    instruction = "Solo ante sospecha de tensión (disnea severa, hipoxemia, shock/ausencia de pulso radial). Aguja/catéter 14G o 10G (≥ 8,25 cm).",
                    detailTip = "Sitios CoTCCC: 4º–5º espacio intercostal en línea axilar anterior (preferido en chalecos) o 2º EIC línea medio-clavicular, siempre por el BORDE SUPERIOR de la costilla inferior.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC),
                    isCritical = true
                ),
                ProtocolStep(
                    id = "r_4",
                    title = "Posición semi-sentada y reevaluación",
                    instruction = "Si está consciente y tolera, coloca en posición semi-incorporada o recostado sobre el lado lesionado para facilitar la expansión del pulmón sano.",
                    detailTip = "Una respiración >20–24 rpm en aumento o SpO₂ <90 % exige revisar sellos o repetir descompresión.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC)
                )
            ),
            equipment = listOf(
                EquipmentItem(
                    name = "Sello torácico con válvula (HyFin / Halo)",
                    usageNote = "Evita entrada de aire exterior permitiendo salida de aire atrapado.",
                    placementRule = "Directo sobre piel limpia en cada herida penetrante entre cuello y ombligo."
                ),
                EquipmentItem(
                    name = "Catéter de descompresión 14G / 10G (8,25 cm)",
                    usageNote = "Alivia la presión intratorácica en neumotórax a tensión.",
                    placementRule = "4º–5º EIC línea axilar anterior o 2º EIC línea medio-clavicular. Borde superior de costilla."
                ),
                EquipmentItem(
                    name = "Pulsioxímetro táctico",
                    usageNote = "Seguimiento de SpO₂ (objetivo ≥ 92–94 %).",
                    placementRule = "Dedo seco y caliente; ten en cuenta que falla en vasoconstricción severa."
                )
            ),
            criticalErrors = listOf(
                "Sellar solo el orificio de entrada y olvidar buscar la herida de salida en espalda o axila.",
                "Puncionar por el borde INFERIOR de la costilla (riesgo de lesionar el paquete vasculonervioso intercostal).",
                "Usar un sello oclusivo sin válvula y no 'eructarlo' cuando el paciente desarrolla disnea progresiva.",
                "Colocar la aguja demasiado medial en el tórax (riesgo cardíaco)."
            ),
            findings = listOf(
                DiagnosticFinding(
                    id = "rf_1",
                    letter = MarchLetter.R,
                    signLabel = "Herida penetrante torácica que burbujea o sopla",
                    bodyRegionHint = "Tórax / Espalda",
                    probableDiagnosis = "Neumotórax abierto (herida torácica aspirante)",
                    severity = SeverityLevel.CRITICAL,
                    immediateAction = "Aplicar sello torácico con válvula en entrada y revisar espalda/axilas para sellar posible salida.",
                    secondaryAction = "Monitorizar dificultad respiratoria y colocar semi-sentado si está consciente.",
                    contraindication = "No empaquetar dentro de la cavidad torácica.",
                    imageRes = R.drawable.img_dx_rf1_openpneumo
                ),
                DiagnosticFinding(
                    id = "rf_2",
                    letter = MarchLetter.R,
                    signLabel = "Disnea progresiva, tórax asimétrico, SpO₂ < 90 %, ingurgitación yugular",
                    bodyRegionHint = "Tórax",
                    probableDiagnosis = "Neumotórax a tensión",
                    severity = SeverityLevel.CRITICAL,
                    immediateAction = "Si hay sello, levantarlo ('eructar'). Si persiste o no hay herida abierta, descompresión torácica con aguja 14G/10G.",
                    secondaryAction = "Insertar perpendicular a la pared torácica en 4º–5º EIC LAA o 2º EIC LMC. Dejar catéter abierto.",
                    contraindication = "No esperar a la desviación traqueal (es un signo muy tardío y pre-parada).",
                    imageRes = R.drawable.img_dx_rf2_tensionpneumo
                ),
                DiagnosticFinding(
                    id = "rf_3",
                    letter = MarchLetter.R,
                    signLabel = "Movimiento paradójico de un segmento costal tras impacto contuso",
                    bodyRegionHint = "Parrilla costal",
                    probableDiagnosis = "Tórax inestable (volet costal) con contusión pulmonar",
                    severity = SeverityLevel.URGENT,
                    immediateAction = "Oxígeno suplementario si disponible, analgesia según protocolo y posición semi-sentada.",
                    secondaryAction = "Evitar vendajes circulares apretados que restrinjan la expansión del resto del tórax.",
                    contraindication = "No inmovilizar el tórax con cintas apretadas alrededor.",
                    imageRes = R.drawable.img_dx_rf3_flailchest
                )
            ),
            quickChecks = listOf(
                QuickCheckQuestion(
                    id = "rq_1",
                    prompt = "Tras sellar una herida de bala en hemitórax derecho con sello oclusivo, el agente empeora: disnea extrema, SpO₂ baja a 84 % y pulso radial débil. ¿Primer paso inmediato?",
                    options = listOf(
                        "Colocar un segundo vendaje más apretado encima",
                        "Levantar un borde del sello ('eructar') y preparar descompresión con aguja si no mejora",
                        "Aplicar torniquete en el brazo derecho",
                        "Dar agua por vía oral"
                    ),
                    correctIndex = 1,
                    rationale = "Un sello obstruido o sin válvula puede convertir un neumotórax abierto en uno a tensión; liberarlo ('eructar') y descomprimir con aguja si persiste salva la vida."
                )
            )
        ),

        // ==================== C — CIRCULACIÓN ====================
        MarchProtocolData(
            letter = MarchLetter.C,
            tagline = "Detectar y revertir el shock hemorrágico de forma precoz.",
            phaseGuidance = mapOf(
                CarePhase.CUF to "Controla hemorragias masivas antes de preocuparte por accesos venosos o fluidos.",
                CarePhase.TFC to "Reevalúa TODOS los torniquetes y empaquetamientos. Evalúa estado mental, pulso radial y relleno capilar. Aplica faja pélvica si sospechas fractura.",
                CarePhase.TACEVAC to "Considera Ácido Tranexámico (TXA) 1 g IV/IO en los primeros 3 h. Reanimación hipotensiva (objetivo PA sistólica 80–90 mmHg si NO hay TCE)."
            ),
            steps = listOf(
                ProtocolStep(
                    id = "c_1",
                    title = "Reevaluar sangrados previos (M)",
                    instruction = "Comprueba visualmente que ningún torniquete ni empaquetamiento esté resangrando después de mover al herido.",
                    detailTip = "El sangrado reanudado tras manipulación es una causa evitable frecuente de shock tardío.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC),
                    isCritical = true
                ),
                ProtocolStep(
                    id = "c_2",
                    title = "Evaluación rápida de perfusión (pulso radial y mental)",
                    instruction = "Palpa pulso radial en muñeca y valora nivel de conciencia (AVPU). Pulso radial ausente o alteración mental sin TCE = shock descompensado.",
                    detailTip = "Usa la regla del Índice de Shock (FC ÷ PA sistólica). Valor > 0,9 sugiere shock moderado; > 1,2 shock severo.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC),
                    isCritical = true
                ),
                ProtocolStep(
                    id = "c_3",
                    title = "Estabilización pélvica",
                    instruction = "Ante mecanismo de alto impacto (atropello, caída, explosión) o dolor pélvico, coloca faja pélvica a la altura de los trocánteres mayores.",
                    detailTip = "Una fractura pélvica en libro abierto puede almacenar más de 2–3 litros de sangre oculta.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC)
                ),
                ProtocolStep(
                    id = "c_4",
                    title = "TXA y reanimación de control de daños (personal habilitado)",
                    instruction = "Si hay hemorragia severa: TXA 1 g IV/IO en 10 min (dentro de las primeras 3 h). Reanimación con sangre total o fluidos tibios evitando cristaloides excesivos.",
                    detailTip = "Si existe traumatismo craneoencefálico moderado-grave, mantén PA sistólica ≥ 110 mmHg (evita hipotensión cerebral).",
                    phases = setOf(CarePhase.TACEVAC)
                )
            ),
            equipment = listOf(
                EquipmentItem(
                    name = "Faja Pélvica Táctica (SAM Pelvic Sling)",
                    usageNote = "Reduce volumen interno pélvico y estabiliza coágulos.",
                    placementRule = "Centrada exactamente sobre los trocánteres mayores (NO en crestas ilíacas)."
                ),
                EquipmentItem(
                    name = "Acceso IV / IO y TXA (Ácido Tranexámico)",
                    usageNote = "Antifibrinolítico para estabilizar coágulos en hemorragia severa.",
                    placementRule = "Dosis estándar TECC/TCCC: 1 g IV/IO lento en 10 min (máx. 3 h post-trauma)."
                ),
                EquipmentItem(
                    name = "Vendajes y compresión secundaria",
                    usageNote = "Control de heridas menores no masivas.",
                    placementRule = "Solo después de asegurar que no existen sangrados arteriales activos."
                )
            ),
            criticalErrors = listOf(
                "Administrar grandes volúmenes de suero salino frío (diluye factores de coagulación y agrava hipotermia).",
                "No reevaluar el torniquete al entrar en fase C o tras subir al herido a la camilla.",
                "Colocar la faja pélvica demasiado alta (en la cintura abdominal).",
                "Permitir hipotensión excesiva (< 90 mmHg) en pacientes con trauma craneal sospechado."
            ),
            findings = listOf(
                DiagnosticFinding(
                    id = "cf_1",
                    letter = MarchLetter.C,
                    signLabel = "Pulso radial débil/ausente, piel fría y sudorosa, confusión",
                    bodyRegionHint = "Sistémico",
                    probableDiagnosis = "Shock hemorrágico descompensado",
                    severity = SeverityLevel.CRITICAL,
                    immediateAction = "Buscar sangrado oculto (espalda, pelvis, abdomen), reevaluar torniquetes y activar evacuación prioritaria.",
                    secondaryAction = "Considerar TXA y reanimación con hemoderivados tibios si hay personal habilitado.",
                    contraindication = "No infundir cristaloides fríos a chorro si hay sangrado activo no controlado.",
                    imageRes = R.drawable.img_dx_cf1_shockdecomp
                ),
                DiagnosticFinding(
                    id = "cf_2",
                    letter = MarchLetter.C,
                    signLabel = "Dolor en cadera tras atropello/explosión + taquicardia",
                    bodyRegionHint = "Pelvis",
                    probableDiagnosis = "Sospecha de fractura pélvica inestable",
                    severity = SeverityLevel.CRITICAL,
                    immediateAction = "Colocar estabilizador pélvico a nivel de trocánteres mayores y atar tobillos juntos.",
                    secondaryAction = "Minimizar movimientos y monitorizar índice de shock de forma seriada.",
                    contraindication = "No presionar repetidamente las crestas ilíacas para 'comprobar si cruje'.",
                    imageRes = R.drawable.img_dx_cf2_pelvicfx
                ),
                DiagnosticFinding(
                    id = "cf_3",
                    letter = MarchLetter.C,
                    signLabel = "Taquicardia leve (105 lpm), PA 115/75, alerta y con sed",
                    bodyRegionHint = "Sistémico",
                    probableDiagnosis = "Shock hemorrágico compensado (estadio inicial)",
                    severity = SeverityLevel.URGENT,
                    immediateAction = "Mantener vigilancia estrecha, controlar hipotermia y preparar traslado médico.",
                    secondaryAction = "Registrar tendencias cada 5 min; un pulso en ascenso predice descompensación.",
                    contraindication = "No fiarse de una PA normal aislada en jóvenes/agentes entrenados.",
                    imageRes = R.drawable.img_dx_cf3_shockcomp
                )
            ),
            quickChecks = listOf(
                QuickCheckQuestion(
                    id = "cq_1",
                    prompt = "¿A qué nivel anatómico exacto se coloca una faja pélvica táctica?",
                    options = listOf(
                        "En el abdomen sobre el ombligo",
                        "Sobre los trocánteres mayores (parte más ancha de las caderas)",
                        "Justo debajo de las costillas",
                        "Alrededor de las rodillas solamente"
                    ),
                    correctIndex = 1,
                    rationale = "La faja pélvica debe centrarse en los trocánteres mayores para cerrar correctamente el anillo pélvico y reducir el sangrado."
                )
            )
        ),

        // ==================== H — HIPOTERMIA / TRAUMA CRANEAL ====================
        MarchProtocolData(
            letter = MarchLetter.H,
            tagline = "Romper la tríada letal y proteger el cerebro de daño secundario.",
            phaseGuidance = mapOf(
                CarePhase.CUF to "No se trata hipotermia bajo fuego. Enfócate en cobertura y torniquete.",
                CarePhase.TFC to "Aísla al herido del suelo frío/húmedo, retira ropa empapada y aplica manta térmica/HPMK. Revisa pupilas, nivel AVPU y lesiones oculares.",
                CarePhase.TACEVAC to "Mantén ambiente cálido durante el traslado. Vigila deterioro neurológico (anisocoria, vómitos, caída de Glasgow). Protege globo ocular con escudo rígido."
            ),
            steps = listOf(
                ProtocolStep(
                    id = "h_1",
                    title = "Prevención activa de hipotermia (Tríada letal)",
                    instruction = "Aísla del suelo, retira ropa húmeda y envuelve con sistema activo de calor (Ready-Heat + manta reflectante / HPMK).",
                    detailTip = "Incluso en verano, un herido que pierde sangre sufre hipotermia → empeora la coagulopatía y la acidosis.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC),
                    isCritical = true
                ),
                ProtocolStep(
                    id = "h_2",
                    title = "Cribado de traumatismo craneoencefálico (TCE)",
                    instruction = "Evalúa AVPU, tamaño y reactividad pupilar, cefalea intensa, vómitos o signos de fractura craneal.",
                    detailTip = "Pupilas desiguales (anisocoria) + caída de conciencia + bradicardia con hipertensión sugieren herniación cerebral.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC),
                    isCritical = true
                ),
                ProtocolStep(
                    id = "h_3",
                    title = "Protección ocular táctica",
                    instruction = "Si hay sospecha de trauma ocular penetrante, coloca un escudo rígido (Fox Eye Shield) SIN ejercer presión sobre el ojo.",
                    detailTip = "Prueba rápida de visión con dedos. Cubrir también el ojo sano reduce movimientos oculares simpáticos.",
                    phases = setOf(CarePhase.TFC, CarePhase.TACEVAC)
                ),
                ProtocolStep(
                    id = "h_4",
                    title = "Empaquetado final para evacuación (MIST)",
                    instruction = "Comprueba fijación de torniquetes, vía aérea, sellos y cabeza elevada 30° si hay TCE sin shock. Prepara reporte radio MIST.",
                    detailTip = "M: Mecanismo, I: Lesiones, S: Signos/Síntomas, T: Tratamientos aplicados y horas.",
                    phases = setOf(CarePhase.TACEVAC)
                )
            ),
            equipment = listOf(
                EquipmentItem(
                    name = "Kit de hipotermia (HPMK / Manta Blizzard)",
                    usageNote = "Evita la pérdida de calor por conducción, convección y radiación.",
                    placementRule = "Aislar debajo del cuerpo del suelo frío y cubrir cabeza/cuello."
                ),
                EquipmentItem(
                    name = "Escudo ocular rígido (Fox Shield)",
                    usageNote = "Protege lesiones penetrantes del globo ocular.",
                    placementRule = "Apoyado en reborde óseo orbitario, nunca gasa apretada encima."
                ),
                EquipmentItem(
                    name = "Linterna pupilar táctica (baja intensidad)",
                    usageNote = "Evalúa simetría y reflejo pupilar sin deslumbrar.",
                    placementRule = "Registrar tamaño y reactividad cada 15 min si hay sospecha de TCE."
                )
            ),
            criticalErrors = listOf(
                "Dejar al herido directamente sobre asfalto frío o mojado creyendo que «no hace tanto frío».",
                "Aplicar vendaje compresivo sobre un ojo lacerado o con objeto empalado.",
                "Omitir la reevaluación de pupilas y nivel mental antes y durante la evacuación.",
                "Aplicar fuentes de calor activas directamente sobre piel desnuda (riesgo de quemadura)."
            ),
            findings = listOf(
                DiagnosticFinding(
                    id = "hf_1",
                    letter = MarchLetter.H,
                    signLabel = "Temblor, piel helada, ropa mojada tras hemorragia",
                    bodyRegionHint = "Sistémico",
                    probableDiagnosis = "Hipotermia inducida por trauma (Tríada letal)",
                    severity = SeverityLevel.URGENT,
                    immediateAction = "Aislar del suelo, quitar ropa húmeda y envolver con HPMK/manta térmica dejando cabeza cubierta.",
                    secondaryAction = "Recalentar de forma gradual y usar fluidos tibios si se administran.",
                    contraindication = "No colocar bolsas de calor directamente sobre piel desnuda.",
                    imageRes = R.drawable.img_dx_hf1_hypothermia
                ),
                DiagnosticFinding(
                    id = "hf_2",
                    letter = MarchLetter.H,
                    signLabel = "Pupila dilatada unilateral + somnolencia progresiva",
                    bodyRegionHint = "Cráneo / Ojos",
                    probableDiagnosis = "TCE grave con aumento de presión intracraneal",
                    severity = SeverityLevel.CRITICAL,
                    immediateAction = "Asegurar vía aérea/oxigenación (evitar hipoxia), elevar cabecera 30° si PA lo permite y evacuación neuroquirúrgica inmediata.",
                    secondaryAction = "Evitar hipotensión (objetivo PA sistólica ≥ 110 mmHg).",
                    contraindication = "No administrar sedación profunda ni permitir caída de SpO₂ < 90 %.",
                    imageRes = R.drawable.img_dx_hf2_anisocoria
                ),
                DiagnosticFinding(
                    id = "hf_3",
                    letter = MarchLetter.H,
                    signLabel = "Esquirla de cristal o lesión abierta en globo ocular",
                    bodyRegionHint = "Ojo",
                    probableDiagnosis = "Trauma ocular penetrante",
                    severity = SeverityLevel.URGENT,
                    immediateAction = "Colocar escudo rígido apoyado en el hueso orbitario sin presionar el ojo.",
                    secondaryAction = "No retirar objetos incrustados y referir a oftalmología urgente.",
                    contraindication = "Prohibido colocar apósito compresivo sobre el ojo abierto.",
                    imageRes = R.drawable.img_dx_hf3_eyeshield
                )
            ),
            quickChecks = listOf(
                QuickCheckQuestion(
                    id = "hq_1",
                    prompt = "¿Por qué un herido con hemorragia necesita prevención de hipotermia incluso a 20 °C de temperatura ambiente?",
                    options = listOf(
                        "Solo por comodidad antes de subir a la ambulancia",
                        "La pérdida sanguínea reduce la producción de calor y el frío frena la coagulación (tríada letal)",
                        "Porque las mantas reemplazan al torniquete",
                        "No hace falta prevenir hipotermia si hace más de 15 °C"
                    ),
                    correctIndex = 1,
                    rationale = "La hipotermia altera las enzimas de la coagulación incluso con caídas leves de temperatura, formando la tríada letal: hipotermia + acidosis + coagulopatía."
                )
            )
        )
    )

    fun getProtocol(letter: MarchLetter): MarchProtocolData =
        allProtocols.first { it.letter == letter }

    val quickMatrix: List<QuickMatrixItem> = listOf(
        QuickMatrixItem("qm_1", MarchLetter.M, "Extremidades", "Sangrado pulsátil rojo brillante", "Hemorragia arterial", "Torniquete CAT/SOF-T proximal + hora", SeverityLevel.CRITICAL, R.drawable.img_dx_mf1_arterial),
        QuickMatrixItem("qm_2", MarchLetter.M, "Zonas de unión", "Sangrado profuso en ingle/axila", "Hemorragia de unión", "Empaquetamiento hemostático + 3 min presión", SeverityLevel.CRITICAL, R.drawable.img_dx_mf2_junctional),
        QuickMatrixItem("qm_3", MarchLetter.M, "Extremidades", "Amputación traumática", "Exanguinación aguda", "Torniquete 5–8 cm sobre muñón", SeverityLevel.CRITICAL, R.drawable.img_dx_mf3_stump),
        QuickMatrixItem("qm_4", MarchLetter.A, "Cabeza/Cuello", "Ronquidos / lengua caída inconsciente", "Obstrucción de vía aérea", "Tracción mandibular + cánula NPA", SeverityLevel.CRITICAL, R.drawable.img_dx_af1_npa),
        QuickMatrixItem("qm_5", MarchLetter.A, "Rostro", "Sangrado bucal + fractura mandibular", "Compromiso facial", "Sentado inclinado hacia delante", SeverityLevel.CRITICAL, R.drawable.img_dx_af2_jaw),
        QuickMatrixItem("qm_6", MarchLetter.A, "Cuello", "Estridor + quemadura nasal", "Edema inhalatorio", "Oxígeno y evacuación urgente", SeverityLevel.CRITICAL, R.drawable.img_dx_af3_edema),
        QuickMatrixItem("qm_7", MarchLetter.R, "Tórax", "Herida aspirante que burbujea", "Neumotórax abierto", "Sello torácico ventilado (entrada y salida)", SeverityLevel.CRITICAL, R.drawable.img_dx_rf1_openpneumo),
        QuickMatrixItem("qm_8", MarchLetter.R, "Tórax", "Disnea extrema + SpO₂ <90 % + asimetría", "Neumotórax a tensión", "Eructar sello o aguja 14G 4º-5º EIC LAA", SeverityLevel.CRITICAL, R.drawable.img_dx_rf2_tensionpneumo),
        QuickMatrixItem("qm_9", MarchLetter.C, "Sistémico", "Pulso radial ausente + piel fría", "Shock descompensado", "Reevaluar M, faja pélvica, TXA/evacuación", SeverityLevel.CRITICAL, R.drawable.img_dx_cf1_shockdecomp),
        QuickMatrixItem("qm_10", MarchLetter.C, "Pelvis", "Dolor pélvico alto impacto + taquicardia", "Fractura pélvica", "Faja en trocánteres mayores", SeverityLevel.CRITICAL, R.drawable.img_dx_cf2_pelvicfx),
        QuickMatrixItem("qm_11", MarchLetter.H, "Cráneo", "Anisocoria + somnolencia rápida", "TCE con hipertensión IC", "Mantener SpO₂ y PA ≥110 + cabecera 30°", SeverityLevel.CRITICAL, R.drawable.img_dx_hf2_anisocoria),
        QuickMatrixItem("qm_12", MarchLetter.H, "Ojos", "Herida penetrante por cristal", "Trauma ocular abierto", "Escudo rígido Fox sin presión", SeverityLevel.URGENT, R.drawable.img_dx_hf3_eyeshield),
        QuickMatrixItem("qm_13", MarchLetter.H, "Sistémico", "Ropa húmeda + escalofríos + palidez", "Hipotermia traumática", "Aislar del suelo + manta activa HPMK", SeverityLevel.URGENT, R.drawable.img_dx_hf1_hypothermia)
    )
}
