package com.example.engine3d

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt

data class MeshBuffer(
    val vertexBuffer: FloatBuffer,
    val normalBuffer: FloatBuffer,
    val vertexCount: Int
)

object MeshBuilder {

    /**
     * Generates a smooth-shaded anatomical 3D tooth crown with sculpted cusps,
     * marginal ridges, cruciform developmental grooves, buccal cervical ridge, and occlusal fossa.
     */
    fun buildToothCrownMesh(
        widthX: Float,
        depthZ: Float,
        heightY: Float,
        cuspCount: Int = 4,
        hasOcclusalCavity: Boolean = false
    ): MeshBuffer {
        val rings = 40
        val sectors = 56

        return buildSmoothGrid(
            rows = rings,
            cols = sectors,
            wrapCols = true,
            flipWinding = false // +u (+Y) x +v (+Z) = +X outward
        ) { u, vNorm ->
            val theta = vNorm * (2f * PI.toFloat())
            val cosT = cos(theta)
            val sinT = sin(theta)

            // Superellipse cross section: squarer molars, softly faceted premolars, ovoid canines
            val p = when {
                cuspCount >= 4 -> 0.62f
                cuspCount == 2 -> 0.74f
                else -> 0.80f
            }
            val sx = sign(cosT) * abs(cosT).pow(p)
            val sz = sign(sinT) * abs(sinT).pow(p)

            // Smooth anatomical cervical constriction (CEJ), watertight closed cervical base (u=0), buccal crest, and occlusal cap (0 at u=1.0)
            val baseClose = smoothstep(0.0f, 0.045f, u)
            val shoulderBlend = smoothstep(0.74f, 0.84f, u)
            val bodyProfile = if (u < 0.30f) {
                0.70f + 0.36f * sin((u / 0.30f) * (PI.toFloat() * 0.5f))
            } else {
                1.06f - 0.16f * ((u - 0.30f) / 0.54f).coerceIn(0f, 1f)
            }
            val capT = ((u - 0.74f) / 0.26f).coerceIn(0f, 1f)
            val capProfile = 0.92f * cos(capT * (PI.toFloat() * 0.5f)).coerceAtLeast(0f)
            val radialProfile = if (u <= 0.001f || u >= 0.999f) {
                0f
            } else {
                (bodyProfile * (1f - shoulderBlend) + capProfile * shoulderBlend) * baseClose
            }

            // Fade all theta-dependent offsets cleanly to 0 at both cervical & occlusal poles
            val poleFade = baseClose * (1f - smoothstep(0.86f, 0.985f, u))

            // Slight buccal cervical crest (+Z) + subtle lingual slope scaled to crown depth
            val buccalBulge = if (sinT > 0f && u < 0.58f) {
                (depthZ * 0.092f) * sinT * sin(u / 0.58f * PI.toFloat()) * poleFade
            } else 0f

            val rx = widthX * 0.5f * radialProfile
            val rz = depthZ * 0.5f * radialProfile

            var x = sx * rx
            var z = sz * rz + buccalBulge
            var y = u * heightY

            val minSpan = kotlin.math.min(widthX, depthZ)
            // Developmental buccal/lingual vertical grooves separating cuspal lobes
            val lobeIndents = if (cuspCount >= 2) {
                -(minSpan * 0.042f) * exp(-cosT * cosT * 12f) * sin(u * PI.toFloat()) * poleFade
            } else {
                // Canines: subtle labial median ridge flanked by mesial/distal facial concavities
                (minSpan * 0.042f) * exp(-cosT * cosT * 7f) * sin(u * PI.toFloat()) * poleFade * (if (sinT > 0f) 1f else -0.4f)
            }
            x += cosT * lobeIndents
            z += sinT * lobeIndents

            if (cuspCount == 1) {
                // Canine: sculpted labial cusp peak + mesial/distal shoulders + lingual cingulum concavity
                if (u > 0.60f) {
                    val tipT = smoothstep(0.60f, 1.0f, u)
                    y += (heightY * 0.145f) * tipT * (1f - 0.44f * abs(sinT) * poleFade) -
                        (heightY * 0.052f) * cosT * cosT * tipT * poleFade
                }
                if (sinT < -0.15f && u > 0.34f && u < 0.88f) {
                    z += (depthZ * 0.11f) * abs(sinT) * sin(((u - 0.34f) / 0.54f) * PI.toFloat()) * poleFade
                }
            } else if (u > 0.64f) {
                val topFactor = ((u - 0.64f) / 0.36f).coerceIn(0f, 1f)
                val cuspPhase = if (cuspCount >= 4) 0.785f else 0.0f
                val cuspWave = cos(cuspCount * theta + cuspPhase)
                val ringRim = sin(topFactor * PI.toFloat())

                // Buccal cusps slightly taller on premolars; smoothly rounded triangular cusp ridges
                val buccalBias = if (cuspCount == 2 && sinT < 0f) 0.64f else 1.0f
                y += (heightY * 0.132f) * cuspWave * ringRim * topFactor * buccalBias * poleFade

                // Smooth central occlusal fossa + cruciform developmental grooves
                if (u > 0.80f) {
                    val centerSink = smoothstep(0.80f, 1.0f, u)
                    val crossGroove = (exp(-abs(cosT) * 4.5f) + exp(-abs(sinT) * 4.5f)) * (heightY * 0.045f) * poleFade
                    val pitDepth = heightY * (if (hasOcclusalCavity) 0.25f else 0.135f)
                    val radialWeight = 1.0f - 0.12f * (radialProfile / 0.92f).coerceIn(0f, 1f)
                    y -= (pitDepth * centerSink + crossGroove * sin(centerSink * PI.toFloat())) * radialWeight
                }
            }

            floatArrayOf(x, y, z)
        }
    }

