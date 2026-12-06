package com.example.model

import androidx.compose.ui.graphics.Color

enum class GameScreen {
    SPLASH,
    MAIN_MENU,
    CHARACTER_SELECT,
    GAMEPLAY,
    GAME_OVER,
    CHARACTER_SHOP,
    COSMETIC_SHOP,
    DAILY_REWARDS,
    SETTINGS,
    ACHIEVEMENTS
}

enum class JellyCharacter(
    val id: String,
    val displayName: String,
    val tagline: String,
    val price: Int,
    val primaryColor: Color,
    val highlightColor: Color,
    val shadowColor: Color,
    val glR: Float,
    val glG: Float,
    val glB: Float
) {
    PINK(
        id = "pink_jelly",
        displayName = "Pink Jelly",
        tagline = "Friendly & Energetic",
        price = 0,
        primaryColor = Color(0xFFFF36A4),
        highlightColor = Color(0xFFFF9BD5),
        shadowColor = Color(0xFFB30E68),
        glR = 1.0f, glG = 0.21f, glB = 0.64f
    ),
    BLUE(
        id = "blue_jelly",
        displayName = "Blue Jelly",
        tagline = "Cool & Adventurous",
        price = 400,
        primaryColor = Color(0xFF1A9CFF),
        highlightColor = Color(0xFF8CD5FF),
        shadowColor = Color(0xFF0A54B5),
        glR = 0.10f, glG = 0.61f, glB = 1.0f
    ),
    GREEN(
        id = "green_jelly",
        displayName = "Green Jelly",
        tagline = "Energetic & Funny",
        price = 750,
        primaryColor = Color(0xFF2ED948),
        highlightColor = Color(0xFF9BFF9F),
        shadowColor = Color(0xFF108A28),
        glR = 0.18f, glG = 0.85f, glB = 0.28f
    ),
    YELLOW(
        id = "yellow_jelly",
        displayName = "Yellow Jelly",
        tagline = "Cheerful & Playful",
        price = 1100,
        primaryColor = Color(0xFFFFC814),
        highlightColor = Color(0xFFFFED85),
        shadowColor = Color(0xFFC27C00),
        glR = 1.0f, glG = 0.78f, glB = 0.08f
    ),
    PURPLE(
        id = "purple_jelly",
        displayName = "Purple Jelly",
        tagline = "Magical & Mysterious",
        price = 1500,
        primaryColor = Color(0xFFA042FF),
        highlightColor = Color(0xFFD9A6FF),
        shadowColor = Color(0xFF5A11B3),
        glR = 0.63f, glG = 0.26f, glB = 1.0f
    ),
    ORANGE(
        id = "orange_jelly",
        displayName = "Orange Jelly",
        tagline = "Brave & Bold",
        price = 2000,
        primaryColor = Color(0xFFFF771C),
        highlightColor = Color(0xFFFFBD78),
        shadowColor = Color(0xFFB83E00),
        glR = 1.0f, glG = 0.47f, glB = 0.11f
    );

    companion object {
        fun fromId(id: String?): JellyCharacter = entries.find { it.id == id } ?: PINK
    }
}

enum class CosmeticCategory(val label: String) {
    HATS("HATS"),
    GLASSES("GLASSES"),
    TRAILS("TRAILS"),
    EFFECTS("EFFECTS")
}

