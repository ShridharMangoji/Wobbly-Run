package com.example.engine

import com.example.audio.SfxType
import com.example.model.ActivePowerUp
import com.example.model.CosmeticItem
import com.example.model.JellyCharacter
import com.example.model.ObstacleType
import com.example.model.PowerUpType
import com.example.model.RunHudState
import com.example.model.WorldTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

enum class CoinVariant(val value: Int, val glR: Float, val glG: Float, val glB: Float, val scale: Float) {
    GOLD(1, 1.0f, 0.82f, 0.14f, 0.62f),
    SILVER(2, 0.82f, 0.90f, 1.0f, 0.66f),
    SPECIAL(5, 1.0f, 0.25f, 0.85f, 0.80f)
}

data class ObstacleEntity(
    val id: Int,
    val type: ObstacleType,
    var lane: Int, // -1, 0, 1
    var x: Float,
    var y: Float,
    var z: Float,
    val phase: Float,
    var active: Boolean = true,
    var triggeredFall: Float = 0f
)

data class CoinEntity(
    var x: Float,
    var y: Float,
    var z: Float,
    val variant: CoinVariant,
    var collected: Boolean = false
)

data class PowerUpEntity(
    val type: PowerUpType,
    var x: Float,
    var y: Float,
    var z: Float,
    var collected: Boolean = false
)

data class SceneryProp(
    var side: Int, // -1 left, +1 right
    var xOffset: Float,
    var yOffset: Float,
    var z: Float,
    var scale: Float,
    var variant: Int
)

data class Particle3D(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    var r: Float,
    var g: Float,
    var b: Float,
    var size: Float,
    var life: Float,
    var maxLife: Float
)

data class RunSummary(
    val score: Int,
    val coins: Int,
    val meters: Int,
    val jumps: Int,
    val slides: Int,
    val powerUps: Int,
    val hitCause: String
)

interface RunnerEventsListener {
    fun onHudUpdate(hud: RunHudState)
    fun onPlaySfx(sfx: SfxType)
    fun onVibrate(ms: Long)
    fun onWorldChanged(world: WorldTheme)
    fun onRunEnded(summary: RunSummary)
}

