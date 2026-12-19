package com.example.engine3d

import android.annotation.SuppressLint
import android.content.Context
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.audio.DentalAudioEngine
import com.example.haptics.DentalHapticsManager
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@SuppressLint("ViewConstructor")
class DentalGLSurfaceView(
    context: Context,
    private val simState: DentalSimulationState,
    haptics: DentalHapticsManager,
    audio: DentalAudioEngine,
    onStepCompleted: (Int) -> Unit
) : GLSurfaceView(context) {

    private val renderer: DentalGLRenderer
    private var prevX = 0f
    private var prevY = 0f
    private var prevFocusX = 0f
    private var prevFocusY = 0f
    private var isMultiTouch = false
    private var viewWidth = 0
    private var viewHeight = 0
    private var currentRenderScale = 1.0f
    private val densityScale = (2.6f / context.resources.displayMetrics.density.coerceAtLeast(1f))

    private val scaleDetector = ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val sens = simState.cameraSensitivity.coerceIn(0.6f, 2.0f)
                val adjustedFactor = (1f + (detector.scaleFactor - 1f) * sens).coerceIn(0.7f, 1.45f)
                simState.targetZoom = (simState.targetZoom / adjustedFactor).coerceIn(
                    DentalSimulationState.MIN_ZOOM,
                    DentalSimulationState.MAX_ZOOM
                )
                return true
            }
        }
    )

    init {
        setEGLContextClientVersion(2)
        renderer = DentalGLRenderer(simState, haptics, audio, onStepCompleted)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        viewWidth = w
        viewHeight = h
        applyHolderScale()
    }

    fun applyRenderScale(scale: Float) {
        val clamped = scale.coerceIn(0.50f, 1.0f)
        if (abs(clamped - currentRenderScale) < 0.02f) return
        currentRenderScale = clamped
        applyHolderScale()
    }

    private fun applyHolderScale() {
        if (viewWidth <= 0 || viewHeight <= 0) return
        if (currentRenderScale >= 0.98f) {
            holder.setSizeFromLayout()
        } else {
            val targetW = (viewWidth * currentRenderScale).roundToInt().coerceAtLeast(320)
            val targetH = (viewHeight * currentRenderScale).roundToInt().coerceAtLeast(320)
            holder.setFixedSize(targetW, targetH)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)

        if (event.pointerCount > 1) {
            val focusX = (event.getX(0) + event.getX(1)) * 0.5f
            val focusY = (event.getY(0) + event.getY(1)) * 0.5f
            if (!isMultiTouch || event.actionMasked == MotionEvent.ACTION_POINTER_DOWN) {
                isMultiTouch = true
                simState.isTouchingSurface = false
                prevFocusX = focusX
                prevFocusY = focusY
                return true
            }
            if (event.actionMasked == MotionEvent.ACTION_MOVE) {
                val dx = (focusX - prevFocusX) * densityScale * simState.cameraSensitivity
                val dy = (focusY - prevFocusY) * densityScale * simState.cameraSensitivity
                if (abs(dx) < 160f && abs(dy) < 160f) {
                    val panSpeed = 0.0042f * (simState.targetZoom / 5.2f)
                    val yawRad = Math.toRadians(simState.cameraYawDeg.toDouble())
                    val cosY = cos(yawRad).toFloat()
                    val sinY = sin(yawRad).toFloat()
                    simState.targetLookAtX = (simState.targetLookAtX - dx * panSpeed * cosY).coerceIn(-3.0f, 3.0f)
                    simState.targetLookAtZ = (simState.targetLookAtZ + dx * panSpeed * sinY).coerceIn(-3.0f, 0.9f)
                    simState.targetLookAtY = (simState.targetLookAtY + dy * panSpeed).coerceIn(-0.25f, 2.35f)
                }
                prevFocusX = focusX
                prevFocusY = focusY
            } else if (event.actionMasked == MotionEvent.ACTION_POINTER_UP) {
                val remainingIdx = if (event.actionIndex == 0) 1 else 0
                if (remainingIdx < event.pointerCount) {
                    prevX = event.getX(remainingIdx)
                    prevY = event.getY(remainingIdx)
                }
                isMultiTouch = false
            }
            return true
        }

        val w = width.coerceAtLeast(1).toFloat()
        val h = height.coerceAtLeast(1).toFloat()

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                isMultiTouch = false
                prevX = event.x
                prevY = event.y
                if (!simState.isCameraMode) {
                    val nx = (event.x / w).coerceIn(0f, 1f)
                    val ny = (event.y / h).coerceIn(0f, 1f)
                    queueEvent { renderer.processToolTouch(nx, ny, 0f, 0f, true) }
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (isMultiTouch) return true
                val x = event.x
                val y = event.y
                val rawDx = x - prevX
                val rawDy = y - prevY
                prevX = x
                prevY = y

                val dx = rawDx * densityScale
                val dy = rawDy * densityScale

                if (simState.isCameraMode) {
                    val sens = simState.cameraSensitivity.coerceIn(0.6f, 2.0f)
                    simState.targetYawDeg = (simState.targetYawDeg - dx * 0.38f * sens).coerceIn(-115f, 115f)
                    simState.targetPitchDeg = (simState.targetPitchDeg + dy * 0.32f * sens).coerceIn(-80f, 82f)
                } else {
                    val nx = (x / w).coerceIn(0f, 1f)
                    val ny = (y / h).coerceIn(0f, 1f)
                    queueEvent { renderer.processToolTouch(nx, ny, dx, dy, true) }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                isMultiTouch = false
                val nx = (event.x / w).coerceIn(0f, 1f)
                val ny = (event.y / h).coerceIn(0f, 1f)
                queueEvent { renderer.processToolTouch(nx, ny, 0f, 0f, false) }
            }
        }
        return true
    }
}

@Composable
fun Dental3DViewport(
    simState: DentalSimulationState,
    haptics: DentalHapticsManager,
    audio: DentalAudioEngine,
    renderScale: Float,
    onStepCompleted: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            DentalGLSurfaceView(ctx, simState, haptics, audio, onStepCompleted).apply {
                applyRenderScale(renderScale)
            }
        },
        update = { view ->
            view.applyRenderScale(renderScale)
        }
    )
}
