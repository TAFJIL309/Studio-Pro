package com.example.feature.camera

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.feature.editor.MainViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit,
    onPhotoCaptured: () -> Unit
) {
    val context = LocalContext.current
    val cameraPermissionState = rememberPermissionState(permission = Manifest.permission.CAMERA)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (cameraPermissionState.status.isGranted) {
            CameraActiveContent(
                viewModel = viewModel,
                onNavigateBack = onNavigateBack,
                onPhotoCaptured = onPhotoCaptured
            )
        } else {
            // Permission requesting landing layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(Color(0xFF161616), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Camera,
                        contentDescription = "Camera Required",
                        tint = Color(0xFF00E5FF),
                        modifier = Modifier.size(40.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Camera Permission Required",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "AI Photo Studio Pro requires camera access to capture professional high-resolution photos and apply real-time AI portrait guides.",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(30.dp))
                Button(
                    onClick = { cameraPermissionState.launchPermissionRequest() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9E00FF))
                ) {
                    Text("Grant Camera Access", color = Color.White)
                }
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = onNavigateBack) {
                    Text("Cancel", color = Color.LightGray)
                }
            }
        }
    }
}

@Composable
fun CameraActiveContent(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit,
    onPhotoCaptured: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var lensFacing by remember { mutableStateOf(CameraSelector.LENS_FACING_BACK) }
    var gridLinesEnabled by remember { mutableStateOf(true) }
    var flashMode by remember { mutableStateOf(ImageCapture.FLASH_MODE_OFF) }
    var zoomRatio by remember { mutableStateOf(1.0f) }
    var isCapturing by remember { mutableStateOf(false) }

    val previewView = remember { PreviewView(context) }
    val imageCapture = remember { ImageCapture.Builder().setFlashMode(flashMode).build() }
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    // Bind cameraX preview lifecycle
    LaunchedEffect(lensFacing, flashMode) {
        val cameraProviderProvider = ProcessCameraProvider.getInstance(context)
        cameraProviderProvider.addListener({
            val cameraProvider = cameraProviderProvider.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            imageCapture.flashMode = flashMode

            val cameraSelector = CameraSelector.Builder()
                .requireLensFacing(lensFacing)
                .build()

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to bind camera: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(context))
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Live Preview Viewport
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        // Overlay Grid lines (Rule of Thirds)
        if (gridLinesEnabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Vertical lines
                drawLine(
                    color = Color.White.copy(0.35f),
                    start = androidx.compose.ui.geometry.Offset(w / 3f, 0f),
                    end = androidx.compose.ui.geometry.Offset(w / 3f, h),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
                drawLine(
                    color = Color.White.copy(0.35f),
                    start = androidx.compose.ui.geometry.Offset(2 * w / 3f, 0f),
                    end = androidx.compose.ui.geometry.Offset(2 * w / 3f, h),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )

                // Horizontal lines
                drawLine(
                    color = Color.White.copy(0.35f),
                    start = androidx.compose.ui.geometry.Offset(0f, h / 3f),
                    end = androidx.compose.ui.geometry.Offset(w, h / 3f),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
                drawLine(
                    color = Color.White.copy(0.35f),
                    start = androidx.compose.ui.geometry.Offset(0f, 2 * h / 3f),
                    end = androidx.compose.ui.geometry.Offset(w, 2 * h / 3f),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
            }
        }

        // TOP CONTROLS BAR (Flash, Grid, Back)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.background(Color.Black.copy(0.5f), CircleShape)
            ) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Grid Toggle
                IconButton(
                    onClick = { gridLinesEnabled = !gridLinesEnabled },
                    modifier = Modifier.background(Color.Black.copy(0.5f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (gridLinesEnabled) Icons.Default.GridOn else Icons.Default.GridOff,
                        contentDescription = "Grid",
                        tint = if (gridLinesEnabled) Color(0xFF00E5FF) else Color.White
                    )
                }

                // Flash Switcher
                IconButton(
                    onClick = {
                        flashMode = when (flashMode) {
                            ImageCapture.FLASH_MODE_OFF -> ImageCapture.FLASH_MODE_ON
                            ImageCapture.FLASH_MODE_ON -> ImageCapture.FLASH_MODE_AUTO
                            else -> ImageCapture.FLASH_MODE_OFF
                        }
                    },
                    modifier = Modifier.background(Color.Black.copy(0.5f), CircleShape)
                ) {
                    val flashIcon = when (flashMode) {
                        ImageCapture.FLASH_MODE_ON -> Icons.Default.FlashOn
                        ImageCapture.FLASH_MODE_AUTO -> Icons.Default.FlashAuto
                        else -> Icons.Default.FlashOff
                    }
                    Icon(imageVector = flashIcon, contentDescription = "Flash", tint = Color.White)
                }
            }
        }

        // BOTTOM CONTROLS (Capture, Swap Camera)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(0.6f))
                .navigationBarsPadding()
                .padding(vertical = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Front/Back lens Switcher
                IconButton(
                    onClick = {
                        lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                            CameraSelector.LENS_FACING_FRONT
                        } else {
                            CameraSelector.LENS_FACING_BACK
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(0.2f), CircleShape)
                ) {
                    Icon(imageVector = Icons.Default.FlipCameraAndroid, contentDescription = "Switch Camera", tint = Color.White)
                }

                // Custom Shutter Trigger
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .border(4.dp, Color.White, CircleShape)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(if (isCapturing) Color.Red else Color.White)
                        .clickable {
                            if (!isCapturing) {
                                isCapturing = true
                                capturePhoto(
                                    imageCapture = imageCapture,
                                    context = context,
                                    cameraExecutor = cameraExecutor,
                                    viewModel = viewModel,
                                    onCompleted = {
                                        isCapturing = false
                                        onPhotoCaptured()
                                    }
                                )
                            }
                        }
                )

                // Mock Gallery Pick shortcut
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(0.2f))
                        .clickable {
                            // Instant landscape mock generator
                            viewModel.loadSamplePhoto("Landscape")
                            onPhotoCaptured()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = "Gallery", tint = Color.White)
                }
            }
        }
    }
}

