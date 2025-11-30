package dev.nikhilkukreja.livelocationtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.nikhilkukreja.livelocationtracker.screens.MainScreen
import dev.nikhilkukreja.livelocationtracker.ui.theme.LiveLocationTrackerTheme
import dev.nikhilkukreja.livelocationtracker.utils.AppStrings

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LiveLocationTrackerTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text(AppStrings.liveLocationTracker) }
                        )
                    },
                    modifier = Modifier.fillMaxSize()

                ) { innerPadding ->
                    MainScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LiveLocationTrackerPreview() {
    LiveLocationTrackerTheme {
        MainScreen()

    }
}