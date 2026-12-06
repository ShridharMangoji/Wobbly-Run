package com.example.ui.screens

import android.opengl.GLSurfaceView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.ads.AdManager
import com.example.ads.AdMobBannerBar
import com.example.ads.AdMobNativeAdCard
import com.example.engine.RunnerWorldState
import com.google.android.gms.ads.nativead.NativeAd
import com.example.engine.WobblyGLRenderer
import com.example.model.JellyCharacter
import com.example.model.PlayerProfile
import com.example.model.RunHudState
import com.example.model.WorldTheme
import com.example.ui.components.CircularMenuButton
import com.example.ui.components.CoinCounterPill
import com.example.ui.components.CoinIconBadge
import com.example.ui.components.GlossyButtonStyle
import com.example.ui.components.GlossyGameButton
import com.example.ui.components.HeaderPillBanner
import com.example.ui.components.JellyMascotAvatar
import com.example.ui.components.OutlinedGameText
import com.example.ui.components.WobblyLogoBanner
import com.example.ui.theme.CardSelectedGlow
import com.example.ui.theme.CoinBadgeBg
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DeepRoyalBlue
import com.example.ui.theme.HeaderBlueBottom
import com.example.ui.theme.HeaderBlueTop
import com.example.ui.theme.PanelBlueBg
import com.example.ui.theme.PanelBlueBorder
import kotlinx.coroutines.delay
import kotlin.math.abs

// 1. SPLASH SCREEN
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        val steps = 28
        for (i in 1..steps) {
            progress = i / steps.toFloat()
            delay(52L)
        }
        onFinished()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.img_bg_sky_castle_1796499103712),
            contentDescription = "Wobbly Run Fantasy Sky World",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x440D2A6B), Color(0x22000000), Color(0x880B1A45))))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            WobblyLogoBanner(compact = false)

            JellyMascotAvatar(
                character = JellyCharacter.PINK,
                modifier = Modifier.size(145.dp)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .width(220.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .border(1.5.dp, Color.White, RoundedCornerShape(50)),
                    color = Color(0xFFFFD028),
                    trackColor = Color(0x88112966)
                )
                Spacer(Modifier.height(6.dp))
                OutlinedGameText(
                    text = "ShriTechKit",
                    fontSize = 18.sp,
                    fillColor = Color.White,
                    strokeColor = Color(0xFF19124A),
                    strokeWidth = 5f
                )
            }
        }
    }
}

