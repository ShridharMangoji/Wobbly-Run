package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AchievementId
import com.example.model.CosmeticCategory
import com.example.model.CosmeticItem
import com.example.model.GameLanguage
import com.example.model.JellyCharacter
import com.example.model.PlayerProfile
import com.example.model.SEVEN_DAY_REWARDS
import com.example.ui.components.CircularMenuButton
import com.example.ui.components.CoinCounterPill
import com.example.ui.components.CoinIconBadge
import com.example.ui.components.CosmeticItemIllustration
import com.example.ui.components.GlossyButtonStyle
import com.example.ui.components.GlossyGameButton
import com.example.ui.components.HeaderPillBanner
import com.example.ui.components.JellyMascotAvatar
import com.example.ui.components.OutlinedGameText
import com.example.ui.theme.ActionGreenBottom
import com.example.ui.theme.ActionGreenTop
import com.example.ui.theme.CardSelectedGlow
import com.example.ui.theme.CoinGold
import com.example.ui.theme.HeaderBlueBottom
import com.example.ui.theme.HeaderBlueTop
import com.example.ui.theme.PanelBlueBg
import com.example.ui.theme.PanelBlueBorder

// 7. CHARACTER SHOP SCREEN (matches showcase screen 7)
@Composable
fun CharacterShopScreen(
    profile: PlayerProfile,
    initialFocus: JellyCharacter? = null,
    onUnlockOrSelect: (JellyCharacter) -> Unit,
    onOpenCosmeticShop: () -> Unit,
    onWatchRewardedCoins: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var selectedIdx by remember {
        val target = initialFocus ?: profile.selectedCharacter
        mutableIntStateOf(JellyCharacter.entries.indexOf(target).coerceAtLeast(0))
    }
    val focused = JellyCharacter.entries[selectedIdx]
    val unlocked = profile.unlockedCharacters.contains(focused.id)
    val equipped = profile.selectedCharacterId == focused.id
    val canAfford = profile.coins >= focused.price

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.img_bg_stage_magic_1796499103680),
            contentDescription = "Character Shop Stage",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CoinCounterPill(coins = profile.coins, onAddClick = onWatchRewardedCoins)
                HeaderPillBanner(title = "CHARACTER SHOP")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlossyGameButton(
                        text = "COSMETICS",
                        onClick = onOpenCosmeticShop,
                        style = GlossyButtonStyle.ORANGE,
                        height = 42.dp,
                        fontSize = 13.sp,
                        tag = "open_cosmetic_shop_button"
                    )
                    GlossyGameButton(
                        text = "BACK",
                        onClick = onBack,
                        style = GlossyButtonStyle.PURPLE,
                        height = 42.dp,
                        fontSize = 13.sp,
                        tag = "char_shop_back_button"
                    )
                }
            }

            // Middle Stage + 3x2 Character Grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Pedestal Showcase
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularMenuButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous",
                            onClick = {
                                selectedIdx = (selectedIdx - 1 + JellyCharacter.entries.size) % JellyCharacter.entries.size
                            },
                            style = GlossyButtonStyle.ORANGE,
                            size = 42.dp,
                            tag = "shop_prev_char"
                        )
                        Box(contentAlignment = Alignment.BottomCenter) {
                            // Golden glow pedestal
                            Canvas(modifier = Modifier.size(165.dp, 36.dp)) {
                                drawOval(
                                    brush = Brush.radialGradient(
                                        listOf(Color(0xCCFFE55C), Color(0x44FF9800), Color.Transparent)
                                    )
                                )
                            }
                            JellyMascotAvatar(
                                character = focused,
                                hat = profile.equippedHat,
                                glasses = profile.equippedGlasses,
                                modifier = Modifier
                                    .size(150.dp)
                                    .padding(bottom = 10.dp)
                            )
                        }
                        CircularMenuButton(
                            icon = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next",
                            onClick = {
                                selectedIdx = (selectedIdx + 1) % JellyCharacter.entries.size
                            },
                            style = GlossyButtonStyle.ORANGE,
                            size = 42.dp,
                            tag = "shop_next_char"
                        )
                    }
                    OutlinedGameText(text = focused.displayName.uppercase(), fontSize = 18.sp)
                    Text(
                        text = focused.tagline,
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFD6EEFF))
                    )
                }

                // Right 3x2 Grid of characters
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .background(PanelBlueBg)
                        .border(2.dp, PanelBlueBorder, RoundedCornerShape(20.dp))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(JellyCharacter.entries) { ch ->
                        val isSel = ch == focused
                        val isOwned = profile.unlockedCharacters.contains(ch.id)
                        val shape = RoundedCornerShape(14.dp)
                        Box(
                            modifier = Modifier
                                .testTag("shop_char_tile_${ch.id}")
                                .height(86.dp)
                                .clip(shape)
                                .background(ch.primaryColor.copy(alpha = 0.45f))
                                .border(
                                    width = if (isSel) 3.dp else 1.5.dp,
                                    color = if (isSel) CardSelectedGlow else Color.White.copy(alpha = 0.5f),
                                    shape = shape
                                )
                                .clickable { selectedIdx = JellyCharacter.entries.indexOf(ch) }
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            JellyMascotAvatar(
                                character = ch,
                                animateBounce = false,
                                modifier = Modifier.size(66.dp)
                            )
                            if (!isOwned) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Locked",
                                    tint = CoinGold,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(16.dp)
                                )
                            } else if (profile.selectedCharacterId == ch.id) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Equipped",
                                    tint = Color(0xFF76FF03),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Action Button
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val btnText = when {
                    equipped -> "EQUIPPED"
                    unlocked -> "EQUIP"
                    else -> "UNLOCK  ${focused.price}"
                }
                GlossyGameButton(
                    text = btnText,
                    onClick = { onUnlockOrSelect(focused) },
                    style = when {
                        equipped -> GlossyButtonStyle.BLUE
                        unlocked || canAfford -> GlossyButtonStyle.GREEN
                        else -> GlossyButtonStyle.RED
                    },
                    enabled = unlocked || canAfford,
                    modifier = Modifier.width(230.dp),
                    height = 48.dp,
                    tag = "char_shop_action_button"
                )
            }
        }
    }
}

