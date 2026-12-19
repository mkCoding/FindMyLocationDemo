package com.example.findmylocation.presentation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocationDisabled
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.findmylocation.locationaccess.UserLocationDetails
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

val jetBlackBackground = Color(0xFF272D2D)
val aliceBlueTitleColor = Color(0xFFEDF5FC)
val emeraldButton = Color(0xFF23CE6B)

@Composable
fun FindMyLocationScreen(
    locationUiState: LocationUiState,
    loadLocation: () -> Unit,
    onRequestPermission: () -> Unit,
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val adView = remember(context, isPreview) {
        if (!isPreview) {
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = "ca-app-pub-3940256099942544/6300978111"
                loadAd(AdRequest.Builder().build())
            }
        } else null
    }

    // Trigger initial load
    LaunchedEffect(Unit) {
        loadLocation()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(jetBlackBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Title pinned at top below status bar
        Text(
            color = aliceBlueTitleColor,
            text = "Find My Location",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 16.dp),
            textAlign = TextAlign.Center
        )

        // Middle content area centered vertically
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = locationUiState,
                transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
                label = "locationState"
            ) { state ->
                when (state) {
                    is LocationUiState.Loading -> {
                        Column(
                            modifier = Modifier.padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 6.dp,
                                color = emeraldButton
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "Finding location....",
                                fontSize = 28.sp,
                                fontStyle = FontStyle.Italic,
                                color = aliceBlueTitleColor
                            )
                        }
                    }

                    is LocationUiState.Success -> {
                        val details = state.data
                        Column(
                            modifier = Modifier.padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp),
                                shape = RoundedCornerShape(8.dp),
                                elevation = CardDefaults.cardElevation(8.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    IconButton(
                                        onClick = {
                                            val addressText = buildString {
                                                if (details.fullStreet.isNotBlank()) append(details.fullStreet)
                                                if (details.city.isNotBlank()) {
                                                    if (isNotEmpty()) append(", ")
                                                    append(details.city)
                                                }
                                                if (details.state.isNotBlank()) {
                                                    if (isNotEmpty()) append(", ")
                                                    append(details.state)
                                                }
                                                if (details.zip.isNotBlank()) {
                                                    if (isNotEmpty()) append(" ")
                                                    append(details.zip)
                                                }
                                            }
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText("Location Address", addressText)
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, "Address copied to clipboard!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy address",
                                            tint = emeraldButton
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        LocationField("Continent", details.continent)
                                        LocationField("Country", details.country)
                                        LocationField("State", details.state)
                                        LocationField("City", details.city)
                                        LocationField("Street", details.street)
                                        LocationField("Street Address", details.fullStreet)
                                        LocationField("Zip", details.zip)
                                    }
                                }
                            }

                            Spacer(Modifier.height(24.dp))
                            Button(
                                colors = ButtonDefaults.buttonColors(
                                    contentColor = Color.Black,
                                    containerColor = emeraldButton
                                ),
                                shape = RoundedCornerShape(8.dp),
                                onClick = loadLocation
                            ) {
                                Text(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontStyle = FontStyle.Italic,
                                    text = "Refresh Location"
                                )
                            }
                        }
                    }

                    is LocationUiState.LocationDisabled -> {
                        Column(
                            modifier = Modifier.padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.LocationDisabled,
                                contentDescription = null,
                                tint = Color(0xFFFF9800),
                                modifier = Modifier.size(80.dp)
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "Please turn on GPS / Location",
                                fontSize = 20.sp,
                                color = Color(0xFFFF9800),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(24.dp))
                            Button(onClick = loadLocation) {
                                Text("Open Location Settings")
                            }
                        }
                    }

                    is LocationUiState.NoInternet -> {
                        Column(
                            modifier = Modifier.padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.WifiOff,
                                contentDescription = null,
                                tint = Color(0xFFD72638),
                                modifier = Modifier.size(80.dp)
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "No Internet Connection",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD72638),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Please connect to Wi-Fi or mobile data and try again.",
                                fontSize = 16.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(24.dp))
                            Button(
                                onClick = loadLocation,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = emeraldButton,
                                    contentColor = Color.Black
                                )
                            ) {
                                Text("Try Again", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    is LocationUiState.PermissionRequired -> {
                        Column(
                            modifier = Modifier.padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.LocationOff,
                                contentDescription = null,
                                tint = Color(0xFFD72638),
                                modifier = Modifier.size(80.dp)
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "Location permission is required",
                                fontSize = 20.sp,
                                color = Color(0xFFD72638),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(24.dp))
                            Button(
                                onClick = onRequestPermission,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = emeraldButton,
                                    contentColor = aliceBlueTitleColor
                                )
                            ) {
                                Text("Allow Location Access", fontSize = 22.sp)
                            }
                        }
                    }

                    is LocationUiState.Error -> {
                        Column(
                            modifier = Modifier.padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("Error: ${state.message}", color = Color.Red)
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = loadLocation) {
                                Text("Try Again")
                            }
                        }
                    }
                }
            }
        }

        // Bottom Banner Ad section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            BannerAd(adView = adView)
        }
    }
}

@Composable
fun LocationField(
    label: String,
    value: String
) {
    Text(
        label,
        color = Color.Gray,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp
    )

    Text(value, fontSize = 22.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)

    Spacer(modifier = Modifier.height(12.dp))
}

@Preview(showBackground = true)
@Composable
fun FindMyLocationScreenPreview() {
    FindMyLocationScreen(
        locationUiState = LocationUiState.Success(
            data = UserLocationDetails(
                continent = "North America",
                country = "United States",
                state = "GA",
                city = "Atlanta",
                street = "Monroe Dr",
                fullStreet = "7045 180th Avenue North East",
                zip = "30324"
            )
        ),
        loadLocation = {},
        onRequestPermission = {}
    )
}

@Preview(showBackground = true)
@Composable
fun ShowUserPermissionRequestScreen() {
    val permission = LocationUiState.PermissionRequired
    FindMyLocationScreen(
        locationUiState = permission,
        loadLocation = {},
        onRequestPermission = {}
    )
}
