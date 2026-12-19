package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

enum class KnowledgeLevel(
    val level: Int,
    val title: String,
    val subtitle: String,
    val badge: String,
    val focusNote: String
) {
    BEGINNER(
        level = 1,
        title = "Principiante",
        subtitle = "Fundamentos y técnicas básicas",
        badge = "Nivel 1 · Básico",
        focusNote = "Casos iniciales con tolerancia amplia y guía paso a paso detallada."
    ),
    INTERMEDIATE(
        level = 2,
        title = "Intermedio",
        subtitle = "Patología moderada y exodoncia",
        badge = "Nivel 2 · Intermedio",
        focusNote = "Mayor precisión angular, control de presión y lesiones periapicales."
    ),
    ADVANCED(
        level = 3,
        title = "Avanzado",
        subtitle = "Casos complejos y urgencias",
        badge = "Nivel 3 · Avanzado",
        focusNote = "Caries cercanas a pulpa, abscesos agudos y máxima exigencia clínica."
    );

    companion object {
        fun fromLevel(level: Int): KnowledgeLevel =
            entries.firstOrNull { it.level == level } ?: BEGINNER
    }
}

enum class ProcedureType(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val baseFeeUsd: Int
) {
    CLEANING(
        id = "cleaning",
        title = "Limpieza Ultrasónica",
        subtitle = "Profilaxis y eliminación de cálculo",
        badge = "Periodoncia",
        baseFeeUsd = 120
    ),
    FILLING(
        id = "filling",
        title = "Empaste Dental",
        subtitle = "Excavación y composite Clase I",
        badge = "Operatoria",
        baseFeeUsd = 180
    ),
    EXTRACTION(
        id = "extraction",
        title = "Exodoncia Simple",
        subtitle = "Anestesia, luxación y extracción",
        badge = "Cirugía Oral",
        baseFeeUsd = 240
    ),
    INFECTION_DRAINAGE(
        id = "infection",
        title = "Drenaje de Infección",
        subtitle = "Absceso, incisión y desinfección",
        badge = "Infecciones",
        baseFeeUsd = 260
    )
}