enum class CosmeticItem(
    val id: String,
    val displayName: String,
    val category: CosmeticCategory,
    val price: Int,
    val accentColor: Color
) {
    // Hats
    CROWN("crown", "Royal Crown", CosmeticCategory.HATS, 500, Color(0xFFFFD028)),
    BASEBALL_CAP("baseball_cap", "Baseball Cap", CosmeticCategory.HATS, 300, Color(0xFFFF3B30)),
    WIZARD_HAT("wizard_hat", "Wizard Hat", CosmeticCategory.HATS, 650, Color(0xFF4B38E8)),
    COWBOY_HAT("cowboy_hat", "Cowboy Hat", CosmeticCategory.HATS, 450, Color(0xFFC47A3A)),
    PARTY_HAT("party_hat", "Party Hat", CosmeticCategory.HATS, 250, Color(0xFFFF4FA3)),
    GOLDEN_HALO("golden_halo", "Golden Halo", CosmeticCategory.HATS, 900, Color(0xFFFFE55C)),

    // Glasses
    SUNGLASSES("sunglasses", "Cool Shades", CosmeticCategory.GLASSES, 350, Color(0xFF263238)),
    STAR_SHADES("star_shades", "Star Glasses", CosmeticCategory.GLASSES, 550, Color(0xFFFFD600)),
    NEON_VISOR("neon_visor", "Neon Visor", CosmeticCategory.GLASSES, 700, Color(0xFF00E5FF)),

    // Trails
    RAINBOW_TRAIL("rainbow_trail", "Rainbow Trail", CosmeticCategory.TRAILS, 600, Color(0xFFFF5E99)),
    STAR_TRAIL("star_trail", "Star Trail", CosmeticCategory.TRAILS, 500, Color(0xFFFFD83B)),
    FIRE_TRAIL("fire_trail", "Fire Trail", CosmeticCategory.TRAILS, 800, Color(0xFFFF5722)),

    // Effects
    SPARKLE_AURA("sparkle_aura", "Sparkle Aura", CosmeticCategory.EFFECTS, 450, Color(0xFF80D8FF)),
    CONFETTI_BURST("confetti_burst", "Confetti Pop", CosmeticCategory.EFFECTS, 650, Color(0xFFFF4081)),
    GALAXY_GLOW("galaxy_glow", "Galaxy Glow", CosmeticCategory.EFFECTS, 950, Color(0xFFB388FF));

    companion object {
        fun fromId(id: String?): CosmeticItem? = entries.find { it.id == id }
    }
}

enum class WorldTheme(
    val id: String,
    val displayName: String,
    val skyR: Float, val skyG: Float, val skyB: Float,
    val trackR: Float, val trackG: Float, val trackB: Float,
    val stripeR: Float, val stripeG: Float, val stripeB: Float,
    val railR: Float, val railG: Float, val railB: Float,
    val propPrimaryR: Float, val propPrimaryG: Float, val propPrimaryB: Float,
    val propSecondaryR: Float, val propSecondaryG: Float, val propSecondaryB: Float,
    val badgeColor: Color
) {
    SKY_WORLD(
        id = "sky", displayName = "Sky World",
        skyR = 0.25f, skyG = 0.65f, skyB = 0.98f,
        trackR = 0.78f, trackG = 0.75f, trackB = 0.70f,
        stripeR = 0.92f, stripeG = 0.89f, stripeB = 0.84f,
        railR = 0.65f, railG = 0.42f, railB = 0.20f,
        propPrimaryR = 0.22f, propPrimaryG = 0.78f, propPrimaryB = 0.35f,
        propSecondaryR = 0.96f, propSecondaryG = 0.97f, propSecondaryB = 1.0f,
        badgeColor = Color(0xFF29B6F6)
    ),
    JUNGLE_WORLD(
        id = "jungle", displayName = "Jungle World",
        skyR = 0.20f, skyG = 0.72f, skyB = 0.56f,
        trackR = 0.52f, trackG = 0.44f, trackB = 0.30f,
        stripeR = 0.34f, stripeG = 0.62f, stripeB = 0.24f,
        railR = 0.38f, railG = 0.26f, railB = 0.12f,
        propPrimaryR = 0.12f, propPrimaryG = 0.65f, propPrimaryB = 0.22f,
        propSecondaryR = 1.0f, propSecondaryG = 0.45f, propSecondaryB = 0.25f,
        badgeColor = Color(0xFF43A047)
    ),
    CANDY_WORLD(
        id = "candy", displayName = "Candy World",
        skyR = 1.0f, skyG = 0.65f, skyB = 0.85f,
        trackR = 0.98f, trackG = 0.85f, trackB = 0.92f,
        stripeR = 0.55f, stripeG = 0.92f, stripeB = 0.88f,
        railR = 0.52f, railG = 0.27f, railB = 0.14f,
        propPrimaryR = 1.0f, propPrimaryG = 0.28f, propPrimaryB = 0.62f,
        propSecondaryR = 1.0f, propSecondaryG = 0.88f, propSecondaryB = 0.28f,
        badgeColor = Color(0xFFEC407A)
    ),
    SNOW_WORLD(
        id = "snow", displayName = "Snow World",
        skyR = 0.48f, skyG = 0.78f, skyB = 0.98f,
        trackR = 0.88f, trackG = 0.95f, trackB = 1.0f,
        stripeR = 0.56f, stripeG = 0.82f, stripeB = 0.98f,
        railR = 0.42f, railG = 0.70f, railB = 0.95f,
        propPrimaryR = 0.16f, propPrimaryG = 0.52f, propPrimaryB = 0.48f,
        propSecondaryR = 0.95f, propSecondaryG = 0.98f, propSecondaryB = 1.0f,
        badgeColor = Color(0xFF26C6DA)
    ),
    LAVA_WORLD(
        id = "lava", displayName = "Lava World",
        skyR = 0.38f, skyG = 0.10f, skyB = 0.12f,
        trackR = 0.26f, trackG = 0.22f, trackB = 0.24f,
        stripeR = 0.98f, stripeG = 0.36f, stripeB = 0.08f,
        railR = 1.0f, railG = 0.48f, railB = 0.05f,
        propPrimaryR = 0.98f, propPrimaryG = 0.26f, propPrimaryB = 0.06f,
        propSecondaryR = 1.0f, propSecondaryG = 0.76f, propSecondaryB = 0.15f,
        badgeColor = Color(0xFFFF5722)
    ),
    NEON_CITY(
        id = "neon", displayName = "Neon City",
        skyR = 0.08f, skyG = 0.06f, skyB = 0.22f,
        trackR = 0.12f, trackG = 0.13f, trackB = 0.26f,
        stripeR = 0.05f, stripeG = 0.92f, stripeB = 0.98f,
        railR = 0.96f, railG = 0.16f, railB = 0.88f,
        propPrimaryR = 0.05f, propPrimaryG = 0.90f, propPrimaryB = 1.0f,
        propSecondaryR = 1.0f, propSecondaryG = 0.18f, propSecondaryB = 0.78f,
        badgeColor = Color(0xFF7C4DFF)
    );

    companion object {
        fun fromId(id: String?): WorldTheme = entries.find { it.id == id } ?: SKY_WORLD
    }
}

