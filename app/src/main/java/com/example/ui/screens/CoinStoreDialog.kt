package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.billing.BillingProduct
import com.example.billing.StoreProductUi
import com.example.model.PlayerProfile
import com.example.ui.components.CircularMenuButton
import com.example.ui.components.CoinIconBadge
import com.example.ui.components.GlossyButtonStyle
import com.example.ui.components.GlossyGameButton
import com.example.ui.components.HeaderPillBanner
import com.example.ui.theme.CardSelectedGlow
import com.example.ui.theme.CoinGold
import com.example.ui.theme.PanelBlueBg
import com.example.ui.theme.PanelBlueBorder

@Composable
fun CoinStoreOverlay(
    profile: PlayerProfile,
    products: List<StoreProductUi>,
    onPurchaseProduct: (BillingProduct) -> Unit,
    onWatchRewardedCoins: () -> Unit,
    onRestorePurchases: () -> Unit,
    onDismiss: () -> Unit
) {
    // Intercept hardware/gesture Back button while popup is visible
    BackHandler(enabled = true) {
        onDismiss()
    }

    val scrimInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xBB071336))
            .clickable(
                interactionSource = scrimInteraction,
                indication = null,
                onClick = onDismiss
            )
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        val cardShape = RoundedCornerShape(24.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .fillMaxHeight(0.92f)
                .shadow(16.dp, cardShape)
                .clip(cardShape)
                .background(Brush.verticalGradient(listOf(Color(0xEE1841A6), Color(0xEE0D225E))))
                .border(3.dp, PanelBlueBorder, cardShape)
                .clickable(
                    interactionSource = cardInteraction,
                    indication = null,
                    onClick = {}
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlossyGameButton(
                    text = "RESTORE",
                    onClick = onRestorePurchases,
                    style = GlossyButtonStyle.BLUE,
                    icon = Icons.Filled.Restore,
                    height = 42.dp,
                    fontSize = 13.sp,
                    tag = "store_restore_button"
                )
                HeaderPillBanner(title = "COIN & VIP STORE")
                CircularMenuButton(
                    icon = Icons.Filled.Close,
                    contentDescription = "Close Store",
                    onClick = onDismiss,
                    style = GlossyButtonStyle.RED,
                    size = 44.dp,
                    tag = "store_close_button"
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 4.dp)
            ) {
                // Free Rewarded Video Coin Offer
                item {
                    val rowShape = RoundedCornerShape(16.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(rowShape)
                            .background(Color(0x5528B514))
                            .border(2.dp, Color(0xFF8CFF66), rowShape)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VideoLibrary,
                            contentDescription = "Rewarded Ad",
                            tint = Color(0xFFFFE55C),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Free +250 Coins",
                                style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                            )
                            Text(
                                text = "Watch a short rewarded video ad",
                                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFD6FFE0))
                            )
                        }
                        GlossyGameButton(
                            text = "WATCH",
                            onClick = onWatchRewardedCoins,
                            style = GlossyButtonStyle.GREEN,
                            height = 42.dp,
                            fontSize = 13.sp,
                            modifier = Modifier.width(115.dp),
                            tag = "store_watch_ad_button"
                        )
                    }
                }

                // Google Play Billing In-App Products
                items(products) { item ->
                    val owned = when (item.product) {
                        BillingProduct.REMOVE_ADS -> profile.adsRemoved
                        BillingProduct.STARTER_BUNDLE -> profile.starterBundleOwned
                        else -> false
                    }
                    val rowShape = RoundedCornerShape(16.dp)
                    Row(
                        modifier = Modifier
                            .testTag("iap_row_${item.product.productId}")
                            .fillMaxWidth()
                            .clip(rowShape)
                            .background(PanelBlueBg)
                            .border(
                                width = if (item.product == BillingProduct.REMOVE_ADS || item.product == BillingProduct.STARTER_BUNDLE) 2.dp else 1.5.dp,
                                color = if (owned) Color(0xFF76FF03) else CardSelectedGlow.copy(alpha = 0.75f),
                                shape = rowShape
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when (item.product) {
                            BillingProduct.REMOVE_ADS -> Icon(
                                imageVector = Icons.Filled.Block,
                                contentDescription = "Remove Ads",
                                tint = Color(0xFFFF6B6B),
                                modifier = Modifier.size(32.dp)
                            )
                            BillingProduct.STARTER_BUNDLE -> Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "Starter Pack",
                                tint = CoinGold,
                                modifier = Modifier.size(32.dp)
                            )
                            else -> CoinIconBadge(size = 32.dp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.product.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            Text(
                                text = item.product.subtitle,
                                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFD1E8FF))
                            )
                        }
                        GlossyGameButton(
                            text = if (owned) "OWNED" else item.displayPrice,
                            onClick = { onPurchaseProduct(item.product) },
                            style = if (owned) GlossyButtonStyle.BLUE else GlossyButtonStyle.ORANGE,
                            enabled = !owned,
                            height = 42.dp,
                            fontSize = 13.sp,
                            modifier = Modifier.width(115.dp),
                            tag = "iap_buy_${item.product.productId}"
                        )
                    }
                }
            }
        }
    }
}