    /**
     * Anatomically sculpted anterior incisor crown with broad chisel-shaped incisal edge,
     * subtle labial developmental lobes, mesio-distal cervical taper, lingual fossa & cingulum,
     * and watertight closed incisal ridge and cervical base.
     */
    fun buildIncisorCrownMesh(widthX: Float = 0.49f, depthZ: Float = 0.39f, heightY: Float = 0.59f): MeshBuffer {
        val rings = 34
        val sectors = 48

        return buildSmoothGrid(
            rows = rings,
            cols = sectors,
            wrapCols = true,
            flipWinding = false
        ) { u, vNorm ->
            val theta = vNorm * (2f * PI.toFloat())
            val cosT = cos(theta)
            val sinT = sin(theta)

            // Flatter labial/lingual faces & crisp mesial/distal line angles via superellipse
            val sx = sign(cosT) * abs(cosT).pow(0.76f)
            val sz = sign(sinT) * abs(sinT).pow(0.84f)

            val baseClose = smoothstep(0.0f, 0.045f, u)
            val edgeClose = smoothstep(0.84f, 1.0f, u)

            // Narrow cervical neck widening smoothly to broad mesio-distal contact & flat chisel incisal edge
            val widthCurve = 0.66f + 0.36f * sin(u.pow(0.75f) * PI.toFloat() * 0.60f)
            val incisalCornerRound = 1f - 0.07f * smoothstep(0.88f, 1.0f, u)
            val taperX = if (u <= 0.001f) 0f else widthCurve * incisalCornerRound * baseClose

            // Labio-lingual profile: convex cervical cingulum crest tapering cleanly to crisp 0-thickness chisel edge at u=1
            val bodyZ = (0.78f + 0.30f * sin((u / 0.45f).coerceAtMost(1f) * PI.toFloat() * 0.5f)) *
                (1f - 0.72f * u * u).coerceAtLeast(0.18f)
            val taperZ = if (u <= 0.001f || u >= 0.999f) 0f else bodyZ * cos(edgeClose * (PI.toFloat() * 0.5f)) * baseClose

            // Subtle 3 vertical labial developmental lobes (catch twin highlights cleanly)
            val labialLobes = if (sinT > 0.15f && u in 0.20f..0.92f) {
                (depthZ * 0.030f) * cos(cosT * 3.8f) * sin(((u - 0.20f) / 0.72f) * PI.toFloat()) * (1f - edgeClose)
            } else 0f

            val x = sx * widthX * 0.5f * taperX
            var z = sz * depthZ * 0.5f * taperZ + (depthZ * 0.115f) * u * u * baseClose + labialLobes

            // Concave lingual fossa above cingulum, fading smoothly into incisal edge
            if (sinT < -0.1f && u > 0.30f && u < 0.90f) {
                z += (depthZ * 0.12f) * abs(sinT) * sin(((u - 0.30f) / 0.60f) * PI.toFloat()) * (1f - edgeClose) * baseClose
            }

            // Soft natural rounding at mesial & distal incisal corners
            val cornerCurve = 1f - 0.042f * (cosT * cosT).pow(1.6f)
            val y = u * heightY * cornerCurve + (heightY * 0.012f) * sin(edgeClose * (PI.toFloat() * 0.5f))
            floatArrayOf(x, y, z)
        }
    }

    /**
     * Anatomical root system with unified cervical root trunk that smoothly bifurcates on molars.
     */
    fun buildToothRootMesh(
        widthX: Float,
        depthZ: Float,
        rootLength: Float,
        bifurcated: Boolean
    ): MeshBuffer {
        val rings = 18
        val sectors = 28

        if (!bifurcated) {
            return buildSmoothGrid(
                rows = rings,
                cols = sectors,
                wrapCols = true,
                flipWinding = true // -u (-Y) x +v (+Z) = -X, so flip -> +X outward
            ) { u, vNorm ->
                val theta = vNorm * (2f * PI.toFloat())
                val taper = (1f - u * 0.84f) * (1f - 0.14f * u * u)
                val rx = widthX * 0.35f * taper
                val rz = depthZ * 0.35f * taper
                // Natural slight distal apical curvature
                val curveX = 0.06f * u * u
                val x = curveX + cos(theta) * rx
                val z = sin(theta) * rz
                val y = 0.06f - u * rootLength
                floatArrayOf(x, y, z)
            }
        }

        // Build unified root trunk + two diverging mesial/distal roots into one MeshBuffer
        val trunkBuffer = buildSmoothGrid(
            rows = 8,
            cols = sectors,
            wrapCols = true,
            flipWinding = true
        ) { u, vNorm ->
            val theta = vNorm * (2f * PI.toFloat())
            val trunkU = u * 0.30f
            val taper = 1.0f - trunkU * 0.30f
            val rx = widthX * 0.40f * taper
            val rz = depthZ * 0.37f * taper
            val pinch = 1.0f - 0.25f * abs(sin(theta)) * u
            floatArrayOf(cos(theta) * rx, 0.06f - trunkU * rootLength, sin(theta) * rz * pinch)
        }

        val leftRoot = buildSmoothGrid(
            rows = 14,
            cols = sectors,
            wrapCols = true,
            flipWinding = true
        ) { u, vNorm ->
            val theta = vNorm * (2f * PI.toFloat())
            val fullU = 0.24f + u * 0.76f
            val taper = (1f - u * 0.86f)
            val rx = widthX * 0.22f * taper
            val rz = depthZ * 0.28f * taper
            val cx = -widthX * (0.14f + 0.14f * u) + 0.04f * u * u
            floatArrayOf(cx + cos(theta) * rx, 0.06f - fullU * rootLength, sin(theta) * rz)
        }

        val rightRoot = buildSmoothGrid(
            rows = 14,
            cols = sectors,
            wrapCols = true,
            flipWinding = true
        ) { u, vNorm ->
            val theta = vNorm * (2f * PI.toFloat())
            val fullU = 0.24f + u * 0.76f
            val taper = (1f - u * 0.86f)
            val rx = widthX * 0.22f * taper
            val rz = depthZ * 0.28f * taper
            val cx = widthX * (0.14f + 0.14f * u) + 0.04f * u * u
            floatArrayOf(cx + cos(theta) * rx, 0.06f - fullU * rootLength, sin(theta) * rz)
        }

        return mergeMeshes(listOf(trunkBuffer, leftRoot, rightRoot))
    }

