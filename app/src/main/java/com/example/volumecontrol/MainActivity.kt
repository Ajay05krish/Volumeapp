package com.example.volumecontrol

import android.content.Context
import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    VolumeControlScreen()
                }
            }
        }
    }
}

@Composable
fun VolumeControlScreen() {
    val context = LocalContext.current
    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    val streams = listOf(
        "Media" to AudioManager.STREAM_MUSIC,
        "Ring" to AudioManager.STREAM_RING,
        "Notifications" to AudioManager.STREAM_NOTIFICATION,
        "Alarm" to AudioManager.STREAM_ALARM
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text("Volume Controller", style = MaterialTheme.typography.headlineMedium)

        streams.forEach { (label, streamType) ->
            VolumeSlider(label = label, streamType = streamType, audioManager = audioManager)
        }
    }
}

@Composable
fun VolumeSlider(label: String, streamType: Int, audioManager: AudioManager) {
    val maxVolume = remember { audioManager.getStreamMaxVolume(streamType) }
    var currentVolume by remember {
        mutableFloatStateOf(audioManager.getStreamVolume(streamType).toFloat())
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.titleMedium)
            Text("${currentVolume.roundToInt()} / $maxVolume")
        }

        Slider(
            value = currentVolume,
            onValueChange = { newValue ->
                currentVolume = newValue
                try {
                    audioManager.setStreamVolume(streamType, newValue.roundToInt(), 0)
                } catch (_: SecurityException) {
                    // Toggling Do Not Disturb / full mute on Ring or Notifications
                    // requires Notification Policy Access on Android 6.0+.
                }
            },
            valueRange = 0f..maxVolume.toFloat(),
            steps = (maxVolume - 1).coerceAtLeast(0)
        )
    }
}
