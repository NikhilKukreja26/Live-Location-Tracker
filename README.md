# Live Location Tracker

**Live Location Tracker** is an Android app (Jetpack Compose) that tracks device location in foreground service and displays it on a Google Map. The app demonstrates: foreground location updates with FusedLocationProvider, broadcasting updates to UI, Maps Compose integration, and a polished Compose UI.

## 🚀 Features
- Foreground `LocationService` using FusedLocationProvider (high accuracy)
- Sends location updates (lat, lon, accuracy, speed, timestamp) to UI via app-targeted broadcast
- Google Maps (Maps Compose) integration with animated camera & marker
- Modern Jetpack Compose UI with start/stop, follow/center controls
- Proper runtime permission handling (Android 13+ notification permission)
- Map hidden until first valid location arrives

## 🔧 Prerequisites
- Android Studio Flamingo / Electric Eel or newer
- JDK 11+
- Device or emulator with Google Play Services
- Google Cloud project with **Maps SDK for Android** enabled and API key

## ⚙️ Setup (quick)
1. Clone repo:
   ```bash
   git clone https://github.com/NikhilKukreja26/Live-Location-Tracker.git
   cd live-location-tracker
   
2. Add Google Maps API key:
   ```bash
   <application ...>
   <meta-data
   android:name="com.google.android.geo.API_KEY"
   android:value="YOUR_GOOGLE_MAPS_API_KEY_HERE" />
   ...
   </application>
   
3. Add dependencies (in app/build.gradle):
    ```bash
   implementation "com.google.android.gms:play-services-maps:21.3.0"
    implementation "com.google.maps.android:maps-compose:6.12.2"
    implementation "androidx.compose.material:material-icons-extended:<compose-version>"


## 📸 Screenshots

### Map View
![Map View](screenshots/map_view.jpeg)


## 🔐 Permissions required
```bash
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" /> <!-- Android 13+ -->
