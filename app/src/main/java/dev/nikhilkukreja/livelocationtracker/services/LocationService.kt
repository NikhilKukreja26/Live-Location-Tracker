package dev.nikhilkukreja.livelocationtracker.services


import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import dev.nikhilkukreja.livelocationtracker.MainActivity
import dev.nikhilkukreja.livelocationtracker.R
import dev.nikhilkukreja.livelocationtracker.utils.AppStrings

class LocationService : Service() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback

    private var notification: NotificationCompat.Builder? = null
    private var notificationManager: NotificationManager? = null

    private  val TAG = AppStrings.locationService
    private  val CHANNEL_ID = "location_channel"
    private  val NOTIFICATION_ID = 1

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        createLocationCallback()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotificationChannel()

        createNotification()

        startForeground(NOTIFICATION_ID, notification?.build())

        startLocationUpdates()
        return START_STICKY
    }

    override fun onBind(p0: Intent?): IBinder? {
        return  null
    }

    override fun onDestroy() {
        super.onDestroy()
        fusedLocationClient.removeLocationUpdates(locationCallback)
        stopSelf()
    }

    private fun startLocationUpdates() {
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
            .setMinUpdateIntervalMillis(2500)
            .build()

        try {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())

        } catch (unlikely: SecurityException) {
            Log.e(TAG, "Lost location permissions. Could not request updates. $unlikely")

        }
    }

    private fun createLocationCallback() {
        locationCallback = object: LocationCallback() {
            override  fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let {location ->
                    Log.d(TAG, "Location: ${location.latitude}, ${location.longitude}")


                    val intent = Intent(AppStrings.locationUpdate).apply {
                        putExtra("latitude", location.latitude)
                        putExtra("longitude", location.longitude)
                        putExtra("accuracy", location.accuracy)
                        putExtra("speed", location.speed)
                        putExtra("timestamp", location.time)
                        `package` = packageName
                    }




                    Log.d(TAG, "About to send broadcast: ${location.latitude}, ${location.longitude}")
                    sendBroadcast(intent)
                    Log.d(TAG, "Broadcast sent")

                    val updatedNotification = notification?.setContentText(
                        "Location: (${location.latitude}, ${location.longitude})"
                    )
                    notificationManager?.notify(1, updatedNotification?.build())
                }
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                AppStrings.notificationChannelName,
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(serviceChannel)
        }
    }

    private fun createNotification() {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE)

        notification =  NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(AppStrings.locationTracking)
            .setContentText(AppStrings.gettingYourLocationIn)
            .setSmallIcon(R.drawable.ic_launcher_background)
            .setContentIntent(pendingIntent)

        notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    }


}