    /**
     * Closed, watertight 3D horseshoe alveolar gingiva following all 14 teeth from left 2nd molar
     * around the anterior segment to right 2nd molar, with scalloped collars, pointed interdental
     * papillae, labial root eminences, midline frenulum, and optional sculpted hard palate + rugae.
     */
    fun buildHorseshoeGingivaMesh(
        toothXs: FloatArray,
        toothZs: FloatArray,
        includePalate: Boolean = false
    ): MeshBuffer {
        val archSegs = 96
        val crossSegs = 28

        // Build smooth spine extending slightly posterior to 2nd molars for retromolar pads
        val spinePts = buildExtendedArchSpine(toothXs, toothZs, extension = 0.36f)

        val ridgeMesh = buildSmoothGrid(
            rows = archSegs,
            cols = crossSegs,
            wrapCols = true,
            flipWinding = true
        ) { u, vNorm ->
            val p = sampleArchSpline(spinePts, u)
            val cx = p[0]
            val cz = p[1]
            val nx = p[2] // Outward buccal normal X
            val nz = p[3] // Outward buccal normal Z

            // Width widens smoothly from anterior incisors toward posterior molar pads
            val posFactor = abs(u - 0.5f) * 2f
            val halfThick = 0.27f + 0.14f * posFactor * posFactor

            // theta = 0 is bottom/apical base (-Y), PI/2 is buccal outer (+n), PI is crest (+Y), 3PI/2 is lingual inner (-n)
            val theta = vNorm * (2f * PI.toFloat())
            val sinT = sin(theta) // +1 buccal, -1 lingual
            val cosT = cos(theta) // -1 apical base, +1 occlusal crest

            // Close ends neatly at retromolar pads (u=0 and u=1)
            val endCap = smoothstep(0.0f, 0.055f, u) * smoothstep(1.0f, 0.945f, u)

            // Scalloped gingival collar dips at tooth centers, rises into pointed interdental papillae between teeth
            var nearestDist = Float.MAX_VALUE
            var secondDist = Float.MAX_VALUE
            for (i in toothXs.indices) {
                val d = hypot(cx - toothXs[i], cz - toothZs[i])
                if (d < nearestDist) {
                    secondDist = nearestDist
                    nearestDist = d
                } else if (d < secondDist) {
                    secondDist = d
                }
            }

            val collarDip = if (nearestDist < 0.19f) {
                val f = 1f - (nearestDist / 0.19f)
                0.082f * f * f
            } else 0f

            // Papilla peak where tooth spacing meets midpoint (nearestDist ~ secondDist)
            val papillaPeak = if (secondDist < 0.46f && nearestDist > 0.09f) {
                val midFactor = (1f - abs(secondDist - nearestDist) / 0.12f).coerceIn(0f, 1f)
                0.092f * midFactor * (1f - (nearestDist / 0.36f).coerceIn(0f, 1f))
            } else 0f

            // Subtle vertical alveolar root eminences on buccal slope & delicate midline labial frenulum
            val buccalSide = cosT.coerceIn(-1f, 1f)
            val rootEminence = if (sinT > 0.20f && nearestDist < 0.18f) {
                val f = 1f - (nearestDist / 0.18f)
                0.030f * f * f * sinT * (1f - abs(buccalSide) * 0.5f)
            } else 0f
            val frenulum = if (sinT > 0.35f && abs(cx) < 0.10f && cz > 0f && cosT < 0.35f) {
                0.034f * exp(-cx * cx * 220f) * smoothstep(0.35f, 0.95f, sinT)
            } else 0f

            val crestMask = smoothstep(0.25f, 1.0f, cosT)
            val offsetRadial = (sinT * halfThick + rootEminence + frenulum) * endCap
            val baseHeight = if (cosT >= 0f) {
                0.12f * cosT.pow(0.68f) + (papillaPeak - collarDip) * crestMask
            } else {
                0.66f * cosT // Closed solid alveolar body down to -0.66
            }
            val finalY = -0.66f + (0.66f + baseHeight) * (0.28f + 0.72f * endCap)

            floatArrayOf(
                cx + nx * offsetRadial,
                finalY,
                cz + nz * offsetRadial
            )
        }

        if (!includePalate) return ridgeMesh

        // Sculpted Hard Palate vault with transverse palatal rugae & incisive papilla for Upper Arch
        val palateRows = 26
        val palateCols = 32
        val palateMesh = buildSmoothGrid(
            rows = palateRows,
            cols = palateCols,
            wrapCols = false,
            flipWinding = false // du (+Z) x dv (+X) = +Y (faces mouth interior after rotateZ(180))
        ) { u, vNorm ->
            // u = 0 posterior soft-hard junction, u = 1 anterior incisive zone
            val sLat = -1f + 2f * vNorm
            val archHalfW = (1.76f - 1.24f * u * u).coerceAtLeast(0.32f)
            val x = sLat * archHalfW
            val z = -1.72f + u * 2.02f * (1f - 0.22f * sLat * sLat)
            val vault = (1f - sLat * sLat).coerceAtLeast(0f)
            val rugae = if (u in 0.42f..0.88f) {
                -0.022f * sin(u * 42f) * vault
            } else 0f
            val incisivePapilla = -0.032f * exp(-x * x * 52f) * exp(-(z - 0.22f) * (z - 0.22f) * 40f)
            // In local pre-rotated upper arch coords (+Y is gingival crest, -Y is deeper cranial):
            // Vault arches downward in local -Y so when rotated 180 deg around Z it domes UPWARD like real human palate!
            val y = -0.08f - 0.36f * vault * (1f - u * 0.45f) + rugae + incisivePapilla
            floatArrayOf(x, y, z)
        }

        return mergeMeshes(listOf(ridgeMesh, palateMesh))
    }

    fun buildGingivaMesh(toothPositionsX: FloatArray, toothPositionsZ: FloatArray? = null): MeshBuffer {
        val zs = toothPositionsZ ?: FloatArray(toothPositionsX.size) { idx ->
            -0.15f * (toothPositionsX[idx] * toothPositionsX[idx]) * 0.25f
        }
        return buildHorseshoeGingivaMesh(toothPositionsX, zs, includePalate = false)
    }

    private fun buildExtendedArchSpine(
        toothXs: FloatArray,
        toothZs: FloatArray,
        extension: Float
    ): List<FloatArray> {
        val pts = mutableListOf<FloatArray>()
        if (toothXs.size >= 2) {
            val dx0 = toothXs[0] - toothXs[1]
            val dz0 = toothZs[0] - toothZs[1]
            val l0 = hypot(dx0, dz0).coerceAtLeast(1e-4f)
            pts.add(floatArrayOf(toothXs[0] + (dx0 / l0) * extension, toothZs[0] + (dz0 / l0) * extension))
        }
        for (i in toothXs.indices) {
            pts.add(floatArrayOf(toothXs[i], toothZs[i]))
        }
        if (toothXs.size >= 2) {
            val last = toothXs.lastIndex
            val dx1 = toothXs[last] - toothXs[last - 1]
            val dz1 = toothZs[last] - toothZs[last - 1]
            val l1 = hypot(dx1, dz1).coerceAtLeast(1e-4f)
            pts.add(floatArrayOf(toothXs[last] + (dx1 / l1) * extension, toothZs[last] + (dz1 / l1) * extension))
        }
        return pts
    }

    private fun sampleArchSpline(pts: List<FloatArray>, u: Float): FloatArray {
        val n = pts.size - 1
        val scaled = u.coerceIn(0f, 1f) * n
        val i0 = scaled.toInt().coerceIn(0, n - 1)
        val t = scaled - i0
        val p0 = pts[(i0 - 1).coerceAtLeast(0)]
        val p1 = pts[i0]
        val p2 = pts[(i0 + 1).coerceAtMost(n)]
        val p3 = pts[(i0 + 2).coerceAtMost(n)]

        // Catmull-Rom position & tangent for silky C1 arch curve
        val t2 = t * t
        val t3 = t2 * t
        val x = 0.5f * ((2f * p1[0]) + (-p0[0] + p2[0]) * t +
            (2f * p0[0] - 5f * p1[0] + 4f * p2[0] - p3[0]) * t2 +
            (-p0[0] + 3f * p1[0] - 3f * p2[0] + p3[0]) * t3)
        val z = 0.5f * ((2f * p1[1]) + (-p0[1] + p2[1]) * t +
            (2f * p0[1] - 5f * p1[1] + 4f * p2[1] - p3[1]) * t2 +
            (-p0[1] + 3f * p1[1] - 3f * p2[1] + p3[1]) * t3)

        val tx = 0.5f * ((-p0[0] + p2[0]) + 2f * (2f * p0[0] - 5f * p1[0] + 4f * p2[0] - p3[0]) * t +
            3f * (-p0[0] + 3f * p1[0] - 3f * p2[0] + p3[0]) * t2)
        val tz = 0.5f * ((-p0[1] + p2[1]) + 2f * (2f * p0[1] - 5f * p1[1] + 4f * p2[1] - p3[1]) * t +
            3f * (-p0[1] + 3f * p1[1] - 3f * p2[1] + p3[1]) * t2)

        // Tangent runs from left molar (-X,-Z) -> front (+X,+Z) -> right molar (+X,-Z).
        // Outward buccal normal = (-tz, +tx) normalized! Check at front: tangent=(1,0) -> normal=(0,+1)=+Z outward!
        // At right molar: tangent=(0,-1) -> normal=(+1,0)=+X outward! At left molar: tangent=(0,+1) -> normal=(-1,0)=-X outward!
        val tLen = hypot(tx, tz).coerceAtLeast(1e-4f)
        val nx = -tz / tLen
        val nz = tx / tLen
        return floatArrayOf(x, z, nx, nz)
    }

