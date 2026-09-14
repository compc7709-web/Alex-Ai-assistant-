package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AlexPrimary
import com.example.ui.theme.AlexSecondary
import com.example.ui.theme.AlexSurfaceVariant
import com.example.ui.theme.AlexTextSecondary
import com.example.viewmodel.AlexState
import com.example.viewmodel.HologramModel
import com.example.viewmodel.MarkDisplayConfig
import kotlin.math.*

private data class Point3D(val x: Float, val y: Float, val z: Float)
private data class Point4D(val x: Float, val y: Float, val z: Float, val w: Float)
private data class PolarJetPoint(val distY: Float, val rCone: Float, val baseAngle: Float, val speed: Float, val isNorth: Boolean, val size: Float)

private fun rotate3D(p: Point3D, rotX: Float, rotY: Float, rotZ: Float): Point3D {
    val cosX = cos(rotX); val sinX = sin(rotX)
    val cosY = cos(rotY); val sinY = sin(rotY)
    val cosZ = cos(rotZ); val sinZ = sin(rotZ)

    // Rotate around X
    val y1 = p.y * cosX - p.z * sinX
    val z1 = p.y * sinX + p.z * cosX

    // Rotate around Y
    val x2 = p.x * cosY + z1 * sinY
    val z2 = -p.x * sinY + z1 * cosY

    // Rotate around Z
    val x3 = x2 * cosZ - y1 * sinZ
    val y3 = x2 * sinZ + y1 * cosZ

    return Point3D(x3, y3, z2)
}

private fun project3D(p: Point3D, centerX: Float, centerY: Float, fov: Float = 360f): Triple<Float, Float, Float> {
    val distance = (fov + p.z + 120f).coerceAtLeast(40f)
    val scale = fov / distance
    val sx = centerX + p.x * scale
    val sy = centerY + p.y * scale
    return Triple(sx, sy, scale)
}

