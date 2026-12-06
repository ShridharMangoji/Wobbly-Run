package com.example.ads

import android.app.Activity
import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AdUnitIds {
    const val APP_ID = "ca-app-pub-6160291948538914~9365227731"

    // Production Ad Unit IDs (automatically active in signed release builds)
    private const val PROD_APP_OPEN = "ca-app-pub-6160291948538914/7860574375"
    private const val PROD_BANNER = "ca-app-pub-6160291948538914/2099760047"
    private const val PROD_INTERSTITIAL_1 = "ca-app-pub-6160291948538914/5133117490"
    private const val PROD_INTERSTITIAL_2 = "ca-app-pub-6160291948538914/4931158709"
    private const val PROD_NATIVE_ADVANCED = "ca-app-pub-6160291948538914/7174178663"
    private const val PROD_REWARDED = "ca-app-pub-6160291948538914/7567709141"
    private const val PROD_REWARDED_INTERSTITIAL = "ca-app-pub-6160291948538914/5338352816"

    // Official Google AdMob Test Ad Unit IDs (safe for debug/emulator testing)
    private const val TEST_APP_OPEN = "ca-app-pub-3940256099942544/9257395921"
    private const val TEST_BANNER = "ca-app-pub-3940256099942544/6300978111"
    private const val TEST_INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
    private const val TEST_NATIVE = "ca-app-pub-3940256099942544/2247696110"
    private const val TEST_REWARDED = "ca-app-pub-3940256099942544/5224354917"
    private const val TEST_REWARDED_INTERSTITIAL = "ca-app-pub-3940256099942544/5354046379"

    val APP_OPEN: String get() = if (BuildConfig.DEBUG) TEST_APP_OPEN else PROD_APP_OPEN
    val BANNER: String get() = if (BuildConfig.DEBUG) TEST_BANNER else PROD_BANNER
    val INTERSTITIAL_1: String get() = if (BuildConfig.DEBUG) TEST_INTERSTITIAL else PROD_INTERSTITIAL_1
    val INTERSTITIAL_2: String get() = if (BuildConfig.DEBUG) TEST_INTERSTITIAL else PROD_INTERSTITIAL_2
    val NATIVE_ADVANCED: String get() = if (BuildConfig.DEBUG) TEST_NATIVE else PROD_NATIVE_ADVANCED
    val REWARDED: String get() = if (BuildConfig.DEBUG) TEST_REWARDED else PROD_REWARDED
    val REWARDED_INTERSTITIAL: String
        get() = if (BuildConfig.DEBUG) TEST_REWARDED_INTERSTITIAL else PROD_REWARDED_INTERSTITIAL
}

class AdManager(context: Context) {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private var appOpenAd: AppOpenAd? = null
    private var interstitial1: InterstitialAd? = null
    private var interstitial2: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var rewardedInterstitialAd: RewardedInterstitialAd? = null
    private var interstitialToggle = false
    private var appOpenShownThisLaunch = false
    private var isInitialized = false
    private var isLoadingRewarded = false

    @Volatile
    var adsRemoved: Boolean = false
        set(value) {
            field = value
            if (value) {
                appOpenAd = null
                interstitial1 = null
                interstitial2 = null
                _nativeAd.value?.destroy()
                _nativeAd.value = null
            }
        }

    private val _nativeAd = MutableStateFlow<NativeAd?>(null)
    val nativeAd: StateFlow<NativeAd?> = _nativeAd.asStateFlow()

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    fun initialize(initialAdsRemoved: Boolean = false) {
        adsRemoved = initialAdsRemoved
        if (isInitialized || !isNetworkAvailable()) return
        try {
            isInitialized = true
            if (BuildConfig.DEBUG) {
                MobileAds.setRequestConfiguration(
                    RequestConfiguration.Builder()
                        .setTestDeviceIds(listOf(AdRequest.DEVICE_ID_EMULATOR))
                        .build()
                )
            }
            MobileAds.initialize(appContext) {
                runOnMain {
                    if (!adsRemoved) {
                        loadAppOpenAd()
                        loadInterstitial1()
                        loadInterstitial2()
                        loadNativeAd()
                    }
                    loadRewardedAd()
                    loadRewardedInterstitialAd()
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "AdMob init failed: ${t.message}")
            isInitialized = false
        }
    }

    fun isNetworkAvailable(): Boolean {
        return try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Throwable) {
            false
        }
    }

