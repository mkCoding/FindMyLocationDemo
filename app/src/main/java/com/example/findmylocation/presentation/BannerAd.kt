package com.example.findmylocation.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.google.android.gms.ads.AdView

@Composable
fun BannerAd(adView: AdView?, modifier: Modifier = Modifier) {
    if (LocalInspectionMode.current || adView == null) {
        Box(modifier = modifier.wrapContentSize()) {
            Text(text = "Google Mobile Ads preview banner.", modifier = Modifier.align(Alignment.Center))
        }
        return
    }

    AndroidView(modifier = modifier.wrapContentSize(), factory = { adView })

    LifecycleResumeEffect(adView) {
        adView.resume()
        onPauseOrDispose { adView.pause() }
    }
}
