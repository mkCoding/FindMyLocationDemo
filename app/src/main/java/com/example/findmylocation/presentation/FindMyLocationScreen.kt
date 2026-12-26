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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocationDisabled
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.findmylocation.locationaccess.UserLocationDetails
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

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
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    LocationField("Continent", details.continent)
                                    LocationField("Country", details.country)
                                    //LocationField("State", details.state)
                                    //LocationField("City", details.city)
                                    //LocationField("Street", details.street)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "Address",
                                            color = Color.Gray,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        LabelIconButton(
                                            icon = Icons.Default.ContentCopy,
                                            contentDescription = "Copy address",
                                            tint = emeraldButton,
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
                                                copyToClipboard(
                                                    context = context,
                                                    label = "Location Address",
                                                    text = addressText,
                                                    toastMessage = "Address copied to clipboard!"
                                                )
                                            }
                                        )
                                    }
                                    Text(
                                        text = "${details.fullStreet} ${details.city}, ${details.state} ${details.zip}",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    //LocationField("Zip", details.zip)
                                    CoordinatesField(
                                        latitude = details.latitude,
                                        longitude = details.longitude
                                    )
                                    details.accuracyMeters?.let { accuracy ->
                                        GpsAccuracyField(accuracyMeters = accuracy)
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

                    is LocationUiState.Offline -> {
                        Column(
                            modifier = Modifier.padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.WifiOff,
                                contentDescription = null,
                                tint = Color(0xFFFF9800),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Offline Mode",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF9800),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Showing live GPS coordinates. Address lookup needs internet.",
                                fontSize = 14.sp,
                                color = Color.LightGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp),
                                shape = RoundedCornerShape(8.dp),
                                elevation = CardDefaults.cardElevation(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                        CoordinatesField(
                                            latitude = state.latitude,
                                            longitude = state.longitude
                                        )
                                        state.accuracyMeters?.let { accuracy ->
                                            GpsAccuracyField(accuracyMeters = accuracy)
                                        }

                                        state.lastKnownAddress?.let { cached ->
                                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                                            val savedLabel = state.lastKnownTimestampMillis?.let { ts ->
                                                "Last known address (${formatTimestamp(ts)})"
                                            } ?: "Last known address"
                                            Text(
                                                text = savedLabel,
                                                color = Color.Gray,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            val summary = buildString {
                                                if (cached.fullStreet.isNotBlank()) append(cached.fullStreet)
                                                if (cached.city.isNotBlank()) {
                                                    if (isNotEmpty()) append(", ")
                                                    append(cached.city)
                                                }
                                                if (cached.state.isNotBlank()) {
                                                    if (isNotEmpty()) append(", ")
                                                    append(cached.state)
                                                }
                                                if (cached.zip.isNotBlank()) {
                                                    if (isNotEmpty()) append(" ")
                                                    append(cached.zip)
                                                }
                                            }
                                            Text(
                                                text = summary.ifBlank { cached.country },
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Medium,
                                                textAlign = TextAlign.Center
                                            )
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
            BannerAd()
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

@Composable
fun CoordinatesField(latitude: Double, longitude: Double) {
    val context = LocalContext.current
    val coordsText = formatCoordinates(latitude, longitude)
    val latText = String.format(Locale.US, "%.6f°", latitude)
    val lngText = String.format(Locale.US, "%.6f°", longitude)
    LocationInfoField(
        label = "Coordinates",
        value = coordsText,
        infoContentDescription = "About coordinates",
        dialogTitle = "What are Coordinates?",
        dialogMessage = "Your exact spot on Earth expressed as latitude (north/south) and longitude (east/west):\n\n" +
            "• Latitude: $latText\n" +
            "• Longitude: $lngText\n\n" +
            "These come straight from GPS satellites, so they work even without internet. " +
            "You can paste them into any map app or share them to pinpoint your location.",
        onCopy = {
            copyToClipboard(
                context = context,
                label = "GPS Coordinates",
                text = coordsText,
                toastMessage = "Coordinates copied to clipboard!"
            )
        },
        copyContentDescription = "Copy coordinates",
        copyButtonText = "Copy coordinates"
    )
}

@Composable
fun GpsAccuracyField(accuracyMeters: Float) {
    LocationInfoField(
        label = "GPS Accuracy",
        value = formatAccuracy(accuracyMeters),
        infoContentDescription = "About GPS accuracy",
        dialogTitle = "What is GPS Accuracy?",
        dialogMessage = "Your phone estimates your position within a radius of ${formatAccuracy(accuracyMeters)} " +
            "(about ${accuracyMeters.roundToInt()} meters in any direction).\n\n" +
            "Smaller numbers mean a tighter, more accurate fix. Being indoors, " +
            "under trees, near tall buildings, or using Battery Saver can widen " +
            "this radius—which is why the address may occasionally appear next " +
            "door or across the street.\n\n" +
            "For best results, step into open sky and tap Refresh Location."
    )
}

@Composable
private fun LocationInfoField(
    label: String,
    value: String,
    infoContentDescription: String,
    dialogTitle: String,
    dialogMessage: String,
    onCopy: (() -> Unit)? = null,
    copyContentDescription: String = "Copy",
    copyButtonText: String = "Copy"
) {
    var showInfoDialog by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            color = Color.Gray,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.width(4.dp))
        LabelIconButton(
            icon = Icons.Outlined.Info,
            contentDescription = infoContentDescription,
            tint = Color.Gray,
            onClick = { showInfoDialog = true }
        )
        if (onCopy != null) {
            Spacer(modifier = Modifier.width(2.dp))
            LabelIconButton(
                icon = Icons.Default.ContentCopy,
                contentDescription = copyContentDescription,
                tint = emeraldButton,
                onClick = onCopy
            )
        }
    }

    Text(
        text = value,
        fontSize = 22.sp,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(12.dp))

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text(dialogTitle) },
            text = { Text(dialogMessage) },
            dismissButton = if (onCopy != null) {
                {
                    TextButton(
                        onClick = {
                            onCopy()
                            showInfoDialog = false
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(copyButtonText)
                    }
                }
            } else {
                null
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("Got it")
                }
            }
        )
    }
}

@Composable
private fun LabelIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit
) {
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 28.dp) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = Color.Transparent,
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun copyToClipboard(
    context: Context,
    label: String,
    text: String,
    toastMessage: String
) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText(label, text)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
}

private fun formatCoordinates(latitude: Double, longitude: Double): String =
    String.format(Locale.US, "%.6f, %.6f", latitude, longitude)

private fun formatAccuracy(accuracyMeters: Float): String =
    "±${accuracyMeters.roundToInt()} m"

private fun formatTimestamp(timestampMillis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
        .format(Date(timestampMillis))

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
                zip = "30324",
                latitude = 33.786552,
                longitude = -84.369374,
                accuracyMeters = 6.2f
            )
        ),
        loadLocation = {},
        onRequestPermission = {}
    )
}

@Preview(showBackground = true)
@Composable
fun OfflineLocationScreenPreview() {
    FindMyLocationScreen(
        locationUiState = LocationUiState.Offline(
            latitude = 33.786552,
            longitude = -84.369374,
            accuracyMeters = 8.4f,
            lastKnownAddress = UserLocationDetails(
                continent = "North America",
                country = "United States",
                state = "GA",
                city = "Atlanta",
                street = "Monroe Dr",
                fullStreet = "7045 180th Avenue North East",
                zip = "30324"
            ),
            lastKnownTimestampMillis = 1766730000000L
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