    private fun loadAppOpenAd() = runOnMain {
        if (adsRemoved || !isNetworkAvailable()) return@runOnMain
        try {
            AppOpenAd.load(
                appContext,
                AdUnitIds.APP_OPEN,
                AdRequest.Builder().build(),
                object : AppOpenAd.AppOpenAdLoadCallback() {
                    override fun onAdLoaded(ad: AppOpenAd) {
                        if (!adsRemoved) appOpenAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(TAG, "AppOpen failed: ${error.message}")
                        appOpenAd = null
                    }
                }
            )
        } catch (t: Throwable) {
            Log.w(TAG, "AppOpen error: ${t.message}")
            appOpenAd = null
        }
    }

    fun showAppOpenIfAvailable(activity: Activity) = runOnMain {
        if (adsRemoved || appOpenShownThisLaunch || activity.isFinishing || activity.isDestroyed) return@runOnMain
        val ad = appOpenAd ?: return@runOnMain
        appOpenShownThisLaunch = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                appOpenAd = null
            }
        }
        try {
            ad.show(activity)
        } catch (_: Throwable) {
            appOpenAd = null
        }
    }

    private fun loadInterstitial1() = runOnMain {
        if (adsRemoved || !isNetworkAvailable()) return@runOnMain
        try {
            InterstitialAd.load(
                appContext,
                AdUnitIds.INTERSTITIAL_1,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        if (!adsRemoved) interstitial1 = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(TAG, "Interstitial1 failed: ${error.message}")
                        interstitial1 = null
                    }
                }
            )
        } catch (_: Throwable) {
            interstitial1 = null
        }
    }

    private fun loadInterstitial2() = runOnMain {
        if (adsRemoved || !isNetworkAvailable()) return@runOnMain
        try {
            InterstitialAd.load(
                appContext,
                AdUnitIds.INTERSTITIAL_2,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        if (!adsRemoved) interstitial2 = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(TAG, "Interstitial2 failed: ${error.message}")
                        interstitial2 = null
                    }
                }
            )
        } catch (_: Throwable) {
            interstitial2 = null
        }
    }

    fun showInterstitial(activity: Activity?, onDone: () -> Unit = {}) = runOnMain {
        if (adsRemoved || activity == null || activity.isFinishing || activity.isDestroyed) {
            onDone()
            return@runOnMain
        }
        val ad = if (!interstitialToggle) {
            interstitialToggle = true
            interstitial1 ?: interstitial2
        } else {
            interstitialToggle = false
            interstitial2 ?: interstitial1
        }
        if (ad == null) {
            loadInterstitial1()
            loadInterstitial2()
            onDone()
            return@runOnMain
        }
        val wasFirst = (ad === interstitial1)
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                if (wasFirst) {
                    interstitial1 = null
                    loadInterstitial1()
                } else {
                    interstitial2 = null
                    loadInterstitial2()
                }
                onDone()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                if (wasFirst) interstitial1 = null else interstitial2 = null
                onDone()
            }
        }
        try {
            ad.show(activity)
        } catch (_: Throwable) {
            onDone()
        }
    }

    private fun loadRewardedAd(onLoadedCallback: ((RewardedAd?) -> Unit)? = null) = runOnMain {
        if (!isNetworkAvailable()) {
            onLoadedCallback?.invoke(null)
            return@runOnMain
        }
        try {
            isLoadingRewarded = true
            RewardedAd.load(
                appContext,
                AdUnitIds.REWARDED,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        isLoadingRewarded = false
                        rewardedAd = ad
                        _isRewardedReady.value = true
                        onLoadedCallback?.invoke(ad)
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoadingRewarded = false
                        Log.w(TAG, "Rewarded failed: ${error.message}")
                        rewardedAd = null
                        _isRewardedReady.value = rewardedInterstitialAd != null
                        onLoadedCallback?.invoke(null)
                    }
                }
            )
        } catch (t: Throwable) {
            isLoadingRewarded = false
            Log.w(TAG, "Rewarded error: ${t.message}")
            rewardedAd = null
            onLoadedCallback?.invoke(null)
        }
    }

    private fun loadRewardedInterstitialAd(onLoadedCallback: ((RewardedInterstitialAd?) -> Unit)? = null) = runOnMain {
        if (!isNetworkAvailable()) {
            onLoadedCallback?.invoke(null)
            return@runOnMain
        }
        try {
            RewardedInterstitialAd.load(
                appContext,
                AdUnitIds.REWARDED_INTERSTITIAL,
                AdRequest.Builder().build(),
                object : RewardedInterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedInterstitialAd) {
                        rewardedInterstitialAd = ad
                        _isRewardedReady.value = true
                        onLoadedCallback?.invoke(ad)
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(TAG, "RewardedInterstitial failed: ${error.message}")
                        rewardedInterstitialAd = null
                        _isRewardedReady.value = rewardedAd != null
                        onLoadedCallback?.invoke(null)
                    }
                }
            )
        } catch (t: Throwable) {
            Log.w(TAG, "RewardedInterstitial error: ${t.message}")
            rewardedInterstitialAd = null
            onLoadedCallback?.invoke(null)
        }
    }

    private fun presentRewardedAd(
        activity: Activity,
        ad: RewardedAd,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit
    ) {
        if (activity.isFinishing || activity.isDestroyed) {
            onUnavailable()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _isRewardedReady.value = rewardedInterstitialAd != null
                loadRewardedAd()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                loadRewardedAd()
                onUnavailable()
            }
        }
        try {
            ad.show(activity) { onRewardEarned() }
        } catch (_: Throwable) {
            rewardedAd = null
            onUnavailable()
        }
    }

    private fun presentRewardedInterstitial(
        activity: Activity,
        ad: RewardedInterstitialAd,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit
    ) {
        if (activity.isFinishing || activity.isDestroyed) {
            onUnavailable()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedInterstitialAd = null
                _isRewardedReady.value = rewardedAd != null
                loadRewardedInterstitialAd()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedInterstitialAd = null
                loadRewardedInterstitialAd()
                onUnavailable()
            }
        }
        try {
            ad.show(activity) { onRewardEarned() }
        } catch (_: Throwable) {
            rewardedInterstitialAd = null
            onUnavailable()
        }
    }

    private var isRewardedRequestActive = false

    fun showRewarded(
        activity: Activity?,
        onLoading: () -> Unit = {},
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit = {}
    ) = runOnMain {
        if (isRewardedRequestActive) return@runOnMain
        if (activity == null || activity.isFinishing || activity.isDestroyed || !isNetworkAvailable()) {
            onUnavailable()
            return@runOnMain
        }
        if (!isInitialized) {
            initialize(adsRemoved)
        }
        val readyAd = rewardedAd
        if (readyAd != null) {
            presentRewardedAd(activity, readyAd, onRewardEarned, onUnavailable)
            return@runOnMain
        }
        val readyRi = rewardedInterstitialAd
        if (readyRi != null) {
            presentRewardedInterstitial(activity, readyRi, onRewardEarned, onUnavailable)
            return@runOnMain
        }
        // Load on demand and show automatically as soon as Google AdMob returns a video
        isRewardedRequestActive = true
        onLoading()
        loadRewardedAd { loaded ->
            if (loaded != null) {
                isRewardedRequestActive = false
                presentRewardedAd(activity, loaded, onRewardEarned, onUnavailable)
            } else {
                loadRewardedInterstitialAd { loadedRi ->
                    isRewardedRequestActive = false
                    if (loadedRi != null) {
                        presentRewardedInterstitial(activity, loadedRi, onRewardEarned, onUnavailable)
                    } else {
                        onUnavailable()
                    }
                }
            }
        }
    }

    fun showRewardedInterstitial(
        activity: Activity?,
        onLoading: () -> Unit = {},
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit = {}
    ) = runOnMain {
        if (isRewardedRequestActive) return@runOnMain
        if (activity == null || activity.isFinishing || activity.isDestroyed || !isNetworkAvailable()) {
            onUnavailable()
            return@runOnMain
        }
        if (!isInitialized) {
            initialize(adsRemoved)
        }
        val riAd = rewardedInterstitialAd
        if (riAd != null) {
            presentRewardedInterstitial(activity, riAd, onRewardEarned, onUnavailable)
            return@runOnMain
        }
        isRewardedRequestActive = true
        onLoading()
        loadRewardedInterstitialAd { loaded ->
            isRewardedRequestActive = false
            if (loaded != null) {
                presentRewardedInterstitial(activity, loaded, onRewardEarned, onUnavailable)
            } else {
                val backup = rewardedAd
                if (backup != null) {
                    presentRewardedAd(activity, backup, onRewardEarned, onUnavailable)
                } else {
                    onUnavailable()
                }
            }
        }
    }

    private fun loadNativeAd() = runOnMain {
        if (adsRemoved || !isNetworkAvailable()) return@runOnMain
        try {
            val loader = AdLoader.Builder(appContext, AdUnitIds.NATIVE_ADVANCED)
                .forNativeAd { ad ->
                    if (adsRemoved) {
                        ad.destroy()
                    } else {
                        _nativeAd.value?.destroy()
                        _nativeAd.value = ad
                    }
                }
                .withAdListener(object : AdListener() {
                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(TAG, "NativeAd failed: ${error.message}")
                    }
                })
                .build()
            loader.loadAd(AdRequest.Builder().build())
        } catch (_: Throwable) {
        }
    }

    fun destroy() {
        _nativeAd.value?.destroy()
        _nativeAd.value = null
    }

    companion object {
        private const val TAG = "WobblyAdManager"
    }
}