// 2. MAIN MENU SCREEN
@Composable
fun MainMenuScreen(
    profile: PlayerProfile,
    adManager: AdManager,
    onPlayClick: () -> Unit,
    onCharacterClick: () -> Unit,
    onShopClick: () -> Unit,
    onRewardsClick: () -> Unit,
    onAchievementsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSelectWorld: (WorldTheme) -> Unit,
    onWatchRewardedCoins: () -> Unit
) {
    val today = System.currentTimeMillis() / 86_400_000L
    val hasDailyReward = profile.isRewardClaimableToday(today)
    val worlds = WorldTheme.entries
    val currentWorldIdx = worlds.indexOf(profile.selectedWorld).coerceAtLeast(0)

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.img_bg_sky_castle_1796499103712),
            contentDescription = "Main Menu Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x330C2058), Color.Transparent, Color(0x660B1840))))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Coins + World Picker + Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CoinCounterPill(
                    coins = profile.coins,
                    onAddClick = onWatchRewardedCoins
                )

                // World Selector pill (cycles through all 6 worlds!)
                Row(
                    modifier = Modifier
                        .testTag("world_selector_pill")
                        .clip(RoundedCornerShape(50))
                        .background(CoinBadgeBg)
                        .border(2.dp, profile.selectedWorld.badgeColor, RoundedCornerShape(50))
                        .clickable {
                            val next = worlds[(currentWorldIdx + 1) % worlds.size]
                            onSelectWorld(next)
                        }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Public,
                        contentDescription = "World",
                        tint = profile.selectedWorld.badgeColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = profile.selectedWorld.displayName,
                        style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularMenuButton(
                        icon = Icons.Filled.CardGiftcard,
                        contentDescription = "Daily Rewards",
                        onClick = onRewardsClick,
                        style = GlossyButtonStyle.ORANGE,
                        size = 46.dp,
                        badgeDot = hasDailyReward,
                        tag = "top_rewards_button"
                    )
                    CircularMenuButton(
                        icon = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        onClick = onSettingsClick,
                        style = GlossyButtonStyle.BLUE,
                        size = 46.dp,
                        tag = "top_settings_button"
                    )
                }
            }

            // Center hero: Logo + Live Selected Character Preview + Big PLAY button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                JellyMascotAvatar(
                    character = profile.selectedCharacter,
                    hat = profile.equippedHat,
                    glasses = profile.equippedGlasses,
                    modifier = Modifier.size(140.dp)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    WobblyLogoBanner(compact = true)
                    Spacer(Modifier.height(6.dp))
                    GlossyGameButton(
                        text = "PLAY",
                        onClick = onPlayClick,
                        style = GlossyButtonStyle.ORANGE,
                        icon = Icons.Filled.PlayArrow,
                        fontSize = 26.sp,
                        height = 58.dp,
                        modifier = Modifier.width(210.dp),
                        tag = "play_button"
                    )
                    if (profile.bestScore > 0) {
                        Spacer(Modifier.height(4.dp))
                        OutlinedGameText(
                            text = "BEST: ${profile.bestScore}",
                            fontSize = 14.sp,
                            fillColor = Color(0xFFFFE55C),
                            strokeWidth = 4f
                        )
                    }
                }
            }

            // Bottom icon navigation dock (matches showcase screen 2)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularMenuButton(
                    icon = Icons.Filled.Person,
                    label = "CHARACTER",
                    contentDescription = "Character Select",
                    onClick = onCharacterClick,
                    size = 48.dp,
                    tag = "nav_character_button"
                )
                CircularMenuButton(
                    icon = Icons.Filled.ShoppingCart,
                    label = "SHOP",
                    contentDescription = "Character and Cosmetic Shop",
                    onClick = onShopClick,
                    size = 48.dp,
                    tag = "nav_shop_button"
                )
                CircularMenuButton(
                    icon = Icons.Filled.CardGiftcard,
                    label = "REWARDS",
                    contentDescription = "7 Day Rewards",
                    onClick = onRewardsClick,
                    size = 48.dp,
                    badgeDot = hasDailyReward,
                    tag = "nav_rewards_button"
                )
                CircularMenuButton(
                    icon = Icons.Filled.EmojiEvents,
                    label = "ACHIEVEMENTS",
                    contentDescription = "Achievements",
                    onClick = onAchievementsClick,
                    size = 48.dp,
                    tag = "nav_achievements_button"
                )
                CircularMenuButton(
                    icon = Icons.Filled.Settings,
                    label = "SETTINGS",
                    contentDescription = "Settings",
                    onClick = onSettingsClick,
                    size = 48.dp,
                    tag = "nav_settings_button"
                )
            }

            // Adaptive AdMob Banner slot cleanly positioned below the dock when loaded
            AdMobBannerBar(adManager = adManager, adsRemoved = profile.adsRemoved)
        }
    }
}

