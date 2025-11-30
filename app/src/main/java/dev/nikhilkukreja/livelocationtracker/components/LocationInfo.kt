package dev.nikhilkukreja.livelocationtracker.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.nikhilkukreja.livelocationtracker.data.UserLocation
import dev.nikhilkukreja.livelocationtracker.utils.AppStrings
import dev.nikhilkukreja.livelocationtracker.utils.formatSpeedKmH
import dev.nikhilkukreja.livelocationtracker.utils.formatTimestamp

@Composable
fun LocationInfo(
    modifier: Modifier = Modifier,
    hasLocation: Boolean = false,
    userLocation: UserLocation,
) {
    AnimatedVisibility(
        visible = hasLocation,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Card(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .wrapContentHeight(),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(AppStrings.latitude, style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = "%.6f".format(userLocation.latitude),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(AppStrings.longitude, style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = "%.6f".format(userLocation.longitude),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(AppStrings.accuracy, style = MaterialTheme.typography.labelSmall)
                        Text(
                            "${"%.1f".format(userLocation.accuracy)} m",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Column {
                        Text(AppStrings.speed, style = MaterialTheme.typography.labelSmall)
                        Text(
                            formatSpeedKmH(userLocation.speed),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(AppStrings.timestamp, style = MaterialTheme.typography.labelSmall)
                        Text(
                            formatTimestamp(userLocation.timestamp),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}