// 8. COSMETIC SHOP SCREEN (matches showcase screen 8)
@Composable
fun CosmeticShopScreen(
    profile: PlayerProfile,
    onUnlockOrEquip: (CosmeticItem) -> Unit,
    onOpenCharacterShop: () -> Unit,
    onWatchRewardedCoins: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var activeCategory by remember { mutableStateOf(CosmeticCategory.HATS) }
    val itemsInCategory = remember(activeCategory) {
        CosmeticItem.entries.filter { it.category == activeCategory }
    }
    var focusedItem by remember(activeCategory) { mutableStateOf(itemsInCategory.first()) }

    val unlocked = profile.unlockedCosmetics.contains(focusedItem.id)
    val equipped = profile.equippedHatId == focusedItem.id ||
        profile.equippedGlassesId == focusedItem.id ||
        profile.equippedTrailId == focusedItem.id ||
        profile.equippedEffectId == focusedItem.id
    val canAfford = profile.coins >= focusedItem.price

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.img_bg_stage_magic_1796499103680),
            contentDescription = "Cosmetic Shop Stage",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CoinCounterPill(coins = profile.coins, onAddClick = onWatchRewardedCoins)
                HeaderPillBanner(title = "COSMETIC SHOP")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlossyGameButton(
                        text = "CHARACTERS",
                        onClick = onOpenCharacterShop,
                        style = GlossyButtonStyle.BLUE,
                        height = 42.dp,
                        fontSize = 13.sp,
                        tag = "open_char_shop_button"
                    )
                    GlossyGameButton(
                        text = "BACK",
                        onClick = onBack,
                        style = GlossyButtonStyle.PURPLE,
                        height = 42.dp,
                        fontSize = 13.sp,
                        tag = "cosmetic_shop_back_button"
                    )
                }
            }

            // Category Tabs: HATS | GLASSES | TRAILS | EFFECTS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CosmeticCategory.entries.forEach { cat ->
                    val selected = cat == activeCategory
                    val shape = RoundedCornerShape(50)
                    Box(
                        modifier = Modifier
                            .testTag("cosmetic_tab_${cat.name}")
                            .padding(horizontal = 5.dp)
                            .clip(shape)
                            .background(
                                if (selected) Brush.verticalGradient(listOf(HeaderBlueTop, HeaderBlueBottom))
                                else Brush.verticalGradient(listOf(Color(0xAA16337A), Color(0xAA0C1D52)))
                            )
                            .border(2.dp, if (selected) CardSelectedGlow else PanelBlueBorder, shape)
                            .clickable { activeCategory = cat }
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (selected) Color(0xFFFFE55C) else Color.White
                            )
                        )
                    }
                }
            }

            // Main Content: Live Mascot Preview + Cosmetic Cards Grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Live preview wearing focused hat/glasses
                Column(
                    modifier = Modifier.width(160.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    JellyMascotAvatar(
                        character = profile.selectedCharacter,
                        hat = if (focusedItem.category == CosmeticCategory.HATS) focusedItem else profile.equippedHat,
                        glasses = if (focusedItem.category == CosmeticCategory.GLASSES) focusedItem else profile.equippedGlasses,
                        modifier = Modifier.size(135.dp)
                    )
                    OutlinedGameText(
                        text = focusedItem.displayName,
                        fontSize = 15.sp,
                        strokeWidth = 4f
                    )
                }

                // Grid of cosmetic items
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .background(PanelBlueBg)
                        .border(2.dp, PanelBlueBorder, RoundedCornerShape(20.dp))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(itemsInCategory) { item ->
                        val isSel = item == focusedItem
                        val isOwned = profile.unlockedCosmetics.contains(item.id)
                        val isEq = profile.equippedHatId == item.id ||
                            profile.equippedGlassesId == item.id ||
                            profile.equippedTrailId == item.id ||
                            profile.equippedEffectId == item.id
                        val shape = RoundedCornerShape(14.dp)

                        Column(
                            modifier = Modifier
                                .testTag("cosmetic_card_${item.id}")
                                .height(92.dp)
                                .clip(shape)
                                .background(Color(0x5598CCFF))
                                .border(
                                    width = if (isSel) 3.dp else 1.5.dp,
                                    color = if (isSel) CardSelectedGlow else Color.White.copy(alpha = 0.6f),
                                    shape = shape
                                )
                                .clickable { focusedItem = item }
                                .padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            CosmeticItemIllustration(
                                item = item,
                                modifier = Modifier.size(50.dp)
                            )
                            Text(
                                text = when {
                                    isEq -> "EQUIPPED"
                                    isOwned -> "OWNED"
                                    else -> "${item.price}"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isEq) Color(0xFF76FF03) else CoinGold
                                )
                            )
                        }
                    }
                }
            }

            // Bottom Equip / Unlock button
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                val label = when {
                    equipped -> "UNEQUIP"
                    unlocked -> "EQUIP"
                    else -> "UNLOCK  ${focusedItem.price}"
                }
                GlossyGameButton(
                    text = label,
                    onClick = { onUnlockOrEquip(focusedItem) },
                    style = when {
                        equipped -> GlossyButtonStyle.ORANGE
                        unlocked || canAfford -> GlossyButtonStyle.GREEN
                        else -> GlossyButtonStyle.RED
                    },
                    enabled = unlocked || canAfford,
                    modifier = Modifier.width(220.dp),
                    height = 46.dp,
                    tag = "cosmetic_action_button"
                )
            }
        }
    }
}

