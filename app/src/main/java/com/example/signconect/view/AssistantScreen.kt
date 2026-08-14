package com.example.signconect.view

import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.signconect.R
import com.example.signconect.viewmodel.AssistantViewModel
import kotlinx.coroutines.launch

@Composable
fun AssistantWithDrawer(
    viewModel: AssistantViewModel,
    onListenPermissionRequest: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(300.dp)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.signconnectlogo),
                        contentDescription = null,
                        modifier = Modifier.size(60.dp).clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Panel de Control", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    Text("Estado del Avatar:", fontWeight = FontWeight.Bold)
                    Text("Conectado (Render Activo)", color = Color(0xFF4CAF50))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Configuración de IA:", fontWeight = FontWeight.Bold)
                    Text("Reconocimiento de voz habilitado.", fontSize = 14.sp)
                }
            }
        }
    ) {
        AssistantMainScreen(
            transcribedText = uiState.transcribedText,
            isListening = uiState.isListening,
            currentVideoRes = uiState.currentVideoRes,
            manualText = uiState.manualText,
            onListenClick = {
                if (!uiState.isListening) onListenPermissionRequest()
                else viewModel.onListenClick()
            },
            onOpenDrawer = { scope.launch { drawerState.open() } },
            onManualTextChange = viewModel::onManualTextChange,
            onManualTextEntry = viewModel::onManualTextEntry,
            onVideoCompleted = viewModel::onVideoCompleted
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssistantMainScreen(
    transcribedText: String,
    isListening: Boolean,
    currentVideoRes: Int?,
    manualText: String,
    onListenClick: () -> Unit,
    onOpenDrawer: () -> Unit,
    onManualTextChange: (String) -> Unit,
    onManualTextEntry: (String) -> Unit,
    onVideoCompleted: () -> Unit
) {
    val context = LocalContext.current

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.2f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "scale"
    )

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.signconnectlogo),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp).clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("SignConect", fontWeight = FontWeight.Bold)
                }
            },
            navigationIcon = {
                IconButton(onClick = onOpenDrawer) { Icon(Icons.Default.Menu, null) }
            }
        )

        Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {

            // 1. ESPACIO PARA EL AVATAR
            Card(
                modifier = Modifier.fillMaxWidth().weight(1.5f).padding(bottom = 12.dp),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(2.dp, Color(0xFF1A73E8).copy(alpha = 0.4f)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (currentVideoRes != null) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setOnCompletionListener { onVideoCompleted() }
                                }
                            },
                            update = { videoView ->
                                val uri = Uri.parse("android.resource://${context.packageName}/$currentVideoRes")
                                if (videoView.tag != currentVideoRes) {
                                    videoView.setVideoURI(uri)
                                    videoView.start()
                                    videoView.tag = currentVideoRes
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.AccessibilityNew,
                                contentDescription = null,
                                modifier = Modifier.size(80.dp),
                                tint = Color(0xFF1A73E8).copy(alpha = 0.2f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Espacio para Avatar 3D",
                                textAlign = TextAlign.Center,
                                color = Color.Gray,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // 2. TARJETA DE TRANSCRIPCIÓN
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(bottom = 12.dp),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(
                    width = if (isListening) 3.dp else 1.5.dp,
                    color = if (isListening) Color.Red else Color(0xFF1A73E8).copy(alpha = 0.2f)
                ),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "LO QUE ESCUCHO:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isListening) Color.Red else Color.Gray,
                        letterSpacing = 1.sp
                    )

                    Text(
                        transcribedText,
                        fontSize = 20.sp,
                        modifier = Modifier.weight(1f).padding(top = 12.dp),
                        lineHeight = 28.sp
                    )

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (isListening) {
                            Surface(
                                modifier = Modifier
                                    .size(60.dp)
                                    .offset(x = 10.dp)
                                    .scale(pulseScale),
                                shape = CircleShape,
                                color = Color.Red.copy(alpha = 0.2f)
                            ) {}
                        }
                        FloatingActionButton(
                            onClick = onListenClick,
                            containerColor = if (isListening) Color.Red else Color(0xFF1A73E8),
                            contentColor = Color.White,
                            shape = CircleShape,
                            modifier = Modifier.offset(x = 10.dp)
                        ) {
                            Icon(if (isListening) Icons.Default.Stop else Icons.Default.Mic, null)
                        }
                    }
                }
            }

            // 3. ENTRADA DE TEXTO MANUAL
            Card(
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.5.dp, Color(0xFF1A73E8).copy(alpha = 0.2f)),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = manualText,
                        onValueChange = onManualTextChange,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Escribe una frase...", fontSize = 14.sp) },
                        shape = RoundedCornerShape(20.dp),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color(0xFF1A73E8),
                            unfocusedIndicatorColor = Color.LightGray
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { onManualTextEntry(manualText) },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF1A73E8))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar", tint = Color.White)
                    }
                }
            }
        }
    }
}
