package com.example.signconect

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.signconect.view.AssistantWithDrawer
import com.example.signconect.view.PresentationScreen
import com.example.signconect.viewmodel.AssistantViewModel

/**
 * Actividad principal que actúa como punto de entrada de la aplicación.
 * Sigue la arquitectura MVCS, delegando la lógica al ViewModel y Servicios.
 */
class MainActivity : ComponentActivity() {
    private val assistantViewModel: AssistantViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            MaterialTheme {
                val view = LocalView.current
                if (!view.isInEditMode) {
                    SideEffect {
                        val window = (view.context as android.app.Activity).window
                        val controller = WindowCompat.getInsetsController(window, view)
                        controller.isAppearanceLightStatusBars = true
                    }
                }

                var currentScreen by remember { mutableStateOf("presentacion") }

                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { isGranted ->
                    if (isGranted) {
                        assistantViewModel.onListenClick()
                    }
                }

                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF8F9FA)) {
                    when (currentScreen) {
                        "presentacion" -> PresentationScreen(onContinue = { currentScreen = "asistente" })
                        "asistente" -> AssistantWithDrawer(
                            viewModel = assistantViewModel,
                            onListenPermissionRequest = {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        )
                    }
                }
            }
        }
    }
}
