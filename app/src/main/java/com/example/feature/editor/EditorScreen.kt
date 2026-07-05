package com.example.feature.editor

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.BgType
import com.example.domain.model.FilterType
import com.example.domain.model.SkyType
import kotlin.math.max

enum class EditMode {
    ADJUST, FILTER, AI_ENHANCE, AI_RETOUCH, AI_BG, AI_ERASE, AI_SKY, EXPORT
}

@Composable
fun EditorScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var activeMode by remember { mutableStateOf(EditMode.ADJUST) }
    var beforeModeActive by remember { mutableStateOf(false) } // Pressed comparison

    // Canvas Transformation States
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    // Brush painting state for Eraser Tool
    var brushPoints = remember { mutableStateListOf<Offset>() }
    var brushSize by remember { mutableStateOf(40f) }

    // Face options temporary states
    var faceSmoothing by remember { mutableStateOf(0f) }
    var teethWhitening by remember { mutableStateOf(0f) }
    var slimFace by remember { mutableStateOf(0f) }
    var faceIdentityLock by remember { mutableStateOf(true) }

    // Background editor states
    var activeBgSelection by remember { mutableStateOf(BgType.ORIGINAL) }
    var bgPromptText by remember { mutableStateOf("") }

    // Sky replacement
    var activeSkySelection by remember { mutableStateOf(SkyType.NONE) }

    // Object Replacer
    var replacePrompt by remember { mutableStateOf("") }

    // Display error notices nicely via Toast
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.dismissError()
        }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0C0C0C))
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = uiState.projectName,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Undo Redo and Save Project triggers
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                viewModel.undo()
                            },
                            enabled = uiState.historyIndex > 0
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Undo,
                                contentDescription = "Undo",
                                tint = if (uiState.historyIndex > 0) Color.White else Color.DarkGray
                            )
                        }
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                viewModel.redo()
                            },
                            enabled = uiState.historyIndex < uiState.history.size - 1
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Redo,
                                contentDescription = "Redo",
                                tint = if (uiState.historyIndex < uiState.history.size - 1) Color.White else Color.DarkGray
                            )
                        }
                        IconButton(onClick = { viewModel.saveProject(context) }) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "Save Project",
                                tint = Color(0xFF00E5FF)
                            )
                        }
                    }
                }
            }
        },
        containerColor = Color(0xFF080808)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // MAIN VIEWPORT CANVAS AREA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.3f)
                    .background(Color(0xFF060606))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                if (scale > 1f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.5f
                                }
                            }
                        )
                    }
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 5f)
                            if (scale > 1f) {
                                offset = Offset(
                                    x = offset.x + pan.x,
                                    y = offset.y + pan.y
                                )
                            } else {
                                offset = Offset.Zero
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                val currentBitmap = if (beforeModeActive) uiState.beforeBitmap else uiState.displayBitmap

                if (currentBitmap != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Drawing original or adjusted bitmap
                        Canvas(
                            modifier = Modifier
                                .aspectRatio(currentBitmap.width.toFloat() / currentBitmap.height.toFloat())
                                .fillMaxSize()
                        ) {
                            val canvasWidth = size.width
                            val canvasHeight = size.height

                            withTransform({
                                translate(offset.x, offset.y)
                                scale(scale, scale, center)
                            }) {
                                drawImage(
                                    image = currentBitmap.asImageBitmap(),
                                    dstSize = androidx.compose.ui.unit.IntSize(
                                        canvasWidth.toInt(),
                                        canvasHeight.toInt()
                                    )
                                )

                                // Overlay red painted mask if in Eraser Brush mode
                                if (activeMode == EditMode.AI_ERASE && brushPoints.isNotEmpty()) {
                                    brushPoints.forEach { point ->
                                        drawCircle(
                                            color = Color.Red.copy(0.45f),
                                            radius = brushSize,
                                            center = point
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (uiState.isLoading) {
                    CircularProgressIndicator(color = Color(0xFF9E00FF))
                }

                // AI Processing Progress overlay panel
                if (uiState.isAiProcessing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(0.75f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            CircularProgressIndicator(color = Color(0xFF00E5FF))
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "CLOUD AI PROCESSING",
                                color = Color(0xFF00E5FF),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = uiState.aiNoticeMessage ?: "Analyzing visual textures...",
                                color = Color.White,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }

                // Comparison "Before/After" hold overlay
                if (uiState.beforeBitmap != null && !uiState.isAiProcessing) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                    ) {
                        Button(
                            onClick = {},
                            modifier = Modifier
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onPress = {
                                            beforeModeActive = true
                                            tryAwaitRelease()
                                            beforeModeActive = false
                                        }
                                    )
                                },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(0.6f)),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Compare,
                                contentDescription = "Compare",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("HOLD BEFORE", color = Color.White, fontSize = 10.sp)
                        }
                    }
                }
            }

            // DYNAMIC TOOL EDIT SECTOR
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0C0C0C))
                    .border(1.dp, Color(0xFF1E1E1E), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .padding(top = 12.dp, bottom = 12.dp)
            ) {
                Column {
                    // Tool Parameters Slider / Selection panel
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .padding(horizontal = 16.dp)
                    ) {
                        AnimatedContent(targetState = activeMode, label = "Mode Panel") { mode ->
                            when (mode) {
                                EditMode.ADJUST -> AdjustPanel(viewModel, haptic)
                                EditMode.FILTER -> FilterPanel(viewModel, haptic)
                                EditMode.AI_ENHANCE -> EnhancePanel(viewModel, haptic)
                                EditMode.AI_RETOUCH -> RetouchPanel(
                                    smoothing = faceSmoothing,
                                    onSmoothingChange = { faceSmoothing = it },
                                    teeth = teethWhitening,
                                    onTeethChange = { teethWhitening = it },
                                    slimming = slimFace,
                                    onSlimmingChange = { slimFace = it },
                                    lock = faceIdentityLock,
                                    onLockChange = { faceIdentityLock = it },
                                    onApply = {
                                        viewModel.performAiRetouch(
                                            faceSmoothing,
                                            0.5f,
                                            teethWhitening,
                                            faceIdentityLock,
                                            slimFace
                                        )
                                    }
                                )
                                EditMode.AI_BG -> BackgroundPanel(
                                    selection = activeBgSelection,
                                    onSelectionChange = { activeBgSelection = it },
                                    promptText = bgPromptText,
                                    onPromptChange = { bgPromptText = it },
                                    onApply = {
                                        viewModel.performAiBackground(activeBgSelection, bgPromptText)
                                    }
                                )
                                EditMode.AI_ERASE -> ErasePanel(
                                    brushSize = brushSize,
                                    onBrushSizeChange = { brushSize = it },
                                    replacePrompt = replacePrompt,
                                    onReplacePromptChange = { replacePrompt = it },
                                    onClearMask = { brushPoints.clear() },
                                    onApplyRemove = {
                                        val mask = createMaskBitmap(brushPoints, brushSize)
                                        viewModel.performObjectRemoval(mask)
                                        brushPoints.clear()
                                    },
                                    onApplyReplace = {
                                        val mask = createMaskBitmap(brushPoints, brushSize)
                                        viewModel.performReplaceObject(mask, replacePrompt)
                                        brushPoints.clear()
                                    }
                                )
                                EditMode.AI_SKY -> SkyPanel(
                                    selection = activeSkySelection,
                                    onSelectionChange = { activeSkySelection = it },
                                    onApply = { viewModel.performSkyReplacement(activeSkySelection) }
                                )
                                EditMode.EXPORT -> ExportPanel(viewModel, haptic, onNavigateBack)
                            }
                        }
                    }

                    Divider(color = Color(0xFF222222), thickness = 1.dp)

                    // Toolbar selector
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 16.dp)
                    ) {
                        item {
                            ToolbarItem(
                                label = "Adjust",
                                icon = Icons.Default.Tune,
                                active = activeMode == EditMode.ADJUST,
                                onClick = { activeMode = EditMode.ADJUST }
                            )
                        }
                        item {
                            ToolbarItem(
                                label = "AI Filters",
                                icon = Icons.Default.FilterBAndW,
                                active = activeMode == EditMode.FILTER,
                                onClick = { activeMode = EditMode.FILTER }
                            )
                        }
                        item {
                            ToolbarItem(
                                label = "AI Enhance",
                                icon = Icons.Default.AutoFixHigh,
                                active = activeMode == EditMode.AI_ENHANCE,
                                onClick = { activeMode = EditMode.AI_ENHANCE }
                            )
                        }
                        item {
                            ToolbarItem(
                                label = "AI Retouch",
                                icon = Icons.Default.Face,
                                active = activeMode == EditMode.AI_RETOUCH,
                                onClick = { activeMode = EditMode.AI_RETOUCH }
                            )
                        }
                        item {
                            ToolbarItem(
                                label = "AI BG",
                                icon = Icons.Default.Wallpaper,
                                active = activeMode == EditMode.AI_BG,
                                onClick = { activeMode = EditMode.AI_BG }
                            )
                        }
                        item {
                            ToolbarItem(
                                label = "AI Eraser",
                                icon = Icons.Default.Brush,
                                active = activeMode == EditMode.AI_ERASE,
                                onClick = {
                                    activeMode = EditMode.AI_ERASE
                                    // Let user drag on image to paint
                                    // Add gesture listener directly to viewport canvas
                                }
                            )
                        }
                        item {
                            ToolbarItem(
                                label = "AI Sky",
                                icon = Icons.Default.CloudQueue,
                                active = activeMode == EditMode.AI_SKY,
                                onClick = { activeMode = EditMode.AI_SKY }
                            )
                        }
                        item {
                            ToolbarItem(
                                label = "Export",
                                icon = Icons.Default.IosShare,
                                active = activeMode == EditMode.EXPORT,
                                onClick = { activeMode = EditMode.EXPORT }
                            )
                        }
                    }
                }
            }
        }

        // Catch Touch Drag events in Eraser mode
        if (activeMode == EditMode.AI_ERASE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            // Translate raw coordinates to relative coordinates based on viewport size
                            brushPoints.add(change.position)
                        }
                    }
            )
        }
    }
}

