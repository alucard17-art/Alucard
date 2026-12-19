package com.example.data

import com.example.R
import kotlin.random.Random

object ClinicalCaseGenerator {

    private data class PatientProfile(
        val name: String,
        val age: Int,
        val avatarRes: Int
    )

    private val patientPool = listOf(
        PatientProfile("Sofía Mendoza", 26, R.drawable.img_patient_cleaning),
        PatientProfile("Lucía Navarro", 31, R.drawable.img_patient_cleaning),
        PatientProfile("Valeria Castro", 24, R.drawable.img_patient_cleaning),
        PatientProfile("Camila Rojas", 29, R.drawable.img_patient_cleaning),
        PatientProfile("Elena Fuentes", 34, R.drawable.img_patient_cleaning),
        PatientProfile("Mariana Ortiz", 22, R.drawable.img_patient_cleaning),
        PatientProfile("Carlos Ramírez", 41, R.drawable.img_patient_filling),
        PatientProfile("Mateo Paredes", 36, R.drawable.img_patient_filling),
        PatientProfile("Diego Herrera", 45, R.drawable.img_patient_filling),
        PatientProfile("Andrés Morales", 38, R.drawable.img_patient_filling),
        PatientProfile("Gabriel Torres", 33, R.drawable.img_patient_filling),
        PatientProfile("Sebastián Cruz", 48, R.drawable.img_patient_filling),
        PatientProfile("Héctor Valdivia", 58, R.drawable.img_patient_extraction),
        PatientProfile("Roberto Aguilar", 63, R.drawable.img_patient_extraction),
        PatientProfile("Fernando Silva", 54, R.drawable.img_patient_extraction),
        PatientProfile("Ernesto Vega", 67, R.drawable.img_patient_extraction),
        PatientProfile("Joaquín Reyes", 61, R.drawable.img_patient_extraction),
        PatientProfile("Arturo Delgado", 52, R.drawable.img_patient_extraction)
    )

    private val cleaningComplaints = listOf(
        "«Me sangran las encías al cepillarme y siento sarro acumulado abajo.»",
        "«Noto depósitos duros en el borde de la encía desde hace meses.»",
        "«Vengo a mi profilaxis porque tengo mal sabor y encías inflamadas.»",
        "«Siento aspereza detrás de los dientes inferiores y halitosis.»"
    )

    private val fillingComplaints = listOf(
        "«Siento un pinchazo con lo frío en esta muela al masticar.»",
        "«Noté un punto oscuro y algo de sensibilidad con bebidas dulces.»",
        "«Me molesta la muela derecha cuando muerdo alimentos sólidos.»",
        "«Se me queda comida atrapada en el surco de esta pieza.»"
    )

    private val extractionComplaints = listOf(
        "«Se me fracturó la corona y el cirujano indicó extraer la raíz.»",
        "«Tengo una pieza con infección periapical crónica sin arreglo.»",
        "«Presento movilidad dolorosa por fractura radicular profunda.»",
        "«El dolor al masticar es constante y la radiografía mostró quiste apical.»"
    )

    private val infectionComplaints = listOf(
        "«Tengo la encía muy hinchada, caliente y me late fuerte con pus.»",
        "«Me salió un bulto doloroso junto a la muela desde ayer en la noche.»",
        "«Siento presión intensa y fiebre leve por una infección en la encía.»",
        "«Supura líquido amarillento al presionar la encía inflamada.»"
    )

    private val toothNotations = arrayOf("Premolar 44", "Molar 46", "Premolar 35", "Canino 43")

