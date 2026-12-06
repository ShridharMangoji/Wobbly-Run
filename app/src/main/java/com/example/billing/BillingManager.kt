package com.example.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class BillingProduct(
    val productId: String,
    val purchaseOptionId: String,
    val tag: String,
    val title: String,
    val subtitle: String,
    val fallbackPrice: String,
    val isConsumable: Boolean,
    val coinAmount: Int = 0
) {
    REMOVE_ADS(
        productId = "remove_ads",
        purchaseOptionId = "buy-remove-ads",
        tag = "no-ads",
        title = "Remove Ads",
        subtitle = "No banner, interstitial, app-open, or native ads",
        fallbackPrice = "$2.99",
        isConsumable = false
    ),
    STARTER_BUNDLE(
        productId = "starter_bundle",
        purchaseOptionId = "buy-starter-bundle",
        tag = "starter-pack",
        title = "Jelly Starter Pack",
        subtitle = "All 6 Jellies + Royal Crown + 2,500 Coins",
        fallbackPrice = "$4.99",
        isConsumable = false,
        coinAmount = 2500
    ),
    COINS_SMALL(
        productId = "coins_pack_small",
        purchaseOptionId = "buy-coins-small",
        tag = "coins-pack",
        title = "1,000 Coins",
        subtitle = "Handful of Shiny Coins",
        fallbackPrice = "$0.99",
        isConsumable = true,
        coinAmount = 1000
    ),
    COINS_MEDIUM(
        productId = "coins_pack_medium",
        purchaseOptionId = "buy-coins-medium",
        tag = "coins-pack",
        title = "3,500 Coins",
        subtitle = "Popular Treasure Sack",
        fallbackPrice = "$2.99",
        isConsumable = true,
        coinAmount = 3500
    ),
    COINS_MEGA(
        productId = "coins_pack_mega",
        purchaseOptionId = "buy-coins-mega",
        tag = "coins-pack",
        title = "10,000 Coins",
        subtitle = "Mega Royal Vault",
        fallbackPrice = "$6.99",
        isConsumable = true,
        coinAmount = 10000
    );

    companion object {
        fun fromId(id: String): BillingProduct? = entries.find { it.productId == id }
    }
}

data class StoreProductUi(
    val product: BillingProduct,
    val displayPrice: String,
    val isAvailableInPlayStore: Boolean
)

interface BillingEntitlementListener {
    fun onProductGranted(product: BillingProduct, purchaseToken: String, isRestore: Boolean)
    fun onBillingMessage(message: String)
}