enum class DentalTool(
    val id: String,
    val displayName: String,
    val shortName: String,
    val roleSummary: String,
    val gestureHint: String,
    val optimalAngleGuide: String
) {
    EXPLORER(
        id = "explorer",
        displayName = "Sonda Exploradora",
        shortName = "Sonda",
        roleSummary = "Detecta depósitos de sarro y desniveles en el margen gingival.",
        gestureHint = "Desliza sobre la base de los dientes para localizar sarro",
        optimalAngleGuide = "10°–25° paralelo al eje dental"
    ),
    ULTRASONIC_SCALER(
        id = "ultrasonic",
        displayName = "Cavitador Ultrasónico",
        shortName = "Ultrasonido",
        roleSummary = "Vibra a alta frecuencia con irrigación de agua para fragmentar el cálculo sin dañar el esmalte.",
        gestureHint = "Barrido horizontal suave (10°–20°) sobre las placas de sarro",
        optimalAngleGuide = "10°–20° tangencial al esmalte"
    ),
    AIR_WATER_SYRINGE(
        id = "syringe_air_water",
        displayName = "Jeringa Triple",
        shortName = "Agua/Aire",
        roleSummary = "Irriga residuos sueltos o gel grabador y seca el campo operatorio.",
        gestureHint = "Mantén o desliza sobre la zona tratada para enjuagar",
        optimalAngleGuide = "45° de irrigación indirecta"
    ),
    POLISHING_CUP(
        id = "polishing_cup",
        displayName = "Copa de Pulido",
        shortName = "Pulidor",
        roleSummary = "Alisa la superficie del esmalte con pasta profiláctica para prevenir nueva placa.",
        gestureHint = "Movimientos circulares suaves sobre las coronas",
        optimalAngleGuide = "Adaptación plana suave"
    ),
    HIGH_SPEED_DRILL(
        id = "drill",
        displayName = "Turbina Alta Velocidad",
        shortName = "Turbina",
        roleSummary = "Fresa de diamante refrigerada por agua para eliminar caries conservando tejido sano.",
        gestureHint = "Toques ligeros e intermitentes dentro de la mancha oscura",
        optimalAngleGuide = "80°–90° eje oclusal"
    ),
    ETCH_GEL(
        id = "etch_gel",
        displayName = "Ácido Grabador 37%",
        shortName = "Ácido 37%",
        roleSummary = "Crea microporos en el esmalte y dentina durante 15 s para una adhesión micromecánica firme.",
        gestureHint = "Aplica el gel azul directamente sobre el esmalte y dentina preparados",
        optimalAngleGuide = "Aplicación puntual interna"
    ),
    BONDING_APPLICATOR(
        id = "bonding",
        displayName = "Adhesivo Universal",
        shortName = "Adhesivo",
        roleSummary = "Microbrush que impregna los túbulos dentinarios grabados y sella la interfaz antes del composite.",
        gestureHint = "Frota suavemente paredes y piso de la cavidad hasta ver brillo vítreo",
        optimalAngleGuide = "Frotado activo 15 s"
    ),
    COMPOSITE_APPLICATOR(
        id = "composite",
        displayName = "Resina Compuesta",
        shortName = "Composite",
        roleSummary = "Material estético fotopolimerizable aplicado en capas de 2 mm para restaurar la anatomía oclusal.",
        gestureHint = "Desliza dentro de la cavidad para rellenar y modelar los surcos",
        optimalAngleGuide = "Compactación incremental"
    ),
    CURING_LIGHT(
        id = "curing_light",
        displayName = "Lámpara LED 450nm",
        shortName = "Fotocurado",
        roleSummary = "Emite luz azul de alta intensidad que polimeriza el adhesivo y endurece la resina.",
        gestureHint = "Mantén el haz de luz azul apuntando perpendicularmente al empaste",
        optimalAngleGuide = "90° perpendicular a la resina"
    ),
    ANESTHESIA_SYRINGE(
        id = "anesthesia",
        displayName = "Jeringa Carpule",
        shortName = "Anestesia",
        roleSummary = "Infiltra anestésico local en tejido sano perilesional para bloquear la sensibilidad.",
        gestureHint = "Infiltra alrededor de la encía sana sin pinchar dentro del pus",
        optimalAngleGuide = "25°–40° paralelo al hueso alveolar"
    ),
    SYNDESMOTOME(
        id = "syndesmotome",
        displayName = "Sindesmótomo",
        shortName = "Sindesm.",
        roleSummary = "Desinserta las fibras gingivales circulares del cuello dental para proteger la encía antes de luxar.",
        gestureHint = "Rodea suavemente el cuello gingival del diente afectado",
        optimalAngleGuide = "15°–30° paralelo al surco"
    ),
    STRAIGHT_ELEVATOR(
        id = "elevator",
        displayName = "Elevador Recto",
        shortName = "Elevador",
        roleSummary = "Corta fibras del ligamento periodontal e inicia la luxación atraumática.",
        gestureHint = "Movimientos cortos de vaivén en la base del diente",
        optimalAngleGuide = "30°–45° hacia el surco gingival"
    ),
    EXTRACTION_FORCEPS(
        id = "forceps",
        displayName = "Fórceps Dental",
        shortName = "Fórceps",
        roleSummary = "Sujeta la corona por debajo del cuello y balancea vestíbulo-lingualmente para extraer el diente intacto.",
        gestureHint = "Balancea de lado a lado y luego tracciona hacia arriba",
        optimalAngleGuide = "Alineado al eje longitudinal"
    ),
    HEMOSTATIC_GAUZE(
        id = "gauze",
        displayName = "Gasa Hemostática",
        shortName = "Gasa",
        roleSummary = "Comprime el alvéolo tras la exodoncia para estabilizar el coágulo sanguíneo.",
        gestureHint = "Mantén presión constante sobre el hueco alveolar vacío",
        optimalAngleGuide = "Compresión vertical uniforme"
    ),
    SCALPEL_LANCET(
        id = "scalpel",
        displayName = "Bisturí N.º 15",
        shortName = "Bisturí",
        roleSummary = "Realiza una incisión precisa en el punto más fluctuante del absceso hasta el periostio para liberar el pus.",
        gestureHint = "Trazo corto horizontal sobre el abultamiento amarillo del absceso",
        optimalAngleGuide = "35°–55° paralelo al margen gingival"
    ),
    ANTISEPTIC_IRRIGATION(
        id = "antiseptic",
        displayName = "Clorhexidina 0.12%",
        shortName = "Antiséptico",
        roleSummary = "Lava profundamente la cavidad abscesada eliminando carga bacteriana y detritus purulento.",
        gestureHint = "Irriga de forma continua sobre la incisión del absceso",
        optimalAngleGuide = "40°–60° hacia el fondo de la bolsa"
    ),
    SURGICAL_CURETTE(
        id = "curette",
        displayName = "Cureta Periodontal",
        shortName = "Cureta",
        roleSummary = "Desbrida cálculo subgingival residual, granuloma alveolar o tabiques purulentos sin lesionar tejido sano.",
        gestureHint = "Raspado suave y controlado sobre el cuello dental o cavidad",
        optimalAngleGuide = "60°–75° cara activa hacia tejido"
    ),
    ANTIBIOTIC_DRESSING(
        id = "dressing",
        displayName = "Drenaje y Apósito",
        shortName = "Drenaje",
        roleSummary = "Coloca un drenaje estéril que mantiene la vía abierta sin suturar cerrado y evita la recaída del absceso.",
        gestureHint = "Mantén pulsado sobre la zona tratada para fijar el apósito",
        optimalAngleGuide = "Colocación atraumática"
    )
}