    fun generateScheduleForLevel(
        level: KnowledgeLevel,
        dayNumber: Int,
        avoidKeys: Set<String> = emptySet(),
        seedSalt: Long = 0L
    ): List<ClinicalCase> {
        val severity = level.level
        if (dayNumber == 1 && seedSalt == 0L) {
            val baseOffset = (level.level - 1) * 4
            return listOf(
                buildCase(
                    dayNumber = 1, slotIndex = 0, type = ProcedureType.CLEANING,
                    targetToothIndex = 1, severity = severity, knowledgeLevel = level,
                    patient = patientPool[(0 + baseOffset) % patientPool.size],
                    rng = Random(101 + level.level * 1000), isEmergency = false
                ),
                buildCase(
                    dayNumber = 1, slotIndex = 1, type = ProcedureType.FILLING,
                    targetToothIndex = 1, severity = severity, knowledgeLevel = level,
                    patient = patientPool[(6 + baseOffset) % patientPool.size],
                    rng = Random(102 + level.level * 1000), isEmergency = false
                ),
                buildCase(
                    dayNumber = 1, slotIndex = 2, type = ProcedureType.EXTRACTION,
                    targetToothIndex = 2, severity = severity, knowledgeLevel = level,
                    patient = patientPool[(12 + baseOffset) % patientPool.size],
                    rng = Random(103 + level.level * 1000), isEmergency = false
                ),
                buildCase(
                    dayNumber = 1, slotIndex = 3, type = ProcedureType.INFECTION_DRAINAGE,
                    targetToothIndex = 1, severity = severity, knowledgeLevel = level,
                    patient = patientPool[(7 + baseOffset) % patientPool.size],
                    rng = Random(104 + level.level * 1000), isEmergency = false
                )
            )
        }

        val rng = Random(level.level * 10007L + dayNumber * 7919L + seedSalt + 31L)
        val casesCount = when {
            dayNumber <= 2 -> 4
            dayNumber <= 4 -> 5
            else -> 6
        }

        val baseTypes = mutableListOf(
            ProcedureType.CLEANING,
            ProcedureType.FILLING,
            ProcedureType.EXTRACTION,
            ProcedureType.INFECTION_DRAINAGE
        )
        while (baseTypes.size < casesCount) {
            baseTypes.add(ProcedureType.entries[rng.nextInt(ProcedureType.entries.size)])
        }
        baseTypes.shuffle(rng)

        val usedPatients = mutableSetOf<String>()
        return baseTypes.mapIndexed { idx, type ->
            val preferredAvatars = when (type) {
                ProcedureType.CLEANING -> patientPool.subList(0, 6)
                ProcedureType.FILLING, ProcedureType.INFECTION_DRAINAGE -> patientPool.subList(6, 12)
                ProcedureType.EXTRACTION -> patientPool.subList(12, 18)
            }
            val patient = preferredAvatars
                .filter { it.name !in usedPatients && "${it.name}:${type.id}" !in avoidKeys }
                .randomOrNull(rng)
                ?: preferredAvatars.filter { it.name !in usedPatients }.randomOrNull(rng)
                ?: preferredAvatars.random(rng)
            usedPatients.add(patient.name)

            val targetTooth = when (type) {
                ProcedureType.CLEANING -> rng.nextInt(4)
                ProcedureType.FILLING -> listOf(0, 1, 2).random(rng)
                ProcedureType.EXTRACTION, ProcedureType.INFECTION_DRAINAGE -> listOf(0, 1, 2, 3).random(rng)
            }

            buildCase(
                dayNumber = dayNumber,
                slotIndex = idx,
                type = type,
                targetToothIndex = targetTooth,
                severity = severity,
                knowledgeLevel = level,
                patient = patient,
                rng = rng,
                isEmergency = false
            )
        }
    }

    fun generateDaySchedule(dayNumber: Int): List<ClinicalCase> {
        val level = when {
            dayNumber <= 2 -> KnowledgeLevel.BEGINNER
            dayNumber <= 4 -> KnowledgeLevel.INTERMEDIATE
            else -> KnowledgeLevel.ADVANCED
        }
        return generateScheduleForLevel(level, dayNumber)
    }

    fun generatePracticeCase(type: ProcedureType, severity: Int = 2): ClinicalCase {
        val level = KnowledgeLevel.fromLevel(severity)
        val rng = Random(System.currentTimeMillis())
        val patient = patientPool.random(rng)
        val targetTooth = when (type) {
            ProcedureType.FILLING -> listOf(0, 1, 2).random(rng)
            else -> rng.nextInt(4)
        }
        return buildCase(
            dayNumber = 0,
            slotIndex = 0,
            type = type,
            targetToothIndex = targetTooth,
            severity = level.level,
            knowledgeLevel = level,
            patient = patient,
            rng = rng,
            isEmergency = false
        ).copy(appointmentSlot = "PRÁCTICA · ${level.title.uppercase()}")
    }

