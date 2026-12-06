package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.GameScreen
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.CharacterSelectScreen
import com.example.ui.screens.CharacterShopScreen
import com.example.ui.screens.CoinStoreOverlay
import com.example.ui.screens.CosmeticShopScreen
import com.example.ui.screens.DailyRewardsScreen
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.CardSelectedGlow
import com.example.ui.theme.CoinBadgeBg
import com.example.ui.theme.WobblyRunTheme

class MainActivity : ComponentActivity() {

    private val viewModel: WobblyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureImmersiveBars()

        setContent {
            WobblyRunTheme {
                WobblyRunRoot(
                    viewModel = viewModel,
                    activity = this
                )
            }
        }
    }

    private fun configureImmersiveBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.statusBars())
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppPaused()
    }

    override fun onResume() {
        super.onResume()
        configureImmersiveBars()
        viewModel.onAppResumed()
    }
}

@Composable
private fun WobblyRunRoot(
    viewModel: WobblyViewModel,
    activity: MainActivity
) {
    val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val hudState by viewModel.hudState.collectAsStateWithLifecycle()
    val lastSummary by viewModel.lastSummary.collectAsStateWithLifecycle()
    val shopFocusChar by viewModel.shopFocusChar.collectAsStateWithLifecycle()
    val toastBanner by viewModel.toastBanner.collectAsStateWithLifecycle()
    val canRevive by viewModel.canReviveThisRun.collectAsStateWithLifecycle()
    val canDoubleCoins by viewModel.canDoubleCoinsThisRun.collectAsStateWithLifecycle()
    val showCoinStore by viewModel.showCoinStore.collectAsStateWithLifecycle()
    val storeProducts by viewModel.storeProducts.collectAsStateWithLifecycle()
    val nativeAd by viewModel.nativeAd.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        when (screen) {
            GameScreen.SPLASH -> {
                SplashScreen(
                    onFinished = { viewModel.onSplashDone(activity) }
                )
            }

            GameScreen.MAIN_MENU -> {
                MainMenuScreen(
                    profile = profile,
                    adManager = viewModel.adManager,
                    onPlayClick = { viewModel.startNewRun() },
                    onCharacterClick = { viewModel.navigateTo(GameScreen.CHARACTER_SELECT) },
                    onShopClick = { viewModel.navigateTo(GameScreen.CHARACTER_SHOP) },
                    onRewardsClick = { viewModel.navigateTo(GameScreen.DAILY_REWARDS) },
                    onAchievementsClick = { viewModel.navigateTo(GameScreen.ACHIEVEMENTS) },
                    onSettingsClick = { viewModel.navigateTo(GameScreen.SETTINGS) },
                    onSelectWorld = { viewModel.selectWorld(it) },
                    onWatchRewardedCoins = { viewModel.openCoinStore() }
                )
            }

            GameScreen.CHARACTER_SELECT -> {
                CharacterSelectScreen(
                    profile = profile,
                    onSelectCharacter = { viewModel.selectCharacter(it) },
                    onOpenShopForCharacter = { viewModel.openShopForCharacter(it) },
                    onBack = { viewModel.navigateTo(GameScreen.MAIN_MENU) }
                )
            }

            GameScreen.GAMEPLAY -> {
                GameplayScreen(
                    worldState = viewModel.worldState,
                    hudState = hudState,
                    onPauseToggle = { viewModel.setPaused(it) },
                    onRestart = { viewModel.restartRun(activity) },
                    onExitHome = { viewModel.exitRunToHome() }
                )
            }

            GameScreen.GAME_OVER -> {
                GameOverScreen(
                    score = lastSummary?.score ?: hudState.score,
                    bestScore = profile.bestScore,
                    runCoins = lastSummary?.coins ?: hudState.runCoins,
                    hitCause = lastSummary?.hitCause ?: hudState.hitCause,
                    profile = profile,
                    nativeAd = nativeAd,
                    canRevive = canRevive,
                    canDoubleCoins = canDoubleCoins,
                    onRetry = { viewModel.restartRun(activity) },
                    onHome = { viewModel.navigateTo(GameScreen.MAIN_MENU) },
                    onShare = { viewModel.shareScore(activity) },
                    onReviveWithAd = { viewModel.reviveRunWithAd(activity) },
                    onDoubleCoinsWithAd = { viewModel.doubleRunCoinsWithRewardedInterstitial(activity) }
                )
            }

            GameScreen.CHARACTER_SHOP -> {
                CharacterShopScreen(
                    profile = profile,
                    initialFocus = shopFocusChar,
                    onUnlockOrSelect = { viewModel.unlockOrSelectCharacter(it) },
                    onOpenCosmeticShop = { viewModel.navigateTo(GameScreen.COSMETIC_SHOP) },
                    onWatchRewardedCoins = { viewModel.openCoinStore() },
                    onBack = { viewModel.navigateTo(GameScreen.MAIN_MENU) }
                )
            }

            GameScreen.COSMETIC_SHOP -> {
                CosmeticShopScreen(
                    profile = profile,
                    onUnlockOrEquip = { viewModel.unlockOrEquipCosmetic(it) },
                    onOpenCharacterShop = { viewModel.navigateTo(GameScreen.CHARACTER_SHOP) },
                    onWatchRewardedCoins = { viewModel.openCoinStore() },
                    onBack = { viewModel.navigateTo(GameScreen.MAIN_MENU) }
                )
            }

            GameScreen.DAILY_REWARDS -> {
                DailyRewardsScreen(
                    profile = profile,
                    onClaimReward = { viewModel.claimDailyReward() },
                    onBack = { viewModel.navigateTo(GameScreen.MAIN_MENU) }
                )
            }

            GameScreen.SETTINGS -> {
                SettingsScreen(
                    profile = profile,
                    onMusicChange = { viewModel.setMusicEnabled(it) },
                    onSoundChange = { viewModel.setSoundEnabled(it) },
                    onVibrationChange = { viewModel.setVibrationEnabled(it) },
                    onLanguageChange = { viewModel.setLanguage(it) },
                    onOpenStore = { viewModel.openCoinStore() },
                    onRestorePurchases = { viewModel.restorePurchases() },
                    onBack = { viewModel.navigateTo(GameScreen.MAIN_MENU) }
                )
            }

            GameScreen.ACHIEVEMENTS -> {
                AchievementsScreen(
                    profile = profile,
                    onClaimAchievement = { viewModel.claimAchievement(it) },
                    onBack = { viewModel.navigateTo(GameScreen.MAIN_MENU) }
                )
            }
        }

        // Google Play Billing & Rewarded Coin Store Overlay
        AnimatedVisibility(
            visible = showCoinStore,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            CoinStoreOverlay(
                profile = profile,
                products = storeProducts,
                onPurchaseProduct = { product -> viewModel.purchaseBillingProduct(activity, product) },
                onWatchRewardedCoins = { viewModel.watchRewardedForBonusCoins(activity) },
                onRestorePurchases = { viewModel.restorePurchases() },
                onDismiss = { viewModel.closeCoinStore() }
            )
        }

        // Animated floating feedback banner for rewards, purchases, and revives
        AnimatedVisibility(
            visible = toastBanner != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .safeDrawingPadding()
                .padding(top = 56.dp)
        ) {
            toastBanner?.let { msg ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(CoinBadgeBg)
                        .border(2.dp, CardSelectedGlow, RoundedCornerShape(50))
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                    )
                }
            }
        }
    }
}