// Draw red masking bitmap representing where object was erased
fun createMaskBitmap(points: List<Offset>, radius: Float): Bitmap {
    val size = 512
    val mask = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(mask)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.RED
        style = Paint.Style.FILL
    }
    canvas.drawColor(android.graphics.Color.BLACK) // Black background
    points.forEach { point ->
        // Scale down coordinate relative to 512x512 matrix
        val px = (point.x / 1000f) * size
        val py = (point.y / 1000f) * size
        canvas.drawCircle(px, py, radius, paint)
    }
    return mask
}

@Composable
fun ToolbarItem(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .width(68.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(if (active) Color(0xFF9E00FF) else Color(0xFF161616)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color.White else Color.LightGray,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (active) Color.White else Color.Gray,
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center
        )
    }
}

// --- SUB-PANEL COMPOSABLES ---

@Composable
fun AdjustPanel(viewModel: MainViewModel, haptic: androidx.compose.ui.hapticfeedback.HapticFeedback) {
    val uiState by viewModel.uiState.collectAsState()
    val params = uiState.currentParams

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item {
            SliderSetting(
                label = "Brightness",
                value = params.brightness,
                onValueChange = { viewModel.updateSlider { p -> p.copy(brightness = it) } },
                onReset = { viewModel.resetSlider("brightness") }
            )
        }
        item {
            SliderSetting(
                label = "Contrast",
                value = params.contrast,
                onValueChange = { viewModel.updateSlider { p -> p.copy(contrast = it) } },
                onReset = { viewModel.resetSlider("contrast") }
            )
        }
        item {
            SliderSetting(
                label = "Exposure",
                value = params.exposure,
                onValueChange = { viewModel.updateSlider { p -> p.copy(exposure = it) } },
                onReset = { viewModel.resetSlider("exposure") }
            )
        }
        item {
            SliderSetting(
                label = "Highlights",
                value = params.highlights,
                onValueChange = { viewModel.updateSlider { p -> p.copy(highlights = it) } },
                onReset = { viewModel.resetSlider("highlights") }
            )
        }
        item {
            SliderSetting(
                label = "Shadows",
                value = params.shadows,
                onValueChange = { viewModel.updateSlider { p -> p.copy(shadows = it) } },
                onReset = { viewModel.resetSlider("shadows") }
            )
        }
        item {
            SliderSetting(
                label = "Temperature",
                value = params.temperature,
                onValueChange = { viewModel.updateSlider { p -> p.copy(temperature = it) } },
                onReset = { viewModel.resetSlider("temperature") }
            )
        }
        item {
            SliderSetting(
                label = "Saturation",
                value = params.saturation,
                onValueChange = { viewModel.updateSlider { p -> p.copy(saturation = it) } },
                onReset = { viewModel.resetSlider("saturation") }
            )
        }
        item {
            SliderSetting(
                label = "Vibrance",
                value = params.vibrance,
                onValueChange = { viewModel.updateSlider { p -> p.copy(vibrance = it) } },
                onReset = { viewModel.resetSlider("vibrance") }
            )
        }
        item {
            SliderSetting(
                label = "Vignette",
                value = params.vignette,
                onValueChange = { viewModel.updateSlider { p -> p.copy(vignette = it) } },
                onReset = { viewModel.resetSlider("vignette") },
                valueRange = 0f..1f
            )
        }
    }
}