    private fun hypot(a: Float, b: Float): Float = sqrt(a * a + b * b)

    /**
     * Deep alveolar extraction socket crater mesh placed cleanly in the gingiva post-extraction.
     */
    fun buildSocketCraterMesh(): MeshBuffer {
        val rings = 12
        val sectors = 24
        return buildSmoothGrid(
            rows = rings,
            cols = sectors,
            wrapCols = true,
            flipWinding = false
        ) { u, vNorm ->
            val theta = vNorm * (2f * PI.toFloat())
            val r = 0.03f + 0.24f * u
            val x = cos(theta) * r * 1.05f
            val z = sin(theta) * r * 0.92f
            // Raised rim at u=0.8..1.0, deep crater at u=0
            val y = -0.18f + 0.20f * u * u + 0.025f * sin(u * PI.toFloat())
            floatArrayOf(x, y, z)
        }
    }

    /**
     * Organic irregular calcified tartar cluster mesh (instead of smooth uniform spheres).
     */
    fun buildCalculusClusterMesh(rx: Float = 0.115f, ry: Float = 0.075f, rz: Float = 0.085f): MeshBuffer {
        val rings = 12
        val sectors = 18
        return buildSmoothGrid(
            rows = rings,
            cols = sectors,
            wrapCols = true,
            flipWinding = true
        ) { u, vNorm ->
            val phi = u * PI.toFloat()
            val v = vNorm * (2f * PI.toFloat())
            val bump = 1.0f + 0.22f * sin(phi * 3.0f + v * 2.0f) + 0.14f * cos(v * 4.0f - phi * 2.0f)
            val x = rx * bump * sin(phi) * cos(v)
            val y = ry * bump * cos(phi)
            val z = rz * bump * sin(phi) * sin(v)
            floatArrayOf(x, y, z)
        }
    }

    /**
     * Sleek closed horseshoe typodont plinth beneath the gingiva in "Solo Dientes" mode.
     */
    fun buildTypodontBaseMesh(toothXs: FloatArray = floatArrayOf(-2.24f, -1.76f, -1.00f, 0f, 1.00f, 1.76f, 2.24f),
                              toothZs: FloatArray = floatArrayOf(-1.98f, -0.62f, 0.22f, 0.50f, 0.22f, -0.62f, -1.98f)): MeshBuffer {
        val archSegs = 64
        val crossSegs = 18
        val spinePts = buildExtendedArchSpine(toothXs, toothZs, extension = 0.48f)

        return buildSmoothGrid(
            rows = archSegs,
            cols = crossSegs,
            wrapCols = true,
            flipWinding = true
        ) { u, vNorm ->
            val p = sampleArchSpline(spinePts, u)
            val cx = p[0]
            val cz = p[1]
            val nx = p[2]
            val nz = p[3]
            val posFactor = abs(u - 0.5f) * 2f
            val halfThick = 0.33f + 0.14f * posFactor * posFactor
            val endCap = smoothstep(0.0f, 0.055f, u) * smoothstep(1.0f, 0.945f, u)
            val theta = vNorm * (2f * PI.toFloat())
            val sx = sign(sin(theta)) * abs(sin(theta)).pow(0.65f)
            val sy = sign(cos(theta)) * abs(cos(theta)).pow(0.65f)
            floatArrayOf(
                cx + nx * sx * halfThick * endCap,
                -0.72f + sy * 0.13f * endCap,
                cz + nz * sx * halfThick * endCap
            )
        }
    }

    /**
     * Smooth ellipsoid/sphere for droplets, caries beds, abscesses, and tool tips.
     */
    fun buildEllipsoidMesh(rx: Float, ry: Float, rz: Float, rings: Int = 12, sectors: Int = 18): MeshBuffer {
        return buildSmoothGrid(
            rows = rings,
            cols = sectors,
            wrapCols = true,
            flipWinding = true // -u (-Y) x +v (+Z) flipped -> +X outward
        ) { u, vNorm ->
            val phi = u * PI.toFloat()
            val v = vNorm * (2f * PI.toFloat())
            floatArrayOf(
                rx * sin(phi) * cos(v),
                ry * cos(phi),
                rz * sin(phi) * sin(v)
            )
        }
    }

    /**
     * Smooth tapered cylinder/cone along +Y from y=0 to y=length.
     */
    fun buildConeCylinderMesh(
        bottomRadius: Float,
        topRadius: Float,
        length: Float,
        sectors: Int = 20
    ): MeshBuffer {
        return buildSmoothGrid(
            rows = 4,
            cols = sectors,
            wrapCols = true,
            flipWinding = false // +u (+Y) x +v (+Z) = +X outward
        ) { u, vNorm ->
            val v = vNorm * (2f * PI.toFloat())
            val r = bottomRadius + (topRadius - bottomRadius) * u
            floatArrayOf(r * cos(v), u * length, r * sin(v))
        }
    }

    /**
     * Curved surgical beak/blade mesh along +Y (used for #15 scalpel blade, explorer hook, forceps beaks).
     */
    fun buildCurvedTipMesh(
        baseWidth: Float = 0.036f,
        tipWidth: Float = 0.008f,
        length: Float = 0.44f,
        curveX: Float = 0.09f
    ): MeshBuffer {
        val rows = 10
        val sectors = 14
        return buildSmoothGrid(
            rows = rows,
            cols = sectors,
            wrapCols = true,
            flipWinding = false
        ) { u, vNorm ->
            val v = vNorm * (2f * PI.toFloat())
            val r = baseWidth + (tipWidth - baseWidth) * u
            val bend = curveX * u * u
            floatArrayOf(bend + r * cos(v), u * length, r * sin(v) * 0.55f)
        }
    }

