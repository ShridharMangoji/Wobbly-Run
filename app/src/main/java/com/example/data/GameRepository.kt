package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AchievementId
import com.example.model.CosmeticCategory
import com.example.model.CosmeticItem
import com.example.model.GameLanguage
import com.example.model.JellyCharacter
import com.example.model.PlayerProfile
import com.example.model.SEVEN_DAY_REWARDS
import com.example.model.WorldTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _profile = MutableStateFlow(loadProfile())
    val profile: StateFlow<PlayerProfile> = _profile.asStateFlow()

    private fun loadProfile(): PlayerProfile {
        val unlockedChars = prefs.getStringSet(KEY_UNLOCKED_CHARS, null)
            ?.toSet()
            ?: setOf(JellyCharacter.PINK.id)
        val unlockedCosmetics = prefs.getStringSet(KEY_UNLOCKED_COSMETICS, null)
            ?.toSet()
            ?: emptySet()
        val claimedAchievements = prefs.getStringSet(KEY_CLAIMED_ACHIEVEMENTS, null)
            ?.toSet()
            ?: emptySet()

        return PlayerProfile(
            coins = prefs.getInt(KEY_COINS, 1250),
            bestScore = prefs.getInt(KEY_BEST_SCORE, 0),
            totalCoinsCollected = prefs.getInt(KEY_TOTAL_COINS, 0),
            totalJumps = prefs.getInt(KEY_TOTAL_JUMPS, 0),
            totalSlides = prefs.getInt(KEY_TOTAL_SLIDES, 0),
            totalMeters = prefs.getInt(KEY_TOTAL_METERS, 0),
            totalPowerUps = prefs.getInt(KEY_TOTAL_POWERUPS, 0),
            gamesPlayed = prefs.getInt(KEY_GAMES_PLAYED, 0),
            unlockedCharacters = unlockedChars + JellyCharacter.PINK.id,
            selectedCharacterId = prefs.getString(KEY_SELECTED_CHAR, JellyCharacter.PINK.id)
                ?: JellyCharacter.PINK.id,
            unlockedCosmetics = unlockedCosmetics,
            equippedHatId = prefs.getString(KEY_EQUIPPED_HAT, null),
            equippedGlassesId = prefs.getString(KEY_EQUIPPED_GLASSES, null),
            equippedTrailId = prefs.getString(KEY_EQUIPPED_TRAIL, null),
            equippedEffectId = prefs.getString(KEY_EQUIPPED_EFFECT, null),
            selectedWorldId = prefs.getString(KEY_SELECTED_WORLD, WorldTheme.SKY_WORLD.id)
                ?: WorldTheme.SKY_WORLD.id,
            rewardStreakDay = prefs.getInt(KEY_REWARD_STREAK, 0),
            lastRewardClaimEpochDay = prefs.getLong(KEY_LAST_REWARD_DAY, -1L),
            claimedAchievements = claimedAchievements,
            musicEnabled = prefs.getBoolean(KEY_MUSIC, true),
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            vibrationEnabled = prefs.getBoolean(KEY_VIBRATION, true),
            language = GameLanguage.fromName(prefs.getString(KEY_LANGUAGE, GameLanguage.ENGLISH.name)),
            adsRemoved = prefs.getBoolean(KEY_ADS_REMOVED, false),
            starterBundleOwned = prefs.getBoolean(KEY_STARTER_BUNDLE, false),
            processedPurchaseTokens = prefs.getStringSet(KEY_PROCESSED_TOKENS, null)?.toSet() ?: emptySet()
        )
    }

    private fun save(profile: PlayerProfile) {
        prefs.edit()
            .putInt(KEY_COINS, profile.coins)
            .putInt(KEY_BEST_SCORE, profile.bestScore)
            .putInt(KEY_TOTAL_COINS, profile.totalCoinsCollected)
            .putInt(KEY_TOTAL_JUMPS, profile.totalJumps)
            .putInt(KEY_TOTAL_SLIDES, profile.totalSlides)
            .putInt(KEY_TOTAL_METERS, profile.totalMeters)
            .putInt(KEY_TOTAL_POWERUPS, profile.totalPowerUps)
            .putInt(KEY_GAMES_PLAYED, profile.gamesPlayed)
            .putStringSet(KEY_UNLOCKED_CHARS, profile.unlockedCharacters)
            .putString(KEY_SELECTED_CHAR, profile.selectedCharacterId)
            .putStringSet(KEY_UNLOCKED_COSMETICS, profile.unlockedCosmetics)
            .putString(KEY_EQUIPPED_HAT, profile.equippedHatId)
            .putString(KEY_EQUIPPED_GLASSES, profile.equippedGlassesId)
            .putString(KEY_EQUIPPED_TRAIL, profile.equippedTrailId)
            .putString(KEY_EQUIPPED_EFFECT, profile.equippedEffectId)
            .putString(KEY_SELECTED_WORLD, profile.selectedWorldId)
            .putInt(KEY_REWARD_STREAK, profile.rewardStreakDay)
            .putLong(KEY_LAST_REWARD_DAY, profile.lastRewardClaimEpochDay)
            .putStringSet(KEY_CLAIMED_ACHIEVEMENTS, profile.claimedAchievements)
            .putBoolean(KEY_MUSIC, profile.musicEnabled)
            .putBoolean(KEY_SOUND, profile.soundEnabled)
            .putBoolean(KEY_VIBRATION, profile.vibrationEnabled)
            .putString(KEY_LANGUAGE, profile.language.name)
            .putBoolean(KEY_ADS_REMOVED, profile.adsRemoved)
            .putBoolean(KEY_STARTER_BUNDLE, profile.starterBundleOwned)
            .putStringSet(KEY_PROCESSED_TOKENS, profile.processedPurchaseTokens)
            .apply()
    }

    private fun updateProfile(transform: (PlayerProfile) -> PlayerProfile) {
        _profile.update { current ->
            val updated = transform(current)
            save(updated)
            updated
        }
    }

    fun hasProcessedPurchaseToken(token: String): Boolean {
        return _profile.value.processedPurchaseTokens.contains(token)
    }

    fun grantConsumableCoins(token: String, amount: Int): Boolean {
        if (amount <= 0 || hasProcessedPurchaseToken(token)) return false
        updateProfile { p ->
            p.copy(
                coins = p.coins + amount,
                totalCoinsCollected = p.totalCoinsCollected + amount,
                processedPurchaseTokens = p.processedPurchaseTokens + token
            )
        }
        return true
    }

    fun grantRemoveAds(token: String): Boolean {
        if (_profile.value.adsRemoved && hasProcessedPurchaseToken(token)) return false
        updateProfile { p ->
            p.copy(
                adsRemoved = true,
                processedPurchaseTokens = p.processedPurchaseTokens + token
            )
        }
        return true
    }

    fun grantStarterBundle(token: String): Boolean {
        val alreadyOwned = _profile.value.starterBundleOwned
        if (alreadyOwned && hasProcessedPurchaseToken(token)) return false
        val allCharacterIds = JellyCharacter.entries.map { it.id }.toSet()
        updateProfile { p ->
            p.copy(
                coins = if (alreadyOwned) p.coins else p.coins + 2500,
                totalCoinsCollected = if (alreadyOwned) p.totalCoinsCollected else p.totalCoinsCollected + 2500,
                unlockedCharacters = p.unlockedCharacters + allCharacterIds,
                unlockedCosmetics = p.unlockedCosmetics + CosmeticItem.CROWN.id,
                starterBundleOwned = true,
                processedPurchaseTokens = p.processedPurchaseTokens + token
            )
        }
        return true
    }

    fun recordRunCompleted(
        score: Int,
        runCoins: Int,
        meters: Int,
        jumps: Int,
        slides: Int,
        powerUps: Int
    ) {
        updateProfile { p ->
            p.copy(
                coins = p.coins + runCoins,
                bestScore = maxOf(p.bestScore, score),
                totalCoinsCollected = p.totalCoinsCollected + runCoins,
                totalMeters = p.totalMeters + meters,
                totalJumps = p.totalJumps + jumps,
                totalSlides = p.totalSlides + slides,
                totalPowerUps = p.totalPowerUps + powerUps,
                gamesPlayed = p.gamesPlayed + 1
            )
        }
    }

    fun addBonusCoins(amount: Int) {
        if (amount <= 0) return
        updateProfile { p ->
            p.copy(
                coins = p.coins + amount,
                totalCoinsCollected = p.totalCoinsCollected + amount
            )
        }
    }

    fun selectCharacter(character: JellyCharacter): Boolean {
        val current = _profile.value
        if (!current.unlockedCharacters.contains(character.id)) return false
        updateProfile { it.copy(selectedCharacterId = character.id) }
        return true
    }

    fun unlockCharacter(character: JellyCharacter): Boolean {
        val current = _profile.value
        if (current.unlockedCharacters.contains(character.id)) {
            selectCharacter(character)
            return true
        }
        if (current.coins < character.price) return false
        updateProfile { p ->
            p.copy(
                coins = p.coins - character.price,
                unlockedCharacters = p.unlockedCharacters + character.id,
                selectedCharacterId = character.id
            )
        }
        return true
    }

    fun unlockOrToggleCosmetic(item: CosmeticItem): Boolean {
        val current = _profile.value
        if (current.unlockedCosmetics.contains(item.id)) {
            toggleEquipCosmetic(item)
            return true
        }
        if (current.coins < item.price) return false
        updateProfile { p ->
            val withUnlocked = p.copy(
                coins = p.coins - item.price,
                unlockedCosmetics = p.unlockedCosmetics + item.id
            )
            applyEquip(withUnlocked, item, forceEquip = true)
        }
        return true
    }

    fun toggleEquipCosmetic(item: CosmeticItem) {
        if (!_profile.value.unlockedCosmetics.contains(item.id)) return
        updateProfile { p -> applyEquip(p, item, forceEquip = false) }
    }

    private fun applyEquip(p: PlayerProfile, item: CosmeticItem, forceEquip: Boolean): PlayerProfile {
        return when (item.category) {
            CosmeticCategory.HATS -> p.copy(
                equippedHatId = if (!forceEquip && p.equippedHatId == item.id) null else item.id
            )
            CosmeticCategory.GLASSES -> p.copy(
                equippedGlassesId = if (!forceEquip && p.equippedGlassesId == item.id) null else item.id
            )
            CosmeticCategory.TRAILS -> p.copy(
                equippedTrailId = if (!forceEquip && p.equippedTrailId == item.id) null else item.id
            )
            CosmeticCategory.EFFECTS -> p.copy(
                equippedEffectId = if (!forceEquip && p.equippedEffectId == item.id) null else item.id
            )
        }
    }

    fun selectWorld(world: WorldTheme) {
        updateProfile { it.copy(selectedWorldId = world.id) }
    }

    fun claimDailyReward(): Int {
        val today = System.currentTimeMillis() / 86_400_000L
        val current = _profile.value
        if (!current.isRewardClaimableToday(today)) return 0
        val nextDayIndex = current.rewardStreakDay % SEVEN_DAY_REWARDS.size
        val reward = SEVEN_DAY_REWARDS[nextDayIndex]
        updateProfile { p ->
            p.copy(
                coins = p.coins + reward.coins,
                totalCoinsCollected = p.totalCoinsCollected + reward.coins,
                rewardStreakDay = (nextDayIndex + 1) % SEVEN_DAY_REWARDS.size,
                lastRewardClaimEpochDay = today
            )
        }
        return reward.coins
    }

    fun claimAchievement(id: AchievementId): Int {
        val current = _profile.value
        if (current.claimedAchievements.contains(id.name)) return 0
        if (current.achievementProgress(id) < id.target) return 0
        updateProfile { p ->
            p.copy(
                coins = p.coins + id.rewardCoins,
                totalCoinsCollected = p.totalCoinsCollected + id.rewardCoins,
                claimedAchievements = p.claimedAchievements + id.name
            )
        }
        return id.rewardCoins
    }

    fun setMusicEnabled(enabled: Boolean) {
        updateProfile { it.copy(musicEnabled = enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        updateProfile { it.copy(soundEnabled = enabled) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        updateProfile { it.copy(vibrationEnabled = enabled) }
    }

    fun setLanguage(language: GameLanguage) {
        updateProfile { it.copy(language = language) }
    }

    companion object {
        private const val PREFS_NAME = "wobbly_run_local_save"
        private const val KEY_COINS = "coins"
        private const val KEY_BEST_SCORE = "best_score"
        private const val KEY_TOTAL_COINS = "total_coins"
        private const val KEY_TOTAL_JUMPS = "total_jumps"
        private const val KEY_TOTAL_SLIDES = "total_slides"
        private const val KEY_TOTAL_METERS = "total_meters"
        private const val KEY_TOTAL_POWERUPS = "total_powerups"
        private const val KEY_GAMES_PLAYED = "games_played"
        private const val KEY_UNLOCKED_CHARS = "unlocked_chars"
        private const val KEY_SELECTED_CHAR = "selected_char"
        private const val KEY_UNLOCKED_COSMETICS = "unlocked_cosmetics"
        private const val KEY_EQUIPPED_HAT = "equipped_hat"
        private const val KEY_EQUIPPED_GLASSES = "equipped_glasses"
        private const val KEY_EQUIPPED_TRAIL = "equipped_trail"
        private const val KEY_EQUIPPED_EFFECT = "equipped_effect"
        private const val KEY_SELECTED_WORLD = "selected_world"
        private const val KEY_REWARD_STREAK = "reward_streak"
        private const val KEY_LAST_REWARD_DAY = "last_reward_day"
        private const val KEY_CLAIMED_ACHIEVEMENTS = "claimed_achievements"
        private const val KEY_MUSIC = "music_enabled"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_VIBRATION = "vibration_enabled"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_ADS_REMOVED = "ads_removed"
        private const val KEY_STARTER_BUNDLE = "starter_bundle_owned"
        private const val KEY_PROCESSED_TOKENS = "processed_purchase_tokens"
    }
}