enum class ObstacleType(val label: String) {
    WOODEN_BLOCK("Wooden Block"),
    ROTATING_HAMMER("Rotating Hammer"),
    MOVING_BLOCK("Moving Block"),
    ROLLING_BALL("Rolling Ball"),
    SPINNING_BAR("Spinning Bar"),
    SLIDING_GATE("Sliding Gate"),
    ROAD_GAP("Road Gap"),
    FALLING_PLATFORM("Falling Platform"),
    GIANT_FAN("Giant Fan"),
    MOVING_BRIDGE("Moving Bridge"),
    SWINGING_PENDULUM("Swinging Pendulum"),
    ROTATING_BARRIER("Rotating Barrier"),
    JUMP_OBSTACLE("Jump Hurdle"),
    LOW_CEILING_BARRIER("Low Barrier"),
    MOVING_LASER_GATE("Laser Gate")
}

enum class PowerUpType(
    val displayName: String,
    val durationSec: Float,
    val color: Color,
    val glR: Float,
    val glG: Float,
    val glB: Float
) {
    COIN_MAGNET("Coin Magnet", 9.0f, Color(0xFFFF2E63), 1.0f, 0.18f, 0.39f),
    SHIELD("Shield", 10.0f, Color(0xFF00E5FF), 0.0f, 0.90f, 1.0f),
    SPEED_BOOST("Speed Boost", 6.0f, Color(0xFFFFC400), 1.0f, 0.77f, 0.0f),
    FLYING_WINGS("Flying Wings", 7.5f, Color(0xFFB388FF), 0.70f, 0.53f, 1.0f)
}

enum class AchievementId(
    val title: String,
    val description: String,
    val target: Int,
    val rewardCoins: Int
) {
    COIN_COLLECTOR("Coin Collector", "Collect 1,000 coins", 1000, 300),
    SUPER_JUMPER("Super Jumper", "Jump 150 times", 150, 250),
    SPEED_RUNNER("Speed Runner", "Run 5,000 meters", 5000, 500),
    SLIDE_PRO("Slide Master", "Slide 100 times", 100, 250),
    POWER_HUNTER("Power Hunter", "Grab 25 power-ups", 25, 350),
    JELLY_SQUAD("Jelly Squad", "Unlock 3 characters", 3, 600),
    FASHION_STAR("Style Icon", "Unlock 4 cosmetics", 4, 450)
}

