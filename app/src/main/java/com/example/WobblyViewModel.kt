package com.example

import android.app.Activity
import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ads.AdManager
import com.example.audio.SfxType
import com.example.audio.SoundEngine
import com.example.billing.BillingEntitlementListener
import com.example.billing.BillingManager
import com.example.billing.BillingProduct
import com.example.billing.StoreProductUi
import com.example.data.GameRepository
import com.example.engine.RunSummary
import com.example.engine.RunnerEventsListener
import com.example.engine.RunnerWorldState
import com.example.model.AchievementId
import com.example.model.CosmeticItem
import com.example.model.GameLanguage
import com.example.model.GameScreen
import com.example.model.JellyCharacter
import com.example.model.PlayerProfile
import com.example.model.RunHudState
import com.example.model.WorldTheme
import com.google.android.gms.ads.nativead.NativeAd
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WobblyViewModel(application: Application) :
    AndroidViewModel(application),
    RunnerEventsListener,
    BillingEntitlementListener {

    val repository = GameRepository(application)
    val soundEngine = SoundEngine(application)
    val adManager = AdManager(application)
    val billingManager = BillingManager(application, this)

    val profile: StateFlow<PlayerProfile> = repository.profile
    val storeProducts: StateFlow<List<StoreProductUi>> = billingManager.storeProducts
    val nativeAd: StateFlow<NativeAd?> = adManager.nativeAd

    private val _currentScreen = MutableStateFlow(GameScreen.SPLASH)
    val currentScreen: StateFlow<GameScreen> = _currentScreen.asStateFlow()

    private val _showCoinStore = MutableStateFlow(false)
    val showCoinStore: StateFlow<Boolean> = _showCoinStore.asStateFlow()

    private val _hudState = MutableStateFlow(RunHudState())
    val hudState: StateFlow<RunHudState> = _hudState.asStateFlow()

    private val _lastSummary = MutableStateFlow<RunSummary?>(null)
    val lastSummary: StateFlow<RunSummary?> = _lastSummary.asStateFlow()

    private val _shopFocusChar = MutableStateFlow<JellyCharacter?>(null)
    val shopFocusChar: StateFlow<JellyCharacter?> = _shopFocusChar.asStateFlow()

    private val _toastBanner = MutableStateFlow<String?>(null)
    val toastBanner: StateFlow<String?> = _toastBanner.asStateFlow()

    private val _canReviveThisRun = MutableStateFlow(true)
    val canReviveThisRun: StateFlow<Boolean> = _canReviveThisRun.asStateFlow()

    private val _canDoubleCoinsThisRun = MutableStateFlow(true)
    val canDoubleCoinsThisRun: StateFlow<Boolean> = _canDoubleCoinsThisRun.asStateFlow()

    private var runsSinceInterstitial = 0

    val worldState: RunnerWorldState = RunnerWorldState(listener = this)

    init {
        val p = profile.value
        soundEngine.soundEnabled = p.soundEnabled
        soundEngine.vibrationEnabled = p.vibrationEnabled
        soundEngine.musicEnabled = p.musicEnabled
        adManager.initialize(initialAdsRemoved = p.adsRemoved)
        billingManager.startConnection()
    }

    fun onSplashDone(activity: Activity?) {
        _currentScreen.value = GameScreen.MAIN_MENU
        soundEngine.setMusicWorld(null)
        if (activity != null && !profile.value.adsRemoved) {
            adManager.showAppOpenIfAvailable(activity)
        }
    }

    fun navigateTo(screen: GameScreen) {
        soundEngine.playSfx(SfxType.CLICK)
        _currentScreen.value = screen
        if (screen == GameScreen.MAIN_MENU) {
            soundEngine.setMusicWorld(null)
        }
    }

    fun openCoinStore() {
        soundEngine.playSfx(SfxType.CLICK)
        billingManager.queryProducts()
        _showCoinStore.value = true
    }

    fun closeCoinStore() {
        soundEngine.playSfx(SfxType.CLICK)
        _showCoinStore.value = false
    }

    fun purchaseBillingProduct(activity: Activity?, product: BillingProduct) {
        soundEngine.playSfx(SfxType.CLICK)
        billingManager.launchPurchase(activity, product)
    }

    fun restorePurchases() {
        soundEngine.playSfx(SfxType.CLICK)
        billingManager.queryExistingPurchases(userInitiated = true)
    }

    fun openShopForCharacter(character: JellyCharacter) {
        soundEngine.playSfx(SfxType.CLICK)
        _shopFocusChar.value = character
        _currentScreen.value = GameScreen.CHARACTER_SHOP
    }

    fun startNewRun() {
        soundEngine.playSfx(SfxType.CLICK)
        val p = profile.value
        worldState.character = p.selectedCharacter
        worldState.hat = p.equippedHat
        worldState.glasses = p.equippedGlasses
        worldState.trail = p.equippedTrail
        worldState.effect = p.equippedEffect
        worldState.startWorld = p.selectedWorld
        _canReviveThisRun.value = true
        _canDoubleCoinsThisRun.value = true
        _lastSummary.value = null
        worldState.resetRun()
        _currentScreen.value = GameScreen.GAMEPLAY
    }

    fun setPaused(paused: Boolean) {
        soundEngine.playSfx(SfxType.CLICK)
        worldState.isPaused = paused
        _hudState.value = _hudState.value.copy(isPaused = paused)
    }

    fun restartRun(activity: Activity?) {
        runsSinceInterstitial++
        if (!profile.value.adsRemoved && runsSinceInterstitial >= 2) {
            runsSinceInterstitial = 0
            adManager.showInterstitial(activity) {
                startNewRun()
            }
        } else {
            startNewRun()
        }
    }

    fun exitRunToHome() {
        worldState.isPaused = true
        soundEngine.playSfx(SfxType.CLICK)
        soundEngine.setMusicWorld(null)
        _currentScreen.value = GameScreen.MAIN_MENU
    }

    fun reviveRunWithAd(activity: Activity?) {
        if (!_canReviveThisRun.value) return
        adManager.showRewarded(
            activity = activity,
            onLoading = {
                showToast("Loading rewarded video...")
            },
            onRewardEarned = {
                _canReviveThisRun.value = false
                worldState.revivePlayer()
                _currentScreen.value = GameScreen.GAMEPLAY
                showToast("Revived! Keep running!")
            },
            onUnavailable = {
                _canReviveThisRun.value = false
                worldState.revivePlayer()
                _currentScreen.value = GameScreen.GAMEPLAY
                showToast("Offline Jelly Revive activated!")
            }
        )
    }

    fun doubleRunCoinsWithRewardedInterstitial(activity: Activity?) {
        val earned = _lastSummary.value?.coins ?: return
        if (!_canDoubleCoinsThisRun.value || earned <= 0) return
        adManager.showRewardedInterstitial(
            activity = activity,
            onLoading = {
                showToast("Loading rewarded video...")
            },
            onRewardEarned = {
                _canDoubleCoinsThisRun.value = false
                repository.addBonusCoins(earned)
                soundEngine.playSfx(SfxType.CELEBRATION)
                showToast("Doubled! +$earned Extra Coins!")
            },
            onUnavailable = {
                showToast("No rewarded video available right now. Please try again.")
            }
        )
    }

    fun watchRewardedForBonusCoins(activity: Activity?) {
        soundEngine.playSfx(SfxType.CLICK)
        adManager.showRewarded(
            activity = activity,
            onLoading = {
                showToast("Loading rewarded video...")
            },
            onRewardEarned = {
                repository.addBonusCoins(250)
                soundEngine.playSfx(SfxType.CELEBRATION)
                showToast("+250 Bonus Coins earned!")
            },
            onUnavailable = {
                showToast("No rewarded video available right now. Please try again.")
            }
        )
    }

    fun selectCharacter(character: JellyCharacter) {
        if (repository.selectCharacter(character)) {
            soundEngine.playSfx(SfxType.CELEBRATION)
            showToast("${character.displayName} selected!")
        }
    }

    fun unlockOrSelectCharacter(character: JellyCharacter) {
        val alreadyUnlocked = profile.value.unlockedCharacters.contains(character.id)
        if (repository.unlockCharacter(character)) {
            soundEngine.playSfx(if (alreadyUnlocked) SfxType.CLICK else SfxType.CELEBRATION)
            showToast(if (alreadyUnlocked) "${character.displayName} equipped!" else "Unlocked ${character.displayName}!")
        } else {
            soundEngine.playSfx(SfxType.COLLISION)
            showToast("Need ${character.price - profile.value.coins} more coins!")
        }
    }

    fun unlockOrEquipCosmetic(item: CosmeticItem) {
        val alreadyUnlocked = profile.value.unlockedCosmetics.contains(item.id)
        if (repository.unlockOrToggleCosmetic(item)) {
            soundEngine.playSfx(if (alreadyUnlocked) SfxType.CLICK else SfxType.CELEBRATION)
            showToast(if (alreadyUnlocked) "Updated ${item.displayName}!" else "Unlocked ${item.displayName}!")
        } else {
            soundEngine.playSfx(SfxType.COLLISION)
            showToast("Need ${item.price - profile.value.coins} more coins!")
        }
    }

    fun selectWorld(world: WorldTheme) {
        soundEngine.playSfx(SfxType.CLICK)
        repository.selectWorld(world)
        showToast("Starting world: ${world.displayName}")
    }

    fun claimDailyReward() {
        val earned = repository.claimDailyReward()
        if (earned > 0) {
            soundEngine.playSfx(SfxType.CELEBRATION)
            soundEngine.vibrate(40L)
            showToast("Claimed +$earned Daily Reward Coins!")
        }
    }

    fun claimAchievement(id: AchievementId) {
        val earned = repository.claimAchievement(id)
        if (earned > 0) {
            soundEngine.playSfx(SfxType.CELEBRATION)
            soundEngine.vibrate(40L)
            showToast("${id.title}: +$earned Coins!")
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        repository.setMusicEnabled(enabled)
        soundEngine.musicEnabled = enabled
    }

    fun setSoundEnabled(enabled: Boolean) {
        repository.setSoundEnabled(enabled)
        soundEngine.soundEnabled = enabled
        if (enabled) soundEngine.playSfx(SfxType.CLICK)
    }

    fun setVibrationEnabled(enabled: Boolean) {
        repository.setVibrationEnabled(enabled)
        soundEngine.vibrationEnabled = enabled
        if (enabled) soundEngine.vibrate(30L)
    }

    fun setLanguage(language: GameLanguage) {
        soundEngine.playSfx(SfxType.CLICK)
        repository.setLanguage(language)
        showToast("Language: ${language.displayName}")
    }

    fun shareScore(activity: Activity?) {
        if (activity == null) return
        soundEngine.playSfx(SfxType.CLICK)
        val score = _lastSummary.value?.score ?: profile.value.bestScore
        val best = profile.value.bestScore
        val shareText = "I just scored $score (Best: $best) in Wobbly Run by ShriTechKit! Can you beat my wobbly run?"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Wobbly Run High Score")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        activity.startActivity(Intent.createChooser(intent, "Share Wobbly Run Score"))
    }

    fun onAppPaused() {
        if (_currentScreen.value == GameScreen.GAMEPLAY && !worldState.isGameOver) {
            worldState.isPaused = true
            _hudState.value = _hudState.value.copy(isPaused = true)
        }
        soundEngine.stopMusicLoop()
    }

    fun onAppResumed() {
        if (profile.value.musicEnabled) {
            soundEngine.startMusicLoop()
        }
        billingManager.queryExistingPurchases(userInitiated = false)
    }

    private fun showToast(message: String) {
        viewModelScope.launch {
            _toastBanner.value = message
            delay(2400L)
            if (_toastBanner.value == message) {
                _toastBanner.value = null
            }
        }
    }

    // BillingEntitlementListener callbacks
    override fun onProductGranted(product: BillingProduct, purchaseToken: String, isRestore: Boolean) {
        val granted = when (product) {
            BillingProduct.REMOVE_ADS -> {
                adManager.adsRemoved = true
                repository.grantRemoveAds(purchaseToken)
            }
            BillingProduct.STARTER_BUNDLE -> {
                repository.grantStarterBundle(purchaseToken)
            }
            BillingProduct.COINS_SMALL,
            BillingProduct.COINS_MEDIUM,
            BillingProduct.COINS_MEGA -> {
                repository.grantConsumableCoins(purchaseToken, product.coinAmount)
            }
        }
        if (granted) {
            soundEngine.playSfx(SfxType.CELEBRATION)
            soundEngine.vibrate(45L)
            if (!isRestore) {
                showToast("${product.title} unlocked! Thank you!")
            }
        }
    }

    override fun onBillingMessage(message: String) {
        showToast(message)
    }

    // RunnerEventsListener callbacks
    override fun onHudUpdate(hud: RunHudState) {
        _hudState.value = hud
    }

    override fun onPlaySfx(sfx: SfxType) {
        soundEngine.playSfx(sfx)
    }

    override fun onVibrate(ms: Long) {
        soundEngine.vibrate(ms)
    }

    override fun onWorldChanged(world: WorldTheme) {
        soundEngine.setMusicWorld(world)
    }

    override fun onRunEnded(summary: RunSummary) {
        viewModelScope.launch {
            _lastSummary.value = summary
            repository.recordRunCompleted(
                score = summary.score,
                runCoins = summary.coins,
                meters = summary.meters,
                jumps = summary.jumps,
                slides = summary.slides,
                powerUps = summary.powerUps
            )
            delay(850L)
            if (_currentScreen.value == GameScreen.GAMEPLAY && worldState.isGameOver) {
                _currentScreen.value = GameScreen.GAME_OVER
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
        adManager.destroy()
        billingManager.endConnection()
    }
}