@Composable
fun HolographicCoreView(
    state: AlexState,
    isSystemOn: Boolean,
    modifier: Modifier = Modifier,
    model: HologramModel = HologramModel.JARVIS_ORBITAL,
    config: MarkDisplayConfig = MarkDisplayConfig()
) {
    if (!isSystemOn) {
        Box(
            modifier = modifier
                .size(260.dp)
                .clip(CircleShape)
                .background(AlexSurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.PowerOff,
                    contentDescription = "System Off",
                    tint = AlexTextSecondary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("OFFLINE", color = AlexTextSecondary, fontSize = 12.sp)
            }
        }
        return
    }

    // Dynamic speeds & hues based on AlexState & Model
    val speedMultiplier = when (state) {
        AlexState.THINKING -> 4.5f
        AlexState.LISTENING -> 1.8f
        AlexState.SPEAKING -> 2.2f
        AlexState.ERROR -> 3.0f
        else -> 1.0f
    }

    // Color palettes tailored to each Hologram model & custom user configuration
    val (primaryColor, secondaryColor, accentColor) = when (model) {
        HologramModel.JARVIS_ORBITAL -> {
            when {
                state == AlexState.THINKING -> Triple(ComposeColor(0xFFA855F7), ComposeColor(0xFFEC4899), ComposeColor(0xFF38BDF8))
                state == AlexState.SPEAKING -> Triple(ComposeColor(0xFF10B981), ComposeColor(0xFF06B6D4), ComposeColor(0xFFFBBF24))
                state == AlexState.ERROR -> Triple(ComposeColor(0xFFEF4444), ComposeColor(0xFFF59E0B), ComposeColor(0xFFB91C1C))
                config.colorTheme == "Solar Flare" -> Triple(ComposeColor(0xFFF59E0B), ComposeColor(0xFFEA580C), ComposeColor(0xFFFBBF24))
                config.colorTheme == "Emerald Globe" -> Triple(ComposeColor(0xFF10B981), ComposeColor(0xFF34D399), ComposeColor(0xFF06B6D4))
                config.colorTheme == "Deep Cosmos" -> Triple(ComposeColor(0xFF6366F1), ComposeColor(0xFFA855F7), ComposeColor(0xFF38BDF8))
                else -> Triple(AlexPrimary, AlexSecondary, ComposeColor(0xFF38BDF8))
            }
        }
        HologramModel.QUANTUM_TESSERACT -> {
            when {
                state == AlexState.THINKING -> Triple(ComposeColor(0xFFEC4899), ComposeColor(0xFFA855F7), ComposeColor(0xFF818CF8))
                state == AlexState.SPEAKING -> Triple(ComposeColor(0xFF06B6D4), ComposeColor(0xFF8B5CF6), ComposeColor(0xFF10B981))
                state == AlexState.ERROR -> Triple(ComposeColor(0xFFF43F5E), ComposeColor(0xFFFB923C), ComposeColor(0xFFDC2626))
                config.colorTheme == "Cyber Matrix" -> Triple(ComposeColor(0xFF10B981), ComposeColor(0xFF22C55E), ComposeColor(0xFF86EFAC))
                config.colorTheme == "Neon Magenta" -> Triple(ComposeColor(0xFFEC4899), ComposeColor(0xFFF43F5E), ComposeColor(0xFFA855F7))
                config.colorTheme == "Ice Hypercube" -> Triple(ComposeColor(0xFF38BDF8), ComposeColor(0xFFE2E8F0), ComposeColor(0xFF0284C7))
                else -> Triple(ComposeColor(0xFF8B5CF6), ComposeColor(0xFF06B6D4), ComposeColor(0xFFC084FC))
            }
        }
        HologramModel.NEURAL_CYBER_SPHERE -> {
            when {
                state == AlexState.THINKING -> Triple(ComposeColor(0xFFF59E0B), ComposeColor(0xFFEF4444), ComposeColor(0xFFA855F7))
                state == AlexState.SPEAKING -> Triple(ComposeColor(0xFF10B981), ComposeColor(0xFFFBBF24), ComposeColor(0xFF06B6D4))
                state == AlexState.ERROR -> Triple(ComposeColor(0xFFDC2626), ComposeColor(0xFFEA580C), ComposeColor(0xFFFBBF24))
                config.colorTheme == "Supernova Redshift" -> Triple(ComposeColor(0xFFEF4444), ComposeColor(0xFFF59E0B), ComposeColor(0xFFFBBF24))
                config.colorTheme == "Deep Synapse" -> Triple(ComposeColor(0xFF9333EA), ComposeColor(0xFF3B82F6), ComposeColor(0xFFC084FC))
                config.colorTheme == "Aurora Borealis" -> Triple(ComposeColor(0xFF10B981), ComposeColor(0xFF06B6D4), ComposeColor(0xFF2DD4BF))
                else -> Triple(ComposeColor(0xFF14B8A6), ComposeColor(0xFFF59E0B), ComposeColor(0xFF3B82F6))
            }
        }
        HologramModel.CHRONOS_SINGULARITY -> {
            when {
                state == AlexState.THINKING -> Triple(ComposeColor(0xFFF43F5E), ComposeColor(0xFFA855F7), ComposeColor(0xFFFBBF24))
                state == AlexState.SPEAKING -> Triple(ComposeColor(0xFF10B981), ComposeColor(0xFF06B6D4), ComposeColor(0xFFF59E0B))
                state == AlexState.ERROR -> Triple(ComposeColor(0xFFEF4444), ComposeColor(0xFF991B1B), ComposeColor(0xFFF97316))
                config.colorTheme == "Quasar Ultramarine" -> Triple(ComposeColor(0xFF2563EB), ComposeColor(0xFF06B6D4), ComposeColor(0xFF38BDF8))
                config.colorTheme == "Event Horizon Crimson" -> Triple(ComposeColor(0xFFE11D48), ComposeColor(0xFF8B5CF6), ComposeColor(0xFFFB7185))
                config.colorTheme == "Pure Obsidian White" -> Triple(ComposeColor(0xFFF1F5F9), ComposeColor(0xFF38BDF8), ComposeColor(0xFF94A3B8))
                else -> Triple(ComposeColor(0xFFF59E0B), ComposeColor(0xFF8B5CF6), ComposeColor(0xFF38BDF8))
            }
        }
        HologramModel.FRACTAL_MERKABA -> {
            when {
                state == AlexState.THINKING -> Triple(ComposeColor(0xFF8B5CF6), ComposeColor(0xFFFBBF24), ComposeColor(0xFF22D3EE))
                state == AlexState.SPEAKING -> Triple(ComposeColor(0xFF2DD4BF), ComposeColor(0xFF6366F1), ComposeColor(0xFFF472B6))
                state == AlexState.ERROR -> Triple(ComposeColor(0xFFF43F5E), ComposeColor(0xFFF59E0B), ComposeColor(0xFF7C3AED))
                config.colorTheme == "Diamond Spark" -> Triple(ComposeColor(0xFFF8FAFC), ComposeColor(0xFF38BDF8), ComposeColor(0xFFE2E8F0))
                config.colorTheme == "Amethyst Sacred" -> Triple(ComposeColor(0xFFA855F7), ComposeColor(0xFFF59E0B), ComposeColor(0xFFC084FC))
                config.colorTheme == "Emerald Lattice" -> Triple(ComposeColor(0xFF10B981), ComposeColor(0xFF06B6D4), ComposeColor(0xFF34D399))
                else -> Triple(ComposeColor(0xFF06B6D4), ComposeColor(0xFFEC4899), ComposeColor(0xFF10B981))
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "3d_hologram_core")

    // Continuous rotation angle with customized speed
    val effectiveSpeed = (speedMultiplier * config.rotationSpeed.coerceIn(0.2f, 4.0f))
    val rotDuration = (7500 / effectiveSpeed).toInt().coerceAtLeast(600)
    val angleRad by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(rotDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation_angle"
    )

    // Pulse animation
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (state == AlexState.LISTENING) 550 else 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_animation"
    )

    // ----------------------------------------------------
    // MODEL 1: JARVIS_ORBITAL Precomputed Geometries
    // ----------------------------------------------------
    val globeRadius = 145f
    val globeLatitudes = remember {
        listOf(-55f, -28f, 0f, 28f, 55f).map { latDeg ->
            val latRad = Math.toRadians(latDeg.toDouble()).toFloat()
            val r = globeRadius * cos(latRad)
            val y = globeRadius * sin(latRad)
            val segments = 36
            (0 until segments).map { i ->
                val a = (i * 2 * Math.PI / segments).toFloat()
                Point3D(r * cos(a), y, r * sin(a))
            }
        }
    }
    val globeLongitudes = remember {
        val count = 6
        (0 until count).map { l ->
            val lonRad = (l * Math.PI / count).toFloat()
            val segments = 36
            (0 until segments).map { i ->
                val a = (i * 2 * Math.PI / segments).toFloat()
                val x0 = globeRadius * cos(a)
                val y0 = globeRadius * sin(a)
                Point3D(x0 * cos(lonRad), y0, x0 * sin(lonRad))
            }
        }
    }
    val ringSegments = 48
    val ring1Points = remember {
        (0 until ringSegments).map { i ->
            val a = (i * 2 * Math.PI / ringSegments).toFloat()
            Point3D(125f * cos(a), 0f, 125f * sin(a))
        }
    }
    val ring2Points = remember {
        (0 until ringSegments).map { i ->
            val a = (i * 2 * Math.PI / ringSegments).toFloat()
            Point3D(0f, 110f * cos(a), 110f * sin(a))
        }
    }
    val ring3Points = remember {
        (0 until ringSegments).map { i ->
            val a = (i * 2 * Math.PI / ringSegments).toFloat()
            Point3D(95f * cos(a), 95f * sin(a), 0f)
        }
    }
    val particlesOrbital = remember {
        val count = 80
        val list = ArrayList<Point3D>(count)
        val rand = java.util.Random(42)
        for (i in 0 until count) {
            val r = 110f + rand.nextFloat() * 45f
            val theta = rand.nextFloat() * 2f * Math.PI.toFloat()
            val phi = acos(2f * rand.nextFloat() - 1f)
            val x = r * sin(phi) * cos(theta)
            val y = r * sin(phi) * sin(theta)
            val z = r * cos(phi)
            list.add(Point3D(x, y, z))
        }
        list
    }

    // ----------------------------------------------------
    // MODEL 2: QUANTUM_TESSERACT Precomputed 4D Geometries
    // ----------------------------------------------------
    val tesseractVertices = remember {
        // 16 vertices of hypercube: (+-1, +-1, +-1, +-1)
        (0 until 16).map { i ->
            Point4D(
                x = if ((i and 1) != 0) 1f else -1f,
                y = if ((i and 2) != 0) 1f else -1f,
                z = if ((i and 4) != 0) 1f else -1f,
                w = if ((i and 8) != 0) 1f else -1f
            )
        }
    }
    val tesseractEdges = remember {
        val edges = mutableListOf<Pair<Int, Int>>()
        for (i in 0 until 16) {
            for (j in (i + 1) until 16) {
                val diff = i xor j
                // Exactly 1 bit differs: power of 2
                if (diff and (diff - 1) == 0) {
                    edges.add(i to j)
                }
            }
        }
        edges
    }
    // Mobius / Lemniscate Infinity loops
    val mobiusLoop1 = remember {
        val count = 60
        (0 until count).map { i ->
            val t = (i * 2 * Math.PI / count).toFloat()
            val denom = 1f + sin(t).pow(2)
            val scale = 125f
            val x = scale * cos(t) / denom
            val y = scale * sin(t) * cos(t) / denom
            val z = 45f * sin(2f * t)
            Point3D(x, y, z)
        }
    }
    val mobiusLoop2 = remember {
        val count = 60
        (0 until count).map { i ->
            val t = (i * 2 * Math.PI / count).toFloat()
            val denom = 1f + sin(t).pow(2)
            val scale = 125f
            val x = 45f * sin(2f * t)
            val y = scale * sin(t) * cos(t) / denom
            val z = scale * cos(t) / denom
            Point3D(x, y, z)
        }
    }
    val quantumParticles = remember {
        val count = 85
        val list = ArrayList<Point3D>(count)
        val rand = java.util.Random(99)
        for (i in 0 until count) {
            val dist = 50f + rand.nextFloat() * 95f
            val t = rand.nextFloat() * 2f * Math.PI.toFloat()
            val p = rand.nextFloat() * 2f * Math.PI.toFloat()
            list.add(Point3D(dist * cos(t), dist * sin(t) * cos(p), dist * sin(p)))
        }
        list
    }

    // ----------------------------------------------------
    // MODEL 3: NEURAL_CYBER_SPHERE Precomputed Geometries
    // ----------------------------------------------------
    val geodesicNodes = remember {
        val nodes = mutableListOf<Point3D>()
        val lats = listOf(-60f, -35f, 0f, 35f, 60f)
        val segs = listOf(8, 12, 16, 12, 8)
        val rBase = 118f
        lats.forEachIndexed { idx, lat ->
            val radLat = Math.toRadians(lat.toDouble()).toFloat()
            val count = segs[idx]
            val ringR = rBase * cos(radLat)
            val y = rBase * sin(radLat)
            for (s in 0 until count) {
                val a = (s * 2 * Math.PI / count).toFloat()
                nodes.add(Point3D(ringR * cos(a), y, ringR * sin(a)))
            }
        }
        nodes
    }
    // DNA Helix Vortex Strands
    val helixStrand1 = remember {
        val count = 48
        (0 until count).map { i ->
            val t = ((i.toFloat() / count) * 4f * Math.PI - 2f * Math.PI).toFloat()
            val r = 75f
            val y = (i.toFloat() / count - 0.5f) * 260f
            Point3D(r * cos(t), y, r * sin(t))
        }
    }
    val helixStrand2 = remember {
        val count = 48
        (0 until count).map { i ->
            val t = ((i.toFloat() / count) * 4f * Math.PI - 2f * Math.PI + Math.PI).toFloat()
            val r = 75f
            val y = (i.toFloat() / count - 0.5f) * 260f
            Point3D(r * cos(t), y, r * sin(t))
        }
    }
    val flareParticles = remember {
        val count = 90
        val rand = java.util.Random(77)
        (0 until count).map {
            val theta = rand.nextFloat() * 2f * Math.PI.toFloat()
            val phi = acos(2f * rand.nextFloat() - 1f)
            val speed = 0.8f + rand.nextFloat() * 1.2f
            Triple(theta, phi, speed)
        }
    }

    // ----------------------------------------------------
    // MODEL 4: CHRONOS_SINGULARITY Precomputed Geometries
    // ----------------------------------------------------
    val accretionSpiral1 = remember {
        val count = 72
        (0 until count).map { i ->
            val fraction = i.toFloat() / count
            val t = fraction * 4f * Math.PI.toFloat()
            val r = 52f + 86f * fraction
            Point3D(r * cos(t), 14f * sin(2.5f * t), r * sin(t))
        }
    }
    val accretionSpiral2 = remember {
        val count = 72
        (0 until count).map { i ->
            val fraction = i.toFloat() / count
            val t = fraction * 4f * Math.PI.toFloat() + Math.PI.toFloat()
            val r = 52f + 86f * fraction
            Point3D(r * cos(t), -14f * sin(2.5f * t), r * sin(t))
        }
    }
    val photonRings = remember {
        listOf(
            (0 until 48).map { i ->
                val a = (i * 2 * Math.PI / 48).toFloat()
                Point3D(82f * cos(a), 0f, 82f * sin(a))
            },
            (0 until 48).map { i ->
                val a = (i * 2 * Math.PI / 48).toFloat()
                Point3D(108f * cos(a), 32f * sin(a), 108f * sin(a))
            },
            (0 until 48).map { i ->
                val a = (i * 2 * Math.PI / 48).toFloat()
                Point3D(124f * cos(a), -32f * sin(a), 124f * sin(a))
            }
        )
    }
    val polarJets = remember {
        val count = 52
        val rand = java.util.Random(108)
        (0 until count).map { i ->
            val isNorth = i % 2 == 0
            val distY = 30f + rand.nextFloat() * 115f
            val rCone = 6f + (distY / 145f) * 36f
            val baseAngle = rand.nextFloat() * 2f * Math.PI.toFloat()
            val speed = 1.0f + rand.nextFloat() * 1.5f
            val size = 1.8f + rand.nextFloat() * 2.2f
            PolarJetPoint(distY, rCone, baseAngle, speed, isNorth, size)
        }
    }
    val horizonMatterParticles = remember {
        val count = 75
        val rand = java.util.Random(404)
        (0 until count).map {
            val r = 48f + rand.nextFloat() * 95f
            val theta = rand.nextFloat() * 2f * Math.PI.toFloat()
            val speed = 0.8f + rand.nextFloat() * 1.5f
            val orbitY = (rand.nextFloat() - 0.5f) * 28f
            Triple(r, theta, Pair(speed, orbitY))
        }
    }

    // ----------------------------------------------------
    // MODEL 5: FRACTAL_MERKABA Precomputed Geometries
    // ----------------------------------------------------
    val merkabaStar = remember {
        val h = 100f
        val s = 92f
        val sqrt3_2 = (sqrt(3.0) / 2.0).toFloat()

        // Tetrahedron 1: Upward apex
        val v1 = Point3D(0f, -h, 0f)
        val v2 = Point3D(0f, h / 3f, s)
        val v3 = Point3D(s * sqrt3_2, h / 3f, -s * 0.5f)
        val v4 = Point3D(-s * sqrt3_2, h / 3f, -s * 0.5f)

        // Tetrahedron 2: Downward apex
        val v5 = Point3D(0f, h, 0f)
        val v6 = Point3D(0f, -h / 3f, -s)
        val v7 = Point3D(-s * sqrt3_2, -h / 3f, s * 0.5f)
        val v8 = Point3D(s * sqrt3_2, -h / 3f, s * 0.5f)

        val vertices = listOf(v1, v2, v3, v4, v5, v6, v7, v8)

        // Edges for Tet 1 (upward)
        val edges1 = listOf(
            0 to 1, 0 to 2, 0 to 3,
            1 to 2, 2 to 3, 3 to 1
        )
        // Edges for Tet 2 (downward)
        val edges2 = listOf(
            4 to 5, 4 to 6, 4 to 7,
            5 to 6, 6 to 7, 7 to 5
        )
        // Cross crystal coupling struts connecting dual stars (valid indices 0..7)
        val crossEdges = listOf(
            0 to 4, 1 to 7, 2 to 5, 3 to 6, 1 to 5, 2 to 6, 3 to 7
        )

        Triple(vertices, edges1 + edges2, crossEdges)
    }

    val prismHexagonRings = remember {
        val segs = 6
        val ringA = (0 until segs).map { i ->
            val a = (i * 2 * Math.PI / segs).toFloat()
            Point3D(135f * cos(a), 0f, 135f * sin(a))
        }
        val ringB = (0 until segs).map { i ->
            val a = (i * 2 * Math.PI / segs + Math.PI / segs).toFloat()
            Point3D(120f * cos(a), 35f * sin(a), 120f * sin(a))
        }
        val ringC = (0 until segs).map { i ->
            val a = (i * 2 * Math.PI / segs).toFloat()
            Point3D(120f * cos(a), -35f * sin(a), 120f * sin(a))
        }
        listOf(ringA, ringB, ringC)
    }

    val crystalSparks = remember {
        val count = 80
        val rand = java.util.Random(555)
        (0 until count).map {
            val r = 55f + rand.nextFloat() * 85f
            val theta = rand.nextFloat() * 2f * Math.PI.toFloat()
            val phi = acos(2f * rand.nextFloat() - 1f)
            val speed = 0.9f + rand.nextFloat() * 1.4f
            Triple(Point3D(r * sin(phi) * cos(theta), r * sin(phi) * sin(theta), r * cos(phi)), speed, rand.nextInt(3))
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(310.dp)
    ) {
        // Holographic Backing Ambient Glow
        Box(
            modifier = Modifier
                .size((250 * pulse).dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(primaryColor.copy(alpha = 0.38f), ComposeColor.Transparent)
                    )
                )
                .blur(32.dp)
        )

        // Native 3D Holographic Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)

            // Function to render projected 3D rings & curves
            fun drawProjectedCurve(points: List<Point3D>, rotX: Float, rotY: Float, rotZ: Float, color: ComposeColor, strokeWidth: Float, isClosed: Boolean = true, isDashed: Boolean = false) {
                val projected = points.map { pt ->
                    val scaledPt = Point3D(pt.x * pulse, pt.y * pulse, pt.z * pulse)
                    val rotated = rotate3D(scaledPt, rotX, rotY, rotZ)
                    val (sx, sy, scale) = project3D(rotated, center.x, center.y)
                    Triple(Offset(sx, sy), scale, rotated.z)
                }

                val limit = if (isClosed) projected.size else projected.size - 1
                for (i in 0 until limit) {
                    if (isDashed && i % 2 == 0) continue
                    val next = (i + 1) % projected.size
                    val p1 = projected[i]
                    val p2 = projected[next]

                    val avgScale = (p1.second + p2.second) / 2f
                    val avgZ = (p1.third + p2.third) / 2f
                    val alpha = if (avgZ > 0) (0.5f + 0.45f * avgScale).coerceIn(0.12f, 0.95f) else (0.22f * avgScale).coerceIn(0.08f, 0.45f)
                    val stroke = strokeWidth * avgScale

                    drawLine(
                        color = color.copy(alpha = alpha),
                        start = p1.first,
                        end = p2.first,
                        strokeWidth = stroke,
                        cap = StrokeCap.Round
                    )
                }
            }

            when (model) {
                // =========================================================================
                // 1. MARK I: JARVIS_ORBITAL (Planetary Wireframe & Concentric Gimbal Rings)
                // =========================================================================
                HologramModel.JARVIS_ORBITAL -> {
                    // Globe Longitudes & Latitudes
                    for (latCircle in globeLatitudes) {
                        drawProjectedCurve(
                            points = latCircle,
                            rotX = (Math.PI / 10f).toFloat(),
                            rotY = angleRad * 0.65f,
                            rotZ = 0f,
                            color = primaryColor,
                            strokeWidth = 1.1.dp.toPx()
                        )
                    }
                    for (lonCircle in globeLongitudes) {
                        drawProjectedCurve(
                            points = lonCircle,
                            rotX = (Math.PI / 10f).toFloat(),
                            rotY = angleRad * 0.65f,
                            rotZ = 0f,
                            color = secondaryColor,
                            strokeWidth = 1.1.dp.toPx()
                        )
                    }

                    // Concentric Gimbal Rings
                    drawProjectedCurve(ring1Points, angleRad * 0.7f, angleRad * 1.1f, angleRad * 0.4f, primaryColor, 2.8.dp.toPx())
                    drawProjectedCurve(ring2Points, (Math.PI / 3f).toFloat() + angleRad * 0.5f, -angleRad * 0.9f, angleRad * 0.6f, secondaryColor, 2.2.dp.toPx())
                    drawProjectedCurve(ring3Points, -angleRad * 0.8f, (Math.PI / 4f).toFloat() + angleRad * 0.6f, -angleRad * 1.2f, primaryColor, 2.0.dp.toPx(), isDashed = true)

                    // Orbiting Particles
                    for (i in particlesOrbital.indices) {
                        val pt = particlesOrbital[i]
                        val swirl = if (state == AlexState.THINKING) 1.5f else 1.0f
                        val rotated = rotate3D(
                            Point3D(pt.x * pulse, pt.y * pulse, pt.z * pulse),
                            rotX = angleRad * 0.4f * swirl,
                            rotY = angleRad * 0.7f * swirl,
                            rotZ = angleRad * 0.3f * swirl
                        )
                        val (sx, sy, scale) = project3D(rotated, center.x, center.y)
                        val pColor = if (i % 2 == 0) primaryColor else secondaryColor
                        val alpha = if (rotated.z > 0) (0.6f + 0.35f * scale).coerceIn(0.2f, 1f) else (0.25f * scale).coerceIn(0.1f, 0.5f)
                        val radius = (if (i % 3 == 0) 3.2.dp.toPx() else 2.0.dp.toPx()) * scale
                        drawCircle(color = pColor.copy(alpha = alpha), radius = radius, center = Offset(sx, sy))
                    }
                }

                // =========================================================================
                // 2. MARK II: QUANTUM_TESSERACT (4D Hypercube & Mobius Infinity Loops)
                // =========================================================================
                HologramModel.QUANTUM_TESSERACT -> {
                    // Render 2 Mobius / Infinity Loops
                    drawProjectedCurve(mobiusLoop1, angleRad * 0.6f, angleRad * 0.8f, angleRad * 0.3f, secondaryColor, 2.4.dp.toPx())
                    drawProjectedCurve(mobiusLoop2, -angleRad * 0.5f, -angleRad * 0.9f, angleRad * 0.7f, primaryColor, 2.0.dp.toPx(), isDashed = true)

                    // 4D Tesseract Rotation & Stereographic Projection
                    val rotXW = angleRad * 0.9f
                    val rotYZ = angleRad * 0.7f
                    val rotXZ = angleRad * 0.5f
                    val size4D = 58f * pulse
                    val cameraW = 2.6f

                    val projected4D = tesseractVertices.map { v ->
                        // Rotate in X-W plane
                        val x1 = v.x * cos(rotXW) - v.w * sin(rotXW)
                        val w1 = v.x * sin(rotXW) + v.w * cos(rotXW)
                        // Rotate in Y-Z plane
                        val y1 = v.y * cos(rotYZ) - v.z * sin(rotYZ)
                        val z1 = v.y * sin(rotYZ) + v.z * cos(rotYZ)
                        // Rotate in X-Z plane
                        val x2 = x1 * cos(rotXZ) - z1 * sin(rotXZ)
                        val z2 = x1 * sin(rotXZ) + z1 * cos(rotXZ)

                        // 4D to 3D perspective projection
                        val factor3D = cameraW / (cameraW - w1 * 0.65f).coerceAtLeast(0.5f)
                        val p3D = Point3D(x2 * factor3D * size4D, y1 * factor3D * size4D, z2 * factor3D * size4D)
                        val (sx, sy, scale) = project3D(p3D, center.x, center.y)
                        Triple(Offset(sx, sy), scale, p3D.z)
                    }

                    // Draw 32 4D Tesseract Edges
                    for ((v1Idx, v2Idx) in tesseractEdges) {
                        if (v1Idx in projected4D.indices && v2Idx in projected4D.indices) {
                            val p1 = projected4D[v1Idx]
                            val p2 = projected4D[v2Idx]
                            val avgScale = (p1.second + p2.second) / 2f
                            val avgZ = (p1.third + p2.third) / 2f
                            val alpha = if (avgZ > 0) (0.6f + 0.35f * avgScale).coerceIn(0.2f, 0.95f) else 0.25f
                            val stroke = 1.8.dp.toPx() * avgScale

                            drawLine(
                                color = primaryColor.copy(alpha = alpha),
                                start = p1.first,
                                end = p2.first,
                                strokeWidth = stroke,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Vertex Glowing Nodes
                    for (pt in projected4D) {
                        drawCircle(
                            color = accentColor.copy(alpha = (0.7f * pt.second).coerceIn(0.3f, 1f)),
                            radius = 3.5.dp.toPx() * pt.second,
                            center = pt.first
                        )
                    }

                    // Quantum Lattice Particles
                    for (i in quantumParticles.indices) {
                        val pt = quantumParticles[i]
                        val rot = rotate3D(pt, angleRad * 0.5f, angleRad * 0.85f, -angleRad * 0.4f)
                        val (sx, sy, scale) = project3D(rot, center.x, center.y)
                        val alpha = if (rot.z > 0) (0.7f * scale).coerceIn(0.2f, 0.95f) else 0.2f
                        drawCircle(
                            color = if (i % 2 == 0) secondaryColor.copy(alpha = alpha) else accentColor.copy(alpha = alpha),
                            radius = 2.4.dp.toPx() * scale,
                            center = Offset(sx, sy)
                        )
                    }
                }

                // =========================================================================
                // 3. MARK III: NEURAL_CYBER_SPHERE (Geodesic Pulsar & DNA Dual Helix Vortex)
                // =========================================================================
                HologramModel.NEURAL_CYBER_SPHERE -> {
                    // DNA Dual-Helix Vortex Strands
                    drawProjectedCurve(helixStrand1, angleRad * 0.4f, angleRad * 0.9f, 0f, primaryColor, 2.5.dp.toPx(), isClosed = false)
                    drawProjectedCurve(helixStrand2, angleRad * 0.4f, angleRad * 0.9f, 0f, secondaryColor, 2.5.dp.toPx(), isClosed = false)

                    // DNA Rung rungs connecting the two strands
                    val rungStep = 4
                    val strand1Rotated = helixStrand1.map { rotate3D(Point3D(it.x * pulse, it.y * pulse, it.z * pulse), angleRad * 0.4f, angleRad * 0.9f, 0f) }
                    val strand2Rotated = helixStrand2.map { rotate3D(Point3D(it.x * pulse, it.y * pulse, it.z * pulse), angleRad * 0.4f, angleRad * 0.9f, 0f) }

                    for (i in 0 until min(strand1Rotated.size, strand2Rotated.size) step rungStep) {
                        val (sx1, sy1, sc1) = project3D(strand1Rotated[i], center.x, center.y)
                        val (sx2, sy2, sc2) = project3D(strand2Rotated[i], center.x, center.y)
                        val avgZ = (strand1Rotated[i].z + strand2Rotated[i].z) / 2f
                        val alpha = if (avgZ > 0) 0.85f else 0.25f
                        drawLine(
                            color = accentColor.copy(alpha = alpha),
                            start = Offset(sx1, sy1),
                            end = Offset(sx2, sy2),
                            strokeWidth = 1.8.dp.toPx() * ((sc1 + sc2) / 2f),
                            cap = StrokeCap.Round
                        )
                    }

                    // Geodesic Pulsar Synaptic Network
                    val projectedNodes = geodesicNodes.map { pt ->
                        val undulation = sin(angleRad * 3f + (pt.y / 10f)).toFloat() * 6f
                        val dynPt = Point3D(pt.x + undulation, pt.y, pt.z + undulation)
                        val rotated = rotate3D(dynPt, angleRad * 0.5f, angleRad * 0.7f, angleRad * 0.3f)
                        val (sx, sy, scale) = project3D(rotated, center.x, center.y)
                        Triple(Offset(sx, sy), scale, rotated.z)
                    }

                    // Connect adjacent synaptic nodes
                    for (i in projectedNodes.indices) {
                        val next = (i + 1) % projectedNodes.size
                        if (i % 3 != 0) {
                            val p1 = projectedNodes[i]
                            val p2 = projectedNodes[next]
                            val alpha = if (p1.third > 0) 0.55f else 0.18f
                            drawLine(
                                color = primaryColor.copy(alpha = alpha),
                                start = p1.first,
                                end = p2.first,
                                strokeWidth = 1.3.dp.toPx() * p1.second,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Synaptic Glowing Nodes
                    for (pt in projectedNodes) {
                        drawCircle(
                            color = if (pt.third > 0) primaryColor else secondaryColor.copy(alpha = 0.3f),
                            radius = 3.2.dp.toPx() * pt.second,
                            center = pt.first
                        )
                    }

                    // Solar Flare Radial Stream
                    val flareRadiusBase = 115f * pulse
                    for (flare in flareParticles) {
                        val (theta, phi, flareSpeed) = flare
                        val dynamicR = flareRadiusBase + ((sin(angleRad * 4f * flareSpeed + theta).toFloat() + 1f) / 2f) * 45f
                        val fx = dynamicR * sin(phi) * cos(theta)
                        val fy = dynamicR * sin(phi) * sin(theta)
                        val fz = dynamicR * cos(phi)

                        val rotFlare = rotate3D(Point3D(fx, fy, fz), angleRad * 0.5f, angleRad * 0.7f, angleRad * 0.3f)
                        val (sx, sy, scale) = project3D(rotFlare, center.x, center.y)
                        val alpha = if (rotFlare.z > 0) (0.75f * scale).coerceIn(0.2f, 1f) else 0.2f

                        drawCircle(
                            color = if (flareSpeed > 1.4f) accentColor.copy(alpha = alpha) else secondaryColor.copy(alpha = alpha),
                            radius = 2.6.dp.toPx() * scale,
                            center = Offset(sx, sy)
                        )
                    }
                }

                // =========================================================================
                // 4. MARK IV: CHRONOS_SINGULARITY (Accretion Disks, Photon Rings & Polar Jets)
                // =========================================================================
                HologramModel.CHRONOS_SINGULARITY -> {
                    val diskTiltX = (Math.PI / 4.2f).toFloat() + sin(angleRad * 0.5f).toFloat() * 0.08f
                    val diskTiltZ = cos(angleRad * 0.4f).toFloat() * 0.06f

                    // 1. Accretion Disk Dual Spiral Arms
                    drawProjectedCurve(
                        points = accretionSpiral1,
                        rotX = diskTiltX,
                        rotY = angleRad * 1.3f,
                        rotZ = diskTiltZ,
                        color = primaryColor,
                        strokeWidth = 2.4.dp.toPx(),
                        isClosed = false
                    )
                    drawProjectedCurve(
                        points = accretionSpiral2,
                        rotX = diskTiltX,
                        rotY = angleRad * 1.3f,
                        rotZ = diskTiltZ,
                        color = secondaryColor,
                        strokeWidth = 2.2.dp.toPx(),
                        isClosed = false
                    )

                    // 2. Gravitational Lensing Photon Rings
                    if (photonRings.isNotEmpty()) {
                        drawProjectedCurve(photonRings[0], diskTiltX, angleRad * 0.9f, 0f, secondaryColor, 2.6.dp.toPx())
                        drawProjectedCurve(photonRings[1], -(Math.PI / 3.2f).toFloat(), -angleRad * 0.75f, angleRad * 0.35f, primaryColor, 1.9.dp.toPx(), isDashed = true)
                        drawProjectedCurve(photonRings[2], (Math.PI / 3.4f).toFloat(), angleRad * 0.65f, -angleRad * 0.4f, accentColor, 1.8.dp.toPx())
                    }

                    // 3. Relativistic Polar Jets (North & South vortex collimation)
                    for (jet in polarJets) {
                        val h = jet.distY + (sin(angleRad * 3f * jet.speed).toFloat() * 16f)
                        val r = jet.rCone * (h / jet.distY) * pulse
                        val theta = jet.baseAngle + angleRad * 2.8f * jet.speed
                        val yPos = if (jet.isNorth) -h else h

                        val pt3d = Point3D(r * cos(theta), yPos, r * sin(theta))
                        val rotated = rotate3D(pt3d, diskTiltX * 0.4f, angleRad * 0.5f, 0f)
                        val (sx, sy, scale) = project3D(rotated, center.x, center.y)

                        val alpha = if (rotated.z > 0) (0.8f * scale).coerceIn(0.2f, 1f) else (0.3f * scale).coerceIn(0.1f, 0.5f)
                        val jetColor = if (jet.isNorth) accentColor else primaryColor

                        drawCircle(
                            color = jetColor.copy(alpha = alpha),
                            radius = jet.size.dp.toPx() * scale,
                            center = Offset(sx, sy)
                        )
                    }

                    // 4. Infalling Matter Swarm in Accretion Plane
                    for (p in horizonMatterParticles) {
                        val (baseR, baseTheta, meta) = p
                        val (speed, orbitY) = meta
                        val theta = baseTheta + angleRad * speed * 1.6f
                        val r = baseR * pulse
                        val x = r * cos(theta)
                        val z = r * sin(theta)
                        val y = orbitY + sin(angleRad * 2.5f + baseR).toFloat() * 7f

                        val rotated = rotate3D(Point3D(x, y, z), diskTiltX, angleRad * 1.1f, diskTiltZ)
                        val (sx, sy, scale) = project3D(rotated, center.x, center.y)
                        val alpha = if (rotated.z > 0) (0.85f * scale).coerceIn(0.25f, 1f) else (0.22f * scale).coerceIn(0.08f, 0.45f)
                        val pColor = if (speed > 1.2f) primaryColor else accentColor

                        drawCircle(
                            color = pColor.copy(alpha = alpha),
                            radius = (if (speed > 1.3f) 2.8.dp.toPx() else 1.8.dp.toPx()) * scale,
                            center = Offset(sx, sy)
                        )
                    }

                    // 5. Central Event Horizon Halo
                    val (hX, hY, hScale) = project3D(Point3D(0f, 0f, 0f), center.x, center.y)
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.22f),
                        radius = 48.dp.toPx() * pulse * hScale,
                        center = Offset(hX, hY)
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.5f),
                        radius = 42.dp.toPx() * pulse * hScale,
                        center = Offset(hX, hY),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                    )
                }

                // =========================================================================
                // 5. MARK V: FRACTAL_MERKABA (Star Tetrahedron Prism Matrix & Crystal Lattice)
                // =========================================================================
                HologramModel.FRACTAL_MERKABA -> {
                    val rotX = angleRad * 0.7f
                    val rotY = angleRad * 0.9f
                    val rotZ = angleRad * 0.45f

                    // 1. Project 8 Merkaba Vertices
                    val (rawVertices, primaryEdges, crossEdges) = merkabaStar
                    val projectedVertices = rawVertices.map { pt ->
                        val scaledPt = Point3D(pt.x * pulse, pt.y * pulse, pt.z * pulse)
                        val rotated = rotate3D(scaledPt, rotX, rotY, rotZ)
                        val (sx, sy, scale) = project3D(rotated, center.x, center.y)
                        Triple(Offset(sx, sy), scale, rotated.z)
                    }

                    // 2. Draw 12 Tetrahedron Edges
                    for ((v1Idx, v2Idx) in primaryEdges) {
                        if (v1Idx in projectedVertices.indices && v2Idx in projectedVertices.indices) {
                            val p1 = projectedVertices[v1Idx]
                            val p2 = projectedVertices[v2Idx]
                            val avgScale = (p1.second + p2.second) / 2f
                            val avgZ = (p1.third + p2.third) / 2f
                            val alpha = if (avgZ > 0) (0.65f + 0.35f * avgScale).coerceIn(0.2f, 0.98f) else 0.28f
                            val stroke = 2.2.dp.toPx() * avgScale

                            drawLine(
                                color = primaryColor.copy(alpha = alpha),
                                start = p1.first,
                                end = p2.first,
                                strokeWidth = stroke,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // 3. Draw Internal Cross-Coupling Laser Struts
                    for ((v1Idx, v2Idx) in crossEdges) {
                        if (v1Idx in projectedVertices.indices && v2Idx in projectedVertices.indices) {
                            val p1 = projectedVertices[v1Idx]
                            val p2 = projectedVertices[v2Idx]
                            val avgScale = (p1.second + p2.second) / 2f
                            val avgZ = (p1.third + p2.third) / 2f
                            val alpha = if (avgZ > 0) 0.5f else 0.18f

                            drawLine(
                                color = secondaryColor.copy(alpha = alpha),
                                start = p1.first,
                                end = p2.first,
                                strokeWidth = 1.4.dp.toPx() * avgScale,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // 4. Draw Apex Glowing Prism Nodes
                    for (pt in projectedVertices) {
                        val alpha = if (pt.third > 0) (0.8f * pt.second).coerceIn(0.35f, 1f) else 0.25f
                        drawCircle(
                            color = accentColor.copy(alpha = alpha * 0.45f),
                            radius = 6.5.dp.toPx() * pt.second,
                            center = pt.first
                        )
                        drawCircle(
                            color = accentColor.copy(alpha = alpha),
                            radius = 3.6.dp.toPx() * pt.second,
                            center = pt.first
                        )
                    }

                    // 5. Outer Concentric Prism Hexagon Rings
                    if (prismHexagonRings.size >= 3) {
                        drawProjectedCurve(prismHexagonRings[0], angleRad * 0.4f, -angleRad * 0.85f, angleRad * 0.3f, primaryColor, 2.2.dp.toPx())
                        drawProjectedCurve(prismHexagonRings[1], -angleRad * 0.5f, angleRad * 0.7f, -angleRad * 0.4f, secondaryColor, 1.8.dp.toPx(), isDashed = true)
                        drawProjectedCurve(prismHexagonRings[2], angleRad * 0.65f, angleRad * 0.5f, angleRad * 0.6f, accentColor, 1.8.dp.toPx())
                    }

                    // 6. Quantum Refraction Sparks
                    for (spark in crystalSparks) {
                        val (basePt, speed, colorIdx) = spark
                        val scaledPt = Point3D(basePt.x * pulse, basePt.y * pulse, basePt.z * pulse)
                        val rotPt = rotate3D(scaledPt, rotX * speed, rotY * speed, rotZ * speed)
                        val (sx, sy, scale) = project3D(rotPt, center.x, center.y)

                        val alpha = if (rotPt.z > 0) (0.75f * scale).coerceIn(0.2f, 1f) else 0.2f
                        val sColor = when (colorIdx) {
                            0 -> primaryColor
                            1 -> secondaryColor
                            else -> accentColor
                        }

                        drawCircle(
                            color = sColor.copy(alpha = alpha),
                            radius = 2.4.dp.toPx() * scale,
                            center = Offset(sx, sy)
                        )
                    }
                }
            }
        }
    }
}