class RunnerWorldState(
    var character: JellyCharacter = JellyCharacter.PINK,
    var hat: CosmeticItem? = null,
    var glasses: CosmeticItem? = null,
    var trail: CosmeticItem? = null,
    var effect: CosmeticItem? = null,
    var startWorld: WorldTheme = WorldTheme.SKY_WORLD,
    private val listener: RunnerEventsListener
) {
    companion object {
        const val LANE_SPACING = 2.25f
        const val BASE_SPEED = 18.5f
        const val MAX_SPEED = 36.0f
        const val GRAVITY = -35.0f
        const val JUMP_VELOCITY = 13.6f
        const val WORLD_SWITCH_METERS = 380
        const val TRACK_SEGMENT_LEN = 6.0f
        const val TRACK_SEGMENT_COUNT = 24
    }

    private val rng = Random(System.currentTimeMillis())
    private var nextObstacleId = 1

    // Player physics & animation
    var targetLane: Int = 0
    var playerX: Float = 0f
    var playerY: Float = 0f
    var playerVy: Float = 0f
    var laneTilt: Float = 0f
    var isSliding: Boolean = false
    var slideTimer: Float = 0f
    var squashY: Float = 1f
    var squashXZ: Float = 1f
    var runCycle: Float = 0f
    var blinkTimer: Float = 2.4f
    var isBlinking: Boolean = false
    var invincibleTimer: Float = 0f
    var hitShakeTimer: Float = 0f
    var gameOverTimer: Float = 0f

    // World & run progression
    var elapsedTime: Float = 0f
    var distanceFloat: Float = 0f
    var trackScroll: Float = 0f
    var currentSpeed: Float = BASE_SPEED
    var score: Int = 0
    var runCoins: Int = 0
    var runJumps: Int = 0
    var runSlides: Int = 0
    var runPowerUps: Int = 0
    var isPaused: Boolean = false
    var isGameOver: Boolean = false
    var hitCause: String = ""

    var currentWorld: WorldTheme = startWorld
    private var currentWorldIndex: Int = WorldTheme.entries.indexOf(startWorld)
    private var nextWorldSwitchMeters: Int = WORLD_SWITCH_METERS
    private var worldBannerTimer: Float = 0f
    private var worldBannerText: String? = null

    private var footstepTimer: Float = 0f
    private var hudSyncTimer: Float = 0f
    private var trailTimer: Float = 0f
    private var weatherTimer: Float = 0f

    // Active power-ups
    val activePowerUps = LinkedHashMap<PowerUpType, Float>()

    // Dynamic world entities
    val obstacles = ArrayList<ObstacleEntity>(48)
    val coins = ArrayList<CoinEntity>(96)
    val powerUps = ArrayList<PowerUpEntity>(8)
    val scenery = ArrayList<SceneryProp>(48)
    val particles = ArrayList<Particle3D>(140)

    private var nextSpawnZ: Float = -26f

    init {
        resetRun()
    }

    fun resetRun() {
        targetLane = 0
        playerX = 0f
        playerY = 0f
        playerVy = 0f
        laneTilt = 0f
        isSliding = false
        slideTimer = 0f
        squashY = 1f
        squashXZ = 1f
        runCycle = 0f
        invincibleTimer = 0.8f
        hitShakeTimer = 0f
        gameOverTimer = 0f

        elapsedTime = 0f
        distanceFloat = 0f
        trackScroll = 0f
        currentSpeed = BASE_SPEED
        score = 0
        runCoins = 0
        runJumps = 0
        runSlides = 0
        runPowerUps = 0
        isPaused = false
        isGameOver = false
        hitCause = ""

        currentWorld = startWorld
        currentWorldIndex = WorldTheme.entries.indexOf(startWorld)
        nextWorldSwitchMeters = WORLD_SWITCH_METERS
        worldBannerText = currentWorld.displayName
        worldBannerTimer = 2.2f

        activePowerUps.clear()
        obstacles.clear()
        coins.clear()
        powerUps.clear()
        particles.clear()
        scenery.clear()

        // Populate initial roadside scenery
        for (i in 0 until 26) {
            val z = 12f - i * 5.2f
            scenery.add(
                SceneryProp(
                    side = -1,
                    xOffset = 6.2f + rng.nextFloat() * 5.5f,
                    yOffset = (rng.nextFloat() - 0.35f) * 2.2f,
                    z = z,
                    scale = 0.85f + rng.nextFloat() * 0.9f,
                    variant = rng.nextInt(3)
                )
            )
            scenery.add(
                SceneryProp(
                    side = 1,
                    xOffset = 6.2f + rng.nextFloat() * 5.5f,
                    yOffset = (rng.nextFloat() - 0.35f) * 2.2f,
                    z = z - 2.3f,
                    scale = 0.85f + rng.nextFloat() * 0.9f,
                    variant = rng.nextInt(3)
                )
            )
        }

        // Spawn initial welcoming coin line & obstacles further ahead
        spawnCoinLine(lane = 0, startZ = -14f, count = 5, arc = false)
        nextSpawnZ = -30f
        while (nextSpawnZ > -118f) {
            spawnNextPattern()
        }

        listener.onWorldChanged(currentWorld)
        emitHud()
    }

    fun revivePlayer() {
        isGameOver = false
        isPaused = false
        gameOverTimer = 0f
        playerY = 0f
        playerVy = 0f
        isSliding = false
        invincibleTimer = 2.8f
        // Clear any obstacles right near the player
        obstacles.removeAll { it.z > -22f && it.z < 6f }
        spawnBurst(playerX, 1.0f, 0f, 0.2f, 0.95f, 1.0f, 18)
        listener.onPlaySfx(SfxType.SHIELD)
        emitHud()
    }

    fun moveLeft() {
        if (isPaused || isGameOver) return
        if (targetLane > -1) {
            targetLane--
            laneTilt = 22f
            listener.onPlaySfx(SfxType.CLICK)
        }
    }

    fun moveRight() {
        if (isPaused || isGameOver) return
        if (targetLane < 1) {
            targetLane++
            laneTilt = -22f
            listener.onPlaySfx(SfxType.CLICK)
        }
    }

    fun jump() {
        if (isPaused || isGameOver) return
        if (activePowerUps.containsKey(PowerUpType.FLYING_WINGS)) return
        if (playerY <= 0.08f) {
            playerVy = JUMP_VELOCITY
            isSliding = false
            slideTimer = 0f
            squashY = 1.32f
            squashXZ = 0.78f
            runJumps++
            spawnBurst(playerX, 0.1f, 0.2f, 0.95f, 0.95f, 1.0f, 8)
            listener.onPlaySfx(SfxType.JUMP)
        }
    }

    fun slide() {
        if (isPaused || isGameOver) return
        if (activePowerUps.containsKey(PowerUpType.FLYING_WINGS)) return
        if (playerY > 0.15f) {
            // Fast slam drop from mid-air
            playerVy = -22f
        }
        isSliding = true
        slideTimer = 0.68f
        squashY = 0.56f
        squashXZ = 1.32f
        runSlides++
        listener.onPlaySfx(SfxType.SLIDE)
    }

    fun update(rawDt: Float) {
        val dt = rawDt.coerceIn(0.001f, 0.05f)
        if (isPaused) return

        elapsedTime += dt
        updateParticles(dt)

        if (isGameOver) {
            gameOverTimer += dt
            if (hitShakeTimer > 0f) hitShakeTimer = (hitShakeTimer - dt).coerceAtLeast(0f)
            return
        }

        // Difficulty ramp & power-up speed
        val baseRamp = (BASE_SPEED + distanceFloat * 0.009f).coerceAtMost(MAX_SPEED)
        val hasSpeedBoost = activePowerUps.containsKey(PowerUpType.SPEED_BOOST)
        val hasWings = activePowerUps.containsKey(PowerUpType.FLYING_WINGS)
        currentSpeed = when {
            hasSpeedBoost -> (baseRamp * 1.58f).coerceAtMost(46f)
            hasWings -> (baseRamp * 1.28f).coerceAtMost(40f)
            else -> baseRamp
        }

        val dz = currentSpeed * dt
        distanceFloat += dz * 0.45f
        trackScroll = (trackScroll + dz) % TRACK_SEGMENT_LEN
        score = (distanceFloat * 10f).toInt() + runCoins * 15

        // World progression
        val metersInt = distanceFloat.toInt()
        if (metersInt >= nextWorldSwitchMeters) {
            nextWorldSwitchMeters += WORLD_SWITCH_METERS
            currentWorldIndex = (currentWorldIndex + 1) % WorldTheme.entries.size
            currentWorld = WorldTheme.entries[currentWorldIndex]
            worldBannerText = currentWorld.displayName
            worldBannerTimer = 2.6f
            spawnBurst(playerX, playerY + 1.2f, 0f, 1.0f, 0.85f, 0.2f, 20)
            listener.onPlaySfx(SfxType.CELEBRATION)
            listener.onWorldChanged(currentWorld)
        }
        if (worldBannerTimer > 0f) {
            worldBannerTimer -= dt
            if (worldBannerTimer <= 0f) worldBannerText = null
        }

        // Power-up timers
        val expiredPowerUps = ArrayList<PowerUpType>()
        for ((type, rem) in activePowerUps) {
            val next = rem - dt
            if (next <= 0f) expiredPowerUps.add(type) else activePowerUps[type] = next
        }
        for (ex in expiredPowerUps) {
            activePowerUps.remove(ex)
            if (ex == PowerUpType.FLYING_WINGS) {
                invincibleTimer = maxOf(invincibleTimer, 1.3f)
            }
        }

        // Timers
        if (invincibleTimer > 0f) invincibleTimer = (invincibleTimer - dt).coerceAtLeast(0f)
        if (hitShakeTimer > 0f) hitShakeTimer = (hitShakeTimer - dt).coerceAtLeast(0f)

        // Blink animation
        blinkTimer -= dt
        if (blinkTimer <= 0f) {
            isBlinking = !isBlinking
            blinkTimer = if (isBlinking) 0.13f else (2.2f + rng.nextFloat() * 2.5f)
        }

        // Horizontal lane spring
        val desiredX = targetLane * LANE_SPACING
        val dx = desiredX - playerX
        playerX += dx * (15.5f * dt).coerceAtMost(1f)
        laneTilt += (dx * -7.5f - laneTilt) * (12f * dt).coerceAtMost(1f)

        // Vertical movement (Flying Wings vs Jump/Gravity)
        if (hasWings) {
            val targetFlyY = 3.25f + sin(elapsedTime * 5.0f) * 0.28f
            playerY += (targetFlyY - playerY) * (7.5f * dt).coerceAtMost(1f)
            playerVy = 0f
            isSliding = false
        } else {
            val prevY = playerY
            playerY += playerVy * dt
            playerVy += GRAVITY * dt
            if (playerY <= 0f) {
                playerY = 0f
                if (prevY > 0.2f) {
                    squashY = 0.72f
                    squashXZ = 1.24f
                    spawnBurst(playerX, 0.08f, 0.1f, 0.92f, 0.90f, 0.85f, 7)
                    listener.onPlaySfx(SfxType.LAND)
                }
                playerVy = 0f
            }
        }

        // Slide timer
        if (isSliding) {
            slideTimer -= dt
            if (slideTimer <= 0f) {
                isSliding = false
            }
        }

        // Squash & stretch recovery
        val targetSquashY = if (isSliding) 0.54f else 1.0f
        val targetSquashXZ = if (isSliding) 1.28f else 1.0f
        squashY += (targetSquashY - squashY) * (10f * dt).coerceAtMost(1f)
        squashXZ += (targetSquashXZ - squashXZ) * (10f * dt).coerceAtMost(1f)

        // Run animation cycle & soft footsteps
        runCycle += dt * (currentSpeed * 0.62f)
        if (playerY <= 0.05f && !isSliding && !hasWings) {
            footstepTimer -= dt
            if (footstepTimer <= 0f) {
                footstepTimer = (0.34f * BASE_SPEED / currentSpeed).coerceIn(0.18f, 0.36f)
                listener.onPlaySfx(SfxType.FOOTSTEP)
            }
        }

        // Cosmetic trail & effect particles
        trailTimer -= dt
        if (trailTimer <= 0f) {
            trailTimer = 0.045f
            emitCosmeticTrail()
        }

        // Environmental weather particles
        weatherTimer -= dt
        if (weatherTimer <= 0f) {
            weatherTimer = 0.08f
            emitWorldWeather()
        }

        // Scroll scenery
        for (prop in scenery) {
            prop.z += dz
            if (prop.z > 16f) {
                prop.z -= 135f
                prop.xOffset = 6.2f + rng.nextFloat() * 5.8f
                prop.scale = 0.85f + rng.nextFloat() * 0.95f
                prop.variant = rng.nextInt(3)
            }
        }

        // Scroll & animate obstacles
        val obsIter = obstacles.iterator()
        while (obsIter.hasNext()) {
            val obs = obsIter.next()
            obs.z += dz
            when (obs.type) {
                ObstacleType.MOVING_BLOCK, ObstacleType.MOVING_BRIDGE -> {
                    obs.x = sin(elapsedTime * 2.3f + obs.phase) * LANE_SPACING
                }
                ObstacleType.ROLLING_BALL -> {
                    obs.z += 6.5f * dt
                }
                ObstacleType.FALLING_PLATFORM -> {
                    if (obs.z > -16f) {
                        obs.triggeredFall = (obs.triggeredFall + dt * 1.4f).coerceAtMost(1.0f)
                        obs.y = -obs.triggeredFall * obs.triggeredFall * 2.6f
                    }
                }
                ObstacleType.SWINGING_PENDULUM -> {
                    obs.x = obs.lane * LANE_SPACING + sin(elapsedTime * 3.1f + obs.phase) * 1.65f
                }
                else -> {}
            }

            if (obs.z > 14f) {
                obsIter.remove()
            } else if (obs.active) {
                checkObstacleCollision(obs, hasSpeedBoost, hasWings)
            }
        }

        // Scroll & collect coins
        val hasMagnet = activePowerUps.containsKey(PowerUpType.COIN_MAGNET)
        val coinIter = coins.iterator()
        while (coinIter.hasNext()) {
            val coin = coinIter.next()
            coin.z += dz
            if (hasMagnet && !coin.collected && coin.z > -16f && coin.z < 3f) {
                val pull = (12f * dt).coerceAtMost(1f)
                coin.x += (playerX - coin.x) * pull
                coin.y += ((playerY + 0.85f) - coin.y) * pull
                coin.z += (0f - coin.z) * (pull * 0.7f)
            }
            if (!coin.collected) {
                val cdx = abs(coin.x - playerX)
                val cdy = abs(coin.y - (playerY + 0.85f))
                val cdz = abs(coin.z)
                if (cdx < 1.15f && cdy < 1.35f && cdz < 1.25f) {
                    coin.collected = true
                    runCoins += coin.variant.value
                    spawnBurst(coin.x, coin.y, coin.z, coin.variant.glR, coin.variant.glG, coin.variant.glB, 6)
                    listener.onPlaySfx(SfxType.COIN)
                }
            }
            if (coin.collected || coin.z > 10f) {
                coinIter.remove()
            }
        }

        // Scroll & collect power-ups
        val puIter = powerUps.iterator()
        while (puIter.hasNext()) {
            val pu = puIter.next()
            pu.z += dz
            if (!pu.collected) {
                val pdx = abs(pu.x - playerX)
                val pdy = abs(pu.y - (playerY + 0.9f))
                val pdz = abs(pu.z)
                if (pdx < 1.25f && pdy < 1.45f && pdz < 1.35f) {
                    pu.collected = true
                    activatePowerUp(pu.type)
                }
            }
            if (pu.collected || pu.z > 10f) {
                puIter.remove()
            }
        }

        // Spawn ahead endlessly
        nextSpawnZ += dz
        while (nextSpawnZ > -115f) {
            spawnNextPattern()
        }

        // Periodic HUD emission (~15Hz to keep Compose buttery smooth)
        hudSyncTimer += dt
        if (hudSyncTimer >= 0.065f) {
            hudSyncTimer = 0f
            emitHud()
        }
    }

    private fun activatePowerUp(type: PowerUpType) {
        activePowerUps[type] = type.durationSec
        runPowerUps++
        spawnBurst(playerX, playerY + 1.0f, 0f, type.glR, type.glG, type.glB, 16)
        listener.onVibrate(28L)
        when (type) {
            PowerUpType.COIN_MAGNET -> listener.onPlaySfx(SfxType.MAGNET)
            PowerUpType.SHIELD -> listener.onPlaySfx(SfxType.SHIELD)
            PowerUpType.SPEED_BOOST -> listener.onPlaySfx(SfxType.SPEED_BOOST)
            PowerUpType.FLYING_WINGS -> {
                listener.onPlaySfx(SfxType.WINGS)
                // Spawn bonus aerial coin ribbon
                for (i in 0 until 14) {
                    val lane = (i / 4) % 3 - 1
                    coins.add(
                        CoinEntity(
                            x = lane * LANE_SPACING,
                            y = 3.55f,
                            z = -12f - i * 3.2f,
                            variant = if (i % 5 == 0) CoinVariant.SPECIAL else CoinVariant.GOLD
                        )
                    )
                }
            }
        }
        emitHud()
    }

    private fun checkObstacleCollision(obs: ObstacleEntity, hasSpeedBoost: Boolean, hasWings: Boolean) {
        if (hasWings && playerY > 2.3f) return
        val zHalf = when (obs.type) {
            ObstacleType.ROAD_GAP, ObstacleType.FALLING_PLATFORM, ObstacleType.MOVING_BRIDGE -> 1.45f
            else -> 0.88f
        }
        if (abs(obs.z) > zHalf) return

        val playerTop = playerY + if (isSliding) 0.65f else 1.55f
        val playerBottom = playerY

        val hit = when (obs.type) {
            ObstacleType.WOODEN_BLOCK, ObstacleType.MOVING_BLOCK, ObstacleType.GIANT_FAN -> {
                abs(obs.x - playerX) < 1.05f && playerBottom < 1.55f
            }
            ObstacleType.JUMP_OBSTACLE, ObstacleType.SPINNING_BAR -> {
                val width = if (obs.type == ObstacleType.SPINNING_BAR) 1.55f else 1.05f
                abs(obs.x - playerX) < width && playerBottom < 0.92f
            }
            ObstacleType.LOW_CEILING_BARRIER -> {
                abs(obs.x - playerX) < 1.25f && playerTop > 0.95f && playerBottom < 2.2f
            }
            ObstacleType.ROAD_GAP, ObstacleType.FALLING_PLATFORM -> {
                val laneWidth = 1.05f
                abs(obs.x - playerX) < laneWidth && playerBottom < 0.22f
            }
            ObstacleType.MOVING_BRIDGE -> {
                // Safe only when on the bridge or jumping over the gap
                abs(obs.x - playerX) > 1.15f && playerBottom < 0.22f
            }
            ObstacleType.ROLLING_BALL -> {
                abs(obs.x - playerX) < 1.0f && playerBottom < 1.35f
            }
            ObstacleType.ROTATING_HAMMER, ObstacleType.SWINGING_PENDULUM -> {
                abs(obs.x - playerX) < 1.05f && playerBottom < 1.65f
            }
            ObstacleType.SLIDING_GATE -> {
                val openAmount = abs(sin(elapsedTime * 2.6f + obs.phase))
                openAmount < 0.42f && abs(obs.x - playerX) < 1.15f && playerBottom < 1.85f
            }
            ObstacleType.ROTATING_BARRIER -> {
                val sweep = abs(sin(elapsedTime * 2.8f + obs.phase))
                abs(obs.x - playerX) < (0.65f + sweep * 0.9f) && playerBottom < 1.35f
            }
            ObstacleType.MOVING_LASER_GATE -> {
                val laserOn = sin(elapsedTime * 3.4f + obs.phase) > -0.15f
                laserOn && abs(obs.x - playerX) < 1.12f && playerTop > 0.9f && playerBottom < 1.75f
            }
        }

        if (!hit) return

        if (hasSpeedBoost) {
            obs.active = false
            score += 50
            spawnBurst(obs.x, 1.0f, obs.z, 1.0f, 0.78f, 0.15f, 14)
            listener.onPlaySfx(SfxType.COLLISION)
            listener.onVibrate(20L)
            return
        }

        if (invincibleTimer > 0f) return

        if (activePowerUps.containsKey(PowerUpType.SHIELD)) {
            activePowerUps.remove(PowerUpType.SHIELD)
            obs.active = false
            invincibleTimer = 1.4f
            hitShakeTimer = 0.25f
            spawnBurst(playerX, playerY + 1.0f, 0f, 0.0f, 0.92f, 1.0f, 20)
            listener.onPlaySfx(SfxType.COLLISION)
            listener.onVibrate(45L)
            emitHud()
            return
        }

        // Trigger Game Over!
        isGameOver = true
        hitShakeTimer = 0.42f
        hitCause = obs.type.label
        spawnBurst(playerX, playerY + 1.0f, 0f, 1.0f, 0.88f, 0.18f, 24)
        listener.onPlaySfx(SfxType.COLLISION)
        listener.onPlaySfx(SfxType.GAME_OVER)
        listener.onVibrate(95L)
        emitHud()
        listener.onRunEnded(
            RunSummary(
                score = score,
                coins = runCoins,
                meters = distanceFloat.toInt(),
                jumps = runJumps,
                slides = runSlides,
                powerUps = runPowerUps,
                hitCause = hitCause
            )
        )
    }

    private fun spawnNextPattern() {
        val spacing = (14.5f + currentSpeed * 0.24f).coerceIn(17.5f, 25.0f)
        val z = nextSpawnZ
        nextSpawnZ -= spacing

        // Pick from all 15 obstacles progressively (first 80m keeps simple iconic ones, then full 15 mix!)
        val pool = if (distanceFloat < 55f) {
            listOf(
                ObstacleType.WOODEN_BLOCK,
                ObstacleType.JUMP_OBSTACLE,
                ObstacleType.LOW_CEILING_BARRIER,
                ObstacleType.ROLLING_BALL,
                ObstacleType.MOVING_BLOCK
            )
        } else {
            ObstacleType.entries
        }

        val type = pool[rng.nextInt(pool.size)]
        val safeLane = rng.nextInt(3) - 1 // Guaranteed passable lane

        when (type) {
            ObstacleType.WOODEN_BLOCK, ObstacleType.GIANT_FAN -> {
                // Block 1 or 2 lanes, NEVER all 3
                val blockCount = if (rng.nextFloat() < 0.55f) 2 else 1
                val candidates = listOf(-1, 0, 1).filter { it != safeLane }.shuffled(rng)
                for (i in 0 until blockCount) {
                    val lane = candidates[i]
                    obstacles.add(
                        ObstacleEntity(
                            id = nextObstacleId++,
                            type = type,
                            lane = lane,
                            x = lane * LANE_SPACING,
                            y = 0f,
                            z = z,
                            phase = rng.nextFloat() * 6.28f
                        )
                    )
                }
                spawnCoinLine(safeLane, z + 3.5f, 5, arc = false)
            }
            ObstacleType.JUMP_OBSTACLE, ObstacleType.LOW_CEILING_BARRIER, ObstacleType.SPINNING_BAR -> {
                // Place across 1 or 2 lanes (plus coins showing jump arc or low slide path!)
                val targetLane = rng.nextInt(3) - 1
                obstacles.add(
                    ObstacleEntity(
                        id = nextObstacleId++,
                        type = type,
                        lane = targetLane,
                        x = targetLane * LANE_SPACING,
                        y = 0f,
                        z = z,
                        phase = rng.nextFloat() * 6.28f
                    )
                )
                if (type == ObstacleType.JUMP_OBSTACLE || type == ObstacleType.SPINNING_BAR) {
                    spawnCoinLine(targetLane, z + 3.2f, 5, arc = true)
                } else {
                    spawnCoinLine(targetLane, z + 3.0f, 4, arc = false, low = true)
                }
            }
            ObstacleType.ROAD_GAP, ObstacleType.FALLING_PLATFORM -> {
                val lane = rng.nextInt(3) - 1
                obstacles.add(
                    ObstacleEntity(
                        id = nextObstacleId++,
                        type = type,
                        lane = lane,
                        x = lane * LANE_SPACING,
                        y = 0f,
                        z = z,
                        phase = rng.nextFloat() * 6.28f
                    )
                )
                spawnCoinLine(lane, z + 3.0f, 5, arc = true)
            }
            else -> {
                val lane = rng.nextInt(3) - 1
                obstacles.add(
                    ObstacleEntity(
                        id = nextObstacleId++,
                        type = type,
                        lane = lane,
                        x = lane * LANE_SPACING,
                        y = 0f,
                        z = z,
                        phase = rng.nextFloat() * 6.28f
                    )
                )
                spawnCoinLine(safeLane, z + 3.0f, 4, arc = false)
            }
        }

        // Occasional Power-Up spawn
        if (rng.nextFloat() < 0.22f) {
            val puType = PowerUpType.entries[rng.nextInt(PowerUpType.entries.size)]
            powerUps.add(
                PowerUpEntity(
                    type = puType,
                    x = safeLane * LANE_SPACING,
                    y = 1.25f,
                    z = z - spacing * 0.48f
                )
            )
        }
    }

    private fun spawnCoinLine(
        lane: Int,
        startZ: Float,
        count: Int,
        arc: Boolean,
        low: Boolean = false
    ) {
        val specialIndex = if (rng.nextFloat() < 0.18f) count / 2 else -1
        for (i in 0 until count) {
            val t = if (count > 1) i.toFloat() / (count - 1) else 0.5f
            val y = when {
                arc -> 1.0f + sin(t * PI).toFloat() * 2.15f
                low -> 0.55f
                else -> 1.0f
            }
            val variant = when {
                i == specialIndex -> CoinVariant.SPECIAL
                rng.nextFloat() < 0.22f -> CoinVariant.SILVER
                else -> CoinVariant.GOLD
            }
            coins.add(
                CoinEntity(
                    x = lane * LANE_SPACING,
                    y = y,
                    z = startZ - i * 1.9f,
                    variant = variant
                )
            )
        }
    }

    private fun emitCosmeticTrail() {
        val t = trail ?: if (activePowerUps.containsKey(PowerUpType.SPEED_BOOST)) CosmeticItem.FIRE_TRAIL else null
        if (t == null && effect == null) return
        val (r, g, b) = when (t) {
            CosmeticItem.RAINBOW_TRAIL -> {
                val hue = (elapsedTime * 3.0f) % 3f
                when {
                    hue < 1f -> Triple(1.0f, hue, 0.2f)
                    hue < 2f -> Triple(0.2f, 1.0f, hue - 1f)
                    else -> Triple(hue - 2f, 0.25f, 1.0f)
                }
            }
            CosmeticItem.STAR_TRAIL -> Triple(1.0f, 0.90f, 0.20f)
            CosmeticItem.FIRE_TRAIL -> Triple(1.0f, 0.36f, 0.08f)
            else -> Triple(0.65f, 0.92f, 1.0f)
        }
        if (particles.size < 130) {
            particles.add(
                Particle3D(
                    x = playerX + (rng.nextFloat() - 0.5f) * 0.55f,
                    y = playerY + 0.55f + rng.nextFloat() * 0.45f,
                    z = 0.55f,
                    vx = (rng.nextFloat() - 0.5f) * 0.9f,
                    vy = 0.6f + rng.nextFloat() * 0.8f,
                    vz = currentSpeed * 0.35f,
                    r = r, g = g, b = b,
                    size = 0.26f,
                    life = 0.48f,
                    maxLife = 0.48f
                )
            )
        }
    }

    private fun emitWorldWeather() {
        if (particles.size >= 130) return
        when (currentWorld) {
            WorldTheme.SNOW_WORLD -> {
                particles.add(
                    Particle3D(
                        x = (rng.nextFloat() - 0.5f) * 16f,
                        y = 7.5f,
                        z = -18f - rng.nextFloat() * 25f,
                        vx = -0.6f, vy = -2.4f, vz = currentSpeed * 0.5f,
                        r = 1f, g = 1f, b = 1f, size = 0.16f, life = 2.4f, maxLife = 2.4f
                    )
                )
            }
            WorldTheme.LAVA_WORLD -> {
                particles.add(
                    Particle3D(
                        x = (rng.nextFloat() - 0.5f) * 14f,
                        y = -0.4f,
                        z = -14f - rng.nextFloat() * 25f,
                        vx = (rng.nextFloat() - 0.5f) * 1.4f, vy = 3.2f, vz = currentSpeed * 0.4f,
                        r = 1f, g = 0.45f, b = 0.08f, size = 0.18f, life = 1.6f, maxLife = 1.6f
                    )
                )
            }
            WorldTheme.NEON_CITY -> {
                val cyan = rng.nextBoolean()
                particles.add(
                    Particle3D(
                        x = (rng.nextFloat() - 0.5f) * 15f,
                        y = 1.5f + rng.nextFloat() * 5f,
                        z = -24f - rng.nextFloat() * 25f,
                        vx = 0f, vy = 0.4f, vz = currentSpeed * 0.65f,
                        r = if (cyan) 0.05f else 1.0f,
                        g = if (cyan) 0.95f else 0.18f,
                        b = 1.0f,
                        size = 0.15f, life = 1.3f, maxLife = 1.3f
                    )
                )
            }
            else -> {}
        }
    }

    private fun spawnBurst(x: Float, y: Float, z: Float, r: Float, g: Float, b: Float, count: Int) {
        repeat(count) {
            if (particles.size < 140) {
                particles.add(
                    Particle3D(
                        x = x,
                        y = y,
                        z = z,
                        vx = (rng.nextFloat() - 0.5f) * 6.5f,
                        vy = 2.0f + rng.nextFloat() * 5.2f,
                        vz = (rng.nextFloat() - 0.5f) * 5.0f,
                        r = r, g = g, b = b,
                        size = 0.22f + rng.nextFloat() * 0.16f,
                        life = 0.55f,
                        maxLife = 0.55f
                    )
                )
            }
        }
    }

    private fun updateParticles(dt: Float) {
        val iter = particles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.z += p.vz * dt
            p.life -= dt
            if (p.life <= 0f) iter.remove()
        }
    }

    private fun emitHud() {
        val powerList = activePowerUps.map { (type, rem) ->
            ActivePowerUp(type, rem, type.durationSec)
        }
        listener.onHudUpdate(
            RunHudState(
                score = score,
                runCoins = runCoins,
                distanceMeters = distanceFloat.toInt(),
                speedMultiplier = currentSpeed / BASE_SPEED,
                currentWorld = currentWorld,
                activePowerUps = powerList,
                isPaused = isPaused,
                isGameOver = isGameOver,
                hitCause = hitCause,
                worldBannerText = worldBannerText
            )
        )
    }
}