    fun generateEmergencyCase(
        dayNumber: Int,
        existingCount: Int,
        level: KnowledgeLevel = KnowledgeLevel.fromLevel((1 + (dayNumber / 2)).coerceIn(1, 3))
    ): ClinicalCase {
        val rng = Random(System.currentTimeMillis())
        val type = listOf(
            ProcedureType.INFECTION_DRAINAGE,
            ProcedureType.EXTRACTION,
            ProcedureType.FILLING
        ).random(rng)
        val patient = patientPool.random(rng)
        val targetTooth = when (type) {
            ProcedureType.FILLING -> listOf(0, 1, 2).random(rng)
            else -> rng.nextInt(4)
        }

        return buildCase(
            dayNumber = dayNumber,
            slotIndex = existingCount,
            type = type,
            targetToothIndex = targetTooth,
            severity = level.level,
            knowledgeLevel = level,
            patient = patient,
            rng = rng,
            isEmergency = true
        )
    }

    private fun buildCase(
        dayNumber: Int,
        slotIndex: Int,
        type: ProcedureType,
        targetToothIndex: Int,
        severity: Int,
        knowledgeLevel: KnowledgeLevel = KnowledgeLevel.fromLevel(severity),
        patient: PatientProfile,
        rng: Random,
        isEmergency: Boolean
    ): ClinicalCase {
        val hour = 9 + slotIndex
        val minute = (slotIndex * 15) % 60
        val slotText = if (isEmergency) {
            "URGENCIA · Sillón 2"
        } else {
            "%02d:%02d · Sillón 1".format(hour, minute)
        }

        val difficultyLabel = when {
            isEmergency -> "Urgencia ${knowledgeLevel.title}"
            else -> knowledgeLevel.title
        }

        val feeBonus = (severity - 1) * 40 + if (isEmergency) 75 else 0
        val toothLabel = toothNotations[targetToothIndex.coerceIn(0, 3)]
        val hasPeriapical = (type == ProcedureType.EXTRACTION && (severity >= 2 || rng.nextBoolean()))
        val idPrefix = "k${knowledgeLevel.level}_d${dayNumber}_s${slotIndex}"
        val caseRank = when (knowledgeLevel) {
            KnowledgeLevel.BEGINNER -> if (isEmergency || dayNumber >= 2) ClinicalRank.PRACTITIONER else ClinicalRank.STUDENT
            KnowledgeLevel.INTERMEDIATE -> if (isEmergency || hasPeriapical) ClinicalRank.ATTENDING else ClinicalRank.RESIDENT
            KnowledgeLevel.ADVANCED -> ClinicalRank.SPECIALIST
        }

        return when (type) {
            ProcedureType.CLEANING -> ClinicalCase(
                id = "${idPrefix}_clean_${rng.nextInt(999)}",
                procedureType = ProcedureType.CLEANING,
                knowledgeLevel = knowledgeLevel,
                requiredRank = caseRank,
                title = when (severity) {
                    1 -> "Profilaxis y Tartrectomía"
                    2 -> "Periodontitis Leve y Sarro"
                    else -> "Raspado Subgingival Severo"
                },
                patientName = patient.name,
                patientAge = patient.age,
                patientAvatarRes = patient.avatarRes,
                appointmentSlot = slotText,
                chiefComplaint = cleaningComplaints[rng.nextInt(cleaningComplaints.size)],
                diagnosis = when (severity) {
                    1 -> "Cálculo supragingival y gingivitis leve"
                    2 -> "Cálculo moderado con sangrado al sondaje"
                    else -> "Cálculo denso adherido e inflamación gingival aguda"
                },
                toothNotation = "Cuadrante 4 (Piezas 43–46)",
                targetToothIndex = targetToothIndex,
                severityLevel = severity,
                difficulty = difficultyLabel,
                estimatedMinutes = 2 + severity,
                feeUsd = type.baseFeeUsd + feeBonus,
                isEmergency = isEmergency,
                tools = listOf(
                    DentalTool.EXPLORER,
                    DentalTool.ULTRASONIC_SCALER,
                    DentalTool.SURGICAL_CURETTE,
                    DentalTool.AIR_WATER_SYRINGE,
                    DentalTool.POLISHING_CUP
                ),
                steps = listOf(
                    ProcedureStep(
                        0, "1. Exploración Periodontal",
                        "Recorre con la sonda el margen gingival de las 4 piezas para detectar sarro supra y subgingival.",
                        "Gesto: Desliza suavemente por el cuello dental (10°–25°)",
                        "El sondaje previo mapea cada espícula de cálculo para trabajar solo donde hay depósito y respetar el cemento.",
                        DentalTool.EXPLORER, "Zonas exploradas"
                    ),
                    ProcedureStep(
                        1, "2. Tartrectomía Ultrasónica",
                        "Adapta el lateral de la punta ultrasónica (10°–20°) con agua constante sobre las placas amarillas.",
                        "Gesto: Barrido horizontal ligero y continuo; nunca claves la punta de frente",
                        "La cavitación con irrigación fractura el sarro sin recalentar ni rayar el esmalte sano.",
                        DentalTool.ULTRASONIC_SCALER, "Sarro eliminado"
                    ),
                    ProcedureStep(
                        2, "3. Raspado Fino con Cureta",
                        "Alisa con la cureta los restos subgingivales en el surco cervical hasta sentir superficie lisa.",
                        "Gesto: Tracción corta hacia coronal (60°–75°) sobre el cuello gingival",
                        "Tras el ultrasonido, la cureta elimina el biofilm adherido microscópico y favorece la desinflamación gingival.",
                        DentalTool.SURGICAL_CURETTE, "Alisado subgingival"
                    ),
                    ProcedureStep(
                        3, "4. Irrigación y Lavado",
                        "Enjuaga el surco gingival con la jeringa triple para arrastrar restos sueltos y coágulos.",
                        "Gesto: Irriga de forma uniforme sobre todo el sector tratado",
                        "La irrigación despeja la bolsa periodontal y permite comprobar visualmente que no quede cálculo residual.",
                        DentalTool.AIR_WATER_SYRINGE, "Lavado del campo"
                    ),
                    ProcedureStep(
                        4, "5. Pulido Coronario",
                        "Pule las coronas con la copa de goma y pasta profiláctica para dejar el esmalte brillante.",
                        "Gesto: Movimientos circulares suaves de cervical hacia oclusal",
                        "Una superficie coronaria ultrasuave dificulta la nueva adhesión de placa bacteriana.",
                        DentalTool.POLISHING_CUP, "Esmalte pulido"
                    )
                )
            )

            ProcedureType.FILLING -> ClinicalCase(
                id = "${idPrefix}_fill_${rng.nextInt(999)}",
                procedureType = ProcedureType.FILLING,
                knowledgeLevel = knowledgeLevel,
                requiredRank = caseRank,
                title = when (severity) {
                    1 -> "Obturación Clase I Simple"
                    2 -> "Caries Dentinaria Media"
                    else -> "Caries Profunda Cerca de Pulpa"
                },
                patientName = patient.name,
                patientAge = patient.age,
                patientAvatarRes = patient.avatarRes,
                appointmentSlot = slotText,
                chiefComplaint = fillingComplaints[rng.nextInt(fillingComplaints.size)],
                diagnosis = when (severity) {
                    1 -> "Caries oclusal incipiente en $toothLabel"
                    2 -> "Caries dentinaria cavitada en $toothLabel"
                    else -> "Caries profunda próxima al techo pulpar en $toothLabel"
                },
                toothNotation = toothLabel,
                targetToothIndex = targetToothIndex,
                severityLevel = severity,
                requiresNerveAnatomy = (severity >= 3),
                difficulty = difficultyLabel,
                estimatedMinutes = 4 + severity,
                feeUsd = type.baseFeeUsd + feeBonus,
                isEmergency = isEmergency,
                tools = listOf(
                    DentalTool.HIGH_SPEED_DRILL,
                    DentalTool.ETCH_GEL,
                    DentalTool.AIR_WATER_SYRINGE,
                    DentalTool.BONDING_APPLICATOR,
                    DentalTool.COMPOSITE_APPLICATOR,
                    DentalTool.CURING_LIGHT,
                    DentalTool.POLISHING_CUP
                ),
                steps = listOf(
                    ProcedureStep(
                        0, "1. Remoción Selectiva de Caries",
                        "Elimina el tejido cariado oscuro de $toothLabel con diseño conservador sin dañar las cúspides.",
                        "Gesto: Toques intermitentes suaves (80°–90°) dentro de la fosa afectada",
                        "Preservar el esmalte sano y la dentina afectada profunda protege el techo pulpar de exposición térmica o mecánica.",
                        DentalTool.HIGH_SPEED_DRILL, "Caries removida"
                    ),
                    ProcedureStep(
                        1, "2. Grabado Ácido (37%)",
                        "Aplica ácido ortofosfórico al 37% cubriendo paredes de esmalte y piso dentinario (15 s).",
                        "Gesto: Mantén o desliza en el interior de la cavidad preparada",
                        "El grabado ácido disuelve parcialmente los prismas creando microporos para retención micromecánica.",
                        DentalTool.ETCH_GEL, "Grabado ácido"
                    ),
                    ProcedureStep(
                        2, "3. Lavado y Secado Controlado",
                        "Lava todo el gel azul con la jeringa triple hasta ver esmalte blanco tiza sin resecar la dentina.",
                        "Gesto: Irriga directamente sobre $toothLabel hasta eliminar todo el ácido",
                        "Retirar el ácido y mantener la dentina ligeramente húmeda evita el colapso de las fibras de colágeno.",
                        DentalTool.AIR_WATER_SYRINGE, "Cavidad lavada"
                    ),
                    ProcedureStep(
                        3, "4. Adhesivo Dentinario (Bonding)",
                        "Frota el adhesivo universal con el microbrush impregnando paredes y piso hasta lograr brillo vítreo.",
                        "Gesto: Frotado activo suave en el interior de la cavidad",
                        "El adhesivo penetra en los túbulos dentinarios grabados creando la capa híbrida que sella contra sensibilidad.",
                        DentalTool.BONDING_APPLICATOR, "Capa híbrida"
                    ),
                    ProcedureStep(
                        4, "5. Modelado de Composite",
                        "Inserta y adapta la resina compuesta en capas de 2 mm devolviendo la anatomía de surcos y cúspides.",
                        "Gesto: Compacta suavemente dentro de la cavidad hasta nivelar los márgenes",
                        "La técnica incremental reduce la contracción de polimerización y evita microfiltraciones marginales.",
                        DentalTool.COMPOSITE_APPLICATOR, "Resina modelada"
                    ),
                    ProcedureStep(
                        5, "6. Fotocurado LED (450 nm)",
                        "Mantén la lámpara LED perpendicular (90°) sobre el empaste para polimerizar adhesivo y resina.",
                        "Gesto: Haz azul fijo y perpendicular sobre la restauración",
                        "La luz azul de 450 nm activa los fotoiniciadores (canforquinona) logrando dureza definitiva.",
                        DentalTool.CURING_LIGHT, "Fotocurado"
                    ),
                    ProcedureStep(
                        6, "7. Ajuste y Pulido Oclusal",
                        "Pule la restauración con la copa para eliminar puntos altos de mordida y dar brillo natural de esmalte.",
                        "Gesto: Pasadas circulares suaves sobre la cara oclusal restaurada",
                        "Un empaste bien pulido evita trauma oclusal al morder y previene tinciones o retención de placa.",
                        DentalTool.POLISHING_CUP, "Pulido final"
                    )
                )
            )

            ProcedureType.EXTRACTION -> ClinicalCase(
                id = "${idPrefix}_ext_${rng.nextInt(999)}",
                procedureType = ProcedureType.EXTRACTION,
                knowledgeLevel = knowledgeLevel,
                requiredRank = caseRank,
                title = if (hasPeriapical) "Exodoncia por Lesión Periapical" else "Exodoncia Simple Atraumática",
                patientName = patient.name,
                patientAge = patient.age,
                patientAvatarRes = patient.avatarRes,
                appointmentSlot = slotText,
                chiefComplaint = extractionComplaints[rng.nextInt(extractionComplaints.size)],
                diagnosis = if (hasPeriapical) {
                    "Granuloma periapical crónico y fractura en $toothLabel"
                } else {
                    "Fractura coronaria subgingival no restaurable en $toothLabel"
                },
                toothNotation = toothLabel,
                targetToothIndex = targetToothIndex,
                severityLevel = severity,
                hasPeriapicalLesion = hasPeriapical,
                requiresNerveAnatomy = (hasPeriapical && severity >= 2),
                difficulty = difficultyLabel,
                estimatedMinutes = 4 + severity,
                feeUsd = type.baseFeeUsd + feeBonus,
                isEmergency = isEmergency,
                tools = listOf(
                    DentalTool.ANESTHESIA_SYRINGE,
                    DentalTool.SYNDESMOTOME,
                    DentalTool.STRAIGHT_ELEVATOR,
                    DentalTool.EXTRACTION_FORCEPS,
                    DentalTool.SURGICAL_CURETTE,
                    DentalTool.HEMOSTATIC_GAUZE
                ),
                steps = listOf(
                    ProcedureStep(
                        0, "1. Bloqueo Anestésico Local",
                        "Infiltra anestesia junto a $toothLabel hasta comprobar el bloqueo sensitivo antes de instrumentar.",
                        "Gesto: Mantén pulsado junto a la encía hasta completar la onda azul",
                        "Confirmar anestesia profunda en encía, hueso alveolar y ligamento periodontal es obligatorio antes de intervenir.",
                        DentalTool.ANESTHESIA_SYRINGE, "Anestesia profunda"
                    ),
                    ProcedureStep(
                        1, "2. Sindesmotomía Gingival",
                        "Desinserta con el sindesmótomo las fibras gingivales alrededor del cuello de $toothLabel.",
                        "Gesto: Contornea suavemente la base gingival de la pieza",
                        "Liberar el epitelio de unión evita desgarros de la mucosa al apoyar después el elevador y el fórceps.",
                        DentalTool.SYNDESMOTOME, "Fibras liberadas"
                    ),
                    ProcedureStep(
                        2, "3. Luxación con Elevador",
                        "Introduce el elevador (30°–45°) en el espacio periodontal para expandir el alvéolo y aflojar $toothLabel.",
                        "Gesto: Movimientos cortos de cuña y rotación controlada",
                        "Fatigar el ligamento periodontal antes del fórceps previene fracturas radiculares.",
                        DentalTool.STRAIGHT_ELEVATOR, "Luxación lograda"
                    ),
                    ProcedureStep(
                        3, "4. Balanceo y Avulsión (Fórceps)",
                        "Sujeta bajo el cuello con el fórceps, balancea vestíbulo-lingualmente y tracciona hacia oclusal.",
                        "Gesto: Oscila de lado a lado (2+ veces) y desliza hacia arriba",
                        "Los movimientos laterales controlados dilatan las corticales óseas para extraer la raíz íntegra.",
                        DentalTool.EXTRACTION_FORCEPS, "Avulsión alveolar"
                    ),
                    ProcedureStep(
                        4, "5. Curetaje Alveolar",
                        "Limpia el interior del alvéolo con la cureta para retirar tejido de granulación o restos apicales.",
                        "Gesto: Raspado suave dentro del hueco alveolar vacío",
                        "Retirar granulomas o esquirlas óseas evita infecciones residuales y permite un coágulo sano.",
                        DentalTool.SURGICAL_CURETTE, "Alvéolo limpio"
                    ),
                    ProcedureStep(
                        5, "6. Compresión Hemostática",
                        "Comprime con gasa estéril sobre el alvéolo para estabilizar el coágulo sanguíneo.",
                        "Gesto: Presión vertical constante sobre el alvéolo",
                        "La compresión firme durante 20–30 min forma el coágulo estable y previene alveolitis seca.",
                        DentalTool.HEMOSTATIC_GAUZE, "Hemostasia"
                    )
                )
            )

            ProcedureType.INFECTION_DRAINAGE -> ClinicalCase(
                id = "${idPrefix}_inf_${rng.nextInt(999)}",
                procedureType = ProcedureType.INFECTION_DRAINAGE,
                knowledgeLevel = knowledgeLevel,
                requiredRank = caseRank,
                title = when (severity) {
                    1 -> "Absceso Gingival Localizado"
                    2 -> "Absceso Periodontal Agudo"
                    else -> "Infección Purulenta con Fístula"
                },
                patientName = patient.name,
                patientAge = patient.age,
                patientAvatarRes = patient.avatarRes,
                appointmentSlot = slotText,
                chiefComplaint = infectionComplaints[rng.nextInt(infectionComplaints.size)],
                diagnosis = when (severity) {
                    1 -> "Absceso gingival fluctuante junto a $toothLabel"
                    2 -> "Absceso periodontal purulento en $toothLabel"
                    else -> "Celulitis localizada y absceso vestibular en $toothLabel"
                },
                toothNotation = "Encía de $toothLabel",
                targetToothIndex = targetToothIndex,
                severityLevel = severity,
                requiresNerveAnatomy = (severity >= 3),
                difficulty = difficultyLabel,
                estimatedMinutes = 4 + severity,
                feeUsd = type.baseFeeUsd + feeBonus,
                isEmergency = isEmergency,
                tools = listOf(
                    DentalTool.ANESTHESIA_SYRINGE,
                    DentalTool.SCALPEL_LANCET,
                    DentalTool.SURGICAL_CURETTE,
                    DentalTool.ANTISEPTIC_IRRIGATION,
                    DentalTool.ANTIBIOTIC_DRESSING
                ),
                steps = listOf(
                    ProcedureStep(
                        0, "1. Anestesia Perilesional",
                        "Anestesia la encía SANA alrededor del absceso (nunca pinches dentro del centro purulento).",
                        "Gesto: Mantén en el borde lateral sano de la inflamación roja",
                        "El pH ácido del pus neutraliza la anestesia y pinchar el centro disemina bacterias hacia espacios profundos.",
                        DentalTool.ANESTHESIA_SYRINGE, "Bloqueo periférico"
                    ),
                    ProcedureStep(
                        1, "2. Incisión Declive (Bisturí N.º 15)",
                        "Incide con el bisturí hasta el periostio sobre el punto más fluctuante para liberar el pus.",
                        "Gesto: Trazo horizontal firme (35°–55°) paralelo al margen gingival",
                        "Atraviesa mucosa y periostio en el punto más declive para descomprimir y evacuar el exudado purulento.",
                        DentalTool.SCALPEL_LANCET, "Exudado drenado"
                    ),
                    ProcedureStep(
                        2, "3. Ruptura de Lóculos y Desbridamiento",
                        "Introduce la cureta para romper tabiques fibrosos internos y desbridar tejido necrótico.",
                        "Gesto: Movimientos cortos y suaves dentro de la cavidad abierta",
                        "Romper lóculos profundos impide que queden bolsas de pus encapsuladas tras la incisión.",
                        DentalTool.SURGICAL_CURETTE, "Desbridamiento"
                    ),
                    ProcedureStep(
                        3, "4. Irrigación con Clorhexidina 0.12%",
                        "Lava abundantemente la cavidad abierta con solución antiséptica hasta aclarar el exudado.",
                        "Gesto: Mantén el chorro continuo sobre la incisión drenada",
                        "El lavado antiséptico arrastra bacterias anaerobias y reduce de inmediato la inflamación tisular.",
                        DentalTool.ANTISEPTIC_IRRIGATION, "Lavado antiséptico"
                    ),
                    ProcedureStep(
                        4, "5. Drenaje Estéril Abierto",
                        "Coloca la mecha de drenaje sin suturar cerrado para mantener la salida abierta 24–48 h.",
                        "Gesto: Mantén pulsado suavemente sobre la incisión limpia",
                        "Nunca se sutura un absceso agudo: el drenaje evita que el borde cierre prematuramente y reaparezca el pus.",
                        DentalTool.ANTIBIOTIC_DRESSING, "Drenaje colocado"
                    )
                )
            )
        }
    }
}