    /**
     * Rounded cushion block for woven surgical gauze pad or antibiotic drain strip.
     */
    fun buildBoxMesh(w: Float, h: Float, d: Float): MeshBuffer {
        val segsU = 10
        val segsV = 16
        return buildSmoothGrid(
            rows = segsU,
            cols = segsV,
            wrapCols = true,
            flipWinding = true
        ) { u, vNorm ->
            val phi = u * PI.toFloat()
            val theta = vNorm * (2f * PI.toFloat())
            val sx = sign(cos(theta)) * abs(cos(theta)).pow(0.45f)
            val sz = sign(sin(theta)) * abs(sin(theta)).pow(0.45f)
            val sy = sign(cos(phi)) * abs(cos(phi)).pow(0.45f)
            val radial = sin(phi).pow(0.45f)
            floatArrayOf(
                w * 0.5f * sx * radial,
                h * 0.5f * sy,
                d * 0.5f * sz * radial
            )
        }
    }

    /**
     * Sculpted anatomical 3D tongue resting behind the mandibular dental arch with median sulcus.
     */
    fun buildTongueMesh(): MeshBuffer {
        val segsU = 24
        val segsV = 28

        return buildSmoothGrid(
            rows = segsU,
            cols = segsV,
            wrapCols = false,
            flipWinding = true
        ) { u, vNorm ->
            val v = -1f + 2f * vNorm
            val width = 1.04f * sin((0.18f + 0.82f * u) * PI.toFloat()).coerceAtLeast(0.16f)
            val x = v * width
            val z = -0.44f - u * 1.68f
            val arch = (1f - v * v).coerceAtLeast(0f)
            val medianSulcus = -0.050f * exp(-v * v * 15f)
            val y = -0.18f + arch * (0.32f + 0.10f * sin(u * PI.toFloat())) + medianSulcus
            floatArrayOf(x, y, z)
        }
    }

    /**
     * Anatomically proportioned open-mouth lips: high upper arch + higher lower lip shelf
     * so the lower lip naturally covers the lower gum base & roots with zero underside gap.
     */
    fun buildLipRingMesh(
        majorRx: Float = 3.92f,
        upperRy: Float = 2.02f,
        lowerRy: Float = 1.56f,
        tubeR: Float = 0.50f
    ): MeshBuffer {
        val majorSegs = 60
        val minorSegs = 24

        return buildSmoothGrid(
            rows = majorSegs,
            cols = minorSegs,
            wrapCols = true,
            flipWinding = false
        ) { u, vNorm ->
            val theta = u * (2f * PI.toFloat())
            val phi = vNorm * (2f * PI.toFloat())
            val cosT = cos(theta)
            val sinT = sin(theta)
            val ry = if (sinT >= 0f) upperRy else lowerRy

            // Distinct Cupid's bow + central tubercle on upper lip; fuller cushioned lower lip
            val bow = if (sinT > 0f) {
                -0.19f * exp(-cosT * cosT * 18f) + 0.06f * exp(-(abs(cosT) - 0.24f).pow(2) * 34f)
            } else {
                -0.05f * exp(-cosT * cosT * 5f)
            }
            val cornerCurveZ = -0.56f * cosT * cosT
            val cx = majorRx * cosT
            val cy = ry * sinT + bow
            val rMod = tubeR * (0.54f + 0.46f * abs(sinT))
            val nx = cosT * cos(phi) * rMod
            val ny = sinT * cos(phi) * rMod
            val nz = sin(phi) * rMod * 1.22f + cornerCurveZ
            floatArrayOf(cx + nx, cy + ny, nz)
        }
    }

    /**
     * Sculpted human lower-and-mid face: cheeks, cheekbones, nasolabial folds, philtrum,
     * nose bridge/tip with bilateral nostril pockets, labiomental sulcus, chin, and jawline.
     */
    fun buildPerioralFaceMesh(
        lipRx: Float = 3.92f,
        upperRy: Float = 2.02f,
        lowerRy: Float = 1.56f,
        lipTubeR: Float = 0.50f
    ): MeshBuffer {
        val radialSegs = 30
        val thetaSegs = 60

        return buildSmoothGrid(
            rows = radialSegs,
            cols = thetaSegs,
            wrapCols = true,
            flipWinding = false // +u (radial outward) x +v (CCW theta) = +Z outward toward viewer
        ) { u, vNorm ->
            val theta = vNorm * (2f * PI.toFloat())
            val cosT = cos(theta)
            val sinT = sin(theta)
            val ry = if (sinT >= 0f) upperRy else lowerRy

            val bow = if (sinT > 0f) {
                -0.21f * exp(-cosT * cosT * 18f) + 0.07f * exp(-(abs(cosT) - 0.24f).pow(2) * 34f)
            } else {
                -0.06f * exp(-cosT * cosT * 5f)
            }
            val rMod = lipTubeR * (0.54f + 0.46f * abs(sinT))
            val startX = (lipRx + rMod * 0.70f) * cosT
            val startY = (ry + rMod * 0.70f) * sinT + bow

            // Broad human face silhouette: wide cheeks, full nasal/malar upper contour, defined chin & jaw below
            val endX = 10.6f * cosT
            val endY = (if (sinT > 0f) 8.4f else 9.4f) * sinT

            val x = startX + (endX - startX) * u
            val y = startY + (endY - startY) * u

            val cornerCurveZ = -0.62f * cosT * cosT - 0.05f
            val headCurveZ = -3.35f * (u * u)

            // Philtral dimple & columns from Cupid's bow up to nasal columella
            val philtrumZone = if (sinT > 0.35f) smoothstep(0.35f, 0.78f, sinT) else 0f
            val philtrumWave = sin(smoothstep(0.03f, 0.42f, u) * PI.toFloat())
            val philtrum = -0.15f * exp(-cosT * cosT * 26f) * philtrumWave * philtrumZone +
                0.08f * exp(-(abs(cosT) - 0.14f).pow(2) * 60f) * philtrumWave * philtrumZone

            // Sculpted nose: bridge, projecting tip, alar wings, and recessed bilateral nostril pockets
            val noseZone = if (sinT > 0.58f) {
                smoothstep(0.58f, 0.88f, sinT) * smoothstep(0.28f, 0.76f, u)
            } else 0f
            val noseTip = 1.85f * noseZone * exp(-cosT * cosT * 14f) * (1f - 0.18f * (u - 0.76f).coerceAtLeast(0f))
            val noseBridge = 1.35f * smoothstep(0.68f, 0.94f, sinT) * smoothstep(0.60f, 1.0f, u) * exp(-cosT * cosT * 22f)
            val noseAlae = 0.68f * noseZone * exp(-(abs(cosT) - 0.25f).pow(2) * 28f) * (1f - 0.45f * smoothstep(0.66f, 0.96f, u))
            val nostrilPit = if (sinT > 0.74f && u in 0.32f..0.58f) {
                -0.34f * smoothstep(0.74f, 0.90f, sinT) *
                    sin(smoothstep(0.32f, 0.58f, u) * PI.toFloat()) *
                    exp(-(abs(cosT) - 0.14f).pow(2) * 85f)
            } else 0f

            // Soft nasolabial fold running diagonally from nose wings outside mouth corners
            val nasolabialFold = if (abs(cosT) in 0.35f..0.75f && sinT > -0.15f) {
                -0.11f * exp(-(abs(cosT) - 0.54f).pow(2) * 32f) * sin(smoothstep(0.08f, 0.48f, u) * PI.toFloat())
            } else 0f

            // Zygomatic cheekbones & full cheeks
            val cheek = 0.78f * smoothstep(0.30f, 0.86f, abs(cosT)) * sin(u * PI.toFloat() * 0.76f)

            // Labiomental sulcus + rounded projecting chin (mentum) + jawline taper
            val chinZone = if (sinT < -0.42f) smoothstep(-0.42f, -0.86f, sinT) else 0f
            val labiomentalDip = -0.16f * chinZone * exp(-cosT * cosT * 6f) *
                sin(smoothstep(0.02f, 0.24f, u) * PI.toFloat())
            val chinProminence = 0.92f * chinZone * smoothstep(0.20f, 0.54f, u) *
                (1f - 0.58f * smoothstep(0.62f, 1.0f, u)) * exp(-cosT * cosT * 4.2f)

            val z = cornerCurveZ + headCurveZ + philtrum + noseTip + noseBridge + noseAlae + nostrilPit +
                nasolabialFold + cheek + labiomentalDip + chinProminence
            floatArrayOf(x, y, z)
        }
    }