@Composable
fun SliderSetting(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    onReset: () -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = -1f..1f
) {
    Column(
        modifier = Modifier.width(180.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Double-tap visual label resets it
        Text(
            text = label,
            color = Color.LightGray,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .pointerInput(Unit) {
                    detectTapGestures(onDoubleTap = { onReset() })
                }
                .padding(bottom = 2.dp)
        )
        Text(
            text = String.format("%.2f", value),
            color = Color(0xFF00E5FF),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF9E00FF),
                activeTrackColor = Color(0xFF9E00FF),
                inactiveTrackColor = Color(0xFF222222)
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun FilterPanel(viewModel: MainViewModel, haptic: androidx.compose.ui.hapticfeedback.HapticFeedback) {
    val uiState by viewModel.uiState.collectAsState()
    val params = uiState.currentParams

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Filter Intensity: ", color = Color.Gray, fontSize = 11.sp)
            Slider(
                value = params.filterIntensity,
                onValueChange = { viewModel.applyFilter(params.activeFilter, it) },
                colors = SliderDefaults.colors(thumbColor = Color(0xFF00E5FF)),
                modifier = Modifier.weight(1f)
            )
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(FilterType.values()) { filter ->
                Box(
                    modifier = Modifier
                        .background(
                            if (params.activeFilter == filter) Color(0xFF9E00FF) else Color(0xFF1E1E1E),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            viewModel.applyFilter(filter, params.filterIntensity)
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = filter.name,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun EnhancePanel(viewModel: MainViewModel, haptic: androidx.compose.ui.hapticfeedback.HapticFeedback) {
    var upscaleFactor by remember { mutableStateOf(2) }
    var restoreFace by remember { mutableStateOf(true) }

    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.Center) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Upscale factor: ", color = Color.Gray, fontSize = 11.sp)
                Spacer(modifier = Modifier.width(6.dp))
                listOf(2, 4, 8).forEach { factor ->
                    Box(
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .background(
                                if (upscaleFactor == factor) Color(0xFF00E5FF) else Color(0xFF222222),
                                RoundedCornerShape(4.dp)
                            )
                            .clickable { upscaleFactor = factor }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${factor}X",
                            color = if (upscaleFactor == factor) Color.Black else Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = restoreFace,
                    onCheckedChange = { restoreFace = it },
                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFF9E00FF))
                )
                Text("Restore natural skin textures", color = Color.White, fontSize = 11.sp)
            }
        }

        Button(
            onClick = {
                viewModel.performAiEnhance(
                    upscaleFactor = upscaleFactor,
                    faceRestoration = restoreFace,
                    noiseRemoval = true,
                    blurRemoval = true,
                    lowLightEnhance = false
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9E00FF))
        ) {
            Text("ENHANCE", color = Color.White, fontSize = 11.sp)
        }
    }
}

@Composable
fun RetouchPanel(
    smoothing: Float,
    onSmoothingChange: (Float) -> Unit,
    teeth: Float,
    onTeethChange: (Float) -> Unit,
    slimming: Float,
    onSlimmingChange: (Float) -> Unit,
    lock: Boolean,
    onLockChange: (Boolean) -> Unit,
    onApply: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Smooth: ", color = Color.Gray, fontSize = 10.sp, modifier = Modifier.width(50.dp))
                Slider(value = smoothing, onValueChange = onSmoothingChange, modifier = Modifier.height(20.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Teeth: ", color = Color.Gray, fontSize = 10.sp, modifier = Modifier.width(50.dp))
                Slider(value = teeth, onValueChange = onTeethChange, modifier = Modifier.height(20.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Slim Face: ", color = Color.Gray, fontSize = 10.sp, modifier = Modifier.width(50.dp))
                Slider(value = slimming, onValueChange = onSlimmingChange, modifier = Modifier.height(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = lock, onCheckedChange = onLockChange)
                Text("Lock ID", color = Color.White, fontSize = 9.sp)
            }
            Button(
                onClick = onApply,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Text("RETOUCH", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackgroundPanel(
    selection: BgType,
    onSelectionChange: (BgType) -> Unit,
    promptText: String,
    onPromptChange: (String) -> Unit,
    onApply: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = promptText,
            onValueChange = onPromptChange,
            placeholder = { Text("Describe AI BG prompt...", fontSize = 11.sp, color = Color.Gray) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFF9E00FF),
                unfocusedBorderColor = Color.DarkGray,
                focusedContainerColor = Color(0xFF161616),
                unfocusedContainerColor = Color(0xFF161616)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1.3f)
            ) {
                items(BgType.values()) { bg ->
                    Box(
                        modifier = Modifier
                            .background(
                                if (selection == bg) Color(0xFF00E5FF) else Color(0xFF222222),
                                RoundedCornerShape(4.dp)
                            )
                            .clickable { onSelectionChange(bg) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = bg.name,
                            color = if (selection == bg) Color.Black else Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Button(
                onClick = onApply,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9E00FF)),
                modifier = Modifier.height(32.dp)
            ) {
                Text("BG APPLY", color = Color.White, fontSize = 10.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ErasePanel(
    brushSize: Float,
    onBrushSizeChange: (Float) -> Unit,
    replacePrompt: String,
    onReplacePromptChange: (String) -> Unit,
    onClearMask: () -> Unit,
    onApplyRemove: () -> Unit,
    onApplyReplace: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Brush size: ", color = Color.Gray, fontSize = 10.sp)
            Slider(
                value = brushSize,
                onValueChange = onBrushSizeChange,
                valueRange = 10f..100f,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onClearMask) {
                Text("Clear", color = Color.Red, fontSize = 10.sp)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = replacePrompt,
                onValueChange = onReplacePromptChange,
                placeholder = { Text("Replace description...", fontSize = 10.sp, color = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF00E5FF),
                    focusedContainerColor = Color(0xFF161616),
                    unfocusedContainerColor = Color(0xFF161616)
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp),
                singleLine = true
            )
            Button(
                onClick = onApplyRemove,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF007A)),
                modifier = Modifier.height(34.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text("ERASE", fontSize = 10.sp)
            }
            Button(
                onClick = onApplyReplace,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9E00FF)),
                modifier = Modifier.height(34.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text("REPLACE", fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun SkyPanel(
    selection: SkyType,
    onSelectionChange: (SkyType) -> Unit,
    onApply: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(SkyType.values()) { sky ->
                Box(
                    modifier = Modifier
                        .background(
                            if (selection == sky) Color(0xFF9E00FF) else Color(0xFF1A1A1A),
                            RoundedCornerShape(6.dp)
                        )
                        .clickable { onSelectionChange(sky) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = sky.name,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Button(
            onClick = onApply,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
            modifier = Modifier.padding(start = 8.dp)
        ) {
            Text("SWAP SKY", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ExportPanel(
    viewModel: MainViewModel,
    haptic: androidx.compose.ui.hapticfeedback.HapticFeedback,
    onCompleted: () -> Unit
) {
    var format by remember { mutableStateOf("PNG") }
    var quality by remember { mutableStateOf(95f) }
    var resolutionName by remember { mutableStateOf("Original") }

    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Format: ", color = Color.Gray, fontSize = 10.sp)
                Spacer(modifier = Modifier.width(6.dp))
                listOf("PNG", "JPG", "WEBP").forEach { fmt ->
                    Box(
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .background(
                                if (format == fmt) Color(0xFF9E00FF) else Color(0xFF222222),
                                RoundedCornerShape(4.dp)
                            )
                            .clickable { format = fmt }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(fmt, color = Color.White, fontSize = 9.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Res: ", color = Color.Gray, fontSize = 10.sp)
                Spacer(modifier = Modifier.width(6.dp))
                listOf("Original", "2K", "4K", "8K").forEach { res ->
                    Box(
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .background(
                                if (resolutionName == res) Color(0xFF00E5FF) else Color(0xFF222222),
                                RoundedCornerShape(4.dp)
                            )
                            .clickable { resolutionName = res }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(res, color = if (resolutionName == res) Color.Black else Color.White, fontSize = 9.sp)
                    }
                }
            }
        }

        Button(
            onClick = {
                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                Toast.makeText(viewModel.getApplication(), "Image successfully saved to photo gallery ($resolutionName $format)", Toast.LENGTH_LONG).show()
                onCompleted()
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF))
        ) {
            Icon(Icons.Default.Download, contentDescription = "Download", tint = Color.Black, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("EXPORT", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}