// 3. CHARACTER SELECTION SCREEN
@Composable
fun CharacterSelectScreen(
    profile: PlayerProfile,
    onSelectCharacter: (JellyCharacter) -> Unit,
    onOpenShopForCharacter: (JellyCharacter) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var focusedIndex by remember {
        mutableStateOf(JellyCharacter.entries.indexOf(profile.selectedCharacter).coerceAtLeast(0))
    }
    val focusedChar = JellyCharacter.entries[focusedIndex]
    val isUnlocked = profile.unlockedCharacters.contains(focusedChar.id)

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.img_bg_stage_magic_1796499103680),
            contentDescription = "Character Select Stage",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CoinCounterPill(coins = profile.coins)
                HeaderPillBanner(title = "CHOOSE YOUR CHARACTER")
                GlossyGameButton(
                    text = "BACK",
                    onClick = onBack,
                    style = GlossyButtonStyle.PURPLE,
                    height = 42.dp,
                    fontSize = 14.sp,
                    tag = "char_select_back_button"
                )
            }

            // Six side-by-side glossy character cards (matches showcase screen 3!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                JellyCharacter.entries.forEachIndexed { idx, character ->
                    val selected = idx == focusedIndex
                    val unlocked = profile.unlockedCharacters.contains(character.id)
                    val cardShape = RoundedCornerShape(18.dp)

                    Box(
                        modifier = Modifier
                            .testTag("character_card_${character.id}")
                            .weight(1f)
                            .fillMaxHeight(if (selected) 0.96f else 0.86f)
                            .shadow(if (selected) 10.dp else 4.dp, cardShape)
                            .clip(cardShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        character.primaryColor.copy(alpha = if (selected) 0.65f else 0.35f),
                                        Color(0xCC122866)
                                    )
                                )
                            )
                            .border(
                                width = if (selected) 3.5.dp else 1.5.dp,
                                color = if (selected) CardSelectedGlow else Color.White.copy(alpha = 0.55f),
                                shape = cardShape
                            )
                            .clickable { focusedIndex = idx }
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Spacer(Modifier.height(2.dp))
                            JellyMascotAvatar(
                                character = character,
                                hat = if (selected) profile.equippedHat else null,
                                glasses = if (selected) profile.equippedGlasses else null,
                                animateBounce = selected,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                            OutlinedGameText(
                                text = character.displayName.replace(" Jelly", ""),
                                fontSize = 13.sp,
                                strokeWidth = 4f
                            )
                            if (!unlocked) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Locked",
                                        tint = CoinGold,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = "${character.price}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = CoinGold)
                                    )
                                }
                            } else if (profile.selectedCharacterId == character.id) {
                                Text(
                                    text = "ACTIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF8CFF66))
                                )
                            } else {
                                Text(
                                    text = "OWNED",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFB3E5FC))
                                )
                            }
                        }
                    }
                }
            }

            // Bottom arrows + SELECT / UNLOCK IN SHOP button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularMenuButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Previous Character",
                    onClick = {
                        focusedIndex = (focusedIndex - 1 + JellyCharacter.entries.size) % JellyCharacter.entries.size
                    },
                    style = GlossyButtonStyle.ORANGE,
                    size = 46.dp,
                    tag = "char_prev_button"
                )
                Spacer(Modifier.width(24.dp))
                GlossyGameButton(
                    text = if (isUnlocked) "SELECT" else "UNLOCK (${focusedChar.price})",
                    onClick = {
                        if (isUnlocked) {
                            onSelectCharacter(focusedChar)
                            onBack()
                        } else {
                            onOpenShopForCharacter(focusedChar)
                        }
                    },
                    style = if (isUnlocked) GlossyButtonStyle.GREEN else GlossyButtonStyle.ORANGE,
                    fontSize = 20.sp,
                    height = 50.dp,
                    modifier = Modifier.width(220.dp),
                    tag = "char_confirm_button"
                )
                Spacer(Modifier.width(24.dp))
                CircularMenuButton(
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Next Character",
                    onClick = {
                        focusedIndex = (focusedIndex + 1) % JellyCharacter.entries.size
                    },
                    style = GlossyButtonStyle.ORANGE,
                    size = 46.dp,
                    tag = "char_next_button"
                )
            }
        }
    }
}