private fun capturePhoto(
    imageCapture: ImageCapture,
    context: Context,
    cameraExecutor: ExecutorService,
    viewModel: MainViewModel,
    onCompleted: () -> Unit
) {
    imageCapture.takePicture(
        cameraExecutor,
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val bitmap = imageProxyToBitmap(image)
                image.close()

                if (bitmap != null) {
                    // Write locally to file
                    val filename = "cap_${System.currentTimeMillis()}.png"
                    val file = File(context.filesDir, filename)
                    try {
                        val out = FileOutputStream(file)
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                        out.flush()
                        out.close()

                        ContextCompat.getMainExecutor(context).execute {
                            // Load captured image straight into Editor
                            viewModel.importPhoto(android.net.Uri.fromFile(file), context)
                            onCompleted()
                        }
                    } catch (e: Exception) {
                        ContextCompat.getMainExecutor(context).execute {
                            Toast.makeText(context, "Save capture failed: ${e.message}", Toast.LENGTH_SHORT).show()
                            onCompleted()
                        }
                    }
                } else {
                    ContextCompat.getMainExecutor(context).execute {
                        Toast.makeText(context, "Bitmap conversion failed", Toast.LENGTH_SHORT).show()
                        onCompleted()
                    }
                }
            }

            override fun onError(exception: androidx.camera.core.ImageCaptureException) {
                ContextCompat.getMainExecutor(context).execute {
                    Toast.makeText(context, "Capture failed: ${exception.message}", Toast.LENGTH_SHORT).show()
                    onCompleted()
                }
            }
        }
    )
}

// Convert CameraX ImageProxy to Bitmap
private fun imageProxyToBitmap(image: ImageProxy): Bitmap? {
    val planeProxy = image.planes[0]
    val buffer = planeProxy.buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    return android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
}
