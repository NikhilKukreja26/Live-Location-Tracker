package dev.nikhilkukreja.livelocationtracker.components

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.nikhilkukreja.livelocationtracker.data.UserLocation
import dev.nikhilkukreja.livelocationtracker.utils.AppStrings

@Composable
fun BottomControls(
    modifier: Modifier,
    isServiceRunning: Boolean = false,
    hasLocation: Boolean = false,
    onStartStopService: () -> Unit,
    onCenterFocusClick: () -> Unit,
) {
    Column(
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExtendedFloatingActionButton(
                icon = {
                    if (!isServiceRunning) Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = AppStrings.start
                    )
                    else Icon(Icons.Default.Stop, contentDescription = AppStrings.stop)
                },
                text = { Text(if (!isServiceRunning) AppStrings.start else AppStrings.stop) },
                onClick = onStartStopService
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (hasLocation) {
                    SmallFloatingActionButton(onClick = onCenterFocusClick) {
                        Icon(Icons.Default.CenterFocusStrong, contentDescription = AppStrings.centerFocus)
                    }
                }
            }
        }
    }
}