    /**
     * Continuous pink labial vestibule apron sealing the inner upper & lower lips directly into
     * the alveolar gingiva so zero underside gap or lower tooth roots show behind the lower lip.
     */
    fun buildLabialVestibuleMesh(): MeshBuffer {
        val thetaSegs = 56
        val bridgeSegs = 12
        return buildSmoothGrid(
            rows = thetaSegs,
            cols = bridgeSegs,
            wrapCols = false,
            flipWinding = false
        ) { u, v ->
            val theta = u * (2f * PI.toFloat())
            val cosT = cos(theta)
            val sinT = sin(theta)
            val lipRy = if (sinT >= 0f) 2.02f else 1.56f
            val bow = if (sinT > 0f) {
                -0.19f * exp(-cosT * cosT * 18f)
            } else {
                -0.05f * exp(-cosT * cosT * 5f)
            }
            val lipInnerX = 3.58f * cosT
            val lipInnerY = (lipRy - 0.30f) * sinT + bow + 0.72f
            val lipInnerZ = 0.84f - 0.54f * cosT * cosT

            // Gingival base ring around lower & upper alveolar arch
            val gumBaseX = 2.38f * cosT
            val gumBaseY = if (sinT >= 0f) 1.98f + 0.22f * sinT else -0.60f + 0.12f * sinT
            val gumBaseZ = 0.40f - 1.12f * cosT * cosT

            val x = lipInnerX + (gumBaseX - lipInnerX) * v
            val y = lipInnerY + (gumBaseY - lipInnerY) * v - 0.10f * sin(v * PI.toFloat()) * (if (sinT < 0f) 1f else -0.45f)
            val z = lipInnerZ + (gumBaseZ - lipInnerZ) * v
            floatArrayOf(x, y, z)
        }
    }

    /**
     * Translucent lateral dental cheek retractor wing sized for the wide "Boca Real" view.
     */
    fun buildCheekRetractorMesh(): MeshBuffer {
        val segsU = 16
        val segsV = 12
        return buildSmoothGrid(
            rows = segsU,
            cols = segsV,
            wrapCols = true,
            flipWinding = false
        ) { u, vNorm ->
            val angle = -0.95f + u * 1.90f // C-arc around corner of mouth
            val phi = vNorm * (2f * PI.toFloat())
            val R = 1.60f
            val r = 0.11f
            val x = 2.74f + R * cos(angle) * 0.52f + r * cos(phi) * cos(angle)
            val y = 0.76f + R * sin(angle) + r * cos(phi) * sin(angle)
            val z = 0.80f + r * sin(phi) - 0.20f * abs(angle)
            floatArrayOf(x, y, z)
        }
    }

    /**
     * Spacious deep buccal mucosa, sculpted hard palate rugae, & posterior oropharynx tunnel.
     */
    fun buildOralCavityDomeMesh(): MeshBuffer {
        val segsU = 36
        val segsV = 22

        return buildSmoothGrid(
            rows = segsU,
            cols = segsV,
            wrapCols = false,
            flipWinding = false // +u (+Y) x +v (-Z) = -X inward!
        ) { u, v ->
            val theta = u * 2f * PI.toFloat()
            val cosT = cos(theta)
            val sinT = sin(theta)
            val radiusScale = 1f - 0.48f * v
            val ry = if (sinT >= 0f) 2.00f else 1.54f
            val x = 3.84f * radiusScale * cosT
            var y = ry * radiusScale * sinT + 0.72f
            if (sinT > 0.35f && v in 0.15f..0.65f) {
                y -= 0.030f * sin(v * 38f) * sinT
            }
            val cornerCurveZ = -0.52f * cosT * cosT * (1f - v)
            val z = 0.88f + cornerCurveZ - v * 4.20f
            floatArrayOf(x, y, z)
        }
    }

    /**
     * Inner dentin core visible inside semi-transparent enamel during anatomical/nerve inspection.
     */
    fun buildDentinCoreMesh(widthX: Float, depthZ: Float, heightY: Float, cuspCount: Int): MeshBuffer {
        return buildToothCrownMesh(
            widthX = widthX * 0.76f,
            depthZ = depthZ * 0.76f,
            heightY = heightY * 0.78f,
            cuspCount = cuspCount,
            hasOcclusalCavity = false
        )
    }