class BillingManager(
    context: Context,
    private val listener: BillingEntitlementListener
) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val productDetailsMap = LinkedHashMap<String, ProductDetails>()
    private var reconnectAttempt = 0

    private val _billingConnected = MutableStateFlow(false)
    val billingConnected: StateFlow<Boolean> = _billingConnected.asStateFlow()

    private val _storeProducts = MutableStateFlow(
        BillingProduct.entries.map {
            StoreProductUi(
                product = it,
                displayPrice = it.fallbackPrice,
                isAvailableInPlayStore = false
            )
        }
    )
    val storeProducts: StateFlow<List<StoreProductUi>> = _storeProducts.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            _billingConnected.value = true
            queryCatalogAndRestore()
            return
        }
        try {
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        reconnectAttempt = 0
                        _billingConnected.value = true
                        queryCatalogAndRestore()
                    } else {
                        _billingConnected.value = false
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _billingConnected.value = false
                    scheduleReconnect()
                }
            })
        } catch (_: Throwable) {
            _billingConnected.value = false
        }
    }

    private fun scheduleReconnect() {
        if (reconnectAttempt >= 3) return
        reconnectAttempt++
        scope.launch {
            delay(2000L * reconnectAttempt)
            startConnection()
        }
    }

    private fun queryCatalogAndRestore() {
        queryProducts()
        queryExistingPurchases(userInitiated = false)
    }

    private fun resolvePurchaseOffer(
        details: ProductDetails?,
        product: BillingProduct
    ): ProductDetails.OneTimePurchaseOfferDetails? {
        if (details == null) return null
        val offers = details.oneTimePurchaseOfferDetailsList
        if (!offers.isNullOrEmpty()) {
            return offers.firstOrNull { it.purchaseOptionId == product.purchaseOptionId }
                ?: offers.firstOrNull()
        }
        return details.oneTimePurchaseOfferDetails
    }

    fun queryProducts() {
        if (!billingClient.isReady) return
        val productList = BillingProduct.entries.map { item ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(item.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient.queryProductDetailsAsync(params) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                productDetailsMap.clear()
                queryResult.productDetailsList.forEach { details ->
                    productDetailsMap[details.productId] = details
                }
                _storeProducts.value = BillingProduct.entries.map { item ->
                    val details = productDetailsMap[item.productId]
                    val offer = resolvePurchaseOffer(details, item)
                    StoreProductUi(
                        product = item,
                        displayPrice = offer?.formattedPrice ?: item.fallbackPrice,
                        isAvailableInPlayStore = details != null
                    )
                }
            }
        }
    }

    fun launchPurchase(activity: Activity?, product: BillingProduct) {
        if (activity == null || activity.isFinishing || activity.isDestroyed) return
        if (!billingClient.isReady) {
            startConnection()
            listener.onBillingMessage("Connecting to Google Play Store...")
            return
        }
        val details = productDetailsMap[product.productId]
        if (details == null) {
            queryProducts()
            listener.onBillingMessage("Configure '${product.productId}' in Play Console to purchase.")
            return
        }
        val offer = resolvePurchaseOffer(details, product)
        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        val offerToken = offer?.offerToken
        if (!offerToken.isNullOrBlank()) {
            productParamsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK &&
            result.responseCode != BillingClient.BillingResponseCode.USER_CANCELED
        ) {
            listener.onBillingMessage("Purchase could not start (${result.debugMessage.ifBlank { "Play Store unavailable" }})")
        }
    }

    fun queryExistingPurchases(userInitiated: Boolean) {
        if (!billingClient.isReady) {
            if (userInitiated) {
                startConnection()
                listener.onBillingMessage("Google Play Store not available right now.")
            }
            return
        }
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        billingClient.queryPurchasesAsync(params) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                var restoredAny = false
                purchases.forEach { purchase ->
                    if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                        processVerifiedPurchase(purchase, isRestore = true)
                        restoredAny = true
                    }
                }
                if (userInitiated) {
                    listener.onBillingMessage(
                        if (restoredAny) "Purchases restored!" else "No previous purchases found."
                    )
                }
            } else if (userInitiated) {
                listener.onBillingMessage("Could not restore purchases right now.")
            }
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { purchase ->
                    when (purchase.purchaseState) {
                        Purchase.PurchaseState.PURCHASED -> {
                            processVerifiedPurchase(purchase, isRestore = false)
                        }
                        Purchase.PurchaseState.PENDING -> {
                            listener.onBillingMessage("Purchase pending confirmation from Google Play.")
                        }
                        else -> {}
                    }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                // Silent return when user cancels Play dialog
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                queryExistingPurchases(userInitiated = true)
            }
            else -> {
                listener.onBillingMessage("Play Store billing error (${billingResult.responseCode}).")
            }
        }
    }

    private fun processVerifiedPurchase(purchase: Purchase, isRestore: Boolean) {
        val token = purchase.purchaseToken
        purchase.products.forEach { productId ->
            val product = BillingProduct.fromId(productId) ?: return@forEach
            if (product.isConsumable) {
                val consumeParams = ConsumeParams.newBuilder()
                    .setPurchaseToken(token)
                    .build()
                billingClient.consumeAsync(consumeParams) { result, _ ->
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        scope.launch {
                            listener.onProductGranted(product, token, isRestore)
                        }
                    }
                }
            } else {
                if (!purchase.isAcknowledged) {
                    val ackParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(token)
                        .build()
                    billingClient.acknowledgePurchase(ackParams) { result ->
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            scope.launch {
                                listener.onProductGranted(product, token, isRestore)
                            }
                        }
                    }
                } else {
                    scope.launch {
                        listener.onProductGranted(product, token, isRestore)
                    }
                }
            }
        }
    }

    fun endConnection() {
        try {
            billingClient.endConnection()
        } catch (_: Throwable) {
        }
    }
}