// 9. SEVEN-DAY REWARDS SCREEN (matches showcase screen 9)
@Composable
fun DailyRewardsScreen(
    profile: PlayerProfile,
    onClaimReward: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val today = System.currentTimeMillis() / 86_400_000L
    val claimable = profile.isRewardClaimableToday(today)
    val currentDayIndex = profile.rewardStreakDay % SEVEN_DAY_REWARDS.size

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.img_bg_rewards_treasure_1796499105704),
            contentDescription = "Daily Rewards Treasure Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x330C1A52))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CoinCounterPill(coins = profile.coins)
                HeaderPillBanner(title = "7 DAY REWARDS", isRedRibbon = true)
                GlossyGameButton(
                    text = "BACK",
                    onClick = onBack,
                    style = GlossyButtonStyle.PURPLE,
                    height = 42.dp,
                    fontSize = 13.sp,
                    tag = "rewards_back_button"
                )
            }

            // 7 Day Vertical Reward Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SEVEN_DAY_REWARDS.forEachIndexed { idx, reward ->
                    val alreadyClaimed = idx < currentDayIndex || (!claimable && idx == currentDayIndex && profile.lastRewardClaimEpochDay == today)
                    val isTodayCard = claimable && idx == currentDayIndex
                    val cardShape = RoundedCornerShape(16.dp)

                    Column(
                        modifier = Modifier
                            .testTag("reward_day_${reward.day}")
                            .weight(1f)
                            .fillMaxHeight(if (isTodayCard) 0.94f else 0.84f)
                            .shadow(if (isTodayCard) 10.dp else 4.dp, cardShape)
                            .clip(cardShape)
                            .background(
                                Brush.verticalGradient(
                                    if (isTodayCard) listOf(Color(0xFFFFF4B8), Color(0xFFFFD54F))
                                    else listOf(Color(0xEEEDF7FF), Color(0xEEB7D8FF))
                                )
                            )
                            .border(
                                width = if (isTodayCard) 3.5.dp else 2.dp,
                                color = if (isTodayCard) Color(0xFFFF6D00) else Color(0xFF42A5F5),
                                shape = cardShape
                            )
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "DAY ${reward.day}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color(0xFF153282),
                                fontWeight = FontWeight.ExtraBold
                            )
                        )

                        when {
                            reward.isMegaChest -> Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "Treasure Chest",
                                tint = Color(0xFFFF8F00),
                                modifier = Modifier.size(38.dp)
                            )
                            reward.isGemPack -> Icon(
                                imageVector = Icons.Filled.Diamond,
                                contentDescription = "Gem Pack",
                                tint = Color(0xFF9C27B0),
                                modifier = Modifier.size(36.dp)
                            )
                            reward.isSpecialGift -> Icon(
                                imageVector = Icons.Filled.CardGiftcard,
                                contentDescription = "Gift Box",
                                tint = Color(0xFFE91E63),
                                modifier = Modifier.size(36.dp)
                            )
                            else -> CoinIconBadge(size = 36.dp)
                        }

                        if (alreadyClaimed) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Claimed",
                                tint = Color(0xFF28B514),
                                modifier = Modifier.size(26.dp)
                            )
                        } else {
                            Text(
                                text = "+${reward.coins}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color(0xFFD46A00),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }
                }
            }

            GlossyGameButton(
                text = if (claimable) "CLAIM DAY ${currentDayIndex + 1} REWARD" else "COME BACK TOMORROW!",
                onClick = onClaimReward,
                style = if (claimable) GlossyButtonStyle.GREEN else GlossyButtonStyle.BLUE,
                enabled = claimable,
                modifier = Modifier.width(280.dp),
                height = 50.dp,
                tag = "claim_daily_reward_button"
            )
        }
    }
}

