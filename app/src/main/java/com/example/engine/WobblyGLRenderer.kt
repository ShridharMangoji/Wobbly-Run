package com.example.engine

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.model.CosmeticItem
import com.example.model.ObstacleType
import com.example.model.PowerUpType
import com.example.model.WorldTheme
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

class WobblyGLRenderer(
    val worldState: RunnerWorldState
) : GLSurfaceView.Renderer {

    private var program = 0
    private var aPosition = 0
    private var aNormal = 0
    private var uMVPMatrix = 0
    private var uModelMatrix = 0
    private var uColor = 0
    private var uLightDir = 0
    private var uCameraPos = 0
    private var uFogColor = 0
    private var uGloss = 0
    private var uEmissive = 0

    private lateinit var boxMesh: GlMesh
    private lateinit var sphereMesh: GlMesh
    private lateinit var cylinderMesh: GlMesh
    private lateinit var coneMesh: GlMesh
    private lateinit var torusMesh: GlMesh

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private var aspectRatio = 16f / 9f
    private var lastFrameNs = 0L

    // Smoothly interpolated sky color for seamless world transitions
    private var skyR = worldState.currentWorld.skyR
    private var skyG = worldState.currentWorld.skyG
    private var skyB = worldState.currentWorld.skyB

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        program = CartoonShader.compileProgram()
        aPosition = GLES20.glGetAttribLocation(program, "aPosition")
        aNormal = GLES20.glGetAttribLocation(program, "aNormal")
        uMVPMatrix = GLES20.glGetUniformLocation(program, "uMVPMatrix")
        uModelMatrix = GLES20.glGetUniformLocation(program, "uModelMatrix")
        uColor = GLES20.glGetUniformLocation(program, "uColor")
        uLightDir = GLES20.glGetUniformLocation(program, "uLightDir")
        uCameraPos = GLES20.glGetUniformLocation(program, "uCameraPos")
        uFogColor = GLES20.glGetUniformLocation(program, "uFogColor")
        uGloss = GLES20.glGetUniformLocation(program, "uGloss")
        uEmissive = GLES20.glGetUniformLocation(program, "uEmissive")

        boxMesh = MeshFactory.createBox()
        sphereMesh = MeshFactory.createSphere()
        cylinderMesh = MeshFactory.createCylinder()
        coneMesh = MeshFactory.createCone()
        torusMesh = MeshFactory.createTorus()

        lastFrameNs = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        aspectRatio = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projMatrix, 0, 56f, aspectRatio, 0.4f, 150f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastFrameNs) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.05f)
        lastFrameNs = now

        worldState.update(dt)

        val theme = worldState.currentWorld
        val lerpRate = (dt * 2.5f).coerceAtMost(1f)
        skyR += (theme.skyR - skyR) * lerpRate
        skyG += (theme.skyG - skyG) * lerpRate
        skyB += (theme.skyB - skyB) * lerpRate

        GLES20.glClearColor(skyR, skyG, skyB, 1.0f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(program)

        // Dynamic FOV boost during Speed Boost
        val targetFov = if (worldState.activePowerUps.containsKey(PowerUpType.SPEED_BOOST)) 66f else 56f
        Matrix.perspectiveM(projMatrix, 0, targetFov, aspectRatio, 0.4f, 150f)

        // Chase camera with subtle follow & hit shake
        val shakeX = if (worldState.hitShakeTimer > 0f) sin(worldState.elapsedTime * 55f) * 0.35f else 0f
        val shakeY = if (worldState.hitShakeTimer > 0f) cos(worldState.elapsedTime * 48f) * 0.25f else 0f
        val camX = worldState.playerX * 0.48f + shakeX
        val camY = 4.35f + worldState.playerY * 0.52f + shakeY
        val camZ = 7.45f

        Matrix.setLookAtM(
            viewMatrix, 0,
            camX, camY, camZ,
            worldState.playerX * 0.35f, 1.35f + worldState.playerY * 0.35f, -14.0f,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        GLES20.glUniform3f(uLightDir, 0.42f, 0.85f, 0.38f)
        GLES20.glUniform3f(uCameraPos, camX, camY, camZ)
        GLES20.glUniform3f(uFogColor, skyR, skyG, skyB)

        // 1. Distant sky decorations (sun/moon + floating castle/mountain silhouette)
        drawSkyBackdrop(theme)

        // 2. Modular 3D track segments
        drawEndlessTrack(theme)

        // 3. World-specific roadside scenery props
        drawScenery(theme)

        // 4. All 15 animated 3D obstacles
        for (obs in worldState.obstacles) {
            if (obs.active) drawObstacle(obs, theme)
        }

        // 5. Rotating 3D Coins
        drawCoins()

        // 6. Glowing 3D Power-ups
        drawPowerUps()

        // 7. Articulated 3D Jelly Mascot + Equipped Cosmetics + Active Power-Up Auras
        drawJellyMascot()

        // 8. 3D Particle Effects
        drawParticles()
    }

    private fun drawSkyBackdrop(theme: WorldTheme) {
        // Radiant Sun or Neon Moon in upper sky
        val sunR = if (theme == WorldTheme.NEON_CITY) 1.0f else 1.0f
        val sunG = if (theme == WorldTheme.NEON_CITY) 0.25f else 0.95f
        val sunB = if (theme == WorldTheme.NEON_CITY) 0.80f else 0.55f
        drawMesh(sphereMesh, 14f, 22f, -108f, 10f, 10f, 10f, 0f, 0f, 0f, sunR, sunG, sunB, 1f, 0.2f, 0.85f)

        // Distant floating fantasy island with castle spire ahead on the horizon
        drawMesh(coneMesh, 0f, 3.5f, -112f, 24f, 12f, 18f, 180f, 0f, 0f, 0.48f, 0.38f, 0.32f, 1f, 0.1f, 0f)
        drawMesh(cylinderMesh, 0f, 10.0f, -112f, 26f, 2.2f, 20f, 0f, 0f, 0f, theme.propPrimaryR, theme.propPrimaryG, theme.propPrimaryB, 1f, 0.15f, 0f)
        // Castle towers
        drawMesh(cylinderMesh, 0f, 15.5f, -112f, 5.5f, 10f, 5.5f, 0f, 0f, 0f, 0.92f, 0.88f, 0.98f, 1f, 0.2f, 0.08f)
        drawMesh(coneMesh, 0f, 22.8f, -112f, 7.2f, 5.5f, 7.2f, 0f, 0f, 0f, theme.propSecondaryR, theme.propSecondaryG, theme.propSecondaryB, 1f, 0.35f, 0.12f)
        drawMesh(cylinderMesh, -6.5f, 14.0f, -110f, 3.5f, 7.5f, 3.5f, 0f, 0f, 0f, 0.90f, 0.86f, 0.96f, 1f, 0.2f, 0.08f)
        drawMesh(coneMesh, -6.5f, 19.5f, -110f, 4.8f, 4.0f, 4.8f, 0f, 0f, 0f, 0.95f, 0.38f, 0.72f, 1f, 0.35f, 0.12f)
        drawMesh(cylinderMesh, 6.5f, 14.0f, -110f, 3.5f, 7.5f, 3.5f, 0f, 0f, 0f, 0.90f, 0.86f, 0.96f, 1f, 0.2f, 0.08f)
        drawMesh(coneMesh, 6.5f, 19.5f, -110f, 4.8f, 4.0f, 4.8f, 0f, 0f, 0f, 0.25f, 0.75f, 1.0f, 1f, 0.35f, 0.12f)
    }

    private fun drawEndlessTrack(theme: WorldTheme) {
        val segLen = RunnerWorldState.TRACK_SEGMENT_LEN
        val trackWidth = 7.4f

        for (i in -2 until RunnerWorldState.TRACK_SEGMENT_COUNT) {
            val z = -i * segLen + worldState.trackScroll
            // Check if a road gap overlaps this segment on any lane
            val gapObs = worldState.obstacles.find {
                it.active && it.type == ObstacleType.ROAD_GAP && abs(it.z - z) < segLen * 0.55f
            }

            if (gapObs == null) {
                // Main road deck
                drawMesh(
                    boxMesh, 0f, -0.45f, z, trackWidth, 0.9f, segLen - 0.08f,
                    0f, 0f, 0f,
                    theme.trackR, theme.trackG, theme.trackB, 1f, 0.25f, 0f
                )
            } else {
                // Draw only the 2 non-gap lanes!
                for (lane in -1..1) {
                    if (lane == gapObs.lane) continue
                    drawMesh(
                        boxMesh, lane * RunnerWorldState.LANE_SPACING, -0.45f, z, 2.25f, 0.9f, segLen - 0.08f,
                        0f, 0f, 0f,
                        theme.trackR, theme.trackG, theme.trackB, 1f, 0.25f, 0f
                    )
                }
            }

            // Lane divider strips
            val stripeEmissive = if (theme == WorldTheme.NEON_CITY || theme == WorldTheme.LAVA_WORLD) 0.45f else 0.05f
            drawMesh(
                boxMesh, -RunnerWorldState.LANE_SPACING * 0.5f, 0.02f, z, 0.14f, 0.04f, segLen * 0.62f,
                0f, 0f, 0f,
                theme.stripeR, theme.stripeG, theme.stripeB, 1f, 0.3f, stripeEmissive
            )
            drawMesh(
                boxMesh, RunnerWorldState.LANE_SPACING * 0.5f, 0.02f, z, 0.14f, 0.04f, segLen * 0.62f,
                0f, 0f, 0f,
                theme.stripeR, theme.stripeG, theme.stripeB, 1f, 0.3f, stripeEmissive
            )

            // Side bridge curbs & wooden/neon fence posts
            for (side in listOf(-1, 1)) {
                val edgeX = side * (trackWidth * 0.5f + 0.18f)
                drawMesh(
                    boxMesh, edgeX, 0.22f, z, 0.32f, 0.55f, segLen,
                    0f, 0f, 0f,
                    theme.railR, theme.railG, theme.railB, 1f, 0.25f, stripeEmissive * 0.7f
                )
                // Fence post + top rail
                drawMesh(
                    boxMesh, edgeX, 0.68f, z, 0.28f, 0.85f, 0.28f,
                    0f, 0f, 0f,
                    theme.railR * 0.85f, theme.railG * 0.85f, theme.railB * 0.85f, 1f, 0.2f, 0f
                )
                drawMesh(
                    boxMesh, edgeX, 0.92f, z, 0.16f, 0.14f, segLen,
                    0f, 0f, 0f,
                    theme.railR, theme.railG, theme.railB, 1f, 0.25f, stripeEmissive * 0.5f
                )
            }
        }
    }

    private fun drawScenery(theme: WorldTheme) {
        for (prop in worldState.scenery) {
            val x = prop.side * prop.xOffset
            val s = prop.scale
            when (theme) {
                WorldTheme.SKY_WORLD -> {
                    // Floating island + fantasy tree + fluffy cloud
                    drawMesh(coneMesh, x, prop.yOffset - 1.5f, prop.z, 3.6f * s, 3.2f * s, 3.6f * s, 180f, 0f, 0f, 0.54f, 0.39f, 0.26f, 1f, 0.1f, 0f)
                    drawMesh(cylinderMesh, x, prop.yOffset + 0.25f, prop.z, 3.9f * s, 0.55f * s, 3.9f * s, 0f, 0f, 0f, 0.26f, 0.82f, 0.34f, 1f, 0.2f, 0f)
                    drawMesh(cylinderMesh, x, prop.yOffset + 1.4f, prop.z, 0.5f * s, 2.0f * s, 0.5f * s, 0f, 0f, 0f, 0.52f, 0.31f, 0.15f, 1f, 0.15f, 0f)
                    drawMesh(sphereMesh, x, prop.yOffset + 2.8f, prop.z, 2.2f * s, 2.0f * s, 2.2f * s, 0f, 0f, 0f, theme.propPrimaryR, theme.propPrimaryG, theme.propPrimaryB, 1f, 0.25f, 0f)
                    if (prop.variant == 0) {
                        drawMesh(sphereMesh, x + prop.side * 2.5f, 5.5f + prop.yOffset, prop.z, 3.8f, 1.8f, 2.4f, 0f, 0f, 0f, 1f, 1f, 1f, 0.92f, 0.1f, 0.15f)
                    }
                }
                WorldTheme.JUNGLE_WORLD -> {
                    // Tall tropical palm/jungle tree with bright flower crown
                    drawMesh(cylinderMesh, x, 1.8f * s, prop.z, 0.65f * s, 4.6f * s, 0.65f * s, 0f, 0f, prop.side * -8f, 0.45f, 0.28f, 0.14f, 1f, 0.1f, 0f)
                    drawMesh(sphereMesh, x, 4.2f * s, prop.z, 3.2f * s, 1.7f * s, 3.2f * s, 0f, 0f, 0f, 0.12f, 0.72f, 0.24f, 1f, 0.2f, 0f)
                    drawMesh(sphereMesh, x, 4.9f * s, prop.z, 1.2f * s, 0.9f * s, 1.2f * s, 0f, 0f, 0f, 1.0f, 0.42f, 0.18f, 1f, 0.4f, 0.1f)
                }
                WorldTheme.CANDY_WORLD -> {
                    // Giant colorful lollipop & gumdrop hill
                    drawMesh(cylinderMesh, x, 1.6f * s, prop.z, 0.28f * s, 4.0f * s, 0.28f * s, 0f, 0f, 0f, 0.98f, 0.96f, 0.94f, 1f, 0.5f, 0.05f)
                    val isPink = prop.variant % 2 == 0
                    drawMesh(
                        cylinderMesh, x, 3.9f * s, prop.z, 2.3f * s, 0.55f * s, 2.3f * s, 90f, 0f, 0f,
                        if (isPink) 1.0f else 0.28f,
                        if (isPink) 0.26f else 0.90f,
                        if (isPink) 0.66f else 0.85f,
                        1f, 0.85f, 0.12f
                    )
                }
                WorldTheme.SNOW_WORLD -> {
                    // Layered snowy pine tree
                    drawMesh(cylinderMesh, x, 0.8f * s, prop.z, 0.55f * s, 1.8f * s, 0.55f * s, 0f, 0f, 0f, 0.42f, 0.26f, 0.15f, 1f, 0.1f, 0f)
                    drawMesh(coneMesh, x, 2.2f * s, prop.z, 2.8f * s, 2.6f * s, 2.8f * s, 0f, 0f, 0f, 0.14f, 0.52f, 0.46f, 1f, 0.2f, 0f)
                    drawMesh(coneMesh, x, 3.7f * s, prop.z, 2.1f * s, 2.2f * s, 2.1f * s, 0f, 0f, 0f, 0.92f, 0.97f, 1.0f, 1f, 0.4f, 0.08f)
                }
                WorldTheme.LAVA_WORLD -> {
                    // Obsidian spire with glowing lava crystal
                    drawMesh(coneMesh, x, 1.8f * s, prop.z, 2.6f * s, 4.8f * s, 2.6f * s, 0f, 0f, 0f, 0.22f, 0.18f, 0.20f, 1f, 0.2f, 0f)
                    drawMesh(coneMesh, x - prop.side * 0.9f, 1.2f * s, prop.z + 0.5f, 1.2f * s, 2.6f * s, 1.2f * s, 0f, 0f, prop.side * 16f, 1.0f, 0.42f, 0.06f, 1f, 0.7f, 0.55f)
                }
                WorldTheme.NEON_CITY -> {
                    // Futuristic glowing skyscraper
                    val h = (4.5f + prop.variant * 2.5f) * s
                    drawMesh(boxMesh, x, h * 0.5f - 1.5f, prop.z, 2.8f * s, h, 2.8f * s, 0f, 0f, 0f, 0.12f, 0.12f, 0.28f, 1f, 0.4f, 0.05f)
                    val cyan = prop.variant % 2 == 0
                    drawMesh(
                        boxMesh, x, h - 1.2f, prop.z, 2.95f * s, 0.35f, 2.95f * s, 0f, 0f, 0f,
                        if (cyan) 0.05f else 1.0f, if (cyan) 0.95f else 0.18f, 1.0f, 1f, 0.6f, 0.85f
                    )
                }
            }
        }
    }

    private fun drawObstacle(obs: ObstacleEntity, theme: WorldTheme) {
        val t = worldState.elapsedTime
        when (obs.type) {
            ObstacleType.WOODEN_BLOCK -> {
                drawMesh(boxMesh, obs.x, 0.85f, obs.z, 1.65f, 1.65f, 1.65f, 0f, 0f, 0f, 0.78f, 0.47f, 0.20f, 1f, 0.25f, 0f)
                drawMesh(boxMesh, obs.x, 0.85f, obs.z + 0.83f, 1.35f, 0.24f, 0.08f, 0f, 0f, 45f, 0.56f, 0.31f, 0.12f, 1f, 0.2f, 0f)
                drawMesh(boxMesh, obs.x, 0.85f, obs.z + 0.83f, 1.35f, 0.24f, 0.08f, 0f, 0f, -45f, 0.56f, 0.31f, 0.12f, 1f, 0.2f, 0f)
            }
            ObstacleType.ROTATING_HAMMER -> {
                val angle = (t * 165f + obs.phase * 57f) % 360f
                drawMesh(cylinderMesh, obs.x, 1.5f, obs.z, 0.35f, 3.0f, 0.35f, 0f, 0f, 0f, 0.45f, 0.50f, 0.60f, 1f, 0.5f, 0f)
                drawMesh(cylinderMesh, obs.x, 1.15f, obs.z, 0.25f, 2.2f, 0.25f, 0f, angle, 90f, 0.95f, 0.72f, 0.15f, 1f, 0.5f, 0f)
                drawMesh(cylinderMesh, obs.x + cos(Math.toRadians(angle.toDouble())).toFloat() * 1.1f, 1.15f, obs.z - sin(Math.toRadians(angle.toDouble())).toFloat() * 1.1f, 0.95f, 1.15f, 0.95f, 90f, angle, 0f, 0.95f, 0.22f, 0.25f, 1f, 0.65f, 0.08f)
            }
            ObstacleType.MOVING_BLOCK -> {
                drawMesh(boxMesh, obs.x, 0.9f, obs.z, 1.7f, 1.7f, 1.5f, 0f, 0f, 0f, 0.96f, 0.32f, 0.18f, 1f, 0.55f, 0.12f)
                drawMesh(boxMesh, obs.x, 0.9f, obs.z + 0.78f, 1.25f, 0.35f, 0.08f, 0f, 0f, 0f, 1.0f, 0.92f, 0.22f, 1f, 0.6f, 0.35f)
            }
            ObstacleType.ROLLING_BALL -> {
                val roll = (t * 320f) % 360f
                drawMesh(sphereMesh, obs.x, 0.92f, obs.z, 1.85f, 1.85f, 1.85f, roll, 0f, 0f, 0.98f, 0.22f, 0.32f, 1f, 0.85f, 0.08f)
                drawMesh(torusMesh, obs.x, 0.92f, obs.z, 1.86f, 1.86f, 1.86f, roll, 0f, 90f, 1.0f, 0.95f, 0.25f, 1f, 0.7f, 0.15f)
            }
            ObstacleType.SPINNING_BAR -> {
                val spin = (t * 210f + obs.phase * 57f) % 360f
                drawMesh(cylinderMesh, obs.x, 0.55f, obs.z, 0.45f, 1.1f, 0.45f, 0f, 0f, 0f, 0.35f, 0.38f, 0.46f, 1f, 0.4f, 0f)
                drawMesh(boxMesh, obs.x, 0.68f, obs.z, 3.2f, 0.34f, 0.34f, 0f, spin, 0f, 1.0f, 0.78f, 0.08f, 1f, 0.6f, 0.2f)
            }
            ObstacleType.SLIDING_GATE -> {
                val open = abs(sin(t * 2.6f + obs.phase)) * 0.95f
                drawMesh(boxMesh, obs.x - 0.55f - open, 1.05f, obs.z, 0.95f, 2.0f, 0.38f, 0f, 0f, 0f, 0.20f, 0.52f, 0.95f, 1f, 0.5f, 0.1f)
                drawMesh(boxMesh, obs.x + 0.55f + open, 1.05f, obs.z, 0.95f, 2.0f, 0.38f, 0f, 0f, 0f, 0.20f, 0.52f, 0.95f, 1f, 0.5f, 0.1f)
            }
            ObstacleType.ROAD_GAP -> {
                // Glowing hazard trim around the open chasm edge
                drawMesh(boxMesh, obs.x, 0.04f, obs.z + 1.45f, 2.15f, 0.12f, 0.24f, 0f, 0f, 0f, 1.0f, 0.22f, 0.18f, 1f, 0.5f, 0.55f)
                drawMesh(boxMesh, obs.x, 0.04f, obs.z - 1.45f, 2.15f, 0.12f, 0.24f, 0f, 0f, 0f, 1.0f, 0.22f, 0.18f, 1f, 0.5f, 0.55f)
            }
            ObstacleType.FALLING_PLATFORM -> {
                val tilt = obs.triggeredFall * 45f
                drawMesh(boxMesh, obs.x, obs.y - 0.12f, obs.z, 2.0f, 0.38f, 2.6f, tilt, 0f, 0f, 0.95f, 0.55f, 0.15f, 1f, 0.35f, 0.18f)
            }
            ObstacleType.GIANT_FAN -> {
                val spin = (t * 480f) % 360f
                drawMesh(torusMesh, obs.x, 1.1f, obs.z, 1.8f, 1.8f, 1.8f, 90f, 0f, 0f, 0.28f, 0.72f, 0.98f, 1f, 0.6f, 0.1f)
                drawMesh(boxMesh, obs.x, 1.1f, obs.z, 1.6f, 0.26f, 0.14f, 0f, 0f, spin, 1.0f, 0.92f, 0.25f, 1f, 0.6f, 0.15f)
                drawMesh(boxMesh, obs.x, 1.1f, obs.z, 1.6f, 0.26f, 0.14f, 0f, 0f, spin + 90f, 1.0f, 0.92f, 0.25f, 1f, 0.6f, 0.15f)
            }
            ObstacleType.MOVING_BRIDGE -> {
                drawMesh(boxMesh, obs.x, 0.12f, obs.z, 2.2f, 0.35f, 2.8f, 0f, 0f, 0f, 0.18f, 0.88f, 0.64f, 1f, 0.45f, 0.22f)
            }
            ObstacleType.SWINGING_PENDULUM -> {
                val pivotX = obs.lane * RunnerWorldState.LANE_SPACING
                drawMesh(boxMesh, pivotX, 3.65f, obs.z, 2.2f, 0.3f, 0.3f, 0f, 0f, 0f, 0.42f, 0.45f, 0.54f, 1f, 0.4f, 0f)
                drawMesh(cylinderMesh, (pivotX + obs.x) * 0.5f, 2.35f, obs.z, 0.14f, 2.4f, 0.14f, 0f, 0f, (obs.x - pivotX) * 18f, 0.82f, 0.85f, 0.90f, 1f, 0.6f, 0f)
                drawMesh(sphereMesh, obs.x, 1.15f, obs.z, 1.35f, 1.35f, 1.35f, 0f, 0f, 0f, 0.25f, 0.25f, 0.32f, 1f, 0.8f, 0.08f)
            }
            ObstacleType.ROTATING_BARRIER -> {
                val spin = (t * 170f + obs.phase * 57f) % 360f
                drawMesh(boxMesh, obs.x, 0.9f, obs.z, 2.2f, 0.38f, 0.38f, 0f, spin, 0f, 0.95f, 0.22f, 0.72f, 1f, 0.6f, 0.15f)
                drawMesh(boxMesh, obs.x, 0.9f, obs.z, 0.38f, 0.38f, 2.2f, 0f, spin, 0f, 0.22f, 0.85f, 0.98f, 1f, 0.6f, 0.15f)
            }
            ObstacleType.JUMP_OBSTACLE -> {
                // Red & white striped hurdle (jump over!)
                drawMesh(boxMesh, obs.x - 0.85f, 0.45f, obs.z, 0.22f, 0.9f, 0.22f, 0f, 0f, 0f, 0.92f, 0.92f, 0.96f, 1f, 0.3f, 0f)
                drawMesh(boxMesh, obs.x + 0.85f, 0.45f, obs.z, 0.22f, 0.9f, 0.22f, 0f, 0f, 0f, 0.92f, 0.92f, 0.96f, 1f, 0.3f, 0f)
                drawMesh(boxMesh, obs.x, 0.72f, obs.z, 2.0f, 0.44f, 0.28f, 0f, 0f, 0f, 0.98f, 0.22f, 0.20f, 1f, 0.5f, 0.15f)
                drawMesh(boxMesh, obs.x, 0.72f, obs.z + 0.15f, 0.55f, 0.44f, 0.05f, 0f, 0f, 0f, 1.0f, 1.0f, 1.0f, 1f, 0.4f, 0.1f)
            }
            ObstacleType.LOW_CEILING_BARRIER -> {
                // High arch with low hanging beam (slide under!)
                drawMesh(boxMesh, obs.x - 1.0f, 1.35f, obs.z, 0.26f, 2.7f, 0.26f, 0f, 0f, 0f, 0.95f, 0.75f, 0.15f, 1f, 0.4f, 0f)
                drawMesh(boxMesh, obs.x + 1.0f, 1.35f, obs.z, 0.26f, 2.7f, 0.26f, 0f, 0f, 0f, 0.95f, 0.75f, 0.15f, 1f, 0.4f, 0f)
                drawMesh(boxMesh, obs.x, 1.72f, obs.z, 2.2f, 1.15f, 0.42f, 0f, 0f, 0f, 0.98f, 0.28f, 0.15f, 1f, 0.5f, 0.15f)
                drawMesh(boxMesh, obs.x, 1.25f, obs.z + 0.22f, 2.0f, 0.18f, 0.06f, 0f, 0f, 0f, 1.0f, 0.92f, 0.15f, 1f, 0.5f, 0.35f)
            }
            ObstacleType.MOVING_LASER_GATE -> {
                val laserOn = sin(t * 3.4f + obs.phase) > -0.15f
                drawMesh(cylinderMesh, obs.x - 0.98f, 1.2f, obs.z, 0.3f, 2.4f, 0.3f, 0f, 0f, 0f, 0.24f, 0.26f, 0.38f, 1f, 0.7f, 0.1f)
                drawMesh(cylinderMesh, obs.x + 0.98f, 1.2f, obs.z, 0.3f, 2.4f, 0.3f, 0f, 0f, 0f, 0.24f, 0.26f, 0.38f, 1f, 0.7f, 0.1f)
                if (laserOn) {
                    drawMesh(boxMesh, obs.x, 1.45f, obs.z, 1.95f, 0.16f, 0.16f, 0f, 0f, 0f, 1.0f, 0.10f, 0.45f, 0.95f, 0.9f, 0.95f)
                    drawMesh(boxMesh, obs.x, 0.95f, obs.z, 1.95f, 0.16f, 0.16f, 0f, 0f, 0f, 0.05f, 0.95f, 1.0f, 0.95f, 0.9f, 0.95f)
                }
            }
        }
    }

    private fun drawCoins() {
        val spin = (worldState.elapsedTime * 195f) % 360f
        for (coin in worldState.coins) {
            if (coin.collected) continue
            val bob = sin(worldState.elapsedTime * 4.5f + coin.z * 0.4f) * 0.12f
            val s = coin.variant.scale
            drawMesh(
                cylinderMesh,
                coin.x, coin.y + bob, coin.z,
                s, 0.18f, s,
                90f, spin, 0f,
                coin.variant.glR, coin.variant.glG, coin.variant.glB, 1f, 0.95f, 0.28f
            )
        }
    }

    private fun drawPowerUps() {
        val spin = (worldState.elapsedTime * 140f) % 360f
        val bob = sin(worldState.elapsedTime * 4.2f) * 0.2f
        for (pu in worldState.powerUps) {
            if (pu.collected) continue
            val y = pu.y + bob
            // Outer glowing aura ring
            drawMesh(torusMesh, pu.x, y, pu.z, 1.15f, 1.15f, 1.15f, spin, spin * 0.6f, 0f, pu.type.glR, pu.type.glG, pu.type.glB, 0.72f, 0.9f, 0.65f)
            // Distinct center silhouette per power-up
            when (pu.type) {
                PowerUpType.COIN_MAGNET -> {
                    drawMesh(torusMesh, pu.x, y, pu.z, 0.78f, 0.78f, 0.78f, 90f, spin, 0f, 1.0f, 0.18f, 0.35f, 1f, 0.85f, 0.35f)
                }
                PowerUpType.SHIELD -> {
                    drawMesh(sphereMesh, pu.x, y, pu.z, 0.78f, 0.78f, 0.78f, 0f, spin, 0f, 0.0f, 0.92f, 1.0f, 0.88f, 1.0f, 0.45f)
                }
                PowerUpType.SPEED_BOOST -> {
                    drawMesh(coneMesh, pu.x, y, pu.z, 0.65f, 1.05f, 0.65f, 0f, spin, 20f, 1.0f, 0.84f, 0.08f, 1f, 0.95f, 0.55f)
                }
                PowerUpType.FLYING_WINGS -> {
                    drawMesh(boxMesh, pu.x - 0.42f, y, pu.z, 0.65f, 0.28f, 0.14f, 0f, spin, 22f, 0.95f, 0.92f, 1.0f, 1f, 0.85f, 0.45f)
                    drawMesh(boxMesh, pu.x + 0.42f, y, pu.z, 0.65f, 0.28f, 0.14f, 0f, spin, -22f, 0.95f, 0.92f, 1.0f, 1f, 0.85f, 0.45f)
                }
            }
        }
    }

    private fun drawJellyMascot() {
        val ch = worldState.character
        val px = worldState.playerX
        val py = worldState.playerY
        val cycle = worldState.runCycle
        val wobble = sin(cycle) * 0.08f
        val bounce = abs(sin(cycle)) * 0.14f

        // Ground shadow directly beneath jelly for crisp spatial perception
        val shadowScale = (1.35f - py * 0.16f).coerceIn(0.45f, 1.35f)
        drawMesh(cylinderMesh, px, 0.02f, 0f, shadowScale, 0.02f, shadowScale * 0.85f, 0f, 0f, 0f, 0.05f, 0.08f, 0.16f, 0.42f, 0f, 0f)

        // Blink transparency during invincibility grace frames
        val alpha = if (worldState.invincibleTimer > 0f && ((worldState.elapsedTime * 18f).toInt() % 2 == 0)) 0.55f else 1.0f

        val sy = worldState.squashY * (1f + wobble)
        val sxz = worldState.squashXZ * (1f - wobble * 0.5f)
        val bodyY = if (worldState.isGameOver) 0.42f else (py + 0.78f * sy + bounce)
        val bodyPitch = when {
            worldState.isGameOver -> 82f
            worldState.isSliding -> -42f
            worldState.activePowerUps.containsKey(PowerUpType.FLYING_WINGS) -> -24f
            else -> -8f
        }
        val bodyRoll = worldState.laneTilt + sin(cycle) * 6f

        // Main glossy jelly body (soft rounded bean)
        drawMesh(
            sphereMesh, px, bodyY, 0f,
            1.12f * sxz, 1.38f * sy, 0.96f * sxz,
            bodyPitch, 0f, bodyRoll,
            ch.glR, ch.glG, ch.glB, alpha, 1.0f, 0.10f
        )

        // Short flexible arms swinging playfully
        val armSwing = sin(cycle) * 34f
        drawMesh(
            sphereMesh, px - 0.62f * sxz, bodyY + 0.02f, -0.05f + sin(cycle) * 0.18f,
            0.34f, 0.52f, 0.34f,
            armSwing, 0f, 26f,
            ch.glR, ch.glG, ch.glB, alpha, 0.95f, 0.08f
        )
        drawMesh(
            sphereMesh, px + 0.62f * sxz, bodyY + 0.02f, -0.05f - sin(cycle) * 0.18f,
            0.34f, 0.52f, 0.34f,
            -armSwing, 0f, -26f,
            ch.glR, ch.glG, ch.glB, alpha, 0.95f, 0.08f
        )

        // Short flexible pumping legs
        if (!worldState.isGameOver) {
            val legSwing = sin(cycle) * 0.28f
            drawMesh(
                sphereMesh, px - 0.28f, py + 0.24f + maxOf(0f, legSwing), legSwing,
                0.36f, 0.46f, 0.42f,
                0f, 0f, 0f,
                ch.glR * 0.92f, ch.glG * 0.92f, ch.glB * 0.92f, alpha, 0.9f, 0.05f
            )
            drawMesh(
                sphereMesh, px + 0.28f, py + 0.24f + maxOf(0f, -legSwing), -legSwing,
                0.36f, 0.46f, 0.42f,
                0f, 0f, 0f,
                ch.glR * 0.92f, ch.glG * 0.92f, ch.glB * 0.92f, alpha, 0.9f, 0.05f
            )
        }

        // Cute back blush highlight + equipped Hats & Glasses
        val headTopY = bodyY + 0.66f * sy
        drawEquippedHat(worldState.hat, px, headTopY, 0f, bodyRoll)
        drawEquippedGlasses(worldState.glasses, px, bodyY + 0.24f * sy, -0.44f, bodyRoll)

        // Active Power-Up 3D visuals on character
        if (worldState.activePowerUps.containsKey(PowerUpType.FLYING_WINGS)) {
            val flap = sin(worldState.elapsedTime * 18f) * 32f
            drawMesh(boxMesh, px - 0.95f, bodyY + 0.22f, 0.28f, 1.15f, 0.14f, 0.62f, 0f, 15f, 15f + flap, 1.0f, 0.96f, 1.0f, 0.95f, 0.8f, 0.45f)
            drawMesh(boxMesh, px + 0.95f, bodyY + 0.22f, 0.28f, 1.15f, 0.14f, 0.62f, 0f, -15f, -15f - flap, 1.0f, 0.96f, 1.0f, 0.95f, 0.8f, 0.45f)
        }
        if (worldState.activePowerUps.containsKey(PowerUpType.SHIELD)) {
            val pulse = 2.05f + sin(worldState.elapsedTime * 7f) * 0.08f
            drawMesh(sphereMesh, px, bodyY, 0f, pulse, pulse, pulse, 0f, 0f, 0f, 0.08f, 0.92f, 1.0f, 0.28f, 1.0f, 0.55f)
        }
        if (worldState.activePowerUps.containsKey(PowerUpType.COIN_MAGNET)) {
            val spin = (worldState.elapsedTime * 220f) % 360f
            drawMesh(torusMesh, px, bodyY, 0f, 1.85f, 1.85f, 1.85f, 18f, spin, 0f, 1.0f, 0.20f, 0.45f, 0.75f, 0.9f, 0.55f)
        }
        if (worldState.isGameOver) {
            // Spinning dizzy stars over head!
            val spin = (worldState.elapsedTime * 240f) % 360f
            for (k in 0 until 4) {
                val a = Math.toRadians((spin + k * 90f).toDouble())
                drawMesh(
                    sphereMesh,
                    px + cos(a).toFloat() * 0.72f,
                    bodyY + 0.75f,
                    sin(a).toFloat() * 0.72f,
                    0.22f, 0.22f, 0.22f, 0f, 0f, 0f,
                    1.0f, 0.92f, 0.15f, 1f, 0.9f, 0.75f
                )
            }
        }
    }

    private fun drawEquippedHat(hat: CosmeticItem?, x: Float, y: Float, z: Float, roll: Float) {
        when (hat) {
            CosmeticItem.CROWN -> {
                drawMesh(cylinderMesh, x, y + 0.08f, z, 0.68f, 0.28f, 0.68f, 0f, 0f, roll, 1.0f, 0.82f, 0.10f, 1f, 0.95f, 0.35f)
                drawMesh(coneMesh, x - 0.22f, y + 0.30f, z, 0.20f, 0.28f, 0.20f, 0f, 0f, roll, 1.0f, 0.86f, 0.15f, 1f, 0.95f, 0.35f)
                drawMesh(coneMesh, x, y + 0.34f, z, 0.22f, 0.34f, 0.22f, 0f, 0f, roll, 1.0f, 0.86f, 0.15f, 1f, 0.95f, 0.35f)
                drawMesh(coneMesh, x + 0.22f, y + 0.30f, z, 0.20f, 0.28f, 0.20f, 0f, 0f, roll, 1.0f, 0.86f, 0.15f, 1f, 0.95f, 0.35f)
            }
            CosmeticItem.BASEBALL_CAP -> {
                drawMesh(sphereMesh, x, y + 0.04f, z, 0.86f, 0.42f, 0.86f, 0f, 0f, roll, 0.96f, 0.18f, 0.20f, 1f, 0.6f, 0.05f)
                drawMesh(boxMesh, x, y - 0.02f, z - 0.38f, 0.64f, 0.09f, 0.46f, 0f, 0f, roll, 0.86f, 0.14f, 0.16f, 1f, 0.5f, 0.05f)
            }
            CosmeticItem.WIZARD_HAT -> {
                drawMesh(cylinderMesh, x, y + 0.02f, z, 1.15f, 0.09f, 1.15f, 0f, 0f, roll, 0.26f, 0.20f, 0.88f, 1f, 0.6f, 0.12f)
                drawMesh(coneMesh, x, y + 0.48f, z, 0.72f, 0.92f, 0.72f, 0f, 0f, roll + 8f, 0.32f, 0.24f, 0.96f, 1f, 0.65f, 0.15f)
            }
            CosmeticItem.COWBOY_HAT -> {
                drawMesh(cylinderMesh, x, y + 0.02f, z, 1.25f, 0.09f, 1.1f, 0f, 0f, roll, 0.74f, 0.44f, 0.20f, 1f, 0.35f, 0f)
                drawMesh(cylinderMesh, x, y + 0.24f, z, 0.68f, 0.38f, 0.68f, 0f, 0f, roll, 0.62f, 0.36f, 0.15f, 1f, 0.35f, 0f)
            }
            CosmeticItem.PARTY_HAT -> {
                drawMesh(coneMesh, x, y + 0.38f, z, 0.62f, 0.78f, 0.62f, 0f, 0f, roll, 1.0f, 0.30f, 0.72f, 1f, 0.7f, 0.18f)
                drawMesh(sphereMesh, x, y + 0.78f, z, 0.22f, 0.22f, 0.22f, 0f, 0f, 0f, 1.0f, 0.92f, 0.20f, 1f, 0.8f, 0.35f)
            }
            CosmeticItem.GOLDEN_HALO -> {
                drawMesh(torusMesh, x, y + 0.34f, z, 0.86f, 0.86f, 0.86f, 0f, 0f, roll, 1.0f, 0.92f, 0.26f, 1f, 1.0f, 0.75f)
            }
            else -> {}
        }
    }

    private fun drawEquippedGlasses(glasses: CosmeticItem?, x: Float, y: Float, z: Float, roll: Float) {
        if (glasses == null) return
        val (r, g, b) = when (glasses) {
            CosmeticItem.SUNGLASSES -> Triple(0.10f, 0.12f, 0.16f)
            CosmeticItem.STAR_SHADES -> Triple(1.0f, 0.84f, 0.08f)
            CosmeticItem.NEON_VISOR -> Triple(0.04f, 0.95f, 1.0f)
            else -> Triple(0.15f, 0.15f, 0.2f)
        }
        drawMesh(boxMesh, x, y, z, 0.84f, 0.24f, 0.18f, 0f, 0f, roll, r, g, b, 0.95f, 0.95f, 0.35f)
    }

    private fun drawParticles() {
        for (p in worldState.particles) {
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            val s = p.size * (0.4f + alpha * 0.8f)
            drawMesh(sphereMesh, p.x, p.y, p.z, s, s, s, 0f, 0f, 0f, p.r, p.g, p.b, alpha, 0.6f, 0.65f)
        }
    }

    private fun drawMesh(
        mesh: GlMesh,
        tx: Float, ty: Float, tz: Float,
        sx: Float, sy: Float, sz: Float,
        rx: Float, ry: Float, rz: Float,
        r: Float, g: Float, b: Float, a: Float,
        gloss: Float,
        emissive: Float
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, tx, ty, tz)
        if (ry != 0f) Matrix.rotateM(modelMatrix, 0, ry, 0f, 1f, 0f)
        if (rx != 0f) Matrix.rotateM(modelMatrix, 0, rx, 1f, 0f, 0f)
        if (rz != 0f) Matrix.rotateM(modelMatrix, 0, rz, 0f, 0f, 1f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)

        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        GLES20.glUniformMatrix4fv(uMVPMatrix, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelMatrix, 1, false, modelMatrix, 0)
        GLES20.glUniform4f(uColor, r, g, b, a)
        GLES20.glUniform1f(uGloss, gloss)
        GLES20.glUniform1f(uEmissive, emissive)

        mesh.draw(aPosition, aNormal)
    }
}