data class ProcedureStep(
    val stepIndex: Int,
    val title: String,
    val instruction: String,
    val gestureCoach: String,
    val clinicalRationale: String,
    val requiredTool: DentalTool,
    val targetLabel: String
)

data class ClinicalCase(
    val id: String,
    val procedureType: ProcedureType,
    val knowledgeLevel: KnowledgeLevel = KnowledgeLevel.BEGINNER,
    val requiredRank: ClinicalRank = ClinicalRank.STUDENT,
    val title: String,
    val patientName: String,
    val patientAge: Int,
    @DrawableRes val patientAvatarRes: Int,
    val appointmentSlot: String,
    val chiefComplaint: String,
    val diagnosis: String,
    val toothNotation: String,
    val targetToothIndex: Int,
    val severityLevel: Int,
    val hasPeriapicalLesion: Boolean = false,
    val requiresNerveAnatomy: Boolean = false,
    val difficulty: String,
    val estimatedMinutes: Int,
    val feeUsd: Int,
    val isEmergency: Boolean = false,
    val tools: List<DentalTool>,
    val steps: List<ProcedureStep>
)

data class AnatomyLayer(
    val id: String,
    val name: String,
    val subtitle: String,
    val hardnessOrRole: String,
    val description: String,
    val clinicalTip: String,
    val accentHex: Long
)

data class ProcedureResult(
    val procedureType: ProcedureType,
    val caseId: String,
    val caseTitle: String,
    val patientName: String,
    val accuracyScore: Int,
    val tissueIntegrity: Int,
    val pressureControl: Int,
    val angleControl: Int,
    val sequenceScore: Int,
    val stars: Int,
    val elapsedSeconds: Int,
    val feeEarnedUsd: Int,
    val clinicalFeedback: List<String>,
    val attemptId: Long = System.nanoTime(),
    val diagnosis: String = "",
    val toothNotation: String = "",
    val knowledgeLevel: KnowledgeLevel = KnowledgeLevel.BEGINNER,
    val excessiveForceCount: Int = 0,
    val angleWarningCount: Int = 0,
    val wrongToolCount: Int = 0,
    val healthyDamageCount: Int = 0,
    val technicalErrors: List<String> = emptyList()
)

data class ClinicalHistoryEntry(
    val attemptId: Long,
    val timestampMs: Long,
    val caseId: String,
    val procedureType: ProcedureType,
    val knowledgeLevel: KnowledgeLevel,
    val caseTitle: String,
    val patientName: String,
    val toothNotation: String,
    val diagnosis: String,
    val accuracyScore: Int,
    val tissueIntegrity: Int,
    val pressureControl: Int,
    val angleControl: Int,
    val sequenceScore: Int,
    val stars: Int,
    val elapsedSeconds: Int,
    val feeEarnedUsd: Int,
    val excessiveForceCount: Int,
    val angleWarningCount: Int,
    val wrongToolCount: Int,
    val healthyDamageCount: Int,
    val technicalErrors: List<String>,
    val clinicalFeedback: List<String>
) {
    val totalErrorCount: Int
        get() = excessiveForceCount + angleWarningCount + wrongToolCount + healthyDamageCount
}