// 10. SETTINGS SCREEN (matches showcase screen 10)
@Composable
fun SettingsScreen(
    profile: PlayerProfile,
    onMusicChange: (Boolean) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onLanguageChange: (GameLanguage) -> Unit,
    onOpenStore: () -> Unit,
    onRestorePurchases: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val languages = GameLanguage.entries
    val langIdx = languages.indexOf(profile.language).coerceAtLeast(0)

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.img_bg_stage_magic_1796499103680),
            contentDescription = "Settings Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            HeaderPillBanner(title = "SETTINGS")

            // Frosted Royal Blue Settings Card
            val panelShape = RoundedCornerShape(24.dp)
            Column(
                modifier = Modifier
                    .width(440.dp)
                    .shadow(12.dp, panelShape)
                    .clip(panelShape)
                    .background(PanelBlueBg)
                    .border(3.dp, PanelBlueBorder, panelShape)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SettingsToggleRow(
                    icon = Icons.Filled.MusicNote,
                    label = "Music",
                    checked = profile.musicEnabled,
                    onCheckedChange = onMusicChange,
                    tag = "settings_music_switch"
                )
                SettingsToggleRow(
                    icon = Icons.Filled.VolumeUp,
                    label = "Sound",
                    checked = profile.soundEnabled,
                    onCheckedChange = onSoundChange,
                    tag = "settings_sound_switch"
                )
                SettingsToggleRow(
                    icon = Icons.Filled.Vibration,
                    label = "Vibration",
                    checked = profile.vibrationEnabled,
                    onCheckedChange = onVibrationChange,
                    tag = "settings_vibration_switch"
                )

                // Language selector row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = "Language",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Language",
                            style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .testTag("lang_prev_button")
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0x55FFFFFF))
                                .clickable {
                                    onLanguageChange(languages[(langIdx - 1 + languages.size) % languages.size])
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Previous Language", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = profile.language.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(color = Color(0xFFFFE55C)),
                            modifier = Modifier.width(86.dp),
                            textAlign = TextAlign.Center
                        )
                        Box(
                            modifier = Modifier
                                .testTag("lang_next_button")
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0x55FFFFFF))
                                .clickable {
                                    onLanguageChange(languages[(langIdx + 1) % languages.size])
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, "Next Language", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlossyGameButton(
                    text = "BACK",
                    onClick = onBack,
                    style = GlossyButtonStyle.PURPLE,
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    height = 44.dp,
                    modifier = Modifier.width(130.dp),
                    tag = "settings_back_button"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlossyGameButton(
                        text = if (profile.adsRemoved) "VIP STORE" else "REMOVE ADS",
                        onClick = onOpenStore,
                        style = GlossyButtonStyle.ORANGE,
                        height = 44.dp,
                        fontSize = 13.sp,
                        tag = "settings_store_button"
                    )
                    GlossyGameButton(
                        text = "RESTORE",
                        onClick = onRestorePurchases,
                        style = GlossyButtonStyle.BLUE,
                        height = 44.dp,
                        fontSize = 13.sp,
                        tag = "settings_restore_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ActionGreenBottom,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFF455A64)
            )
        )
    }
}