// 4 & 5. GAMEPLAY SCREEN + PAUSE OVERLAY
@Composable
fun GameplayScreen(
    worldState: RunnerWorldState,
    hudState: RunHudState,
    onPauseToggle: (Boolean) -> Unit,
    onRestart: () -> Unit,
    onExitHome: () -> Unit
) {
    BackHandler {
        if (!hudState.isGameOver) {
            onPauseToggle(!hudState.isPaused)
        }
    }

    var glViewRef by remember { mutableStateOf<GLSurfaceView?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            glViewRef?.onPause()
        }
    }

    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }
    var swipeConsumed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(worldState) {
                detectDragGestures(
                    onDragStart = {
                        dragAccumX = 0f
                        dragAccumY = 0f
                        swipeConsumed = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        if (swipeConsumed) return@detectDragGestures
                        dragAccumX += dragAmount.x
                        dragAccumY += dragAmount.y
                        val threshold = 42f
                        if (abs(dragAccumX) > threshold || abs(dragAccumY) > threshold) {
                            if (abs(dragAccumX) > abs(dragAccumY)) {
                                if (dragAccumX > 0) worldState.moveRight() else worldState.moveLeft()
                            } else {
                                if (dragAccumY < 0) worldState.jump() else worldState.slide()
                            }
                            swipeConsumed = true
                        }
                    }
                )
            }
    ) {
        // Real hardware-accelerated 3D OpenGL ES 2.0 Surface
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                GLSurfaceView(ctx).apply {
                    setEGLContextClientVersion(2)
                    setRenderer(WobblyGLRenderer(worldState))
                    renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                    glViewRef = this
                }
            }
        )

        // HUD Overlay (matches showcase screen 4)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Top-left Coins & Score pills + Active Power-Ups
            Column(
                modifier = Modifier.align(Alignment.TopStart),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoinCounterPill(coins = hudState.runCoins)

                    // Star Score pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(CoinBadgeBg)
                            .border(2.dp, Color(0xFFFFD83B), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Score",
                            tint = CoinGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = hudState.score.toString(),
                            style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                        )
                    }

                    // World Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(hudState.currentWorld.badgeColor.copy(alpha = 0.88f))
                            .border(1.5.dp, Color.White, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${hudState.currentWorld.displayName} • ${hudState.distanceMeters}m",
                            style = MaterialTheme.typography.labelMedium.copy(color = Color.White)
                        )
                    }
                }

                // Active power-up timers
                hudState.activePowerUps.forEach { pu ->
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xBB102050))
                            .border(1.5.dp, pu.type.color, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = pu.type.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(color = pu.type.color)
                        )
                        Spacer(Modifier.width(8.dp))
                        LinearProgressIndicator(
                            progress = { (pu.remainingSec / pu.maxSec).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .width(64.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = pu.type.color,
                            trackColor = Color.White.copy(alpha = 0.25f)
                        )
                    }
                }
            }

            // Top-right Pause Button
            CircularMenuButton(
                icon = Icons.Filled.Pause,
                contentDescription = "Pause Game",
                onClick = { onPauseToggle(true) },
                style = GlossyButtonStyle.ORANGE,
                size = 48.dp,
                modifier = Modifier.align(Alignment.TopEnd),
                tag = "pause_button"
            )

            // Animated World Transition Banner
            AnimatedVisibility(
                visible = hudState.worldBannerText != null && !hudState.isPaused,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 48.dp)
            ) {
                hudState.worldBannerText?.let { banner ->
                    HeaderPillBanner(title = banner.uppercase())
                }
            }

            // Subtle corner quick-action Jump & Slide controls for effortless landscape accessibility
            if (!hudState.isPaused && !hudState.isGameOver) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularMenuButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Move Left",
                        onClick = { worldState.moveLeft() },
                        style = GlossyButtonStyle.BLUE,
                        size = 48.dp,
                        tag = "ctrl_left_button"
                    )
                    CircularMenuButton(
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Move Right",
                        onClick = { worldState.moveRight() },
                        style = GlossyButtonStyle.BLUE,
                        size = 48.dp,
                        tag = "ctrl_right_button"
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularMenuButton(
                        icon = Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Slide",
                        onClick = { worldState.slide() },
                        style = GlossyButtonStyle.PURPLE,
                        size = 48.dp,
                        tag = "ctrl_slide_button"
                    )
                    CircularMenuButton(
                        icon = Icons.Filled.KeyboardArrowUp,
                        contentDescription = "Jump",
                        onClick = { worldState.jump() },
                        style = GlossyButtonStyle.GREEN,
                        size = 48.dp,
                        tag = "ctrl_jump_button"
                    )
                }
            }
        }

        // 5. PAUSE OVERLAY (matches showcase screen 5)
        AnimatedVisibility(
            visible = hudState.isPaused && !hudState.isGameOver,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99081438)),
                contentAlignment = Alignment.Center
            ) {
                val cardShape = RoundedCornerShape(26.dp)
                Column(
                    modifier = Modifier
                        .width(290.dp)
                        .shadow(14.dp, cardShape)
                        .clip(cardShape)
                        .background(Brush.verticalGradient(listOf(Color(0xFFF0F8FF), Color(0xFFD6EAFF))))
                        .border(4.dp, Color(0xFF42A5F5), cardShape)
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.verticalGradient(listOf(HeaderBlueTop, HeaderBlueBottom)))
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        OutlinedGameText(text = "PAUSED", fontSize = 24.sp)
                    }

                    GlossyGameButton(
                        text = "RESUME",
                        onClick = { onPauseToggle(false) },
                        style = GlossyButtonStyle.GREEN,
                        icon = Icons.Filled.PlayArrow,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "pause_resume_button"
                    )
                    GlossyGameButton(
                        text = "RESTART",
                        onClick = onRestart,
                        style = GlossyButtonStyle.ORANGE,
                        icon = Icons.Filled.Refresh,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "pause_restart_button"
                    )
                    GlossyGameButton(
                        text = "HOME",
                        onClick = onExitHome,
                        style = GlossyButtonStyle.PURPLE,
                        icon = Icons.Filled.Home,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "pause_home_button"
                    )
                }
            }
        }
    }
}

