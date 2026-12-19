package com.example.engine3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.audio.DentalAudioEngine
import com.example.data.DentalTool
import com.example.data.ProcedureType
import com.example.haptics.DentalHapticsManager
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class DentalGLRenderer(
    private val simState: DentalSimulationState,
    private val haptics: DentalHapticsManager,
    private val audio: DentalAudioEngine,
    private val onStepCompleted: (Int) -> Unit
) : GLSurfaceView.Renderer {

    private var surfaceProgram = 0
    private var particleProgram = 0

    // Shader handles - surface
    private var uMVPMatrixLoc = 0
    private var uModelMatrixLoc = 0
    private var uNormalMatrixLoc = 0
    private var uCameraPosLoc = 0
    private var uBaseColorLoc = 0
    private var uEmissiveColorLoc = 0
    private var uShininessLoc = 0
    private var uSpecularStrengthLoc = 0
    private var uFresnelStrengthLoc = 0
    private var uAlphaLoc = 0
    private var uMaterialModeLoc = 0
    private var uToothBoundsLoc = 0
    private var uShaderQualityLoc = 0
    private var aPositionLoc = 0
    private var aNormalLoc = 0

    // Shader handles - particle
    private var pMVPMatrixLoc = 0
    private var pPositionLoc = 0
    private var pSizeLoc = 0
    private var pColorLoc = 0

    // Procedural 3D meshes (Wheeler's Dental Anatomy realistic human crown proportions)
    private lateinit var molarCrownMesh: MeshBuffer
    private lateinit var molarSecondCrownMesh: MeshBuffer
    private lateinit var cavityCrownMesh: MeshBuffer
    private lateinit var premolarCrownMesh: MeshBuffer
    private lateinit var canineCrownMesh: MeshBuffer
    private lateinit var upperMolarCrownMesh: MeshBuffer
    private lateinit var upperMolarSecondCrownMesh: MeshBuffer
    private lateinit var upperPremolarCrownMesh: MeshBuffer
    private lateinit var upperCanineCrownMesh: MeshBuffer
    private lateinit var upperCentralCrownMesh: MeshBuffer
    private lateinit var upperLateralCrownMesh: MeshBuffer
    private lateinit var lowerCentralCrownMesh: MeshBuffer
    private lateinit var lowerLateralCrownMesh: MeshBuffer
    private lateinit var singleRootMesh: MeshBuffer
    private lateinit var bifurcatedRootMesh: MeshBuffer
    private lateinit var gingivaLowerMesh: MeshBuffer
    private lateinit var gingivaUpperPalateMesh: MeshBuffer
    private lateinit var typodontBaseMesh: MeshBuffer
    private lateinit var noduleMesh: MeshBuffer
    private lateinit var patchMesh: MeshBuffer
    private lateinit var socketMesh: MeshBuffer
    private lateinit var socketCraterMesh: MeshBuffer
    private lateinit var gauzeMesh: MeshBuffer
    private lateinit var shaftMesh: MeshBuffer
    private lateinit var tipConeMesh: MeshBuffer
    private lateinit var curvedTipMesh: MeshBuffer
    private lateinit var burTipMesh: MeshBuffer
    private lateinit var needleMesh: MeshBuffer
    private lateinit var handpieceHeadMesh: MeshBuffer
    private lateinit var curingConeMesh: MeshBuffer
    private lateinit var sprayConeMesh: MeshBuffer
    private lateinit var cursorRingMesh: MeshBuffer
    private lateinit var abscessMesh: MeshBuffer
    private lateinit var drainStripMesh: MeshBuffer
    private lateinit var tongueMesh: MeshBuffer
    private lateinit var lipRingMesh: MeshBuffer
    private lateinit var perioralFaceMesh: MeshBuffer
    private lateinit var labialVestibuleMesh: MeshBuffer
    private lateinit var cheekRetractorMesh: MeshBuffer
    private lateinit var oralCavityDomeMesh: MeshBuffer
    private lateinit var dentinMolarMesh: MeshBuffer
    private lateinit var dentinPremolarMesh: MeshBuffer
    private lateinit var dentinCanineMesh: MeshBuffer
    private lateinit var dentinIncisorMesh: MeshBuffer
    private lateinit var pulpMolarMesh: MeshBuffer
    private lateinit var pulpSingleMesh: MeshBuffer
    private lateinit var mandibularNerveMesh: MeshBuffer
    private lateinit var mandibularVesselsMesh: MeshBuffer

    // Complete 14-tooth Mandibular (Lower) Horseshoe Arch (FDI 47..41, 31..37) scaled to Wheeler real dental arch
    private val lowerX = floatArrayOf(
        -1.84f, -1.69f, -1.45f, -1.18f, -0.84f, -0.49f, -0.165f,
         0.165f, 0.49f,  0.84f,  1.18f,  1.45f,  1.69f,  1.84f
    )
    private val lowerZ = floatArrayOf(
        -1.43f, -0.84f, -0.37f, -0.02f,  0.24f,  0.40f,  0.46f,
         0.46f,  0.40f,  0.24f, -0.02f, -0.37f, -0.84f, -1.43f
    )
    private val lowerYaw = floatArrayOf(
        -83f, -75f, -62f, -46f, -28f, -14f, -4f,
          4f,  14f,  28f,  46f,  62f,  75f, 83f
    )

    // Complete 14-tooth Maxillary (Upper) Horseshoe Arch (FDI 17..11, 21..27)
    private val upperX = floatArrayOf(
        -1.96f, -1.82f, -1.60f, -1.36f, -1.05f, -0.68f, -0.255f,
         0.255f, 0.68f,  1.05f,  1.36f,  1.60f,  1.82f,  1.96f
    )
    private val upperZ = floatArrayOf(
        -1.48f, -0.90f, -0.43f, -0.06f,  0.23f,  0.44f,  0.54f,
         0.54f,  0.44f,  0.23f, -0.06f, -0.43f, -0.90f, -1.48f
    )
    private val upperYaw = floatArrayOf(
        -83f, -76f, -63f, -48f, -30f, -16f, -5f,
          5f,  16f,  30f,  48f,  63f,  76f, 83f
    )

    // Maps ClinicalCase.targetToothIndex (0=Premolar 44, 1=Molar 46, 2=Premolar 35, 3=Canino 43) -> lower arch index
    private val targetArchIndices = intArrayOf(3, 1, 11, 4)

    // Calculus nodule normalized local offsets (5 per target tooth = 20 total)
    private val calculusOffsets = arrayOf(
        floatArrayOf(-0.13f, 0.08f, 0.21f),
        floatArrayOf(0.0f, 0.06f, 0.23f),
        floatArrayOf(0.13f, 0.08f, 0.21f),
        floatArrayOf(-0.10f, 0.09f, -0.20f),
        floatArrayOf(0.11f, 0.07f, -0.20f)
    )

    // Caries / filling 12 sub-zones inside occlusal pit of realistic molar crown (height ~0.44)
    private val cariesOffsets = arrayOf(
        floatArrayOf(0.0f, 0.38f, 0.0f),
        floatArrayOf(-0.09f, 0.39f, 0.04f),
        floatArrayOf(0.09f, 0.39f, 0.04f),
        floatArrayOf(-0.08f, 0.39f, -0.06f),
        floatArrayOf(0.08f, 0.39f, -0.06f),
        floatArrayOf(0.0f, 0.40f, 0.10f),
        floatArrayOf(0.0f, 0.40f, -0.10f),
        floatArrayOf(-0.14f, 0.41f, 0.0f),
        floatArrayOf(0.14f, 0.41f, 0.0f),
        floatArrayOf(-0.05f, 0.36f, 0.02f),
        floatArrayOf(0.05f, 0.36f, -0.02f),
        floatArrayOf(0.0f, 0.37f, 0.04f)
    )

    // Matrices
    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    private val normalMatrix = FloatArray(16)
    private val viewProjMatrix = FloatArray(16)
    private val invViewProjMatrix = FloatArray(16)
    private val tmpInvMatrix = FloatArray(16)
    private val savedMatrix = FloatArray(16)
    private val rayNearPt = FloatArray(4)
    private val rayFarPt = FloatArray(4)
    private val rayWorldNear = FloatArray(4)
    private val rayWorldFar = FloatArray(4)

    private var viewportWidth = 1
    private var viewportHeight = 1
    private var lastFrameNs = System.nanoTime()
    private var renderToolX = 0f
    private var renderToolY = 1.2f
    private var renderToolZ = 0.4f
    private var holdAccumDt = 0f
    private var lastWarningEventMs = 0L

    // 3D Particle pool
    private class Particle {
        var active = false
        var x = 0f; var y = 0f; var z = 0f
        var vx = 0f; var vy = 0f; var vz = 0f
        var life = 0f; var maxLife = 0.5f
        var size = 12f
        var r = 1f; var g = 1f; var b = 1f; var a = 1f
    }

    private val maxParticles = 140
    private val particles = Array(maxParticles) { Particle() }
    private val pPosBuf: FloatBuffer = allocFloatBuffer(maxParticles * 3)
    private val pSizeBuf: FloatBuffer = allocFloatBuffer(maxParticles)
    private val pColorBuf: FloatBuffer = allocFloatBuffer(maxParticles * 4)

    // Camera position cache
    private var camX = 0f
    private var camY = 2.5f
    private var camZ = 5.2f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.031f, 0.071f, 0.090f, 1.0f) // Deep OR microscope #081217
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        surfaceProgram = DentalShaders.compileProgram(
            DentalShaders.SURFACE_VERTEX_SHADER,
            DentalShaders.SURFACE_FRAGMENT_SHADER
        )
        particleProgram = DentalShaders.compileProgram(
            DentalShaders.PARTICLE_VERTEX_SHADER,
            DentalShaders.PARTICLE_FRAGMENT_SHADER
        )

        uMVPMatrixLoc = GLES20.glGetUniformLocation(surfaceProgram, "uMVPMatrix")
        uModelMatrixLoc = GLES20.glGetUniformLocation(surfaceProgram, "uModelMatrix")
        uNormalMatrixLoc = GLES20.glGetUniformLocation(surfaceProgram, "uNormalMatrix")
        uCameraPosLoc = GLES20.glGetUniformLocation(surfaceProgram, "uCameraPos")
        uBaseColorLoc = GLES20.glGetUniformLocation(surfaceProgram, "uBaseColor")
        uEmissiveColorLoc = GLES20.glGetUniformLocation(surfaceProgram, "uEmissiveColor")
        uShininessLoc = GLES20.glGetUniformLocation(surfaceProgram, "uShininess")
        uSpecularStrengthLoc = GLES20.glGetUniformLocation(surfaceProgram, "uSpecularStrength")
        uFresnelStrengthLoc = GLES20.glGetUniformLocation(surfaceProgram, "uFresnelStrength")
        uAlphaLoc = GLES20.glGetUniformLocation(surfaceProgram, "uAlpha")
        uMaterialModeLoc = GLES20.glGetUniformLocation(surfaceProgram, "uMaterialMode")
        uToothBoundsLoc = GLES20.glGetUniformLocation(surfaceProgram, "uToothBounds")
        uShaderQualityLoc = GLES20.glGetUniformLocation(surfaceProgram, "uShaderQuality")
        aPositionLoc = GLES20.glGetAttribLocation(surfaceProgram, "aPosition")
        aNormalLoc = GLES20.glGetAttribLocation(surfaceProgram, "aNormal")

        pMVPMatrixLoc = GLES20.glGetUniformLocation(particleProgram, "uMVPMatrix")
        pPositionLoc = GLES20.glGetAttribLocation(particleProgram, "aPosition")
        pSizeLoc = GLES20.glGetAttribLocation(particleProgram, "aSize")
        pColorLoc = GLES20.glGetAttribLocation(particleProgram, "aColor")

        // Build all 3D anatomical meshes with Wheeler real human permanent crown proportions (1 mm ~ 0.058 world units)
        molarCrownMesh = MeshBuilder.buildToothCrownMesh(0.62f, 0.58f, 0.44f, cuspCount = 4, hasOcclusalCavity = false)
        molarSecondCrownMesh = MeshBuilder.buildToothCrownMesh(0.57f, 0.54f, 0.41f, cuspCount = 4, hasOcclusalCavity = false)
        cavityCrownMesh = MeshBuilder.buildToothCrownMesh(0.62f, 0.58f, 0.44f, cuspCount = 4, hasOcclusalCavity = true)
        premolarCrownMesh = MeshBuilder.buildToothCrownMesh(0.41f, 0.44f, 0.47f, cuspCount = 2, hasOcclusalCavity = false)
        canineCrownMesh = MeshBuilder.buildToothCrownMesh(0.40f, 0.42f, 0.60f, cuspCount = 1, hasOcclusalCavity = false)

        upperMolarCrownMesh = MeshBuilder.buildToothCrownMesh(0.60f, 0.62f, 0.44f, cuspCount = 4, hasOcclusalCavity = false)
        upperMolarSecondCrownMesh = MeshBuilder.buildToothCrownMesh(0.54f, 0.58f, 0.41f, cuspCount = 4, hasOcclusalCavity = false)
        upperPremolarCrownMesh = MeshBuilder.buildToothCrownMesh(0.41f, 0.50f, 0.48f, cuspCount = 2, hasOcclusalCavity = false)
        upperCanineCrownMesh = MeshBuilder.buildToothCrownMesh(0.44f, 0.45f, 0.57f, cuspCount = 1, hasOcclusalCavity = false)
        upperCentralCrownMesh = MeshBuilder.buildIncisorCrownMesh(widthX = 0.49f, depthZ = 0.39f, heightY = 0.59f)
        upperLateralCrownMesh = MeshBuilder.buildIncisorCrownMesh(widthX = 0.38f, depthZ = 0.35f, heightY = 0.51f)
        lowerCentralCrownMesh = MeshBuilder.buildIncisorCrownMesh(widthX = 0.31f, depthZ = 0.33f, heightY = 0.50f)
        lowerLateralCrownMesh = MeshBuilder.buildIncisorCrownMesh(widthX = 0.34f, depthZ = 0.35f, heightY = 0.53f)

        singleRootMesh = MeshBuilder.buildToothRootMesh(0.39f, 0.41f, 0.58f, bifurcated = false)
        bifurcatedRootMesh = MeshBuilder.buildToothRootMesh(0.58f, 0.54f, 0.58f, bifurcated = true)
        gingivaLowerMesh = MeshBuilder.buildHorseshoeGingivaMesh(lowerX, lowerZ, includePalate = false)
        gingivaUpperPalateMesh = MeshBuilder.buildHorseshoeGingivaMesh(upperX, upperZ, includePalate = true)
        typodontBaseMesh = MeshBuilder.buildTypodontBaseMesh(lowerX, lowerZ)

        dentinMolarMesh = MeshBuilder.buildDentinCoreMesh(0.62f, 0.58f, 0.44f, cuspCount = 4)
        dentinPremolarMesh = MeshBuilder.buildDentinCoreMesh(0.41f, 0.44f, 0.47f, cuspCount = 2)
        dentinCanineMesh = MeshBuilder.buildDentinCoreMesh(0.40f, 0.42f, 0.60f, cuspCount = 1)
        dentinIncisorMesh = MeshBuilder.buildDentinCoreMesh(0.32f, 0.34f, 0.50f, cuspCount = 1)
        pulpMolarMesh = MeshBuilder.buildPulpMesh(0.62f, 0.58f, 0.44f, 0.58f, bifurcated = true)
        pulpSingleMesh = MeshBuilder.buildPulpMesh(0.41f, 0.44f, 0.47f, 0.58f, bifurcated = false)
        mandibularNerveMesh = MeshBuilder.buildMandibularNerveMesh(lowerX, lowerZ)
        mandibularVesselsMesh = MeshBuilder.buildMandibularVesselsMesh(lowerX, lowerZ)

        noduleMesh = MeshBuilder.buildCalculusClusterMesh(0.082f, 0.055f, 0.064f)
        patchMesh = MeshBuilder.buildEllipsoidMesh(0.068f, 0.040f, 0.068f, rings = 10, sectors = 16)
        socketMesh = MeshBuilder.buildEllipsoidMesh(0.24f, 0.08f, 0.23f, rings = 12, sectors = 18)
        socketCraterMesh = MeshBuilder.buildSocketCraterMesh()
        gauzeMesh = MeshBuilder.buildBoxMesh(0.50f, 0.18f, 0.46f)

        shaftMesh = MeshBuilder.buildConeCylinderMesh(0.044f, 0.068f, 1.35f, sectors = 20)
        tipConeMesh = MeshBuilder.buildConeCylinderMesh(0.010f, 0.040f, 0.38f, sectors = 16)
        curvedTipMesh = MeshBuilder.buildCurvedTipMesh(0.030f, 0.007f, 0.39f, curveX = 0.075f)
        burTipMesh = MeshBuilder.buildEllipsoidMesh(0.026f, 0.044f, 0.026f, rings = 10, sectors = 14)
        needleMesh = MeshBuilder.buildConeCylinderMesh(0.0045f, 0.013f, 0.42f, sectors = 12)
        handpieceHeadMesh = MeshBuilder.buildConeCylinderMesh(0.088f, 0.088f, 0.22f, sectors = 20)
        curingConeMesh = MeshBuilder.buildConeCylinderMesh(0.28f, 0.065f, 0.72f, sectors = 22)
        sprayConeMesh = MeshBuilder.buildConeCylinderMesh(0.18f, 0.018f, 0.48f, sectors = 18)
        cursorRingMesh = MeshBuilder.buildEllipsoidMesh(0.085f, 0.025f, 0.085f, rings = 8, sectors = 20)
        abscessMesh = MeshBuilder.buildEllipsoidMesh(0.28f, 0.20f, 0.22f, rings = 14, sectors = 20)
        drainStripMesh = MeshBuilder.buildBoxMesh(0.11f, 0.05f, 0.28f)
        tongueMesh = MeshBuilder.buildTongueMesh()
        lipRingMesh = MeshBuilder.buildLipRingMesh()
        perioralFaceMesh = MeshBuilder.buildPerioralFaceMesh()
        labialVestibuleMesh = MeshBuilder.buildLabialVestibuleMesh()
        cheekRetractorMesh = MeshBuilder.buildCheekRetractorMesh()
        oralCavityDomeMesh = MeshBuilder.buildOralCavityDomeMesh()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportWidth = max(1, width)
        viewportHeight = max(1, height)
        GLES20.glViewport(0, 0, viewportWidth, viewportHeight)
        val ratio = viewportWidth.toFloat() / viewportHeight.toFloat()
        Matrix.perspectiveM(projMatrix, 0, 42f, ratio, 0.4f, 30f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val frameStartNs = System.nanoTime()
        val dt = ((frameStartNs - lastFrameNs) / 1_000_000_000.0f).coerceIn(0.001f, 0.05f)
        lastFrameNs = frameStartNs

        updateSimulation(dt)

        GLES20.glDepthMask(true)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // Responsive camera interpolation (fluid orbit, pinch zoom & zone focus)
        val camAlpha = min(1f, dt * 20f)
        simState.cameraYawDeg += (simState.targetYawDeg - simState.cameraYawDeg) * camAlpha
        simState.cameraPitchDeg += (simState.targetPitchDeg - simState.cameraPitchDeg) * camAlpha
        simState.cameraZoom += (simState.targetZoom - simState.cameraZoom) * camAlpha
        simState.cameraLookAtX += (simState.targetLookAtX - simState.cameraLookAtX) * camAlpha
        simState.cameraLookAtY += (simState.targetLookAtY - simState.cameraLookAtY) * camAlpha
        simState.cameraLookAtZ += (simState.targetLookAtZ - simState.cameraLookAtZ) * camAlpha

        val yawRad = Math.toRadians(simState.cameraYawDeg.toDouble())
        val pitchRad = Math.toRadians(simState.cameraPitchDeg.toDouble())
        val r = simState.cameraZoom
        camX = simState.cameraLookAtX + (r * cos(pitchRad) * sin(yawRad)).toFloat()
        camY = simState.cameraLookAtY + (r * sin(pitchRad)).toFloat()
        camZ = simState.cameraLookAtZ + (r * cos(pitchRad) * cos(yawRad)).toFloat()

        Matrix.setLookAtM(
            viewMatrix, 0,
            camX, camY, camZ,
            simState.cameraLookAtX, simState.cameraLookAtY, simState.cameraLookAtZ,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(viewProjMatrix, 0, projMatrix, 0, viewMatrix, 0)
        Matrix.invertM(invViewProjMatrix, 0, viewProjMatrix, 0)

        GLES20.glUseProgram(surfaceProgram)
        GLES20.glUniform3f(uCameraPosLoc, camX, camY, camZ)
        GLES20.glUniform1i(uShaderQualityLoc, simState.shaderQuality.coerceIn(0, 2))

        val showLowerJaw = simState.cameraPitchDeg > -22f
        val showUpperJaw = simState.cameraPitchDeg < 44f
        val showFaceFrame = simState.showFullMouth &&
            simState.mouthDetailLevel >= 2 &&
            abs(simState.cameraYawDeg) <= 42f &&
            simState.cameraPitchDeg in -22f..44f

        if (showFaceFrame) {
            drawFullMouthEnvironment()
        } else if (simState.showFullMouth && simState.mouthDetailLevel >= 1 && showLowerJaw) {
            // Keep living tongue behind lower teeth even in medium detail or lateral/occlusal views
            drawTongueOnly()
        }

        if (showUpperJaw) {
            drawUpperMaxillaryArch()
        }

        if (showLowerJaw) {
            val showInternal = simState.showInternalAnatomy
            if (showInternal) {
                // Pass 1: Opaque internal neurovascular core (mandibular nerve, vessels, pulp horns & root canals)
                drawInternalAnatomyCore()
                // Pass 2: Semi-transparent outer shell (dentin, roots, gingiva, enamel) revealing internal structures
                GLES20.glDepthMask(false)
                drawGingiva(alpha = 0.36f)
                drawTeethAndPathology(internalCutaway = true)
                GLES20.glDepthMask(true)
            } else {
                drawGingiva(alpha = 1f)
                drawTeethAndPathology(internalCutaway = false)
            }
        }

        drawActiveTool3D()
        drawParticles(dt)

        // Optional FPS pacing for Low / Medium battery & thermal efficiency
        val fpsLimit = simState.targetFps.coerceIn(24, 60)
        if (fpsLimit < 58) {
            val budgetNs = 1_000_000_000L / fpsLimit
            val spentNs = System.nanoTime() - frameStartNs
            val remainMs = (budgetNs - spentNs) / 1_000_000L
            if (remainMs in 1..38) {
                try {
                    Thread.sleep(remainMs)
                } catch (_: InterruptedException) {
                }
            }
        }
    }

    private fun updateSimulation(dt: Float) {
        simState.toolAnimPhase += dt * 16f
        val cursorLerp = min(1f, dt * 28f)
        renderToolX += (simState.toolPosX - renderToolX) * cursorLerp
        renderToolY += (simState.toolPosY - renderToolY) * cursorLerp
        renderToolZ += (simState.toolPosZ - renderToolZ) * cursorLerp

        if (simState.pulpAlertFlash > 0f) {
            simState.pulpAlertFlash = max(0f, simState.pulpAlertFlash - dt * 2.5f)
        }
        if (simState.numbingRipple > 0f) {
            simState.numbingRipple = max(0f, simState.numbingRipple - dt * 1.1f)
        }
        if (!simState.isTouchingSurface) {
            holdAccumDt = 0f
            simState.currentPressure = max(0f, simState.currentPressure - dt * 2.5f)
            // Elastic return on tooth rocking when released before extraction
            if (!simState.isToothExtracted) {
                simState.toothRockAngle *= max(0f, 1f - dt * 5f)
            }
        } else if (!simState.isCameraMode && simState.hoveredToothIndex >= 0) {
            // Smooth continuous progress while user holds finger steady on target (anesthesia, LED curing, spray, gauze, dressing)
            holdAccumDt += dt
            if (holdAccumDt >= 0.045f) {
                holdAccumDt = 0f
                val tool = simState.activeTool
                if (tool == DentalTool.ANESTHESIA_SYRINGE ||
                    tool == DentalTool.ETCH_GEL ||
                    tool == DentalTool.BONDING_APPLICATOR ||
                    tool == DentalTool.AIR_WATER_SYRINGE ||
                    tool == DentalTool.COMPOSITE_APPLICATOR ||
                    tool == DentalTool.CURING_LIGHT ||
                    tool == DentalTool.HEMOSTATIC_GAUZE ||
                    tool == DentalTool.ANTISEPTIC_IRRIGATION ||
                    tool == DentalTool.ANTIBIOTIC_DRESSING
                ) {
                    applyToolMechanics(
                        simState.hoveredToothIndex,
                        simState.toolPosX,
                        simState.toolPosY,
                        simState.toolPosZ,
                        0f,
                        0f,
                        4f
                    )
                }
            }
        }
        if (simState.isToothExtracted && simState.toothLiftY < 2.2f) {
            simState.toothLiftY += dt * 2.4f
        }
    }

    private fun drawTongueOnly() {
        val tongueBreath = 0.020f * sin(simState.toolAnimPhase * 0.18f)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, -0.04f + tongueBreath, -0.04f)
        drawMesh(
            mesh = tongueMesh,
            r = 0.84f, g = 0.36f, b = 0.45f,
            shininess = 34f, specular = 0.40f, fresnel = 0.22f, alpha = 1f,
            materialMode = 4
        )
    }

    private fun drawUpperMaxillaryArch() {
        val upperArchY = 1.44f
        val upperArchZ = -0.10f
        val upperTiltDeg = -6f

        // Upper alveolar horseshoe gingiva + sculpted hard palate with palatal rugae (rotated +180 deg around Z -> det = +1!)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, upperArchY, upperArchZ)
        Matrix.rotateM(modelMatrix, 0, upperTiltDeg, 1f, 0f, 0f)
        Matrix.rotateM(modelMatrix, 0, 180f, 0f, 0f, 1f)
        drawMesh(
            mesh = gingivaUpperPalateMesh,
            r = 0.91f, g = 0.48f, b = 0.55f,
            shininess = 34f, specular = 0.42f, fresnel = 0.24f, alpha = 1f,
            materialMode = 2
        )

        // All 14 Maxillary Teeth (FDI 17..11, 21..27)
        for (i in upperX.indices) {
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, 0f, upperArchY, upperArchZ)
            Matrix.rotateM(modelMatrix, 0, upperTiltDeg, 1f, 0f, 0f)
            Matrix.translateM(modelMatrix, 0, upperX[i], 0f, upperZ[i])
            Matrix.rotateM(modelMatrix, 0, upperYaw[i], 0f, 1f, 0f)
            if (i == 5 || i == 8) {
                // Subtle lingual step on upper lateral incisors as in natural dentition
                Matrix.translateM(modelMatrix, 0, 0f, 0f, -0.015f)
            }
            Matrix.rotateM(modelMatrix, 0, 180f, 0f, 0f, 1f)
            if (i in 5..8) {
                // Gentle labial crown torque tilts incisal edges naturally outward
                Matrix.rotateM(modelMatrix, 0, 4.5f, 1f, 0f, 0f)
            }

            val crownMesh = when (i) {
                0, 13 -> upperMolarSecondCrownMesh
                1, 12 -> upperMolarCrownMesh
                2, 3, 10, 11 -> upperPremolarCrownMesh
                4, 9 -> upperCanineCrownMesh
                5, 8 -> upperLateralCrownMesh
                else -> upperCentralCrownMesh
            }
            val (halfW, crownH) = when (i) {
                0, 13 -> 0.27f to 0.41f
                1, 12 -> 0.30f to 0.44f
                2, 3, 10, 11 -> 0.205f to 0.48f
                4, 9 -> 0.22f to 0.57f
                5, 8 -> 0.19f to 0.51f
                else -> 0.245f to 0.59f
            }
            val isUpperCanine = (i == 4 || i == 9)
            val isUpperIncisor = (i in 5..8)
            val r = if (isUpperIncisor) 0.97f else 0.96f
            val g = when {
                isUpperCanine -> 0.91f
                isUpperIncisor -> 0.95f
                else -> 0.93f
            }
            val b = when {
                isUpperCanine -> 0.82f
                isUpperIncisor -> 0.90f
                else -> 0.86f
            }
            drawMesh(
                mesh = crownMesh,
                r = r, g = g, b = b,
                shininess = 88f, specular = 0.72f, fresnel = 0.42f, alpha = 1f,
                materialMode = 1,
                toothHalfWidth = halfW,
                toothHeight = crownH
            )
        }
    }

    private fun drawFullMouthEnvironment() {
        // 1. Deep oral cavity mucosa & throat depth shadow
        Matrix.setIdentityM(modelMatrix, 0)
        drawMesh(
            mesh = oralCavityDomeMesh,
            r = 0.50f, g = 0.15f, b = 0.21f,
            shininess = 22f, specular = 0.28f, fresnel = 0.10f, alpha = 1f,
            materialMode = 4
        )

        // 2. Sculpted 3D Tongue with lingual papillae & subtle breathing motion
        drawTongueOnly()

        // 3. Pink labial vestibule apron sealing inner upper/lower lips into gingiva (hides underside/roots)
        Matrix.setIdentityM(modelMatrix, 0)
        drawMesh(
            mesh = labialVestibuleMesh,
            r = 0.84f, g = 0.40f, b = 0.47f,
            shininess = 32f, specular = 0.40f, fresnel = 0.20f, alpha = 1f,
            materialMode = 2
        )

        // 4. Sculpted human lower-and-mid face (cheeks, chin, philtrum, nose with nostrils)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, 0.72f, 0.94f)
        Matrix.rotateM(modelMatrix, 0, -9f, 1f, 0f, 0f)
        drawMesh(
            mesh = perioralFaceMesh,
            r = 0.88f, g = 0.67f, b = 0.55f,
            shininess = 18f, specular = 0.16f, fresnel = 0.14f, alpha = 1f,
            materialMode = 6
        )

        // 5. Anatomically proportioned vermilion lips (lower lip comfortably frames & covers lower base)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, 0f, 0.72f, 0.94f)
        Matrix.rotateM(modelMatrix, 0, -9f, 1f, 0f, 0f)
        drawMesh(
            mesh = lipRingMesh,
            r = 0.78f, g = 0.30f, b = 0.38f,
            shininess = 44f, specular = 0.50f, fresnel = 0.26f, alpha = 1f,
            materialMode = 4
        )

        // 6. Translucent lateral dental cheek retractors holding the wider mouth open
        for (side in floatArrayOf(1f, -1f)) {
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.scaleM(modelMatrix, 0, side, 1f, 1f)
            drawMesh(
                mesh = cheekRetractorMesh,
                r = 0.74f, g = 0.92f, b = 0.98f,
                shininess = 88f, specular = 0.65f, fresnel = 0.35f, alpha = 0.40f
            )
        }
    }

    private fun targetArchIdx(): Int = targetArchIndices[simState.targetToothIndex.coerceIn(0, 3)]

    private fun worldPointFromToothLocal(archIdx: Int, lx: Float, ly: Float, lz: Float): FloatArray {
        val rad = Math.toRadians(lowerYaw[archIdx].toDouble())
        val cosY = cos(rad).toFloat()
        val sinY = sin(rad).toFloat()
        return floatArrayOf(
            lowerX[archIdx] + lx * cosY + lz * sinY,
            ly,
            lowerZ[archIdx] - lx * sinY + lz * cosY
        )
    }

    private fun drawInternalAnatomyCore() {
        // 1. Inferior Alveolar Nerve trunk + bilateral mental foramen branches + 14 apical dental twigs
        Matrix.setIdentityM(modelMatrix, 0)
        drawMesh(
            mesh = mandibularNerveMesh,
            r = 0.98f, g = 0.84f, b = 0.22f,
            emissiveR = 0.18f, emissiveG = 0.13f, emissiveB = 0.01f,
            shininess = 36f, specular = 0.42f, fresnel = 0.24f, alpha = 1f
        )

        // 2. Companion Alveolar Artery & Vein bundle
        Matrix.setIdentityM(modelMatrix, 0)
        drawMesh(
            mesh = mandibularVesselsMesh,
            r = 0.84f, g = 0.14f, b = 0.22f,
            emissiveR = 0.08f, emissiveG = 0.01f, emissiveB = 0.02f,
            shininess = 42f, specular = 0.45f, fresnel = 0.20f, alpha = 1f
        )

        // 3. Living Pulp Chambers + Pulp Horns + Root Canals inside all 14 mandibular teeth
        val pulse = 0.12f + 0.08f * sin(simState.toolAnimPhase * 0.45f)
        val targetArch = targetArchIdx()
        for (i in lowerX.indices) {
            val isExtractionTarget = (simState.procedureType == ProcedureType.EXTRACTION && i == targetArch)
            if (isExtractionTarget && simState.isToothExtracted && simState.toothLiftY >= 2.15f) continue
            val liftY = if (isExtractionTarget) simState.toothLiftY + simState.forcepsExtractionProgress * 0.55f else 0f
            val rockDeg = if (isExtractionTarget) simState.toothRockAngle else 0f

            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, lowerX[i], liftY, lowerZ[i])
            Matrix.rotateM(modelMatrix, 0, lowerYaw[i], 0f, 1f, 0f)
            Matrix.rotateM(modelMatrix, 0, rockDeg, 1f, 0f, 0.3f)
            val isMolar = (i == 0 || i == 1 || i == 12 || i == 13)
            val pulpMesh = if (isMolar) pulpMolarMesh else pulpSingleMesh
            val alertBoost = if (simState.procedureType == ProcedureType.FILLING && i == targetArch) {
                simState.pulpAlertFlash * 0.45f
            } else 0f
            drawMesh(
                mesh = pulpMesh,
                r = 0.94f, g = 0.18f, b = 0.22f,
                emissiveR = pulse + alertBoost, emissiveG = 0.03f, emissiveB = 0.04f,
                shininess = 48f, specular = 0.50f, fresnel = 0.22f, alpha = 1f
            )
        }
    }

    private fun drawGingiva(alpha: Float = 1f) {
        if (!simState.showFullMouth && alpha > 0.8f) {
            // Sleek horseshoe dental laboratory typodont plinth underneath gingiva
            Matrix.setIdentityM(modelMatrix, 0)
            drawMesh(
                mesh = typodontBaseMesh,
                r = 0.12f, g = 0.20f, b = 0.25f,
                shininess = 46f, specular = 0.40f, fresnel = 0.20f, alpha = 1f,
                materialMode = 0
            )
        }

        Matrix.setIdentityM(modelMatrix, 0)
        // Color transitions from inflamed reddish-coral to healthy soft stippled pink as calculus is cleaned
        val infl = if (simState.procedureType == ProcedureType.CLEANING) simState.gumInflammation else 0.10f
        var r = 0.91f + infl * 0.05f
        var g = 0.50f - infl * 0.18f
        var b = 0.56f - infl * 0.15f

        // Subtle cyan/blanched anesthetic infiltration tint on extraction/infection case
        val numbWave = if (simState.procedureType == ProcedureType.EXTRACTION ||
            simState.procedureType == ProcedureType.INFECTION_DRAINAGE
        ) {
            max(simState.anesthesiaLevel * 0.18f, simState.numbingRipple * 0.40f)
        } else 0f
        r = r * (1f - numbWave) + 0.48f * numbWave
        g = g * (1f - numbWave) + 0.88f * numbWave
        b = b * (1f - numbWave) + 0.92f * numbWave

        drawMesh(
            mesh = gingivaLowerMesh,
            r = r, g = g, b = b,
            emissiveR = numbWave * 0.12f, emissiveG = numbWave * 0.26f, emissiveB = numbWave * 0.28f,
            shininess = 34f, specular = 0.42f, fresnel = 0.24f, alpha = alpha,
            materialMode = 2
        )

        val extArch = targetArchIdx()
        // Extraction alveolar socket crater, fresh blood clot & woven hemostatic gauze
        if (simState.procedureType == ProcedureType.EXTRACTION &&
            (simState.forcepsExtractionProgress > 0.18f || simState.isToothExtracted)
        ) {
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, lowerX[extArch], 0.04f, lowerZ[extArch])
            Matrix.rotateM(modelMatrix, 0, lowerYaw[extArch], 0f, 1f, 0f)
            drawMesh(
                mesh = socketCraterMesh,
                r = 0.56f, g = 0.14f, b = 0.17f,
                shininess = 44f, specular = 0.48f, fresnel = 0.16f, alpha = 1f,
                materialMode = 2
            )

            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, lowerX[extArch], 0.0f, lowerZ[extArch])
            Matrix.rotateM(modelMatrix, 0, lowerYaw[extArch], 0f, 1f, 0f)
            val bleed = simState.socketBleeding
            drawMesh(
                mesh = socketMesh,
                r = 0.34f + 0.32f * bleed, g = 0.04f, b = 0.07f,
                shininess = 62f, specular = 0.65f, fresnel = 0.16f, alpha = 0.98f,
                materialMode = 2
            )

            // Residual alveolar granulation / debris inside socket crater removed during Step 4 (Curettage)
            val granulationVis = (1f - simState.socketCurettageProgress).coerceIn(0f, 1f)
            if (simState.isToothExtracted && granulationVis > 0.04f) {
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, lowerX[extArch], 0.03f, lowerZ[extArch])
                Matrix.scaleM(modelMatrix, 0, 0.45f * granulationVis, 0.45f * granulationVis, 0.45f * granulationVis)
                drawMesh(
                    mesh = abscessMesh,
                    r = 0.72f, g = 0.14f, b = 0.18f,
                    shininess = 24f, specular = 0.25f, fresnel = 0.12f, alpha = 0.92f,
                    materialMode = 2
                )
            }

            if (simState.gauzeProgress > 0.02f) {
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(
                    modelMatrix, 0,
                    lowerX[extArch],
                    0.14f + (1f - simState.gauzeProgress) * 0.18f,
                    lowerZ[extArch]
                )
                Matrix.rotateM(modelMatrix, 0, lowerYaw[extArch], 0f, 1f, 0f)
                Matrix.scaleM(
                    modelMatrix, 0,
                    0.78f + 0.24f * simState.gauzeProgress,
                    1.0f - 0.30f * simState.gauzeProgress,
                    0.78f + 0.24f * simState.gauzeProgress
                )
                val bloodTint = 0.14f * (1f - simState.gauzeProgress * 0.45f)
                drawMesh(
                    mesh = gauzeMesh,
                    r = 0.97f, g = 0.95f - bloodTint, b = 0.95f - bloodTint,
                    shininess = 8f, specular = 0.06f, fresnel = 0.08f, alpha = 0.98f,
                    materialMode = 5
                )
            }
        }

        // 3D Gingival Abscess & Infection Drainage Visualization (rotated along target tooth's buccal normal!)
        if (simState.procedureType == ProcedureType.INFECTION_DRAINAGE) {
            val infArch = targetArchIdx()
            val pulse = 1.0f + 0.032f * sin(simState.toolAnimPhase * 0.4f) * (1f - simState.pusDrainProgress)
            val swell = (0.32f + 0.68f * simState.abscessSwelling) * pulse
            val calmWash = simState.antisepticWashLevel

            // Hyperemic erythematous base halo around the abscess
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, lowerX[infArch], -0.03f, lowerZ[infArch])
            Matrix.rotateM(modelMatrix, 0, lowerYaw[infArch], 0f, 1f, 0f)
            Matrix.translateM(modelMatrix, 0, 0f, 0f, 0.28f)
            Matrix.scaleM(modelMatrix, 0, 1.15f, 0.55f * swell + 0.3f, 0.78f)
            drawMesh(
                mesh = abscessMesh,
                r = 0.82f - 0.06f * calmWash,
                g = 0.18f + 0.24f * calmWash,
                b = 0.24f + 0.22f * calmWash,
                shininess = 36f, specular = 0.42f, fresnel = 0.20f, alpha = 0.72f,
                materialMode = 2
            )

            // Tense shiny erythematous bulge on buccal mucosa
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, lowerX[infArch], -0.02f, lowerZ[infArch])
            Matrix.rotateM(modelMatrix, 0, lowerYaw[infArch], 0f, 1f, 0f)
            Matrix.translateM(modelMatrix, 0, 0f, 0f, 0.33f)
            Matrix.scaleM(modelMatrix, 0, 0.92f, swell * 0.92f, swell * 0.92f)
            drawMesh(
                mesh = abscessMesh,
                r = 0.94f - 0.12f * calmWash,
                g = 0.20f + 0.28f * calmWash,
                b = 0.26f + 0.26f * calmWash,
                emissiveR = 0.10f * (1f - calmWash), emissiveG = 0f, emissiveB = 0f,
                shininess = 56f, specular = 0.64f, fresnel = 0.30f, alpha = 1f,
                materialMode = 2
            )

            val pusVis = (1f - simState.pusDrainProgress).coerceIn(0f, 1f)
            if (pusVis > 0.04f) {
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, lowerX[infArch], 0.02f, lowerZ[infArch])
                Matrix.rotateM(modelMatrix, 0, lowerYaw[infArch], 0f, 1f, 0f)
                Matrix.translateM(modelMatrix, 0, 0f, 0f, 0.45f)
                Matrix.scaleM(modelMatrix, 0, 0.42f * pusVis, 0.40f * pusVis, 0.34f * pusVis)
                drawMesh(
                    mesh = abscessMesh,
                    r = 0.96f, g = 0.89f, b = 0.48f,
                    emissiveR = 0.12f * pusVis, emissiveG = 0.09f * pusVis, emissiveB = 0f,
                    shininess = 32f, specular = 0.45f, fresnel = 0.14f, alpha = 0.95f
                )
            } else {
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, lowerX[infArch], 0.02f, lowerZ[infArch])
                Matrix.rotateM(modelMatrix, 0, lowerYaw[infArch], 0f, 1f, 0f)
                Matrix.translateM(modelMatrix, 0, 0f, 0f, 0.44f)
                Matrix.scaleM(modelMatrix, 0, 1.15f, 0.40f, 0.34f)
                drawMesh(
                    mesh = drainStripMesh,
                    r = 0.44f - 0.10f * calmWash, g = 0.06f + 0.14f * calmWash, b = 0.09f + 0.14f * calmWash,
                    shininess = 28f, specular = 0.38f, fresnel = 0.1f, alpha = 0.96f
                )
            }

            if (simState.drainPlacedLevel > 0.04f) {
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, lowerX[infArch], 0.02f, lowerZ[infArch])
                Matrix.rotateM(modelMatrix, 0, lowerYaw[infArch], 0f, 1f, 0f)
                Matrix.translateM(modelMatrix, 0, 0f, 0f, 0.43f)
                Matrix.scaleM(modelMatrix, 0, 0.95f, 0.95f, simState.drainPlacedLevel)
                drawMesh(
                    mesh = drainStripMesh,
                    r = 0.88f, g = 0.97f, b = 0.94f,
                    emissiveR = 0f, emissiveG = 0.06f, emissiveB = 0.06f,
                    shininess = 10f, specular = 0.10f, fresnel = 0.08f, alpha = 0.98f,
                    materialMode = 5
                )
            }
        }
    }

    private fun drawTeethAndPathology(internalCutaway: Boolean = false) {
        val targetIdx = simState.targetToothIndex
        val targetArch = targetArchIdx()

        for (i in lowerX.indices) {
            val interactiveZone = targetArchIndices.indexOf(i) // 0..3 if interactive target slot, -1 otherwise
            val isExtractionTarget = (simState.procedureType == ProcedureType.EXTRACTION && i == targetArch)
            if (isExtractionTarget && simState.isToothExtracted && simState.toothLiftY >= 2.15f) {
                continue
            }

            val liftY = if (isExtractionTarget) simState.toothLiftY + simState.forcepsExtractionProgress * 0.55f else 0f
            val rockDeg = if (isExtractionTarget) simState.toothRockAngle else 0f
            val isMolar = (i == 0 || i == 1 || i == 12 || i == 13)
            val isPremolar = (i == 2 || i == 3 || i == 10 || i == 11)
            val isCanine = (i == 4 || i == 9)

            // Gingival sulcus collar ring grounding the tooth cleanly into the gum tissue
            if ((!isExtractionTarget || liftY < 0.20f) && !internalCutaway) {
                val toothHasCalculus = simState.procedureType == ProcedureType.CLEANING && interactiveZone >= 0 &&
                    (0 until 5).any { simState.calculusIntegrity[interactiveZone * 5 + it] > 0.1f }
                val ringScale = when {
                    isMolar -> 2.4f
                    isPremolar -> 1.9f
                    isCanine -> 1.8f
                    else -> 1.35f
                }
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, lowerX[i], 0.03f, lowerZ[i])
                Matrix.rotateM(modelMatrix, 0, lowerYaw[i], 0f, 1f, 0f)
                Matrix.scaleM(modelMatrix, 0, ringScale, 1.05f, ringScale * 0.92f)
                drawMesh(
                    mesh = cursorRingMesh,
                    r = if (toothHasCalculus || isExtractionTarget) 0.84f else 0.74f,
                    g = if (toothHasCalculus || isExtractionTarget) 0.18f else 0.29f,
                    b = if (toothHasCalculus || isExtractionTarget) 0.24f else 0.36f,
                    shininess = 28f, specular = 0.34f, fresnel = 0.14f, alpha = if (toothHasCalculus) 0.72f else 0.44f,
                    materialMode = 2
                )
            }

            val toothMatrixSetup = {
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, lowerX[i], liftY, lowerZ[i])
                Matrix.rotateM(modelMatrix, 0, lowerYaw[i], 0f, 1f, 0f)
                Matrix.rotateM(modelMatrix, 0, rockDeg, 1f, 0f, 0.3f)
            }

            // Root: hidden inside gingiva/bone in normal mode unless being extracted & lifted, OR visible in internal cutaway
            val showRoot = internalCutaway || (isExtractionTarget && (liftY > 0.05f || simState.forcepsExtractionProgress > 0.08f))
            if (showRoot) {
                toothMatrixSetup()
                val rootMesh = if (isMolar) bifurcatedRootMesh else singleRootMesh
                drawMesh(
                    mesh = rootMesh,
                    r = 0.85f, g = 0.78f, b = 0.62f,
                    shininess = 24f, specular = 0.28f, fresnel = 0.14f,
                    alpha = if (internalCutaway) 0.44f else 1f
                )
            }

            // Periapical granuloma / infected lesion attached to root apex
            if (simState.hasPeriapicalLesion && i == targetArch && ((isExtractionTarget && liftY > 0.15f) || internalCutaway)) {
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, lowerX[i], liftY - 0.54f, lowerZ[i])
                Matrix.scaleM(modelMatrix, 0, 0.32f, 0.35f, 0.32f)
                drawMesh(
                    mesh = abscessMesh,
                    r = 0.78f, g = 0.18f, b = 0.22f,
                    emissiveR = if (internalCutaway) 0.14f else 0f, emissiveG = 0f, emissiveB = 0f,
                    shininess = 28f, specular = 0.35f, fresnel = 0.16f, alpha = 0.96f,
                    materialMode = 2
                )
            }

            // Inner Dentin core during anatomical cutaway or brief pulp-proximity warning
            val pulpFlashOnTarget = (!internalCutaway && simState.procedureType == ProcedureType.FILLING &&
                i == targetArch && simState.pulpAlertFlash > 0.14f)
            if (internalCutaway) {
                toothMatrixSetup()
                val dentinMesh = when {
                    isMolar -> dentinMolarMesh
                    isPremolar -> dentinPremolarMesh
                    isCanine -> dentinCanineMesh
                    else -> dentinIncisorMesh
                }
                drawMesh(
                    mesh = dentinMesh,
                    r = 0.92f, g = 0.79f, b = 0.48f,
                    shininess = 28f, specular = 0.25f, fresnel = 0.15f, alpha = 0.44f
                )
            } else if (pulpFlashOnTarget) {
                toothMatrixSetup()
                val pulpMesh = if (isMolar) pulpMolarMesh else pulpSingleMesh
                drawMesh(
                    mesh = pulpMesh,
                    r = 0.98f, g = 0.20f, b = 0.22f,
                    emissiveR = 0.55f * simState.pulpAlertFlash, emissiveG = 0.05f, emissiveB = 0.05f,
                    shininess = 48f, specular = 0.5f, fresnel = 0.25f, alpha = 0.95f
                )
            }

            // Crown
            toothMatrixSetup()
            if (i in 5..8) {
                // Subtle natural labial flare on lower incisors
                Matrix.rotateM(modelMatrix, 0, 3.2f, 1f, 0f, 0f)
            }
            val crownMesh = when {
                simState.procedureType == ProcedureType.FILLING && i == targetArch -> cavityCrownMesh
                i == 0 || i == 13 -> molarSecondCrownMesh
                i == 1 || i == 12 -> molarCrownMesh
                isPremolar -> premolarCrownMesh
                isCanine -> canineCrownMesh
                i == 5 || i == 8 -> lowerLateralCrownMesh
                else -> lowerCentralCrownMesh
            }
            val (halfW, crownH) = when {
                i == 0 || i == 13 -> 0.285f to 0.41f
                i == 1 || i == 12 -> 0.31f to 0.44f
                isPremolar -> 0.205f to 0.47f
                isCanine -> 0.20f to 0.60f
                i == 5 || i == 8 -> 0.17f to 0.53f
                else -> 0.155f to 0.50f
            }

            val polishBoost = if (simState.procedureType == ProcedureType.CLEANING) {
                (simState.polishProgress * 0.75f + simState.fineScaleProgress * 0.25f).coerceIn(0f, 1f)
            } else 0.56f
            val isHovered = (interactiveZone >= 0 && simState.hoveredToothIndex == interactiveZone && simState.isTouchingSurface)

            var emissiveR = 0f
            var emissiveG = 0f
            var emissiveB = 0f
            if (isExtractionTarget && simState.currentStepIndex < 4) {
                emissiveR = 0.05f; emissiveG = 0.018f; emissiveB = 0.015f
            }
            if (isHovered && simState.activeTool == DentalTool.EXPLORER) {
                emissiveG = 0.10f; emissiveB = 0.12f
            }
            if (simState.procedureType == ProcedureType.FILLING && i == targetArch && simState.pulpAlertFlash > 0f) {
                emissiveR += simState.pulpAlertFlash * 0.55f
            }

            val extDark = if (isExtractionTarget) 0.07f else 0f
            val canineWarmth = if (isCanine) 0.03f else 0f
            val enamelR = 0.96f + 0.03f * polishBoost - extDark
            val enamelG = 0.92f + 0.06f * polishBoost - extDark * 1.2f - canineWarmth * 0.6f
            val enamelB = 0.86f + 0.10f * polishBoost - extDark * 1.5f - canineWarmth * 1.5f
            val crownAlpha = when {
                internalCutaway -> 0.30f
                pulpFlashOnTarget -> 0.44f
                else -> 1f
            }

            drawMesh(
                mesh = crownMesh,
                r = enamelR, g = enamelG, b = enamelB,
                emissiveR = emissiveR, emissiveG = emissiveG, emissiveB = emissiveB,
                shininess = 74f + 64f * polishBoost,
                specular = 0.64f + 0.30f * polishBoost,
                fresnel = 0.44f,
                alpha = crownAlpha,
                materialMode = 1,
                toothHalfWidth = halfW,
                toothHeight = crownH
            )

            // Realistic cervical carious/fractured lesion rotated cleanly onto buccal face
            if (isExtractionTarget && !simState.isToothExtracted) {
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, lowerX[i], liftY + 0.11f, lowerZ[i])
                Matrix.rotateM(modelMatrix, 0, lowerYaw[i], 0f, 1f, 0f)
                Matrix.rotateM(modelMatrix, 0, rockDeg, 1f, 0f, 0.3f)
                Matrix.translateM(modelMatrix, 0, 0f, 0f, 0.20f)
                Matrix.scaleM(modelMatrix, 0, 1.10f, 0.85f, 0.65f)
                drawMesh(
                    mesh = noduleMesh,
                    r = 0.25f, g = 0.14f, b = 0.10f,
                    shininess = 8f, specular = 0.12f, fresnel = 0.04f, alpha = 1f
                )
            }

            // Cleaning procedure: 5 irregular calcified calculus clusters per interactive target tooth
            if (simState.procedureType == ProcedureType.CLEANING && interactiveZone >= 0) {
                val radiusScale = if (isMolar) 1.18f else 0.95f
                for (n in 0 until 5) {
                    val globalIdx = interactiveZone * 5 + n
                    val integrity = simState.calculusIntegrity[globalIdx]
                    if (integrity > 0.05f) {
                        val off = calculusOffsets[n]
                        Matrix.setIdentityM(modelMatrix, 0)
                        Matrix.translateM(modelMatrix, 0, lowerX[i], 0f, lowerZ[i])
                        Matrix.rotateM(modelMatrix, 0, lowerYaw[i], 0f, 1f, 0f)
                        Matrix.translateM(modelMatrix, 0, off[0] * radiusScale, off[1], off[2] * radiusScale)
                        Matrix.rotateM(modelMatrix, 0, (n * 47 + interactiveZone * 23).toFloat(), 0f, 1f, 0f)
                        val s = 0.48f + 0.68f * integrity
                        Matrix.scaleM(modelMatrix, 0, s, s, s)
                        val isSubgingival = (n % 2 == 1)
                        drawMesh(
                            mesh = noduleMesh,
                            r = if (isSubgingival) 0.56f else 0.78f,
                            g = if (isSubgingival) 0.44f else 0.67f,
                            b = if (isSubgingival) 0.24f else 0.38f,
                            shininess = 10f, specular = 0.14f, fresnel = 0.06f, alpha = 1f
                        )
                    }
                }
            }

            // Filling procedure: occlusal caries -> cavity -> acid etch -> bonding -> composite -> cured -> polished resin
            if (simState.procedureType == ProcedureType.FILLING && i == targetArch) {
                drawFillingPathologyOnMolar(targetArch)
            }
        }

        // Pulsing 3D Target Guidance Halo in Guided Mode to teach exact working zone
        if (simState.guidedMode && simState.show3dGuideBeacon && !simState.isTouchingSurface) {
            drawGuidedTargetBeacon(targetIdx)
        }
    }

    private fun drawGuidedTargetBeacon(targetIdx: Int) {
        val pulse = 0.88f + 0.18f * sin(simState.toolAnimPhase * 0.45f)
        val archIdx = targetArchIndices[targetIdx.coerceIn(0, 3)]
        val pos = when (simState.procedureType) {
            ProcedureType.CLEANING -> floatArrayOf(0f, 0.12f, 0.36f)
            ProcedureType.FILLING -> floatArrayOf(lowerX[archIdx], 0.44f, lowerZ[archIdx])
            ProcedureType.EXTRACTION -> {
                if (simState.currentStepIndex == 0) worldPointFromToothLocal(archIdx, 0f, 0.12f, 0.32f)
                else floatArrayOf(lowerX[archIdx], 0.38f, lowerZ[archIdx])
            }
            ProcedureType.INFECTION_DRAINAGE -> {
                if (simState.currentStepIndex == 0) worldPointFromToothLocal(archIdx, 0.30f, 0.10f, 0.30f)
                else worldPointFromToothLocal(archIdx, 0f, 0.06f, 0.44f)
            }
        }
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, pos[0], pos[1], pos[2])
        if (simState.procedureType != ProcedureType.CLEANING) {
            Matrix.rotateM(modelMatrix, 0, lowerYaw[archIdx], 0f, 1f, 0f)
        }
        val sx = if (simState.procedureType == ProcedureType.CLEANING) 10f * pulse else 1.65f * pulse
        Matrix.scaleM(modelMatrix, 0, sx, 1.0f, 1.65f * pulse)
        drawMesh(
            mesh = cursorRingMesh,
            r = 0.18f, g = 0.92f, b = 0.85f,
            emissiveR = 0.12f, emissiveG = 0.55f, emissiveB = 0.52f,
            shininess = 16f, specular = 0.2f, fresnel = 0.1f, alpha = 0.45f
        )
    }

    private fun drawFillingPathologyOnMolar(targetArch: Int) {
        val avgCariesLeft = simState.cariesRemaining.average().toFloat()
        val etch = simState.etchGelLevel
        val rinsed = simState.etchRinsedLevel
        val bond = simState.bondingLevel
        val comp = simState.compositeLevel
        val cured = simState.curingLevel
        val polish = simState.fillingPolishLevel

        for (k in cariesOffsets.indices) {
            val off = cariesOffsets[k]
            val cLeft = simState.cariesRemaining[k]

            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, lowerX[targetArch], 0f, lowerZ[targetArch])
            Matrix.rotateM(modelMatrix, 0, lowerYaw[targetArch], 0f, 1f, 0f)
            Matrix.translateM(modelMatrix, 0, off[0], off[1] - 0.025f, off[2])

            when {
                // Step 0 / early: dark carious dentin patches
                cLeft > 0.08f -> {
                    val s = 0.7f + 0.55f * cLeft
                    Matrix.scaleM(modelMatrix, 0, s, s * 0.9f, s)
                    drawMesh(
                        mesh = patchMesh,
                        r = 0.24f + 0.12f * (1f - cLeft),
                        g = 0.15f + 0.08f * (1f - cLeft),
                        b = 0.10f + 0.05f * (1f - cLeft),
                        shininess = 6f, specular = 0.08f, fresnel = 0.02f, alpha = 1f
                    )
                }
                // Steps 4-6: Composite resin building up, curing, and final mirror occlusal polish
                comp > 0.04f -> {
                    val layerFill = (comp * 1.15f).coerceIn(0.2f, 1.15f)
                    Matrix.translateM(modelMatrix, 0, 0f, 0.03f * comp, 0f)
                    Matrix.scaleM(modelMatrix, 0, 1.12f * layerFill, 1.1f * layerFill, 1.12f * layerFill)
                    val shine = 25f + 65f * cured + 35f * polish
                    val emissiveBlue = if (simState.activeTool == DentalTool.CURING_LIGHT && simState.isTouchingSurface) {
                        0.28f * (0.6f + 0.4f * sin(simState.toolAnimPhase))
                    } else 0f
                    drawMesh(
                        mesh = patchMesh,
                        r = 0.95f + 0.02f * polish, g = 0.93f + 0.02f * polish, b = 0.87f + 0.03f * polish,
                        emissiveR = 0f, emissiveG = emissiveBlue * 0.35f, emissiveB = emissiveBlue,
                        shininess = shine,
                        specular = 0.35f + 0.45f * cured + 0.16f * polish,
                        fresnel = 0.25f + 0.12f * cured + 0.08f * polish,
                        alpha = 1f,
                        materialMode = if (cured > 0.4f) 1 else 0
                    )
                }
                // Step 3: Universal adhesive (glistening glassy translucent golden resin film over frosted floor)
                bond > 0.04f -> {
                    Matrix.scaleM(modelMatrix, 0, 1.04f, 0.85f, 1.04f)
                    drawMesh(
                        mesh = patchMesh,
                        r = 0.98f, g = 0.94f, b = 0.72f,
                        shininess = 96f, specular = 0.90f, fresnel = 0.38f, alpha = 0.86f
                    )
                }
                // Steps 1-2: Cobalt blue 37% phosphoric acid etch gel -> washed matte chalk surface
                etch > 0.05f -> {
                    val blueVis = (etch * (1f - rinsed)).coerceIn(0f, 1f)
                    Matrix.scaleM(modelMatrix, 0, 1.05f, 0.85f, 1.05f)
                    if (blueVis > 0.08f) {
                        drawMesh(
                            mesh = patchMesh,
                            r = 0.15f, g = 0.48f, b = 0.96f,
                            emissiveR = 0.04f, emissiveG = 0.12f, emissiveB = 0.25f,
                            shininess = 50f, specular = 0.6f, fresnel = 0.25f, alpha = 0.88f * blueVis
                        )
                    } else if (rinsed > 0.1f) {
                        // Frosted white etched dentin/enamel floor ready for bonding
                        drawMesh(
                            mesh = patchMesh,
                            r = 0.93f, g = 0.94f, b = 0.94f,
                            shininess = 4f, specular = 0.04f, fresnel = 0.05f, alpha = 1f
                        )
                    }
                }
                // Clean excavated dentin floor (warm pink pulpal proximity cue on severe cases)
                avgCariesLeft < 0.95f -> {
                    Matrix.scaleM(modelMatrix, 0, 0.95f, 0.7f, 0.95f)
                    val deepPulpHint = if (simState.severityLevel >= 3) 0.08f else 0f
                    drawMesh(
                        mesh = patchMesh,
                        r = 0.88f + deepPulpHint, g = 0.76f - deepPulpHint, b = 0.54f - deepPulpHint * 0.5f,
                        shininess = 14f, specular = 0.16f, fresnel = 0.08f, alpha = 1f
                    )
                }
            }
        }
    }

    private fun drawActiveTool3D() {
        if (!simState.isTouchingSurface || simState.isCameraMode) return

        val tx = renderToolX
        val ty = renderToolY
        val tz = renderToolZ

        // Subtle surface targeting ring on the tooth
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, tx, ty + 0.03f, tz)
        val ringColor = when (simState.feedbackTone) {
            FeedbackTone.GOOD -> floatArrayOf(0.18f, 0.90f, 0.84f)
            FeedbackTone.WARNING -> floatArrayOf(0.96f, 0.62f, 0.04f)
            FeedbackTone.DANGER -> floatArrayOf(0.94f, 0.26f, 0.26f)
            FeedbackTone.NEUTRAL -> floatArrayOf(0.65f, 0.90f, 0.98f)
        }
        drawMesh(
            mesh = cursorRingMesh,
            r = ringColor[0], g = ringColor[1], b = ringColor[2],
            emissiveR = ringColor[0] * 0.4f, emissiveG = ringColor[1] * 0.4f, emissiveB = ringColor[2] * 0.4f,
            shininess = 20f, specular = 0.2f, fresnel = 0.2f, alpha = 0.65f
        )

        val vib = sin(simState.toolAnimPhase * 2.5f) * 0.015f
        val tool = simState.activeTool

        // Base tool transform oriented cleanly above/toward the contact point + interactive clinical tilt
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, tx, ty + 0.06f, tz + 0.08f)
        Matrix.rotateM(modelMatrix, 0, 28f + simState.toolTiltOffsetDeg, 1f, 0f, 0f)
        Matrix.rotateM(modelMatrix, 0, -18f, 0f, 0f, 1f)

        when (tool) {
            DentalTool.ULTRASONIC_SCALER, DentalTool.EXPLORER, DentalTool.STRAIGHT_ELEVATOR,
            DentalTool.SCALPEL_LANCET, DentalTool.SURGICAL_CURETTE, DentalTool.SYNDESMOTOME -> {
                Matrix.translateM(modelMatrix, 0, vib, 0f, 0f)
                System.arraycopy(modelMatrix, 0, savedMatrix, 0, 16)
                if (tool == DentalTool.ULTRASONIC_SCALER) {
                    drawMesh(
                        mesh = sprayConeMesh,
                        r = 0.56f, g = 0.94f, b = 0.99f,
                        emissiveR = 0.06f, emissiveG = 0.16f, emissiveB = 0.22f,
                        shininess = 18f, specular = 0.2f, fresnel = 0.15f, alpha = 0.24f
                    )
                    System.arraycopy(savedMatrix, 0, modelMatrix, 0, 16)
                }
                // Curved anatomical tip for scalpel #15, explorer hook, surgical curette, & syndesmotome; tapered gouge for elevator/scaler
                val useCurved = tool == DentalTool.EXPLORER ||
                    tool == DentalTool.SCALPEL_LANCET ||
                    tool == DentalTool.SURGICAL_CURETTE ||
                    tool == DentalTool.SYNDESMOTOME
                drawMesh(
                    if (useCurved) curvedTipMesh else tipConeMesh,
                    0.87f, 0.91f, 0.95f, shininess = 98f, specular = 0.92f, materialMode = 3
                )
                // Knurled metallic collar ring between tip and ergonomic handle
                Matrix.translateM(modelMatrix, 0, 0f, 0.35f, 0f)
                Matrix.scaleM(modelMatrix, 0, 0.65f, 0.30f, 0.65f)
                drawMesh(handpieceHeadMesh, 0.78f, 0.82f, 0.88f, shininess = 92f, specular = 0.88f, materialMode = 3)
                System.arraycopy(savedMatrix, 0, modelMatrix, 0, 16)
                Matrix.translateM(modelMatrix, 0, 0f, 0.40f, 0f)
                val accentR = when (tool) {
                    DentalTool.ULTRASONIC_SCALER -> 0.10f
                    DentalTool.SCALPEL_LANCET -> 0.82f
                    DentalTool.SURGICAL_CURETTE -> 0.22f
                    DentalTool.SYNDESMOTOME -> 0.12f
                    else -> 0.74f
                }
                val accentG = when (tool) {
                    DentalTool.ULTRASONIC_SCALER -> 0.68f
                    DentalTool.SCALPEL_LANCET -> 0.30f
                    DentalTool.SURGICAL_CURETTE -> 0.62f
                    DentalTool.SYNDESMOTOME -> 0.66f
                    else -> 0.78f
                }
                val accentB = when (tool) {
                    DentalTool.ULTRASONIC_SCALER -> 0.72f
                    DentalTool.SCALPEL_LANCET -> 0.36f
                    DentalTool.SURGICAL_CURETTE -> 0.78f
                    DentalTool.SYNDESMOTOME -> 0.58f
                    else -> 0.82f
                }
                drawMesh(shaftMesh, accentR, accentG, accentB, shininess = 78f, specular = 0.75f, materialMode = 3)
            }
            DentalTool.ANESTHESIA_SYRINGE, DentalTool.ETCH_GEL, DentalTool.AIR_WATER_SYRINGE,
            DentalTool.ANTISEPTIC_IRRIGATION -> {
                System.arraycopy(modelMatrix, 0, savedMatrix, 0, 16)
                if (tool == DentalTool.AIR_WATER_SYRINGE || tool == DentalTool.ANTISEPTIC_IRRIGATION) {
                    val isChlor = tool == DentalTool.ANTISEPTIC_IRRIGATION
                    drawMesh(
                        mesh = sprayConeMesh,
                        r = if (isChlor) 0.22f else 0.72f,
                        g = if (isChlor) 0.92f else 0.95f,
                        b = if (isChlor) 0.76f else 1.0f,
                        shininess = 18f, specular = 0.2f, fresnel = 0.12f, alpha = 0.26f
                    )
                    System.arraycopy(savedMatrix, 0, modelMatrix, 0, 16)
                }
                val tipM = if (tool == DentalTool.ANESTHESIA_SYRINGE) needleMesh else tipConeMesh
                drawMesh(tipM, 0.88f, 0.92f, 0.96f, shininess = 94f, specular = 0.88f, materialMode = 3)

                if (tool == DentalTool.ANESTHESIA_SYRINGE) {
                    // Inner cyan anesthetic solution inside glass carpule + metallic hub
                    Matrix.translateM(modelMatrix, 0, 0f, 0.39f, 0f)
                    Matrix.scaleM(modelMatrix, 0, 0.65f, 0.68f, 0.65f)
                    drawMesh(shaftMesh, 0.28f, 0.86f, 0.94f, shininess = 60f, specular = 0.5f, alpha = 0.75f)
                    System.arraycopy(savedMatrix, 0, modelMatrix, 0, 16)
                }

                Matrix.translateM(modelMatrix, 0, 0f, 0.39f, 0f)
                val barrelColor = when (tool) {
                    DentalTool.ETCH_GEL -> floatArrayOf(0.18f, 0.48f, 0.96f)
                    DentalTool.ANTISEPTIC_IRRIGATION -> floatArrayOf(0.14f, 0.78f, 0.66f)
                    DentalTool.ANESTHESIA_SYRINGE -> floatArrayOf(0.82f, 0.92f, 0.96f)
                    else -> floatArrayOf(0.84f, 0.89f, 0.92f)
                }
                val barrelAlpha = if (tool == DentalTool.ANESTHESIA_SYRINGE) 0.56f else 1f
                drawMesh(
                    shaftMesh,
                    barrelColor[0], barrelColor[1], barrelColor[2],
                    shininess = 85f, specular = 0.78f, alpha = barrelAlpha,
                    materialMode = if (tool == DentalTool.ANESTHESIA_SYRINGE) 0 else 3
                )
            }
            DentalTool.BONDING_APPLICATOR -> {
                // Fine microbrush flock tip + bright indigo/cyan ergonomic handle
                System.arraycopy(modelMatrix, 0, savedMatrix, 0, 16)
                drawMesh(burTipMesh, 0.98f, 0.90f, 0.46f, shininess = 42f, specular = 0.40f)
                drawMesh(tipConeMesh, 0.24f, 0.28f, 0.36f, shininess = 50f, specular = 0.45f)
                Matrix.translateM(modelMatrix, 0, 0f, 0.36f, 0f)
                drawMesh(shaftMesh, 0.28f, 0.42f, 0.92f, shininess = 74f, specular = 0.70f, materialMode = 3)
            }
            DentalTool.HIGH_SPEED_DRILL, DentalTool.POLISHING_CUP, DentalTool.COMPOSITE_APPLICATOR -> {
                Matrix.translateM(modelMatrix, 0, vib, 0f, 0f)
                System.arraycopy(modelMatrix, 0, savedMatrix, 0, 16)
                if (tool == DentalTool.HIGH_SPEED_DRILL) {
                    // Handpiece built-in LED spotlight cone
                    drawMesh(
                        mesh = sprayConeMesh,
                        r = 0.86f, g = 0.96f, b = 1.0f,
                        emissiveR = 0.14f, emissiveG = 0.20f, emissiveB = 0.26f,
                        shininess = 18f, specular = 0.1f, fresnel = 0.1f, alpha = 0.20f
                    )
                    System.arraycopy(savedMatrix, 0, modelMatrix, 0, 16)
                    // Diamond bur head at very tip
                    drawMesh(burTipMesh, 0.86f, 0.92f, 0.98f, shininess = 100f, specular = 0.96f, materialMode = 3)
                }
                drawMesh(tipConeMesh, 0.88f, 0.92f, 0.96f, shininess = 98f, specular = 0.94f, materialMode = 3)
                System.arraycopy(savedMatrix, 0, modelMatrix, 0, 16)
                Matrix.translateM(modelMatrix, 0, 0f, 0.22f, 0f)
                drawMesh(handpieceHeadMesh, 0.82f, 0.86f, 0.91f, shininess = 92f, specular = 0.88f, materialMode = 3)
                System.arraycopy(savedMatrix, 0, modelMatrix, 0, 16)
                Matrix.translateM(modelMatrix, 0, 0f, 0.40f, 0f)
                val bodyColor = when (tool) {
                    DentalTool.HIGH_SPEED_DRILL -> floatArrayOf(0.14f, 0.58f, 0.88f)
                    DentalTool.POLISHING_CUP -> floatArrayOf(0.18f, 0.78f, 0.68f)
                    else -> floatArrayOf(0.55f, 0.72f, 0.86f)
                }
                drawMesh(shaftMesh, bodyColor[0], bodyColor[1], bodyColor[2], shininess = 78f, specular = 0.75f, materialMode = 3)
            }
            DentalTool.CURING_LIGHT -> {
                System.arraycopy(modelMatrix, 0, savedMatrix, 0, 16)
                drawMesh(
                    mesh = curingConeMesh,
                    r = 0.16f, g = 0.56f, b = 1.0f,
                    emissiveR = 0.10f, emissiveG = 0.38f, emissiveB = 0.96f,
                    shininess = 24f, specular = 0.2f, fresnel = 0.2f, alpha = 0.46f
                )
                System.arraycopy(savedMatrix, 0, modelMatrix, 0, 16)
                // Amber eye-shield collar around fiber optic head
                Matrix.translateM(modelMatrix, 0, 0f, 0.33f, 0f)
                Matrix.scaleM(modelMatrix, 0, 1.35f, 0.22f, 1.35f)
                drawMesh(handpieceHeadMesh, 0.92f, 0.46f, 0.08f, shininess = 48f, specular = 0.45f, alpha = 0.82f)
                System.arraycopy(savedMatrix, 0, modelMatrix, 0, 16)
                Matrix.translateM(modelMatrix, 0, 0f, 0.38f, 0f)
                drawMesh(handpieceHeadMesh, 0.24f, 0.30f, 0.38f, shininess = 80f, specular = 0.78f, materialMode = 3)
                Matrix.translateM(modelMatrix, 0, 0f, 0.31f, 0f)
                drawMesh(shaftMesh, 0.16f, 0.24f, 0.32f, shininess = 68f, specular = 0.68f, materialMode = 3)
            }
            DentalTool.EXTRACTION_FORCEPS -> {
                // Articulated anatomical forceps: dual curved beaks + central surgical hinge + dual handles
                System.arraycopy(modelMatrix, 0, savedMatrix, 0, 16)
                Matrix.translateM(modelMatrix, 0, -0.075f, 0f, 0f)
                drawMesh(curvedTipMesh, 0.84f, 0.88f, 0.92f, shininess = 94f, specular = 0.90f, materialMode = 3)
                System.arraycopy(savedMatrix, 0, modelMatrix, 0, 16)
                Matrix.translateM(modelMatrix, 0, 0.075f, 0f, 0f)
                Matrix.scaleM(modelMatrix, 0, -1f, 1f, 1f)
                drawMesh(curvedTipMesh, 0.84f, 0.88f, 0.92f, shininess = 94f, specular = 0.90f, materialMode = 3)
                System.arraycopy(savedMatrix, 0, modelMatrix, 0, 16)
                Matrix.translateM(modelMatrix, 0, 0f, 0.34f, 0f)
                Matrix.scaleM(modelMatrix, 0, 0.95f, 0.42f, 0.95f)
                drawMesh(handpieceHeadMesh, 0.76f, 0.82f, 0.88f, shininess = 94f, specular = 0.90f, materialMode = 3)
                System.arraycopy(savedMatrix, 0, modelMatrix, 0, 16)
                Matrix.translateM(modelMatrix, 0, -0.045f, 0.40f, 0f)
                Matrix.rotateM(modelMatrix, 0, 3.5f, 0f, 0f, 1f)
                drawMesh(shaftMesh, 0.70f, 0.76f, 0.82f, shininess = 88f, specular = 0.84f, materialMode = 3)
                System.arraycopy(savedMatrix, 0, modelMatrix, 0, 16)
                Matrix.translateM(modelMatrix, 0, 0.045f, 0.40f, 0f)
                Matrix.rotateM(modelMatrix, 0, -3.5f, 0f, 0f, 1f)
                drawMesh(shaftMesh, 0.70f, 0.76f, 0.82f, shininess = 88f, specular = 0.84f, materialMode = 3)
            }
            DentalTool.HEMOSTATIC_GAUZE, DentalTool.ANTIBIOTIC_DRESSING -> {
                val cR = if (tool == DentalTool.ANTIBIOTIC_DRESSING) 0.86f else 0.97f
                val cG = if (tool == DentalTool.ANTIBIOTIC_DRESSING) 0.96f else 0.97f
                val cB = if (tool == DentalTool.ANTIBIOTIC_DRESSING) 0.92f else 0.98f
                drawMesh(gauzeMesh, cR, cG, cB, shininess = 8f, specular = 0.06f, materialMode = 5)
            }
        }
    }

    private fun drawMesh(
        mesh: MeshBuffer,
        r: Float, g: Float, b: Float,
        emissiveR: Float = 0f, emissiveG: Float = 0f, emissiveB: Float = 0f,
        shininess: Float = 32f,
        specular: Float = 0.4f,
        fresnel: Float = 0.2f,
        alpha: Float = 1f,
        materialMode: Int = 0,
        toothHalfWidth: Float = 0.25f,
        toothHeight: Float = 0.50f
    ) {
        Matrix.multiplyMM(mvpMatrix, 0, viewProjMatrix, 0, modelMatrix, 0)
        // Normal matrix = inverse transpose of modelMatrix (reuses pre-allocated buffer for zero GC pressure)
        if (Matrix.invertM(tmpInvMatrix, 0, modelMatrix, 0)) {
            Matrix.transposeM(normalMatrix, 0, tmpInvMatrix, 0)
        } else {
            Matrix.setIdentityM(normalMatrix, 0)
        }

        GLES20.glUniformMatrix4fv(uMVPMatrixLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelMatrixLoc, 1, false, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uNormalMatrixLoc, 1, false, normalMatrix, 0)
        GLES20.glUniform3f(uBaseColorLoc, r, g, b)
        GLES20.glUniform3f(uEmissiveColorLoc, emissiveR, emissiveG, emissiveB)
        GLES20.glUniform1f(uShininessLoc, shininess)
        GLES20.glUniform1f(uSpecularStrengthLoc, specular)
        GLES20.glUniform1f(uFresnelStrengthLoc, fresnel)
        GLES20.glUniform1f(uAlphaLoc, alpha)
        GLES20.glUniform1i(uMaterialModeLoc, materialMode)
        GLES20.glUniform2f(uToothBoundsLoc, toothHalfWidth, toothHeight)

        GLES20.glEnableVertexAttribArray(aPositionLoc)
        GLES20.glVertexAttribPointer(aPositionLoc, 3, GLES20.GL_FLOAT, false, 0, mesh.vertexBuffer)

        GLES20.glEnableVertexAttribArray(aNormalLoc)
        GLES20.glVertexAttribPointer(aNormalLoc, 3, GLES20.GL_FLOAT, false, 0, mesh.normalBuffer)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)

        GLES20.glDisableVertexAttribArray(aPositionLoc)
        GLES20.glDisableVertexAttribArray(aNormalLoc)
    }

    private fun drawParticles(dt: Float) {
        var activeCount = 0
        pPosBuf.clear()
        pSizeBuf.clear()
        pColorBuf.clear()

        for (p in particles) {
            if (!p.active) continue
            p.life += dt
            if (p.life >= p.maxLife) {
                p.active = false
                continue
            }
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.z += p.vz * dt
            p.vy -= 1.8f * dt

            val fade = 1f - (p.life / p.maxLife)
            pPosBuf.put(p.x); pPosBuf.put(p.y); pPosBuf.put(p.z)
            pSizeBuf.put(p.size * (0.7f + 0.5f * fade))
            pColorBuf.put(p.r); pColorBuf.put(p.g); pColorBuf.put(p.b); pColorBuf.put(p.a * fade)
            activeCount++
        }

        if (activeCount == 0) return
        pPosBuf.position(0)
        pSizeBuf.position(0)
        pColorBuf.position(0)

        GLES20.glUseProgram(particleProgram)
        GLES20.glDepthMask(false)
        GLES20.glUniformMatrix4fv(pMVPMatrixLoc, 1, false, viewProjMatrix, 0)

        GLES20.glEnableVertexAttribArray(pPositionLoc)
        GLES20.glVertexAttribPointer(pPositionLoc, 3, GLES20.GL_FLOAT, false, 0, pPosBuf)

        GLES20.glEnableVertexAttribArray(pSizeLoc)
        GLES20.glVertexAttribPointer(pSizeLoc, 1, GLES20.GL_FLOAT, false, 0, pSizeBuf)

        GLES20.glEnableVertexAttribArray(pColorLoc)
        GLES20.glVertexAttribPointer(pColorLoc, 4, GLES20.GL_FLOAT, false, 0, pColorBuf)

        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, activeCount)

        GLES20.glDisableVertexAttribArray(pPositionLoc)
        GLES20.glDisableVertexAttribArray(pSizeLoc)
        GLES20.glDisableVertexAttribArray(pColorLoc)
        GLES20.glDepthMask(true)
    }

    private fun spawnParticle(
        x: Float, y: Float, z: Float,
        vx: Float, vy: Float, vz: Float,
        size: Float, maxLife: Float,
        r: Float, g: Float, b: Float, a: Float = 0.9f
    ) {
        for (p in particles) {
            if (!p.active) {
                p.active = true
                p.x = x; p.y = y; p.z = z
                p.vx = vx; p.vy = vy; p.vz = vz
                p.size = size
                p.life = 0f
                p.maxLife = maxLife
                p.r = r; p.g = g; p.b = b; p.a = a
                return
            }
        }
    }

    private fun spawnSprayBurst(x: Float, y: Float, z: Float, r: Float, g: Float, b: Float, count: Int = 3, speed: Float = 1.4f) {
        val pQual = simState.particleQuality
        if (pQual <= 0) return
        val actualCount = if (pQual == 1) max(1, count / 2) else count
        repeat(actualCount) {
            val vx = (Random.nextFloat() - 0.5f) * speed
            val vy = (Random.nextFloat() * 0.85f + 0.25f) * speed
            val vz = (Random.nextFloat() - 0.5f) * speed
            spawnParticle(
                x, y, z, vx, vy, vz,
                size = 11f + Random.nextFloat() * 14f,
                maxLife = 0.28f + Random.nextFloat() * 0.28f,
                r = r, g = g, b = b
            )
        }
    }

    /**
     * Called on GL thread from GLSurfaceView.queueEvent when the user touches or drags in Tool mode.
     * normX and normY are normalized [0..1] viewport coordinates so raycasting stays accurate at any renderScale.
     */
    fun processToolTouch(normX: Float, normY: Float, dx: Float, dy: Float, isDownOrMove: Boolean) {
        if (!isDownOrMove) {
            simState.isTouchingSurface = false
            return
        }
        if (viewportWidth <= 0 || viewportHeight <= 0) return

        // Unproject normalized screen point to 3D ray using pre-allocated buffers
        val ndcX = 2f * normX - 1f
        val ndcY = 1f - 2f * normY
        rayNearPt[0] = ndcX; rayNearPt[1] = ndcY; rayNearPt[2] = -1f; rayNearPt[3] = 1f
        rayFarPt[0] = ndcX; rayFarPt[1] = ndcY; rayFarPt[2] = 1f; rayFarPt[3] = 1f

        Matrix.multiplyMV(rayWorldNear, 0, invViewProjMatrix, 0, rayNearPt, 0)
        Matrix.multiplyMV(rayWorldFar, 0, invViewProjMatrix, 0, rayFarPt, 0)
        if (abs(rayWorldNear[3]) < 1e-5f || abs(rayWorldFar[3]) < 1e-5f) return

        val ox = rayWorldNear[0] / rayWorldNear[3]
        val oy = rayWorldNear[1] / rayWorldNear[3]
        val oz = rayWorldNear[2] / rayWorldNear[3]

        val fx = rayWorldFar[0] / rayWorldFar[3]
        val fy = rayWorldFar[1] / rayWorldFar[3]
        val fz = rayWorldFar[2] / rayWorldFar[3]

        var dirX = fx - ox
        var dirY = fy - oy
        var dirZ = fz - oz
        val len = sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ)
        if (len < 1e-5f) return
        dirX /= len; dirY /= len; dirZ /= len

        // Intersect ray with all 14 lower teeth and pick closest
        var bestT = Float.MAX_VALUE
        var bestArch = -1
        var hitX = 0f; var hitY = 0f; var hitZ = 0f
        val extArch = targetArchIdx()
        val easy = simState.touchAssistEasy
        val sphereRadius = if (easy) 0.45f else 0.37f

        for (i in lowerX.indices) {
            if (simState.procedureType == ProcedureType.EXTRACTION && i == extArch && simState.isToothExtracted) {
                continue
            }
            val cx = lowerX[i]
            val cy = 0.28f + (if (simState.procedureType == ProcedureType.EXTRACTION && i == extArch) simState.forcepsExtractionProgress * 0.55f else 0f)
            val cz = lowerZ[i]

            val ocX = ox - cx
            val ocY = oy - cy
            val ocZ = oz - cz
            val b = ocX * dirX + ocY * dirY + ocZ * dirZ
            val c = ocX * ocX + ocY * ocY + ocZ * ocZ - sphereRadius * sphereRadius
            val disc = b * b - c
            if (disc >= 0f) {
                val t = -b - sqrt(disc)
                if (t > 0.1f && t < bestT) {
                    bestT = t
                    bestArch = i
                    hitX = ox + dirX * t
                    hitY = (oy + dirY * t).coerceIn(0.02f, 0.72f)
                    hitZ = oz + dirZ * t
                }
            }
        }

        // Also test buccal gingival target sphere for infection/anesthesia in frontal low-pitch views
        if (bestArch == -1 && (simState.procedureType == ProcedureType.INFECTION_DRAINAGE || simState.procedureType == ProcedureType.EXTRACTION)) {
            val gp = worldPointFromToothLocal(extArch, 0f, 0.06f, 0.36f)
            val ocX = ox - gp[0]
            val ocY = oy - gp[1]
            val ocZ = oz - gp[2]
            val rGum = if (easy) 0.56f else 0.44f
            val b = ocX * dirX + ocY * dirY + ocZ * dirZ
            val c = ocX * ocX + ocY * ocY + ocZ * ocZ - rGum * rGum
            val disc = b * b - c
            if (disc >= 0f) {
                val t = -b - sqrt(disc)
                if (t > 0.1f) {
                    bestArch = extArch
                    hitX = ox + dirX * t
                    hitY = (oy + dirY * t).coerceIn(0.0f, 0.45f)
                    hitZ = oz + dirZ * t
                }
            }
        }

        // Also test gingival arch plane y = 0.06 across the entire 14-tooth horseshoe (for anesthesia & socket gauze)
        if (bestArch == -1 && abs(dirY) > 0.01f) {
            val tPlane = (0.06f - oy) / dirY
            if (tPlane > 0.1f) {
                val px = ox + dirX * tPlane
                val pz = oz + dirZ * tPlane
                if (abs(px) <= 2.5f && pz in -2.2f..0.85f) {
                    hitX = px
                    hitY = 0.06f
                    hitZ = pz
                    var minDist = Float.MAX_VALUE
                    for (i in lowerX.indices) {
                        val d = hypot(px - lowerX[i], pz - lowerZ[i])
                        if (d < minDist) {
                            minDist = d
                            bestArch = i
                        }
                    }
                }
            }
        }

        if (bestArch == -1) {
            simState.isTouchingSurface = false
            return
        }

        // Friendly finger-target assist: if touching near the guided target tooth, avoid accidental neighbor-tooth misfires
        if (easy && simState.procedureType != ProcedureType.CLEANING && bestArch != extArch) {
            val distToTarget = hypot(hitX - lowerX[extArch], hitZ - lowerZ[extArch])
            if (distToTarget < 0.64f) {
                bestArch = extArch
            }
        }

        val bestTooth = if (simState.procedureType == ProcedureType.CLEANING) {
            val exact = targetArchIndices.indexOf(bestArch)
            if (exact >= 0) exact else {
                var nearestZone = 0
                var minD = Float.MAX_VALUE
                for (z in targetArchIndices.indices) {
                    val aIdx = targetArchIndices[z]
                    val d = hypot(hitX - lowerX[aIdx], hitZ - lowerZ[aIdx])
                    if (d < minD) {
                        minD = d
                        nearestZone = z
                    }
                }
                nearestZone
            }
        } else {
            val exact = targetArchIndices.indexOf(bestArch)
            if (exact == simState.targetToothIndex) exact else 99
        }

        simState.isTouchingSurface = true
        simState.hoveredToothIndex = bestTooth
        simState.toolPosX = hitX
        simState.toolPosY = hitY
        simState.toolPosZ = hitZ

        val dragSpeed = hypot(dx, dy)
        val normSpeed = (dragSpeed / 46f).coerceIn(0.15f, 1.0f)
        simState.currentPressure = normSpeed

        applyToolMechanics(bestTooth, hitX, hitY, hitZ, dx, dy, dragSpeed)
    }

    private fun applyToolMechanics(
        toothIdx: Int,
        hx: Float, hy: Float, hz: Float,
        dx: Float, dy: Float, dragSpeed: Float
    ) {
        var tool = simState.activeTool
        if (simState.autoSyncStepTool) {
            val expected = expectedToolForCurrentStep(simState.procedureType, simState.currentStepIndex)
            if (expected != null && tool != expected) {
                tool = expected
                simState.activeTool = expected
            }
        }
        if (simState.aiAngleStabilizer && abs(simState.toolTiltOffsetDeg) > 6f) {
            simState.toolTiltOffsetDeg *= 0.80f
        }
        val baseLimit = if (simState.aiPressureDampening) {
            86f - simState.severityLevel * 2f
        } else {
            62f - simState.severityLevel * 4f
        }
        val speedLimit = if (simState.touchAssistEasy) baseLimit + 18f else baseLimit
        val excessiveSpeed = dragSpeed > speedLimit
        audio.triggerToolSound(tool)

        when (simState.procedureType) {
            ProcedureType.CLEANING -> applyCleaningMechanics(toothIdx, hx, hy, hz, tool, dx, dy, dragSpeed, excessiveSpeed)
            ProcedureType.FILLING -> applyFillingMechanics(toothIdx, hx, hy, hz, tool, dx, dy, dragSpeed, excessiveSpeed)
            ProcedureType.EXTRACTION -> applyExtractionMechanics(toothIdx, hx, hy, hz, tool, dx, dy, dragSpeed, excessiveSpeed)
            ProcedureType.INFECTION_DRAINAGE -> applyInfectionMechanics(toothIdx, hx, hy, hz, tool, dx, dy, dragSpeed, excessiveSpeed)
        }
    }

    private fun expectedToolForCurrentStep(type: ProcedureType, step: Int): DentalTool? = when (type) {
        ProcedureType.CLEANING -> when (step) {
            0 -> DentalTool.EXPLORER
            1 -> DentalTool.ULTRASONIC_SCALER
            2 -> DentalTool.SURGICAL_CURETTE
            3 -> DentalTool.AIR_WATER_SYRINGE
            4 -> DentalTool.POLISHING_CUP
            else -> null
        }
        ProcedureType.FILLING -> when (step) {
            0 -> DentalTool.HIGH_SPEED_DRILL
            1 -> DentalTool.ETCH_GEL
            2 -> DentalTool.AIR_WATER_SYRINGE
            3 -> DentalTool.BONDING_APPLICATOR
            4 -> DentalTool.COMPOSITE_APPLICATOR
            5 -> DentalTool.CURING_LIGHT
            6 -> DentalTool.POLISHING_CUP
            else -> null
        }
        ProcedureType.EXTRACTION -> when (step) {
            0 -> DentalTool.ANESTHESIA_SYRINGE
            1 -> DentalTool.SYNDESMOTOME
            2 -> DentalTool.STRAIGHT_ELEVATOR
            3 -> DentalTool.EXTRACTION_FORCEPS
            4 -> DentalTool.SURGICAL_CURETTE
            5 -> DentalTool.HEMOSTATIC_GAUZE
            else -> null
        }
        ProcedureType.INFECTION_DRAINAGE -> when (step) {
            0 -> DentalTool.ANESTHESIA_SYRINGE
            1 -> DentalTool.SCALPEL_LANCET
            2 -> DentalTool.SURGICAL_CURETTE
            3 -> DentalTool.ANTISEPTIC_IRRIGATION
            4 -> DentalTool.ANTIBIOTIC_DRESSING
            else -> null
        }
    }

    private fun applyCleaningMechanics(
        toothIdx: Int,
        hx: Float, hy: Float, hz: Float,
        tool: DentalTool,
        dx: Float, dy: Float, dragSpeed: Float,
        excessiveSpeed: Boolean
    ) {
        val step = simState.currentStepIndex
        if (simState.guidedMode && !isExpectedCleaningTool(step, tool)) {
            registerWrongTool(step)
            return
        }

        val mult = simState.toolSpeedMultiplier.coerceIn(0.7f, 1.8f)
        val easy = simState.touchAssistEasy

        // Compute working angle (10-25 deg is ideal for scaler/explorer)
        val strokeAngle = if (dragSpeed > 3f) {
            Math.toDegrees(kotlin.math.atan2(abs(dy).toDouble(), max(1f, abs(dx)).toDouble())).toInt()
        } else 15
        val effectiveAngle = (strokeAngle * 0.55f + 12f + abs(simState.toolTiltOffsetDeg)).toInt().coerceIn(5, 88)
        simState.currentAngleDeg = effectiveAngle

        when (tool) {
            DentalTool.EXPLORER -> {
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                if (!simState.explorerCheckedZones[toothIdx]) {
                    simState.explorerCheckedZones[toothIdx] = true
                    haptics.pulseSoftAction()
                    val count = simState.explorerCheckedZones.count { it }
                    simState.setFeedback("Sonda (${effectiveAngle}°): pieza ${toothIdx + 1} explorada ($count/4)", FeedbackTone.GOOD)
                    if (count >= 4 && simState.currentStepIndex == 0) {
                        advanceStep(1, DentalTool.ULTRASONIC_SCALER, "Ahora usa el Cavitador Ultrasónico en ángulo rasante (10°–20°)")
                    }
                }
            }
            DentalTool.ULTRASONIC_SCALER -> {
                if (excessiveSpeed) {
                    registerExcessiveForce("¡Presión y velocidad excesivas! Desliza suave para no rayar el esmalte")
                    return
                }
                if (effectiveAngle > (if (easy) 46 else 38) && dragSpeed > 6f) {
                    registerWrongAngle(
                        effectiveAngle,
                        "⚠ Ángulo incorrecto (${effectiveAngle}°): inclina la punta a 10°–20° paralela al diente"
                    )
                    return
                }
                var hitAnyNodule = false
                val zoneIdx = toothIdx.coerceIn(0, 3)
                val archIdx = targetArchIndices[zoneIdx]
                val isMolar = (archIdx == 1)
                val radiusScale = if (isMolar) 1.18f else 0.95f
                val hitDist = if (easy) 0.58f else 0.44f

                for (n in 0 until 5) {
                    val globalIdx = zoneIdx * 5 + n
                    if (simState.calculusIntegrity[globalIdx] <= 0.05f) continue
                    val off = calculusOffsets[n]
                    val wp = worldPointFromToothLocal(archIdx, off[0] * radiusScale, off[1], off[2] * radiusScale)
                    val wx = wp[0]
                    val wy = wp[1]
                    val wz = wp[2]
                    val dist = sqrt((hx - wx) * (hx - wx) + (hy - wy) * (hy - wy) + (hz - wz) * (hz - wz))
                    if (dist < hitDist) {
                        hitAnyNodule = true
                        simState.calculusIntegrity[globalIdx] = max(0f, simState.calculusIntegrity[globalIdx] - 0.19f * mult)
                        simState.debrisLevel = min(1f, simState.debrisLevel + 0.04f)
                        spawnSprayBurst(wx, wy, wz, 0.72f, 0.94f, 0.98f, count = 4, speed = 1.5f)
                        if (simState.calculusIntegrity[globalIdx] <= 0.05f) {
                            spawnSprayBurst(wx, wy, wz, 0.85f, 0.74f, 0.40f, count = 3, speed = 1.1f)
                        }
                    }
                }
                // Touch-assist: if touching this target tooth and a hidden/lingual nodule remains, chip closest one cleanly
                if (!hitAnyNodule && easy) {
                    var bestGlobal = -1
                    var bestD = 0.88f
                    for (n in 0 until 5) {
                        val gIdx = zoneIdx * 5 + n
                        if (simState.calculusIntegrity[gIdx] > 0.05f) {
                            val off = calculusOffsets[n]
                            val wp = worldPointFromToothLocal(archIdx, off[0] * radiusScale, off[1], off[2] * radiusScale)
                            val d = hypot(hx - wp[0], hz - wp[2])
                            if (d < bestD) {
                                bestD = d
                                bestGlobal = gIdx
                            }
                        }
                    }
                    if (bestGlobal >= 0) {
                        hitAnyNodule = true
                        simState.calculusIntegrity[bestGlobal] = max(0f, simState.calculusIntegrity[bestGlobal] - 0.19f * mult)
                        simState.debrisLevel = min(1f, simState.debrisLevel + 0.04f)
                        spawnSprayBurst(hx, hy, hz, 0.72f, 0.94f, 0.98f, count = 3, speed = 1.3f)
                    }
                }
                if (hitAnyNodule) {
                    simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                    haptics.pulseUltrasonic()
                    val cleaned = simState.calculusIntegrity.count { it <= 0.05f }
                    simState.gumInflammation = max(0.22f, 0.85f * (1f - cleaned / 20f))
                    simState.setFeedback("✓ Ángulo óptimo (${effectiveAngle}°) — Sarro $cleaned/20", FeedbackTone.GOOD)
                    if (cleaned >= 19 && simState.currentStepIndex <= 1) {
                        for (k in simState.calculusIntegrity.indices) simState.calculusIntegrity[k] = 0f
                        advanceStep(2, DentalTool.SURGICAL_CURETTE, "Sarro grueso removido. Alisa el borde subgingival con la Cureta Gracey")
                    }
                } else {
                    simState.techniqueIndicator = TechniqueIndicator.READY
                    spawnSprayBurst(hx, hy, hz, 0.72f, 0.94f, 0.98f, count = 2, speed = 1.1f)
                    if (hy > 0.45f) {
                        simState.setFeedback("Acerca la punta al borde de la encía donde está el sarro", FeedbackTone.NEUTRAL)
                    }
                }
            }
            DentalTool.SURGICAL_CURETTE -> {
                if (excessiveSpeed) {
                    registerExcessiveForce("¡Presión excesiva! Alisa suavemente la raíz subgingival sin desgarrar la encía")
                    return
                }
                val curetteAngle = (66 - abs(simState.toolTiltOffsetDeg)).toInt().coerceIn(25, 88)
                simState.currentAngleDeg = curetteAngle
                if (curetteAngle < 44) {
                    registerWrongAngle(
                        curetteAngle,
                        "⚠ Ángulo subóptimo (${curetteAngle}°): coloca la hoja de la cureta a 60°–75° sobre la raíz"
                    )
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                haptics.pulseSoftAction()
                simState.fineScaleProgress = min(1f, simState.fineScaleProgress + 0.055f * mult)
                simState.gumInflammation = max(0.06f, simState.gumInflammation - 0.01f)
                spawnSprayBurst(hx, 0.08f, hz, 0.88f, 0.82f, 0.62f, count = 2, speed = 0.8f)
                simState.setFeedback("✓ Alisado radicular fino (${curetteAngle}°) · ${(simState.fineScaleProgress * 100).toInt()}%", FeedbackTone.GOOD)
                if (simState.fineScaleProgress >= 0.99f && simState.currentStepIndex == 2) {
                    advanceStep(3, DentalTool.AIR_WATER_SYRINGE, "Raspado fino completo. Irriga y limpia con la Jeringa Triple")
                }
            }
            DentalTool.AIR_WATER_SYRINGE -> {
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                simState.currentAngleDeg = (45 + simState.toolTiltOffsetDeg.toInt()).coerceIn(15, 80)
                spawnSprayBurst(hx, hy, hz, 0.78f, 0.95f, 1.0f, count = 5, speed = 1.8f)
                haptics.pulseSoftAction()
                simState.rinseProgress = min(1f, simState.rinseProgress + 0.052f * mult)
                simState.debrisLevel = max(0f, simState.debrisLevel - 0.05f)
                simState.setFeedback("Irrigando y limpiando el surco gingival...", FeedbackTone.GOOD)
                if (simState.rinseProgress >= 0.99f && simState.currentStepIndex == 3) {
                    advanceStep(4, DentalTool.POLISHING_CUP, "Campo limpio. Pule las coronas con la Copa de Pulido")
                }
            }
            DentalTool.POLISHING_CUP -> {
                if (excessiveSpeed) {
                    registerExcessiveForce("Movimientos más suaves para no sobrecalentar el esmalte")
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                spawnSprayBurst(hx, hy, hz, 0.55f, 0.96f, 0.90f, count = 2, speed = 0.8f)
                haptics.pulseSoftAction()
                simState.polishProgress = min(1f, simState.polishProgress + 0.048f * mult)
                simState.setFeedback("Puliendo esmalte coronario... ${(simState.polishProgress * 100).toInt()}%", FeedbackTone.GOOD)
                if (simState.polishProgress >= 0.99f && simState.currentStepIndex == 4) {
                    haptics.pulseStepComplete()
                    onStepCompleted(5)
                }
            }
            else -> registerWrongTool(step)
        }
    }

    private fun applyFillingMechanics(
        toothIdx: Int,
        hx: Float, hy: Float, hz: Float,
        tool: DentalTool,
        dx: Float, dy: Float, dragSpeed: Float,
        excessiveSpeed: Boolean
    ) {
        val step = simState.currentStepIndex
        if (simState.guidedMode && !isExpectedFillingTool(step, tool)) {
            registerWrongTool(step)
            return
        }

        val mult = simState.toolSpeedMultiplier.coerceIn(0.7f, 1.8f)
        val easy = simState.touchAssistEasy

        val isTargetMolar = (toothIdx == simState.targetToothIndex)
        val archIdx = targetArchIdx()
        val distToPitXZ = hypot(hx - lowerX[archIdx], hz - lowerZ[archIdx])
        val drillAngle = (86 - abs(simState.toolTiltOffsetDeg) - distToPitXZ * (if (easy) 24f else 35f)).toInt().coerceIn(30, 90)
        simState.currentAngleDeg = drillAngle

        val drillLimit = if (easy) 0.44f else 0.34f
        val cavityLimit = if (easy) 0.48f else 0.38f

        when (tool) {
            DentalTool.HIGH_SPEED_DRILL -> {
                if (!isTargetMolar || distToPitXZ > drillLimit) {
                    simState.techniqueIndicator = TechniqueIndicator.TISSUE_DANGER
                    simState.healthyDamageEvents++
                    simState.tissueIntegrity = max(0.25f, simState.tissueIntegrity - 0.015f)
                    haptics.pulseWarning()
                    simState.setFeedback("⚠ ¡Peligro! Fresando esmalte sano fuera de la caries", FeedbackTone.DANGER)
                    return
                }
                if (excessiveSpeed) {
                    simState.pulpAlertFlash = 1f
                    registerExcessiveForce("⚠ ¡Presión excesiva! Riesgo de exponer la pulpa dental")
                    return
                }
                if (drillAngle < (if (easy) 56 else 62)) {
                    registerWrongAngle(
                        drillAngle,
                        "⚠ Ángulo inclinado (${drillAngle}°): mantén la turbina a 80°–90° sobre la fosa"
                    )
                    return
                }
                var excavated = false
                val speedFactor = mult / (0.85f + 0.15f * simState.severityLevel)
                val patchRadius = if (easy) 0.32f else 0.24f
                for (k in cariesOffsets.indices) {
                    if (simState.cariesRemaining[k] <= 0.02f) continue
                    val off = cariesOffsets[k]
                    val wp = worldPointFromToothLocal(archIdx, off[0], off[1], off[2])
                    if (hypot(hx - wp[0], hz - wp[2]) < patchRadius) {
                        simState.cariesRemaining[k] = max(0f, simState.cariesRemaining[k] - 0.17f * speedFactor)
                        excavated = true
                    }
                }
                if (excavated) {
                    simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                    haptics.pulseDrillSmooth()
                    spawnSprayBurst(hx, hy, hz, 0.45f, 0.32f, 0.22f, count = 3, speed = 1.2f)
                    spawnSprayBurst(hx, hy, hz, 0.80f, 0.95f, 1.0f, count = 2, speed = 1.3f)
                    val pct = (simState.cariesRemaining.map { 1f - it }.average() * 100).toInt()
                    simState.setFeedback("✓ Ángulo ${drillAngle}° · Excavando caries ($pct%)", FeedbackTone.GOOD)
                    if (pct >= 94 && simState.currentStepIndex == 0) {
                        for (k in simState.cariesRemaining.indices) simState.cariesRemaining[k] = 0f
                        advanceStep(1, DentalTool.ETCH_GEL, "Cavidad limpia. Aplica el Ácido Grabador 37%")
                    }
                }
            }
            DentalTool.ETCH_GEL -> {
                if (!isTargetMolar || distToPitXZ > cavityLimit) {
                    simState.techniqueIndicator = TechniqueIndicator.READY
                    simState.setFeedback("Apunta dentro de la cavidad de la pieza afectada", FeedbackTone.NEUTRAL)
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                haptics.pulseSoftAction()
                simState.etchGelLevel = min(1f, simState.etchGelLevel + 0.058f * mult)
                spawnSprayBurst(hx, hy, hz, 0.20f, 0.55f, 0.98f, count = 2, speed = 0.6f)
                simState.setFeedback("Aplicando ácido ortofosfórico 37%... ${(simState.etchGelLevel * 100).toInt()}%", FeedbackTone.GOOD)
                if (simState.etchGelLevel >= 0.99f && simState.currentStepIndex == 1) {
                    advanceStep(2, DentalTool.AIR_WATER_SYRINGE, "Gel aplicado. Enjuaga y seca con la Jeringa Triple")
                }
            }
            DentalTool.AIR_WATER_SYRINGE -> {
                if (!isTargetMolar) {
                    simState.techniqueIndicator = TechniqueIndicator.READY
                    simState.setFeedback("Dirige el lavado hacia la cavidad preparada", FeedbackTone.NEUTRAL)
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                haptics.pulseSoftAction()
                simState.etchRinsedLevel = min(1f, simState.etchRinsedLevel + 0.058f * mult)
                spawnSprayBurst(hx, hy, hz, 0.72f, 0.92f, 1.0f, count = 5, speed = 1.7f)
                simState.setFeedback("Lavando gel grabador y secando esmalte...", FeedbackTone.GOOD)
                if (simState.etchRinsedLevel >= 0.99f && simState.currentStepIndex == 2) {
                    advanceStep(3, DentalTool.BONDING_APPLICATOR, "Esmalte grabado y seco. Aplica el Adhesivo Universal")
                }
            }
            DentalTool.BONDING_APPLICATOR -> {
                if (!isTargetMolar || distToPitXZ > cavityLimit) {
                    simState.techniqueIndicator = TechniqueIndicator.READY
                    simState.setFeedback("Frota el microaplicador con adhesivo dentro de la cavidad", FeedbackTone.NEUTRAL)
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                haptics.pulseSoftAction()
                simState.bondingLevel = min(1f, simState.bondingLevel + 0.062f * mult)
                spawnSprayBurst(hx, hy, hz, 0.98f, 0.90f, 0.52f, count = 2, speed = 0.5f)
                simState.setFeedback("Impregnando túbulos dentinarios con adhesivo... ${(simState.bondingLevel * 100).toInt()}%", FeedbackTone.GOOD)
                if (simState.bondingLevel >= 0.99f && simState.currentStepIndex == 3) {
                    advanceStep(4, DentalTool.COMPOSITE_APPLICATOR, "Adhesivo aplicado. Modela el Composite por incrementos")
                }
            }
            DentalTool.COMPOSITE_APPLICATOR -> {
                if (!isTargetMolar || distToPitXZ > cavityLimit) {
                    simState.techniqueIndicator = TechniqueIndicator.READY
                    simState.setFeedback("Deposita la resina dentro de la cavidad preparada", FeedbackTone.NEUTRAL)
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                haptics.pulseSoftAction()
                simState.compositeLevel = min(1f, simState.compositeLevel + 0.058f * mult)
                simState.setFeedback("Modelando resina compuesta... ${(simState.compositeLevel * 100).toInt()}%", FeedbackTone.GOOD)
                if (simState.compositeLevel >= 0.99f && simState.currentStepIndex == 4) {
                    advanceStep(5, DentalTool.CURING_LIGHT, "Empaste modelado. Fotopolimeriza con la Lámpara LED 450nm")
                }
            }
            DentalTool.CURING_LIGHT -> {
                if (!isTargetMolar) {
                    simState.techniqueIndicator = TechniqueIndicator.READY
                    simState.setFeedback("Apunta el haz azul LED directamente sobre el empaste", FeedbackTone.NEUTRAL)
                    return
                }
                if (drillAngle < (if (easy) 58 else 65)) {
                    registerWrongAngle(
                        drillAngle,
                        "⚠ Haz LED oblicuo (${drillAngle}°): colócalo a 90° sobre el empaste"
                    )
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                haptics.pulseSoftAction()
                simState.curingLevel = min(1f, simState.curingLevel + 0.052f * mult)
                spawnSprayBurst(lowerX[archIdx], 0.52f, lowerZ[archIdx], 0.25f, 0.65f, 1.0f, count = 2, speed = 0.7f)
                simState.setFeedback("✓ Fotocurado óptimo (${drillAngle}°) · ${(simState.curingLevel * 100).toInt()}%", FeedbackTone.GOOD)
                if (simState.curingLevel >= 0.99f && simState.currentStepIndex == 5) {
                    advanceStep(6, DentalTool.POLISHING_CUP, "Resina curada. Ajusta y pule la oclusión con la Copa de Pulido")
                }
            }
            DentalTool.POLISHING_CUP -> {
                if (!isTargetMolar) {
                    simState.techniqueIndicator = TechniqueIndicator.READY
                    simState.setFeedback("Pule suavemente la superficie oclusal restaurada", FeedbackTone.NEUTRAL)
                    return
                }
                if (excessiveSpeed) {
                    registerExcessiveForce("Movimientos más suaves para no generar calor sobre la resina")
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                haptics.pulseSoftAction()
                simState.fillingPolishLevel = min(1f, simState.fillingPolishLevel + 0.058f * mult)
                spawnSprayBurst(lowerX[archIdx], 0.46f, lowerZ[archIdx], 0.85f, 0.98f, 0.95f, count = 2, speed = 0.75f)
                simState.setFeedback("Puliendo restauración hasta brillo espejo... ${(simState.fillingPolishLevel * 100).toInt()}%", FeedbackTone.GOOD)
                if (simState.fillingPolishLevel >= 0.99f && simState.currentStepIndex == 6) {
                    haptics.pulseStepComplete()
                    onStepCompleted(7)
                }
            }
            else -> registerWrongTool(step)
        }
    }

    private fun applyExtractionMechanics(
        toothIdx: Int,
        hx: Float, hy: Float, hz: Float,
        tool: DentalTool,
        dx: Float, dy: Float, dragSpeed: Float,
        excessiveSpeed: Boolean
    ) {
        val step = simState.currentStepIndex
        if (simState.guidedMode && !isExpectedExtractionTool(step, tool)) {
            registerWrongTool(step)
            return
        }

        val mult = simState.toolSpeedMultiplier.coerceIn(0.7f, 1.8f)
        val easy = simState.touchAssistEasy

        val tIdx = simState.targetToothIndex
        val archIdx = targetArchIdx()
        val nearTarget = (toothIdx == tIdx) || (hypot(hx - lowerX[archIdx], hz - lowerZ[archIdx]) < if (easy) 0.88f else 0.72f)
        if (!nearTarget) {
            simState.techniqueIndicator = TechniqueIndicator.READY
            simState.setFeedback("Trabaja sobre la pieza afectada (marcada con anillo oscuro)", FeedbackTone.NEUTRAL)
            return
        }

        val elevAngle = (38 + simState.toolTiltOffsetDeg.toInt()).coerceIn(8, 85)
        simState.currentAngleDeg = elevAngle

        when (tool) {
            DentalTool.ANESTHESIA_SYRINGE -> {
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                haptics.pulseSoftAction()
                simState.anesthesiaLevel = min(1f, simState.anesthesiaLevel + 0.062f * mult)
                simState.numbingRipple = 1f
                val wp = worldPointFromToothLocal(archIdx, 0f, 0.12f, 0.28f)
                spawnSprayBurst(wp[0], wp[1], wp[2], 0.35f, 0.95f, 0.95f, count = 2, speed = 0.6f)
                simState.setFeedback("Infiltrando anestesia local... ${(simState.anesthesiaLevel * 100).toInt()}%", FeedbackTone.GOOD)
                if (simState.anesthesiaLevel >= 0.99f && simState.currentStepIndex == 0) {
                    advanceStep(1, DentalTool.SYNDESMOTOME, "Zona anestesiada. Desprende la encía marginal con el Sindesmótomo")
                }
            }
            DentalTool.SYNDESMOTOME -> {
                if (simState.anesthesiaLevel < 0.8f) {
                    simState.techniqueIndicator = TechniqueIndicator.TISSUE_DANGER
                    simState.healthyDamageEvents++
                    simState.tissueIntegrity = max(0.25f, simState.tissueIntegrity - 0.03f)
                    haptics.pulseWarning()
                    simState.setFeedback("⚠ ¡Dolor del paciente! Aplica anestesia antes de realizar sindesmotomía", FeedbackTone.DANGER)
                    return
                }
                if (excessiveSpeed) {
                    registerExcessiveForce("⚠ ¡Fuerza excesiva en el surco! Separa la encía con suavidad")
                    return
                }
                val syndAngle = (22 + abs(simState.toolTiltOffsetDeg)).toInt().coerceIn(5, 80)
                simState.currentAngleDeg = syndAngle
                if (syndAngle > 45) {
                    registerWrongAngle(
                        syndAngle,
                        "⚠ Ángulo abierto (${syndAngle}°): sigue el eje de la raíz (10°–35°)"
                    )
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                haptics.pulseSoftAction()
                simState.syndesmotomyLevel = min(1f, simState.syndesmotomyLevel + 0.062f * mult)
                val wp = worldPointFromToothLocal(archIdx, 0f, 0.08f, 0.22f)
                spawnSprayBurst(wp[0], wp[1], wp[2], 0.78f, 0.14f, 0.18f, count = 2, speed = 0.45f)
                simState.setFeedback("✓ Sindesmotomía (${syndAngle}°) · ${(simState.syndesmotomyLevel * 100).toInt()}%", FeedbackTone.GOOD)
                if (simState.syndesmotomyLevel >= 0.99f && simState.currentStepIndex == 1) {
                    advanceStep(2, DentalTool.STRAIGHT_ELEVATOR, "Fibras cervicales liberadas. Luxa con el Elevador Recto (25°–50°)")
                }
            }
            DentalTool.STRAIGHT_ELEVATOR -> {
                if (simState.anesthesiaLevel < 0.8f) {
                    simState.techniqueIndicator = TechniqueIndicator.TISSUE_DANGER
                    simState.healthyDamageEvents++
                    simState.tissueIntegrity = max(0.25f, simState.tissueIntegrity - 0.03f)
                    haptics.pulseWarning()
                    simState.setFeedback("⚠ ¡Dolor del paciente! Aplica anestesia antes de luxar", FeedbackTone.DANGER)
                    return
                }
                if (simState.syndesmotomyLevel < 0.75f) {
                    simState.techniqueIndicator = TechniqueIndicator.TISSUE_DANGER
                    simState.healthyDamageEvents++
                    simState.tissueIntegrity = max(0.25f, simState.tissueIntegrity - 0.02f)
                    haptics.pulseWarning()
                    simState.setFeedback("⚠ ¡Encía adherida! Libera primero el cuello con el Sindesmótomo", FeedbackTone.DANGER)
                    return
                }
                if (excessiveSpeed) {
                    registerExcessiveForce("⚠ ¡Palanca muy brusca! Movimientos cortos para no fracturar raíz")
                    return
                }
                if (elevAngle < 20 || elevAngle > 60) {
                    registerWrongAngle(
                        elevAngle,
                        "⚠ Ángulo subóptimo (${elevAngle}°): ajusta inclinación entre 25° y 50°"
                    )
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                val sway = (dx * 0.48f).coerceIn(-14f, 14f)
                simState.toothRockAngle = (simState.toothRockAngle + sway * 0.38f).coerceIn(-16f, 16f)
                val luxFactor = mult / (0.85f + 0.15f * simState.severityLevel)
                simState.luxationLevel = min(1f, simState.luxationLevel + 0.056f * luxFactor)
                if (Random.nextFloat() < 0.35f) {
                    val wp = worldPointFromToothLocal(archIdx, 0f, 0.10f, 0.24f)
                    spawnSprayBurst(wp[0], wp[1], wp[2], 0.72f, 0.14f, 0.18f, count = 2, speed = 0.55f)
                }
                haptics.pulseSoftAction()
                simState.setFeedback("✓ Luxación (${elevAngle}°) · ${(simState.luxationLevel * 100).toInt()}%", FeedbackTone.GOOD)
                if (simState.luxationLevel >= 0.99f && simState.currentStepIndex == 2) {
                    haptics.pulseLigamentSnap()
                    val wp = worldPointFromToothLocal(archIdx, 0f, 0.12f, 0.20f)
                    spawnSprayBurst(wp[0], wp[1], wp[2], 0.78f, 0.12f, 0.16f, count = 5, speed = 0.9f)
                    advanceStep(3, DentalTool.EXTRACTION_FORCEPS, "Diente luxado. Sujeta con el Fórceps, balancea y extrae")
                }
            }
            DentalTool.EXTRACTION_FORCEPS -> {
                if (simState.luxationLevel < 0.65f) {
                    simState.techniqueIndicator = TechniqueIndicator.TISSUE_DANGER
                    simState.healthyDamageEvents++
                    simState.tissueIntegrity = max(0.25f, simState.tissueIntegrity - 0.03f)
                    haptics.pulseWarning()
                    simState.setFeedback("⚠ ¡Ligamento aún firme! Luxa primero con el Elevador", FeedbackTone.DANGER)
                    return
                }
                if (excessiveSpeed && simState.rockReversals < 2) {
                    registerExcessiveForce("⚠ ¡Tirón brusco! Balancea suavemente de lado a lado primero")
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                val signThreshold = if (easy) 1.0f else 2.0f
                val signX = if (dx > signThreshold) 1 else if (dx < -signThreshold) -1 else 0
                if (signX != 0 && signX != simState.rockSignLast) {
                    if (simState.rockSignLast != 0) simState.rockReversals++
                    simState.rockSignLast = signX
                }
                simState.toothRockAngle = (simState.toothRockAngle + dx * 0.32f).coerceIn(-22f, 22f)

                val pullBonus = (if (dy < -1.2f && simState.rockReversals >= 2) 0.085f else 0.042f) * mult
                simState.forcepsExtractionProgress = min(1f, simState.forcepsExtractionProgress + pullBonus)
                haptics.pulseSoftAction()

                val pct = (simState.forcepsExtractionProgress * 100).toInt()
                val msg = if (simState.rockReversals < 2) {
                    "Balanceando vestíbulo-lingualmente ($pct%)..."
                } else {
                    "✓ Tracción controlada hacia oclusal ($pct%)"
                }
                simState.setFeedback(msg, FeedbackTone.GOOD)

                if (simState.forcepsExtractionProgress >= 0.99f && !simState.isToothExtracted) {
                    simState.isToothExtracted = true
                    audio.playExtractionPop()
                    haptics.pulseLigamentSnap()
                    advanceStep(4, DentalTool.SURGICAL_CURETTE, "¡Pieza extraída íntegra! Legra el alvéolo suavemente con la Cureta")
                }
            }
            DentalTool.SURGICAL_CURETTE -> {
                if (!simState.isToothExtracted) {
                    simState.techniqueIndicator = TechniqueIndicator.READY
                    simState.setFeedback("Extrae primero la pieza antes de curetear el alvéolo", FeedbackTone.NEUTRAL)
                    return
                }
                if (excessiveSpeed) {
                    registerExcessiveForce("⚠ ¡Legrado brusco! Raspa suavemente las paredes del alvéolo")
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                haptics.pulseSoftAction()
                simState.socketCurettageProgress = min(1f, simState.socketCurettageProgress + 0.064f * mult)
                spawnSprayBurst(lowerX[archIdx], 0.06f, lowerZ[archIdx], 0.76f, 0.18f, 0.22f, count = 2, speed = 0.7f)
                simState.setFeedback("Curetaje alveolar limpiando tejido de granulación... ${(simState.socketCurettageProgress * 100).toInt()}%", FeedbackTone.GOOD)
                if (simState.socketCurettageProgress >= 0.99f && simState.currentStepIndex == 4) {
                    advanceStep(5, DentalTool.HEMOSTATIC_GAUZE, "Alvéolo limpio. Comprime con la Gasa Hemostática")
                }
            }
            DentalTool.HEMOSTATIC_GAUZE -> {
                if (!simState.isToothExtracted) {
                    simState.techniqueIndicator = TechniqueIndicator.READY
                    simState.setFeedback("Extrae primero la pieza antes de colocar la gasa", FeedbackTone.NEUTRAL)
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                haptics.pulseSoftAction()
                simState.gauzeProgress = min(1f, simState.gauzeProgress + 0.062f * mult)
                simState.socketBleeding = max(0.08f, 1f - simState.gauzeProgress)
                simState.setFeedback("Estabilizando coágulo alveolar... ${(simState.gauzeProgress * 100).toInt()}%", FeedbackTone.GOOD)
                if (simState.gauzeProgress >= 0.99f && simState.currentStepIndex == 5) {
                    haptics.pulseStepComplete()
                    audio.playStepChime()
                    onStepCompleted(6)
                }
            }
            else -> registerWrongTool(step)
        }
    }

    private fun applyInfectionMechanics(
        toothIdx: Int,
        hx: Float, hy: Float, hz: Float,
        tool: DentalTool,
        dx: Float, dy: Float, dragSpeed: Float,
        excessiveSpeed: Boolean
    ) {
        val step = simState.currentStepIndex
        if (simState.guidedMode && !isExpectedInfectionTool(step, tool)) {
            registerWrongTool(step)
            return
        }

        val mult = simState.toolSpeedMultiplier.coerceIn(0.7f, 1.8f)
        val easy = simState.touchAssistEasy

        val tIdx = simState.targetToothIndex
        val archIdx = targetArchIdx()
        val abscessPt = worldPointFromToothLocal(archIdx, 0f, 0.05f, 0.40f)
        val distToAbscess = hypot(hx - abscessPt[0], hz - abscessPt[2])
        val nearZone = (toothIdx == tIdx) || (distToAbscess < if (easy) 1.05f else 0.88f)
        if (!nearZone) {
            simState.techniqueIndicator = TechniqueIndicator.READY
            simState.setFeedback("Trabaja en la zona del absceso junto a la pieza afectada", FeedbackTone.NEUTRAL)
            return
        }

        val scalpelAngle = (44 + simState.toolTiltOffsetDeg.toInt()).coerceIn(10, 85)
        simState.currentAngleDeg = scalpelAngle

        when (tool) {
            DentalTool.ANESTHESIA_SYRINGE -> {
                val centerDangerRadius = if (easy) 0.13f else 0.20f
                if (distToAbscess < centerDangerRadius) {
                    simState.techniqueIndicator = TechniqueIndicator.TISSUE_DANGER
                    simState.healthyDamageEvents++
                    simState.tissueIntegrity = max(0.25f, simState.tissueIntegrity - 0.025f)
                    haptics.pulseWarning()
                    audio.playWarningBeep()
                    simState.setFeedback("⚠ ¡No pinches dentro del pus! Infiltra en el borde SANO lateral", FeedbackTone.DANGER)
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                haptics.pulseSoftAction()
                simState.anesthesiaLevel = min(1f, simState.anesthesiaLevel + 0.062f * mult)
                simState.numbingRipple = 1f
                spawnSprayBurst(hx, 0.12f, hz, 0.35f, 0.95f, 0.95f, count = 2, speed = 0.6f)
                simState.setFeedback("✓ Bloqueo perilesional seguro... ${(simState.anesthesiaLevel * 100).toInt()}%", FeedbackTone.GOOD)
                if (simState.anesthesiaLevel >= 0.99f && simState.currentStepIndex == 0) {
                    advanceStep(1, DentalTool.SCALPEL_LANCET, "Periferia anestesiada. Incide suavemente con el Bisturí (35°–55°)")
                }
            }
            DentalTool.SCALPEL_LANCET -> {
                if (simState.anesthesiaLevel < 0.8f) {
                    simState.techniqueIndicator = TechniqueIndicator.TISSUE_DANGER
                    simState.healthyDamageEvents++
                    simState.tissueIntegrity = max(0.25f, simState.tissueIntegrity - 0.03f)
                    haptics.pulseWarning()
                    audio.playWarningBeep()
                    simState.setFeedback("⚠ ¡Dolor agudo! Anestesia la periferia antes de incidir", FeedbackTone.DANGER)
                    return
                }
                if (excessiveSpeed) {
                    registerExcessiveForce("⚠ ¡Corte muy brusco! Trazo suave para no lesionar mucosa")
                    return
                }
                if (scalpelAngle < 25 || scalpelAngle > 65) {
                    registerWrongAngle(
                        scalpelAngle,
                        "⚠ Ángulo inadecuado (${scalpelAngle}°): inclina el bisturí entre 35° y 55°"
                    )
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                haptics.pulseSoftAction()
                simState.pusDrainProgress = min(1f, simState.pusDrainProgress + 0.062f * mult)
                simState.abscessSwelling = max(0.22f, 1f - simState.pusDrainProgress * 0.68f)
                spawnSprayBurst(abscessPt[0], 0.06f, abscessPt[2], 0.96f, 0.88f, 0.42f, count = 4, speed = 1.1f)
                simState.setFeedback("✓ Drenando exudado purulento (${(simState.pusDrainProgress * 100).toInt()}%)", FeedbackTone.GOOD)
                if (simState.pusDrainProgress >= 0.99f && simState.currentStepIndex == 1) {
                    advanceStep(2, DentalTool.SURGICAL_CURETTE, "Absceso abierto. Rompe tabiques y desbrida con la Cureta")
                }
            }
            DentalTool.SURGICAL_CURETTE -> {
                if (simState.pusDrainProgress < 0.85f) {
                    simState.techniqueIndicator = TechniqueIndicator.TISSUE_DANGER
                    simState.setFeedback("Realiza primero la incisión con el Bisturí para abrir el drenaje", FeedbackTone.WARNING)
                    return
                }
                if (excessiveSpeed) {
                    registerExcessiveForce("⚠ ¡Raspado agresivo! Rompe tabiques suavemente")
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                haptics.pulseSoftAction()
                simState.curettageProgress = min(1f, simState.curettageProgress + 0.060f * mult)
                simState.abscessSwelling = max(0.06f, simState.abscessSwelling - 0.015f)
                spawnSprayBurst(abscessPt[0], 0.06f, abscessPt[2], 0.82f, 0.34f, 0.40f, count = 2, speed = 0.8f)
                simState.setFeedback("Rompiendo tabiques y desbridando... ${(simState.curettageProgress * 100).toInt()}%", FeedbackTone.GOOD)
                if (simState.curettageProgress >= 0.99f && simState.currentStepIndex == 2) {
                    advanceStep(3, DentalTool.ANTISEPTIC_IRRIGATION, "Tabiques rotos. Irriga profusamente con Clorhexidina 0.12%")
                }
            }
            DentalTool.ANTISEPTIC_IRRIGATION -> {
                if (simState.pusDrainProgress < 0.85f) {
                    simState.techniqueIndicator = TechniqueIndicator.TISSUE_DANGER
                    simState.setFeedback("Realiza primero la incisión con el Bisturí para abrir el drenaje", FeedbackTone.WARNING)
                    return
                }
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                haptics.pulseSoftAction()
                simState.antisepticWashLevel = min(1f, simState.antisepticWashLevel + 0.062f * mult)
                spawnSprayBurst(abscessPt[0], 0.08f, abscessPt[2], 0.30f, 0.92f, 0.86f, count = 5, speed = 1.6f)
                simState.setFeedback("Irrigando bolsa con clorhexidina 0.12%... ${(simState.antisepticWashLevel * 100).toInt()}%", FeedbackTone.GOOD)
                if (simState.antisepticWashLevel >= 0.99f && simState.currentStepIndex == 3) {
                    advanceStep(4, DentalTool.ANTIBIOTIC_DRESSING, "Cavidad lavada. Coloca el Drenaje estéril para sellar")
                }
            }
            DentalTool.ANTIBIOTIC_DRESSING -> {
                simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
                haptics.pulseSoftAction()
                simState.drainPlacedLevel = min(1f, simState.drainPlacedLevel + 0.064f * mult)
                simState.setFeedback("Fijando drenaje y medicación local... ${(simState.drainPlacedLevel * 100).toInt()}%", FeedbackTone.GOOD)
                if (simState.drainPlacedLevel >= 0.99f && simState.currentStepIndex == 4) {
                    haptics.pulseStepComplete()
                    audio.playStepChime()
                    onStepCompleted(5)
                }
            }
            else -> registerWrongTool(step)
        }
    }

    private fun isExpectedCleaningTool(step: Int, tool: DentalTool) = when (step) {
        0 -> tool == DentalTool.EXPLORER
        1 -> tool == DentalTool.ULTRASONIC_SCALER
        2 -> tool == DentalTool.SURGICAL_CURETTE
        3 -> tool == DentalTool.AIR_WATER_SYRINGE
        4 -> tool == DentalTool.POLISHING_CUP
        else -> true
    }

    private fun isExpectedFillingTool(step: Int, tool: DentalTool) = when (step) {
        0 -> tool == DentalTool.HIGH_SPEED_DRILL
        1 -> tool == DentalTool.ETCH_GEL
        2 -> tool == DentalTool.AIR_WATER_SYRINGE
        3 -> tool == DentalTool.BONDING_APPLICATOR
        4 -> tool == DentalTool.COMPOSITE_APPLICATOR
        5 -> tool == DentalTool.CURING_LIGHT
        6 -> tool == DentalTool.POLISHING_CUP
        else -> true
    }

    private fun isExpectedExtractionTool(step: Int, tool: DentalTool) = when (step) {
        0 -> tool == DentalTool.ANESTHESIA_SYRINGE
        1 -> tool == DentalTool.SYNDESMOTOME
        2 -> tool == DentalTool.STRAIGHT_ELEVATOR
        3 -> tool == DentalTool.EXTRACTION_FORCEPS
        4 -> tool == DentalTool.SURGICAL_CURETTE
        5 -> tool == DentalTool.HEMOSTATIC_GAUZE
        else -> true
    }

    private fun isExpectedInfectionTool(step: Int, tool: DentalTool) = when (step) {
        0 -> tool == DentalTool.ANESTHESIA_SYRINGE
        1 -> tool == DentalTool.SCALPEL_LANCET
        2 -> tool == DentalTool.SURGICAL_CURETTE
        3 -> tool == DentalTool.ANTISEPTIC_IRRIGATION
        4 -> tool == DentalTool.ANTIBIOTIC_DRESSING
        else -> true
    }

    private fun registerWrongTool(step: Int) {
        simState.techniqueIndicator = TechniqueIndicator.ANGLE_WARNING
        val now = System.currentTimeMillis()
        if (now - lastWarningEventMs > 260L) {
            lastWarningEventMs = now
            simState.wrongToolEvents++
            haptics.pulseWarning()
            audio.playWarningBeep()
        }
        simState.setFeedback("⚠ Selecciona el instrumento indicado para el Paso ${step + 1}", FeedbackTone.WARNING)
    }

    private fun registerWrongAngle(angleDeg: Int, message: String) {
        if (simState.aiAngleStabilizer) {
            simState.toolTiltOffsetDeg = 0f
            simState.techniqueIndicator = TechniqueIndicator.OPTIMAL
            simState.setFeedback("IA estabilizó el ángulo automáticamente", FeedbackTone.GOOD)
            return
        }
        simState.techniqueIndicator = TechniqueIndicator.ANGLE_WARNING
        val now = System.currentTimeMillis()
        if (now - lastWarningEventMs > 260L) {
            lastWarningEventMs = now
            simState.angleWarningEvents++
            simState.tissueIntegrity = max(0.25f, simState.tissueIntegrity - 0.01f)
            haptics.pulseWarning()
            audio.playWarningBeep()
        }
        simState.setFeedback(message, FeedbackTone.WARNING)
    }

    private fun registerExcessiveForce(message: String) {
        simState.techniqueIndicator = TechniqueIndicator.PRESSURE_WARNING
        val now = System.currentTimeMillis()
        if (now - lastWarningEventMs > 260L) {
            lastWarningEventMs = now
            simState.excessiveForceEvents++
            simState.tissueIntegrity = max(0.25f, simState.tissueIntegrity - 0.015f)
            haptics.pulseWarning()
            audio.playWarningBeep()
        }
        simState.setFeedback(message, FeedbackTone.DANGER)
    }

    private fun advanceStep(nextStep: Int, nextTool: DentalTool, msg: String) {
        simState.currentStepIndex = nextStep
        if (simState.guidedMode) {
            simState.activeTool = nextTool
        }
        haptics.pulseStepComplete()
        audio.playStepChime()
        simState.setFeedback(msg, FeedbackTone.GOOD)
        onStepCompleted(nextStep)
    }

    private fun allocFloatBuffer(floatCount: Int): FloatBuffer {
        return ByteBuffer.allocateDirect(floatCount * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
    }
}
