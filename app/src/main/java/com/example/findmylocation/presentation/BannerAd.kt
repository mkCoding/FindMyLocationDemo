package com.example.findmylocation.presentation

import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

private const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
private const val RELEASE_BANNER_AD_UNIT_ID = "ca-app-pub-1856747988527762/3875150765"

@Composable
fun BannerAd(modifier: Modifier = Modifier) {
    if (LocalInspectionMode.current) {
        Box(modifier = modifier.wrapContentSize()) {
            Text(
                text = "Google Mobile Ads preview banner.",
                modifier = Modifier.align(Alignment.Center)
            )
        }
        return
    }

    val context = LocalContext.current
    val adView = remember(context) { createBannerAdView(context) }

    DisposableEffect(adView) {
        onDispose { adView.destroy() }
    }

    LifecycleResumeEffect(adView) {
        adView.resume()
        onPauseOrDispose { adView.pause() }
    }

    AndroidView(modifier = modifier.wrapContentSize(), factory = { adView })
}

private fun createBannerAdView(context: Context): AdView {
    val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    return AdView(context).apply {
        setAdSize(AdSize.BANNER)
        adUnitId = if (isDebuggable) TEST_BANNER_AD_UNIT_ID else RELEASE_BANNER_AD_UNIT_ID
        adListener = object : AdListener() {
            override fun onAdLoaded() {
                Log.d("BannerAd", "Ad loaded successfully")
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                Log.e("BannerAd", "Ad failed to load: ${error.code} - ${error.message}")
            }
        }
        loadAd(AdRequest.Builder().build())
    }
}
