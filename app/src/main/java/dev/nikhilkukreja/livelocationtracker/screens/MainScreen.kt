package dev.nikhilkukreja.livelocationtracker.screens

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.rememberCameraPositionState
import dev.nikhilkukreja.livelocationtracker.components.BottomControls
import dev.nikhilkukreja.livelocationtracker.components.LocationInfo
import dev.nikhilkukreja.livelocationtracker.components.PlaceholderLocation
import dev.nikhilkukreja.livelocationtracker.components.ShowGoogleMapWithMarker
import dev.nikhilkukreja.livelocationtracker.data.UserLocation
import dev.nikhilkukreja.livelocationtracker.services.LocationService
import dev.nikhilkukreja.livelocationtracker.utils.AppStrings
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    // Permissions
    val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.POST_NOTIFICATIONS)
    } else {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> /* no-op */ }

    LaunchedEffect(Unit) { permissionLauncher.launch(permissions) }

    // UI state
    var userLocation by remember { mutableStateOf(UserLocation()) }
    var isServiceRunning by remember { mutableStateOf(false) }
    var followLocation by remember { mutableStateOf(true) }

    // Map state
    val initialLatLng = LatLng(19.0, 72.0)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initialLatLng, 12f)
    }
    var mapLoaded by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    // Broadcast receiver (RECEIVER_NOT_EXPORTED)
    DisposableEffect(key1 = context.applicationContext) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                try {
                    if (intent?.action == AppStrings.locationUpdate) {
                        val lat = intent.getDoubleExtra("latitude", 0.0)
                        val lng = intent.getDoubleExtra("longitude", 0.0)
                        val acc = intent.getFloatExtra("accuracy", 0f)
                        val spd = intent.getFloatExtra("speed", 0f)
                        val ts = intent.getLongExtra("timestamp", 0L)

                        val newLoc = UserLocation(lat, lng, acc, spd, ts)
                        Log.d("MainScreen", "Broadcast received: $newLoc")
                        userLocation = newLoc

                        // animate camera only if map loaded
                        if (followLocation && lat != 0.0 && lng != 0.0 && mapLoaded) {
                            coroutineScope.launch {
                                val target = LatLng(lat, lng)
                                cameraPositionState.animate(
                                    CameraUpdateFactory.newLatLngZoom(
                                        target,
                                        16f
                                    )
                                )
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("MainScreen", "onReceive error: ${e.message}")
                }
            }
        }

        val filter = IntentFilter(AppStrings.locationUpdate)
        try {
            ContextCompat.registerReceiver(
                context.applicationContext,
                receiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            Log.d("MainScreen", "Receiver registered")
        } catch (e: Exception) {
            Log.e("MainScreen", "Receiver register failed: ${e.message}")
        }

        onDispose {
            try {
                context.applicationContext.unregisterReceiver(receiver)
            } catch (e: Exception) {
                Log.w("MainScreen", "Unregister failed: ${e.message}")
            }
        }
    }

    // Whether we have a valid location
    val hasLocation = remember(userLocation) {
        userLocation.latitude != 0.0 || userLocation.longitude != 0.0
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (hasLocation) {
            ShowGoogleMapWithMarker(
                cameraPositionState = cameraPositionState,
                onMapLoaded = { mapLoaded = true },
                userLocation = userLocation
            )
        } else {
            PlaceholderLocation(
                onClick = {
                    // start service
                    val intent = Intent(context, LocationService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(
                        intent
                    )
                    else context.startService(intent)
                    isServiceRunning = true

                }
            )
        }

        LocationInfo(
            hasLocation = hasLocation,
            userLocation = userLocation,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 18.dp)
        )

        BottomControls(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            isServiceRunning = isServiceRunning,
            hasLocation = hasLocation,
            onStartStopService = {
                if (!isServiceRunning) {
                    val intent = Intent(context, LocationService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(
                        intent
                    )
                    else context.startService(intent)
                    isServiceRunning = true
                } else {
                    val intent = Intent(context, LocationService::class.java)
                    context.stopService(intent)
                    isServiceRunning = false
                }
            },
            onCenterFocusClick = {
                coroutineScope.launch {
                    cameraPositionState.animate(
                        CameraUpdateFactory.newLatLngZoom(
                            LatLng(userLocation.latitude, userLocation.longitude),
                            16f
                        )
                    )
                }
            }
        )
    }
}