@Composable
fun AdMobBannerBar(
    adManager: AdManager,
    adsRemoved: Boolean,
    modifier: Modifier = Modifier
) {
    if (adsRemoved || !adManager.isNetworkAvailable()) return

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isLoaded by remember { mutableStateOf(false) }

    val adView = remember(context) {
        AdView(context).apply {
            val widthDp = (context.resources.displayMetrics.widthPixels /
                context.resources.displayMetrics.density).toInt().coerceAtLeast(320)
            setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp))
            adUnitId = AdUnitIds.BANNER
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    isLoaded = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoaded = false
                }
            }
            try {
                loadAd(AdRequest.Builder().build())
            } catch (_: Throwable) {
                isLoaded = false
            }
        }
    }

    DisposableEffect(lifecycleOwner, adView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> adView.resume()
                Lifecycle.Event.ON_PAUSE -> adView.pause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            adView.pause()
            adView.destroy()
        }
    }

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .then(if (isLoaded) Modifier.wrapContentHeight() else Modifier.height(0.dp)),
        factory = { adView }
    )
}

@Composable
fun AdMobNativeAdCard(
    nativeAd: NativeAd?,
    adsRemoved: Boolean,
    modifier: Modifier = Modifier
) {
    if (adsRemoved || nativeAd == null) return

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp),
        factory = { ctx ->
            val dp = ctx.resources.displayMetrics.density
            fun Int.dpPx() = (this * dp).toInt()

            val adView = NativeAdView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }

            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(10.dpPx(), 6.dpPx(), 10.dpPx(), 6.dpPx())
                background = GradientDrawable().apply {
                    setColor(AndroidColor.parseColor("#DD132D7A"))
                    setStroke(2.dpPx(), AndroidColor.parseColor("#5DC8FF"))
                    cornerRadius = 14f * dp
                }
            }

            val badge = TextView(ctx).apply {
                text = "Ad"
                setTextColor(AndroidColor.parseColor("#141E46"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
                setTypeface(null, Typeface.BOLD)
                setPadding(5.dpPx(), 1.dpPx(), 5.dpPx(), 1.dpPx())
                background = GradientDrawable().apply {
                    setColor(AndroidColor.parseColor("#FFD028"))
                    cornerRadius = 6f * dp
                }
            }
            row.addView(badge)

            val iconView = ImageView(ctx).apply {
                layoutParams = LinearLayout.LayoutParams(36.dpPx(), 36.dpPx()).apply {
                    marginStart = 8.dpPx()
                    marginEnd = 8.dpPx()
                }
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
            row.addView(iconView)

            val textCol = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            val headlineView = TextView(ctx).apply {
                setTextColor(AndroidColor.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                setTypeface(null, Typeface.BOLD)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            val bodyView = TextView(ctx).apply {
                setTextColor(AndroidColor.parseColor("#D1E8FF"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            textCol.addView(headlineView)
            textCol.addView(bodyView)
            row.addView(textCol)

            val ctaButton = Button(ctx).apply {
                setTextColor(AndroidColor.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                setTypeface(null, Typeface.BOLD)
                setPadding(12.dpPx(), 4.dpPx(), 12.dpPx(), 4.dpPx())
                minHeight = 32.dpPx()
                minimumHeight = 32.dpPx()
                background = GradientDrawable().apply {
                    setColor(AndroidColor.parseColor("#28B514"))
                    cornerRadius = 18f * dp
                }
            }
            row.addView(ctaButton)

            adView.addView(row)
            adView.iconView = iconView
            adView.headlineView = headlineView
            adView.bodyView = bodyView
            adView.callToActionView = ctaButton
            adView
        },
        update = { adView ->
            (adView.headlineView as? TextView)?.text = nativeAd.headline ?: ""
            (adView.bodyView as? TextView)?.text = nativeAd.body ?: ""
            val iconDrawable = nativeAd.icon?.drawable
            (adView.iconView as? ImageView)?.apply {
                if (iconDrawable != null) {
                    setImageDrawable(iconDrawable)
                    visibility = android.view.View.VISIBLE
                } else {
                    visibility = android.view.View.GONE
                }
            }
            (adView.callToActionView as? Button)?.apply {
                val cta = nativeAd.callToAction
                if (!cta.isNullOrBlank()) {
                    text = cta
                    visibility = android.view.View.VISIBLE
                } else {
                    visibility = android.view.View.GONE
                }
            }
            adView.setNativeAd(nativeAd)
        }
    )
}