    /**
     * Living dental pulp chamber with cusp pulp horns and root canal(s) descending to the root apex.
     */
    fun buildPulpMesh(
        widthX: Float,
        depthZ: Float,
        heightY: Float,
        rootLength: Float,
        bifurcated: Boolean
    ): MeshBuffer {
        val chamber = buildSmoothGrid(
            rows = 16,
            cols = 24,
            wrapCols = true,
            flipWinding = false
        ) { u, vNorm ->
            val theta = vNorm * (2f * PI.toFloat())
            val cosT = cos(theta)
            val sinT = sin(theta)
            val radial = sin(u * PI.toFloat()).pow(0.65f)
            val rx = widthX * 0.20f * radial
            val rz = depthZ * 0.20f * radial
            // Subtle pulp horns pointing toward cusps
            val hornBoost = if (u > 0.55f && cuspCountOrZero(bifurcated) > 0) {
                0.08f * cos(4f * theta + 0.785f) * sin(((u - 0.55f) / 0.45f) * PI.toFloat())
            } else 0f
            val y = 0.04f + u * (heightY * 0.54f) + hornBoost
            floatArrayOf(cosT * rx, y, sinT * rz)
        }

        val meshes = mutableListOf(chamber)
        if (!bifurcated) {
            meshes.add(
                buildTubeAlongPath(
                    points = listOf(
                        floatArrayOf(0f, 0.14f, 0f),
                        floatArrayOf(0.01f, -rootLength * 0.30f, 0f),
                        floatArrayOf(0.03f, -rootLength * 0.65f, 0f),
                        floatArrayOf(0.05f, -rootLength * 0.94f, 0f)
                    ),
                    rStart = widthX * 0.095f,
                    rEnd = 0.016f,
                    sectors = 12
                )
            )
        } else {
            val leftOffset = -widthX * 0.15f
            val rightOffset = widthX * 0.15f
            meshes.add(
                buildTubeAlongPath(
                    points = listOf(
                        floatArrayOf(0f, 0.14f, 0f),
                        floatArrayOf(leftOffset * 0.55f, -rootLength * 0.25f, 0f),
                        floatArrayOf(leftOffset * 1.15f, -rootLength * 0.60f, 0f),
                        floatArrayOf(leftOffset * 1.45f, -rootLength * 0.94f, 0f)
                    ),
                    rStart = widthX * 0.075f,
                    rEnd = 0.014f,
                    sectors = 12
                )
            )
            meshes.add(
                buildTubeAlongPath(
                    points = listOf(
                        floatArrayOf(0f, 0.14f, 0f),
                        floatArrayOf(rightOffset * 0.55f, -rootLength * 0.25f, 0f),
                        floatArrayOf(rightOffset * 1.15f, -rootLength * 0.60f, 0f),
                        floatArrayOf(rightOffset * 1.45f, -rootLength * 0.94f, 0f)
                    ),
                    rStart = widthX * 0.075f,
                    rEnd = 0.014f,
                    sectors = 12
                )
            )
        }
        return mergeMeshes(meshes)
    }

    private fun cuspCountOrZero(bifurcated: Boolean): Int = if (bifurcated) 4 else 2

    /**
     * Inferior Alveolar Nerve trunk curving along the full 14-tooth mandibular horseshoe canal,
     * bilateral mental foramen branches, and ascending apical dental nerve twigs to every root.
     */
    fun buildMandibularNerveMesh(toothXs: FloatArray, toothZs: FloatArray): MeshBuffer {
        val parts = mutableListOf<MeshBuffer>()
        val spine = buildExtendedArchSpine(toothXs, toothZs, extension = 0.20f)
        val trunkPts = (0..28).map { step ->
            val t = step / 28f
            val p = sampleArchSpline(spine, t)
            val y = -0.58f - 0.07f * sin(t * PI.toFloat())
            floatArrayOf(p[0], y, p[1])
        }
        parts.add(buildTubeAlongPath(trunkPts, rStart = 0.048f, rEnd = 0.048f, sectors = 12))

        // Bilateral Mental Nerve branches emerging through left & right mental foramina near premolars
        for (side in floatArrayOf(-1f, 1f)) {
            parts.add(
                buildTubeAlongPath(
                    points = listOf(
                        floatArrayOf(side * 1.28f, -0.60f, -0.20f),
                        floatArrayOf(side * 1.38f, -0.50f, -0.10f),
                        floatArrayOf(side * 1.48f, -0.40f, 0.04f)
                    ),
                    rStart = 0.032f,
                    rEnd = 0.014f,
                    sectors = 10
                )
            )
        }

        // Ascending apical nerve filaments connecting main trunk to every root apex
        for (i in toothXs.indices) {
            val tx = toothXs[i]
            val tz = toothZs[i]
            parts.add(
                buildTubeAlongPath(
                    points = listOf(
                        floatArrayOf(tx, -0.60f, tz),
                        floatArrayOf(tx, -0.50f, tz),
                        floatArrayOf(tx, -0.40f, tz)
                    ),
                    rStart = 0.020f,
                    rEnd = 0.012f,
                    sectors = 8
                )
            )
        }
        return mergeMeshes(parts)
    }

    /**
     * Companion Inferior Alveolar Artery & Vein plexus running alongside the 14-tooth mandibular nerve.
     */
    fun buildMandibularVesselsMesh(toothXs: FloatArray, toothZs: FloatArray): MeshBuffer {
        val parts = mutableListOf<MeshBuffer>()
        val spine = buildExtendedArchSpine(toothXs, toothZs, extension = 0.20f)
        val vesselPts = (0..28).map { step ->
            val t = step / 28f
            val p = sampleArchSpline(spine, t)
            val y = -0.64f - 0.05f * sin(t * PI.toFloat())
            floatArrayOf(p[0] - p[2] * 0.04f, y, p[1] - p[3] * 0.04f)
        }
        parts.add(buildTubeAlongPath(vesselPts, rStart = 0.034f, rEnd = 0.034f, sectors = 10))

        for (i in toothXs.indices) {
            val tx = toothXs[i]
            val tz = toothZs[i]
            parts.add(
                buildTubeAlongPath(
                    points = listOf(
                        floatArrayOf(tx + 0.025f, -0.65f, tz),
                        floatArrayOf(tx + 0.02f, -0.53f, tz),
                        floatArrayOf(tx + 0.015f, -0.42f, tz)
                    ),
                    rStart = 0.015f,
                    rEnd = 0.009f,
                    sectors = 8
                )
            )
        }
        return mergeMeshes(parts)
    }

