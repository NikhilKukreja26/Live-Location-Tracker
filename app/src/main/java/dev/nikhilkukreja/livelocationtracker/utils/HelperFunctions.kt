package dev.nikhilkukreja.livelocationtracker.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

 fun formatTimestamp(epochMillis: Long): String {
    if (epochMillis <= 0L) return "--:--"
    val sdf = SimpleDateFormat("dd MMM yyyy hh:mm:ss", Locale.getDefault())
    return sdf.format(Date(epochMillis))
}

 fun formatSpeedKmH(speedMetersPerSec: Float): String {
    if (speedMetersPerSec <= 0f) return "0.0 km/h"
    val kmh = speedMetersPerSec * 3.6f
    return String.format(Locale.getDefault(), "%.1f km/h", kmh)
}