data class ClinicShiftState(
    val currentKnowledgeLevel: KnowledgeLevel = KnowledgeLevel.BEGINNER,
    val currentDay: Int = 1,
    val maxUnlockedDay: Int = 1,
    val totalEarningsUsd: Int = 0,
    val totalPatientsTreated: Int = 0,
    val dayCases: List<ClinicalCase> = emptyList(),
    val completedByCaseId: Map<String, ProcedureResult> = emptyMap(),
    val allHistoryScores: List<Int> = emptyList(),
    val progression: UserProgressionState = UserProgressionState(),
    val clinicalHistory: List<ClinicalHistoryEntry> = emptyList()
) {
    val completedCount: Int get() = completedByCaseId.size
    val totalDayCases: Int get() = dayCases.size.coerceAtLeast(1)
    val isDayCompleted: Boolean get() = dayCases.isNotEmpty() && completedByCaseId.size >= dayCases.size
    val averageAccuracy: Int
        get() = if (progression.record.totalPatientsTreated > 0) progression.averageAccuracy
        else if (allHistoryScores.isEmpty()) 0
        else allHistoryScores.average().toInt()
    val clinicalLevel: Int
        get() = progression.currentRank.tier
    val clinicalRank: String
        get() = progression.currentRank.title
}

object DentalCatalog {

    val anatomyLayers: List<AnatomyLayer> = listOf(
        AnatomyLayer(
            id = "enamel",
            name = "Esmalte Dental",
            subtitle = "Capa externa coronaria",
            hardnessOrRole = "96% hidroxiapatita · Tejido más duro",
            description = "Recubre y protege la corona anatómica frente a fuerzas masticatorias y ácidos. Es translúcido y carece de terminaciones nerviosas.",
            clinicalTip = "Durante limpiezas y empastes, preserva el esmalte sano evitando fresados excesivos o angulaciones agresivas.",
            accentHex = 0xFF0EA5E9
        ),
        AnatomyLayer(
            id = "dentin",
            name = "Dentina",
            subtitle = "Núcleo elástico bajo el esmalte",
            hardnessOrRole = "70% mineral · Túbulos dentinarios",
            description = "Tejido amarillento que da color real al diente y absorbe impactos. Contiene túbulos microscópicos conectados a la pulpa.",
            clinicalTip = "Al excavar una caries, la dentina sana suena firme al explorador; la cariada se siente blanda y oscura.",
            accentHex = 0xFFEAB308
        ),
        AnatomyLayer(
            id = "pulp",
            name = "Pulpa Dental",
            subtitle = "Cámara y conductos radiculares",
            hardnessOrRole = "Tejido vásculo-nervioso vital",
            description = "Aporta sensibilidad, nutrición y defensa inmunológica al diente. Su exposición bacteriana o mecánica produce pulpitis y abscesos.",
            clinicalTip = "Controla siempre la profundidad de la turbina en cavidades profundas para evitar perforar el techo pulpar.",
            accentHex = 0xFFEF4444
        ),
        AnatomyLayer(
            id = "nerve",
            name = "Nervio Alveolar Inferior",
            subtitle = "Conducto dentario y ramas apicales",
            hardnessOrRole = "Inervación sensitiva mandibular",
            description = "Recorre el interior del hueso mandibular por debajo de los ápices radiculares y emite fibras nerviosas hacia cada raíz dental y el foramen mentoniano.",
            clinicalTip = "En exodoncias profundas e infecciones periapicales se debe proteger este tronco nervioso y bloquearlo con anestesia regional sin lesionar el ápice.",
            accentHex = 0xFFFACC15
        ),
        AnatomyLayer(
            id = "pdl",
            name = "Ligamento Periodontal",
            subtitle = "Fibras de inserción hueso-raíz",
            hardnessOrRole = "Amortiguador viscoelástico",
            description = "Conjunto de fibras colágenas que suspenden la raíz dentro del alvéolo dental y transmiten propiocepción al morder.",
            clinicalTip = "En una exodoncia, el elevador recto busca seccionar y fatigar estas fibras antes de usar el fórceps.",
            accentHex = 0xFF00B4A6
        ),
        AnatomyLayer(
            id = "gingiva",
            name = "Encía, Mucosa y Absceso",
            subtitle = "Periodonto de protección e inserción",
            hardnessOrRole = "Sello biológico y soporte óseo",
            description = "La encía sella el cuello dental frente a bacterias; cuando se acumula infección purulenta forma un absceso gingival que requiere drenaje.",
            clinicalTip = "Nunca infiltres anestesia directo en el centro del pus: anestesia la periferia sana antes de incidir y lavar con clorhexidina.",
            accentHex = 0xFFE05A6D
        )
    )
}
