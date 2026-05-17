package com.example.flashlightstrobemode

import android.content.Context
import android.hardware.camera2.CameraManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val cameraManager by lazy {
        getSystemService(Context.CAMERA_SERVICE) as CameraManager
    }
    private val cameraId by lazy {
        cameraManager.cameraIdList?.firstOrNull() ?: "0"
    }

    private fun setTorch(state: Boolean) {
        try {
            cameraManager.setTorchMode(cameraId, state)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isFlashOn by remember { mutableStateOf(false) }
            var isStrobeActive by remember { mutableStateOf(false) }
            var brightness by remember { mutableStateOf(50f) } // 0 to 100

            val coroutineScope = rememberCoroutineScope()

            // Handle strobe toggling
            LaunchedEffect(isStrobeActive) {
                if (isStrobeActive) {
                    while (isStrobeActive) {
                        setTorch(true)
                        delay((1f - brightness / 100f) * 800L + 200L) // faster with higher brightness
                        setTorch(false)
                        delay((1f - brightness / 100f) * 800L + 200L)
                    }
                } else {
                    setTorch(false)
                }
            }

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colors.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Flashlight Strobe Mode",
                        fontSize = 24.sp,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        Text(text = "Flashlight")
                        Switch(
                            checked = isFlashOn,
                            onCheckedChange = {
                                isFlashOn = it
                                if (!isStrobeActive) {
                                    setTorch(it)
                                }
                            },
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        Text(text = "Strobe")
                        Switch(
                            checked = isStrobeActive,
                            onCheckedChange = {
                                isStrobeActive = it
                                if (!it) {
                                    isFlashOn = false
                                }
                            },
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Brightness (${brightness.toInt()})")
                        Slider(
                            value = brightness,
                            onValueChange = { brightness = it },
                            valueRange = 0f..100f,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}