    private fun buildTubeAlongPath(
        points: List<FloatArray>,
        rStart: Float,
        rEnd: Float,
        sectors: Int = 12
    ): MeshBuffer {
        val rows = (points.size - 1).coerceAtLeast(1)
        return buildSmoothGrid(
            rows = rows,
            cols = sectors,
            wrapCols = true,
            flipWinding = false
        ) { u, vNorm ->
            val idxFloat = u * rows
            val i0 = idxFloat.toInt().coerceIn(0, rows - 1)
            val i1 = (i0 + 1).coerceIn(0, rows)
            val frac = idxFloat - i0
            val p0 = points[i0]
            val p1 = points[i1]
            val cx = p0[0] + (p1[0] - p0[0]) * frac
            val cy = p0[1] + (p1[1] - p0[1]) * frac
            val cz = p0[2] + (p1[2] - p0[2]) * frac

            // Tangent along path
            val prev = points[(i0).coerceAtLeast(0)]
            val next = points[(i0 + 1).coerceAtMost(rows)]
            var tx = next[0] - prev[0]
            var ty = next[1] - prev[1]
            var tz = next[2] - prev[2]
            val tLen = sqrt(tx * tx + ty * ty + tz * tz).coerceAtLeast(1e-5f)
            tx /= tLen; ty /= tLen; tz /= tLen

            // Stable orthonormal frame (N, B) perpendicular to tangent
            var ux = 0f; var uy = 0f; var uz = 1f
            if (abs(tz) > 0.85f) {
                ux = 1f; uy = 0f; uz = 0f
            }
            var nx = uy * tz - uz * ty
            var ny = uz * tx - ux * tz
            var nz = ux * ty - uy * tx
            val nLen = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-5f)
            nx /= nLen; ny /= nLen; nz /= nLen

            val bx = ty * nz - tz * ny
            val by = tz * nx - tx * nz
            val bz = tx * ny - ty * nx

            val angle = vNorm * (2f * PI.toFloat())
            val cosA = cos(angle)
            val sinA = sin(angle)
            val r = rStart + (rEnd - rStart) * u
            floatArrayOf(
                cx + (nx * cosA + bx * sinA) * r,
                cy + (ny * cosA + by * sinA) * r,
                cz + (nz * cosA + bz * sinA) * r
            )
        }
    }

    /**
     * Evaluates a parametric (rows x cols) surface grid and computes smooth averaged vertex normals
     * so organic dental anatomy renders with silky photographic specular highlights and zero faceting.
     */
    private fun buildSmoothGrid(
        rows: Int,
        cols: Int,
        wrapCols: Boolean,
        flipWinding: Boolean,
        sampler: (u: Float, vNorm: Float) -> FloatArray
    ): MeshBuffer {
        val gridPts = Array(rows + 1) { r ->
            val u = r.toFloat() / rows
            Array(cols + 1) { c ->
                val vNorm = c.toFloat() / cols
                sampler(u, vNorm)
            }
        }

        // Accumulate area-weighted face normals at each grid vertex
        val normAcc = Array(rows + 1) { Array(cols + 1) { FloatArray(3) } }

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val p00 = gridPts[r][c]
                val p10 = gridPts[r + 1][c]
                val p11 = gridPts[r + 1][c + 1]
                val p01 = gridPts[r][c + 1]

                addFaceNormal(normAcc[r][c], normAcc[r + 1][c], normAcc[r + 1][c + 1], p00, p10, p11, flipWinding)
                addFaceNormal(normAcc[r][c], normAcc[r + 1][c + 1], normAcc[r][c + 1], p00, p11, p01, flipWinding)
            }
        }

        // Seamlessly weld column 0 and column cols normals when wrapping 360°
        if (wrapCols) {
            for (r in 0..rows) {
                val n0 = normAcc[r][0]
                val nLast = normAcc[r][cols]
                val sx = n0[0] + nLast[0]
                val sy = n0[1] + nLast[1]
                val sz = n0[2] + nLast[2]
                n0[0] = sx; n0[1] = sy; n0[2] = sz
                nLast[0] = sx; nLast[1] = sy; nLast[2] = sz
            }
        }

        // Average normals across collapsed pole rows (e.g. occlusal center pit or ellipsoid poles)
        for (poleRow in intArrayOf(0, rows)) {
            val a = gridPts[poleRow][0]
            val b = gridPts[poleRow][cols / 2]
            val dSq = (a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2])
            if (dSq < 1e-6f) {
                var sx = 0f; var sy = 0f; var sz = 0f
                for (c in 0 until cols) {
                    sx += normAcc[poleRow][c][0]
                    sy += normAcc[poleRow][c][1]
                    sz += normAcc[poleRow][c][2]
                }
                for (c in 0..cols) {
                    normAcc[poleRow][c][0] = sx
                    normAcc[poleRow][c][1] = sy
                    normAcc[poleRow][c][2] = sz
                }
            }
        }

        // Normalize accumulated vertex normals
        for (r in 0..rows) {
            for (c in 0..cols) {
                val n = normAcc[r][c]
                val len = sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2])
                if (len > 1e-6f) {
                    n[0] /= len; n[1] /= len; n[2] /= len
                } else {
                    n[0] = 0f; n[1] = 1f; n[2] = 0f
                }
            }
        }

        val verts = ArrayList<Float>(rows * cols * 18)
        val norms = ArrayList<Float>(rows * cols * 18)

        fun emitVertex(p: FloatArray, n: FloatArray) {
            verts.add(p[0]); verts.add(p[1]); verts.add(p[2])
            norms.add(n[0]); norms.add(n[1]); norms.add(n[2])
        }

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val p00 = gridPts[r][c]; val n00 = normAcc[r][c]
                val p10 = gridPts[r + 1][c]; val n10 = normAcc[r + 1][c]
                val p11 = gridPts[r + 1][c + 1]; val n11 = normAcc[r + 1][c + 1]
                val p01 = gridPts[r][c + 1]; val n01 = normAcc[r][c + 1]

                if (!flipWinding) {
                    emitVertex(p00, n00); emitVertex(p10, n10); emitVertex(p11, n11)
                    emitVertex(p00, n00); emitVertex(p11, n11); emitVertex(p01, n01)
                } else {
                    emitVertex(p00, n00); emitVertex(p11, n11); emitVertex(p10, n10)
                    emitVertex(p00, n00); emitVertex(p01, n01); emitVertex(p11, n11)
                }
            }
        }

        return toMeshBuffer(verts, norms)
    }

    private fun addFaceNormal(
        na: FloatArray, nb: FloatArray, nc: FloatArray,
        a: FloatArray, b: FloatArray, c: FloatArray,
        flipWinding: Boolean
    ) {
        val ux = b[0] - a[0]; val uy = b[1] - a[1]; val uz = b[2] - a[2]
        val vx = c[0] - a[0]; val vy = c[1] - a[1]; val vz = c[2] - a[2]
        var nx = uy * vz - uz * vy
        var ny = uz * vx - ux * vz
        var nz = ux * vy - uy * vx
        if (flipWinding) {
            nx = -nx; ny = -ny; nz = -nz
        }
        na[0] += nx; na[1] += ny; na[2] += nz
        nb[0] += nx; nb[1] += ny; nb[2] += nz
        nc[0] += nx; nc[1] += ny; nc[2] += nz
    }

    private fun mergeMeshes(meshes: List<MeshBuffer>): MeshBuffer {
        var totalFloats = 0
        for (m in meshes) totalFloats += m.vertexCount * 3
        val vb = ByteBuffer.allocateDirect(totalFloats * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        val nb = ByteBuffer.allocateDirect(totalFloats * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        for (m in meshes) {
            m.vertexBuffer.position(0)
            m.normalBuffer.position(0)
            vb.put(m.vertexBuffer)
            nb.put(m.normalBuffer)
            m.vertexBuffer.position(0)
            m.normalBuffer.position(0)
        }
        vb.position(0)
        nb.position(0)
        return MeshBuffer(vb, nb, totalFloats / 3)
    }

    private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
        val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    private fun toMeshBuffer(verts: List<Float>, norms: List<Float>): MeshBuffer {
        val vArr = verts.toFloatArray()
        val nArr = norms.toFloatArray()
        val vb = ByteBuffer.allocateDirect(vArr.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        vb.put(vArr).position(0)
        val nb = ByteBuffer.allocateDirect(nArr.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
        nb.put(nArr).position(0)
        return MeshBuffer(vb, nb, vArr.size / 3)
    }
}