data class DailyRewardDef(
    val day: Int,
    val title: String,
    val coins: Int,
    val isSpecialGift: Boolean = false,
    val isGemPack: Boolean = false,
    val isMegaChest: Boolean = false
)

val SEVEN_DAY_REWARDS = listOf(
    DailyRewardDef(1, "150", 150),
    DailyRewardDef(2, "300", 300),
    DailyRewardDef(3, "500", 500, isSpecialGift = true),
    DailyRewardDef(4, "650", 650),
    DailyRewardDef(5, "900", 900, isGemPack = true),
    DailyRewardDef(6, "1200", 1200),
    DailyRewardDef(7, "2500", 2500, isMegaChest = true)
)

enum class GameLanguage(val displayName: String) {
    ENGLISH("English"),
    HINDI("हिन्दी"),
    SPANISH("Español"),
    FRENCH("Français"),
    JAPANESE("日本語");

    companion object {
        fun fromName(name: String?): GameLanguage = entries.find { it.name == name } ?: ENGLISH
    }
}

data class ActivePowerUp(
    val type: PowerUpType,
    val remainingSec: Float,
    val maxSec: Float
)

data class RunHudState(
    val score: Int = 0,
    val runCoins: Int = 0,
    val distanceMeters: Int = 0,
    val speedMultiplier: Float = 1.0f,
    val currentWorld: WorldTheme = WorldTheme.SKY_WORLD,
    val activePowerUps: List<ActivePowerUp> = emptyList(),
    val isPaused: Boolean = false,
    val isGameOver: Boolean = false,
    val hitCause: String = "",
    val worldBannerText: String? = null
)

data class PlayerProfile(
    val coins: Int = 1250,
    val bestScore: Int = 0,
    val totalCoinsCollected: Int = 0,
    val totalJumps: Int = 0,
    val totalSlides: Int = 0,
    val totalMeters: Int = 0,
    val totalPowerUps: Int = 0,
    val gamesPlayed: Int = 0,
    val unlockedCharacters: Set<String> = setOf(JellyCharacter.PINK.id),
    val selectedCharacterId: String = JellyCharacter.PINK.id,
    val unlockedCosmetics: Set<String> = emptySet(),
    val equippedHatId: String? = null,
    val equippedGlassesId: String? = null,
    val equippedTrailId: String? = null,
    val equippedEffectId: String? = null,
    val selectedWorldId: String = WorldTheme.SKY_WORLD.id,
    val rewardStreakDay: Int = 0,
    val lastRewardClaimEpochDay: Long = -1L,
    val claimedAchievements: Set<String> = emptySet(),
    val musicEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val language: GameLanguage = GameLanguage.ENGLISH,
    val adsRemoved: Boolean = false,
    val starterBundleOwned: Boolean = false,
    val processedPurchaseTokens: Set<String> = emptySet()
) {
    val selectedCharacter: JellyCharacter get() = JellyCharacter.fromId(selectedCharacterId)
    val selectedWorld: WorldTheme get() = WorldTheme.fromId(selectedWorldId)
    val equippedHat: CosmeticItem? get() = CosmeticItem.fromId(equippedHatId)
    val equippedGlasses: CosmeticItem? get() = CosmeticItem.fromId(equippedGlassesId)
    val equippedTrail: CosmeticItem? get() = CosmeticItem.fromId(equippedTrailId)
    val equippedEffect: CosmeticItem? get() = CosmeticItem.fromId(equippedEffectId)

    fun achievementProgress(id: AchievementId): Int = when (id) {
        AchievementId.COIN_COLLECTOR -> totalCoinsCollected
        AchievementId.SUPER_JUMPER -> totalJumps
        AchievementId.SPEED_RUNNER -> totalMeters
        AchievementId.SLIDE_PRO -> totalSlides
        AchievementId.POWER_HUNTER -> totalPowerUps
        AchievementId.JELLY_SQUAD -> unlockedCharacters.size
        AchievementId.FASHION_STAR -> unlockedCosmetics.size
    }

    fun isRewardClaimableToday(currentEpochDay: Long): Boolean {
        return lastRewardClaimEpochDay < currentEpochDay
    }
}