// 11. ACHIEVEMENTS SCREEN (matches showcase screen 11)
@Composable
fun AchievementsScreen(
    profile: PlayerProfile,
    onClaimAchievement: (AchievementId) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val claimedCount = profile.claimedAchievements.size
    val totalCount = AchievementId.entries.size

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.img_bg_stage_magic_1796499103680),
            contentDescription = "Achievements Trophy Room",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CoinCounterPill(coins = profile.coins)
                HeaderPillBanner(title = "ACHIEVEMENTS")
                GlossyGameButton(
                    text = "BACK",
                    onClick = onBack,
                    style = GlossyButtonStyle.PURPLE,
                    height = 42.dp,
                    fontSize = 13.sp,
                    tag = "achievements_back_button"
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Trophy Pedestal Showcase
                Column(
                    modifier = Modifier
                        .width(180.dp)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(Color(0x99FFD54F), Color.Transparent))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Golden Trophy",
                            tint = CoinGold,
                            modifier = Modifier.size(96.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedGameText(
                        text = "$claimedCount / $totalCount",
                        fontSize = 22.sp,
                        fillColor = Color(0xFFFFE55C)
                    )
                    Text(
                        text = "COMPLETED",
                        style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFFD6EEFF))
                    )
                }

                // Right Scrollable Achievement Cards
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(AchievementId.entries) { ach ->
                        val progress = profile.achievementProgress(ach).coerceAtMost(ach.target)
                        val fraction = (progress.toFloat() / ach.target.toFloat()).coerceIn(0f, 1f)
                        val pct = (fraction * 100).toInt()
                        val claimed = profile.claimedAchievements.contains(ach.name)
                        val readyToClaim = !claimed && progress >= ach.target
                        val cardShape = RoundedCornerShape(18.dp)

                        Row(
                            modifier = Modifier
                                .testTag("achievement_card_${ach.name}")
                                .fillMaxWidth()
                                .clip(cardShape)
                                .background(PanelBlueBg)
                                .border(
                                    width = if (readyToClaim) 2.5.dp else 1.5.dp,
                                    color = if (readyToClaim) CardSelectedGlow else PanelBlueBorder,
                                    shape = cardShape
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF2860C8)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (ach) {
                                        AchievementId.SPEED_RUNNER -> Icons.Filled.RocketLaunch
                                        AchievementId.SUPER_JUMPER -> Icons.Filled.Star
                                        else -> Icons.Filled.EmojiEvents
                                    },
                                    contentDescription = ach.title,
                                    tint = CoinGold,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ach.title,
                                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                                )
                                Text(
                                    text = "${ach.description} ($progress/${ach.target})",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFB3E5FC))
                                )
                                Spacer(Modifier.height(5.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    LinearProgressIndicator(
                                        progress = { fraction },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(9.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = if (fraction >= 1f) ActionGreenTop else Color(0xFF4FC3F7),
                                        trackColor = Color(0xFF0E235C)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "$pct%",
                                        style = MaterialTheme.typography.labelMedium.copy(color = Color.White)
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            when {
                                claimed -> Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Claimed",
                                    tint = Color(0xFF76FF03),
                                    modifier = Modifier.size(28.dp)
                                )
                                readyToClaim -> GlossyGameButton(
                                    text = "+${ach.rewardCoins}",
                                    onClick = { onClaimAchievement(ach) },
                                    style = GlossyButtonStyle.GREEN,
                                    height = 38.dp,
                                    fontSize = 13.sp,
                                    tag = "claim_ach_${ach.name}"
                                )
                                else -> Row(verticalAlignment = Alignment.CenterVertically) {
                                    CoinIconBadge(size = 20.dp)
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${ach.rewardCoins}",
                                        style = MaterialTheme.typography.labelLarge.copy(color = CoinGold)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