// 6. GAME OVER SCREEN (matches showcase screen 6)
@Composable
fun GameOverScreen(
    score: Int,
    bestScore: Int,
    runCoins: Int,
    hitCause: String,
    profile: PlayerProfile,
    nativeAd: NativeAd?,
    canRevive: Boolean,
    canDoubleCoins: Boolean,
    onRetry: () -> Unit,
    onHome: () -> Unit,
    onShare: () -> Unit,
    onReviveWithAd: () -> Unit,
    onDoubleCoinsWithAd: () -> Unit
) {
    BackHandler { onHome() }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.img_bg_gameover_sky_1796499107697),
            contentDescription = "Game Over Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x550C1C52), Color(0x33081238), Color(0x880B1840))))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            HeaderPillBanner(title = "GAME OVER", isRedRibbon = true)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Dizzy Jelly Character sitting on track with circling stars
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    JellyMascotAvatar(
                        character = profile.selectedCharacter,
                        isDizzy = true,
                        modifier = Modifier.size(145.dp)
                    )
                    if (hitCause.isNotBlank()) {
                        Text(
                            text = "Bonked by $hitCause!",
                            style = MaterialTheme.typography.labelLarge.copy(color = Color(0xFFFFE57F))
                        )
                    }
                }

                // Right: Frosted Royal Blue Score Card
                val cardShape = RoundedCornerShape(22.dp)
                Column(
                    modifier = Modifier
                        .width(260.dp)
                        .clip(cardShape)
                        .background(PanelBlueBg)
                        .border(2.5.dp, PanelBlueBorder, cardShape)
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "SCORE",
                        style = MaterialTheme.typography.labelLarge.copy(color = Color(0xFFB3E5FC))
                    )
                    OutlinedGameText(
                        text = score.toString(),
                        fontSize = 34.sp,
                        fillColor = Color.White,
                        strokeWidth = 7f
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Best Score",
                            tint = CoinGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "BEST SCORE: $bestScore",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = CoinGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CoinIconBadge(size = 18.dp)
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "+$runCoins Coins Earned",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF9BFF80))
                        )
                    }
                }
            }

            // Native Advanced Ad Card (auto-hidden when offline or Remove Ads owned)
            AdMobNativeAdCard(
                nativeAd = nativeAd,
                adsRemoved = profile.adsRemoved,
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .padding(bottom = 6.dp)
            )

            // Bottom action buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlossyGameButton(
                    text = "RETRY",
                    onClick = onRetry,
                    style = GlossyButtonStyle.GREEN,
                    icon = Icons.Filled.Refresh,
                    modifier = Modifier.width(135.dp),
                    tag = "gameover_retry_button"
                )
                if (canRevive) {
                    GlossyGameButton(
                        text = "REVIVE",
                        onClick = onReviveWithAd,
                        style = GlossyButtonStyle.ORANGE,
                        icon = Icons.Filled.VideoLibrary,
                        modifier = Modifier.width(135.dp),
                        tag = "gameover_revive_button"
                    )
                }
                if (canDoubleCoins && runCoins > 0) {
                    GlossyGameButton(
                        text = "2× COINS",
                        onClick = onDoubleCoinsWithAd,
                        style = GlossyButtonStyle.BLUE,
                        icon = Icons.Filled.Star,
                        modifier = Modifier.width(142.dp),
                        tag = "gameover_double_coins_button"
                    )
                }
                GlossyGameButton(
                    text = "HOME",
                    onClick = onHome,
                    style = GlossyButtonStyle.PURPLE,
                    icon = Icons.Filled.Home,
                    modifier = Modifier.width(125.dp),
                    tag = "gameover_home_button"
                )
                CircularMenuButton(
                    icon = Icons.Filled.Share,
                    contentDescription = "Share Score",
                    onClick = onShare,
                    style = GlossyButtonStyle.BLUE,
                    size = 48.dp,
                    tag = "gameover_share_button"
                )
            }
        }
    }
}
