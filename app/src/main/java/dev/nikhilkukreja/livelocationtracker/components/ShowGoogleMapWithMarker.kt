package dev.nikhilkukreja.livelocationtracker.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberUpdatedMarkerState
import dev.nikhilkukreja.livelocationtracker.data.UserLocation

@Composable
fun ShowGoogleMapWithMarker(
    modifier: Modifier = Modifier,
    cameraPositionState: CameraPositionState,
    onMapLoaded: () -> Unit,
    userLocation: UserLocation
) {
    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        uiSettings = MapUiSettings(zoomControlsEnabled = false),
        properties = MapProperties(isMyLocationEnabled = false),
        onMapLoaded = onMapLoaded
    ) {
        Marker(
            state = rememberUpdatedMarkerState(
                LatLng(
                    userLocation.latitude,
                    userLocation.longitude
                )
            ),
            snippet = "Acc: ${"%.1f".format(userLocation.accuracy)} m"
        )
    }
}