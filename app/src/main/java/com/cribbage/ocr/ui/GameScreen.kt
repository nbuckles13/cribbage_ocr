package com.cribbage.ocr.ui

import android.Manifest
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.cribbage.ocr.domain.Card
import com.cribbage.ocr.domain.GamePhase
import com.cribbage.ocr.domain.GameState
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun GameScreen(viewModel: GameViewModel) {
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    if (cameraPermissionState.status.isGranted) {
        GameContent(viewModel)
    } else {
        PermissionDeniedScreen(
            onRequestPermission = { cameraPermissionState.launchPermissionRequest() }
        )
    }
}

@Composable
fun GameContent(viewModel: GameViewModel) {
    val gameState by viewModel.gameState.collectAsState()
    val showCardConfirmation by viewModel.showCardConfirmation.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Camera Preview (takes up 60% of screen)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.6f)
            ) {
                CameraPreview(viewModel)

                // Detection overlay
                DetectionOverlay(
                    modifier = Modifier.align(Alignment.TopStart)
                )
            }

            // Game Info Panel (takes up 40% of screen)
            GameInfoPanel(
                gameState = gameState,
                onStartGame = { viewModel.startGame() },
                onResetGame = { viewModel.resetGame() },
                onResetCount = { viewModel.resetCount() },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.4f)
            )
        }

        // Card confirmation dialog
        showCardConfirmation?.let { card ->
            CardConfirmationDialog(
                card = card,
                onConfirm = { viewModel.confirmCard(card) },
                onDismiss = { viewModel.dismissCardConfirmation() }
            )
        }
    }
}

@Composable
fun CameraPreview(viewModel: GameViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                viewModel.cameraManager.startCamera(lifecycleOwner, this)
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun DetectionOverlay(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(16.dp)
            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text(
            text = "Point camera at cards",
            color = Color.White,
            fontSize = 14.sp
        )
    }
}

@Composable
fun GameInfoPanel(
    gameState: GameState,
    onStartGame: () -> Unit,
    onResetGame: () -> Unit,
    onResetCount: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Score Display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                gameState.players.forEach { player ->
                    ScoreCard(
                        playerName = "Player ${player.id}",
                        score = player.score,
                        isActive = gameState.currentPlayerIndex == player.id - 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Current count and last action
            if (gameState.phase == GamePhase.PEGGING) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Current Count: ${gameState.currentCount}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        gameState.lastScoringAction?.let { action ->
                            Text(
                                text = action,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // Game log
            LazyColumn(
                modifier = Modifier.weight(1f),
                reverseLayout = true
            ) {
                items(gameState.gameLog.reversed()) { logEntry ->
                    Text(
                        text = logEntry,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Control buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (gameState.phase) {
                    GamePhase.SETUP -> {
                        Button(
                            onClick = onStartGame,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Start Game")
                        }
                    }
                    GamePhase.PEGGING -> {
                        Button(
                            onClick = onResetCount,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Go / Reset Count")
                        }
                        Button(
                            onClick = onResetGame,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Reset Game")
                        }
                    }
                    else -> {}
                }
            }
        }
    }
}

@Composable
fun ScoreCard(
    playerName: String,
    score: Int,
    isActive: Boolean
) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .then(
                if (isActive) Modifier.border(
                    2.dp,
                    MaterialTheme.colorScheme.primary,
                    RoundedCornerShape(8.dp)
                ) else Modifier
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = playerName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = score.toString(),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun CardConfirmationDialog(
    card: Card,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Card Detected") },
        text = {
            Column {
                Text("Detected card: ${card}")
                Text("Add this card to the game?", fontSize = 14.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun PermissionDeniedScreen(onRequestPermission: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Camera permission is required",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            Button(onClick = onRequestPermission) {
                Text("Grant Permission")
            }
        }
    }
}
