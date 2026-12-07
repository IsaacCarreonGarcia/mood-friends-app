package com.example.moodly

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// The colors of the app (purple), one set for light and one for dark
private val LightColors = lightColorScheme(
    primary = Color(0xFF6C5CE7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3DEFF),
    secondary = Color(0xFFFF7EB3),
    background = Color(0xFFF7F5FF),
    surface = Color.White,
    surfaceVariant = Color(0xFFECE8FA)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9D8DF7),
    onPrimary = Color(0xFF1B1530),
    primaryContainer = Color(0xFF3A3170),
    secondary = Color(0xFFFF7EB3),
    background = Color(0xFF14111F),
    surface = Color(0xFF1E1A2E),
    surfaceVariant = Color(0xFF2A2540)
)

// Every screen uses this theme. Dark mode now follows the light sensor
@Composable
fun MoodlyTheme(darkTheme: Boolean = isDarkFromLightSensor(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, content = content)
}

// Reads the light sensor. When the room is dark, the app uses dark mode
@Composable
fun isDarkFromLightSensor(): Boolean {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    //If the phone has no light sensor, we use the phone setting
    var isDark by remember {mutableStateOf(systemDark) }

    //DisposableEffect starts the sensor and stops it when the screen closes
    DisposableEffect(Unit) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = manager.getDefaultSensor(Sensor.TYPE_LIGHT)

        // this object receives the light value (in lux) every time it changes
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                isDark = event.values[0] < 20f // less than 20 lux = dark room
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            }
        }

        if (sensor !=null) {
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        }

        // onDispose runs when the screen closes: we stop listening
        onDispose {
            manager.unregisterListener(listener)
        }
    }
    return isDark
}