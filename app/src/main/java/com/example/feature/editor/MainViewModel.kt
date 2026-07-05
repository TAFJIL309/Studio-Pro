package com.example.feature.editor

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AIPhotoStudioApplication
import com.example.core.data.ProjectEntity
import com.example.core.network.AIResult
import com.example.core.network.AIService
import com.example.core.utils.ImageProcessor
import com.example.domain.model.*
import com.example.domain.repository.ProjectRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class EditorUiState(
    val currentProjectId: Int? = null,
    val projectName: String = "Untitled Project",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isAiProcessing: Boolean = false,
    val aiNoticeMessage: String? = null,
    val originalBitmap: Bitmap? = null,
    val displayBitmap: Bitmap? = null, // Current active adjusted preview bitmap
    val beforeBitmap: Bitmap? = null,    // Held for before-after sliding comparisons
    val currentParams: EditorParams = EditorParams(),
    val layers: List<EditorLayer> = emptyList(),
    val activeLayerId: String? = null,
    val history: List<HistoryItem> = emptyList(),
    val historyIndex: Int = -1,
    val errorMessage: String? = null,
    val isProUser: Boolean = false,
    val showProScreen: Boolean = false,
    val showPrivacyNotice: Boolean = false,
    val exportQuality: Int = 90, // Low, Medium, High, Maximum
    val exportFormat: String = "PNG" // PNG, JPG, WEBP
)

class MainViewModel(
    application: Application,
    private val projectRepository: ProjectRepository,
    private val aiService: AIService
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private val _projects = MutableStateFlow<List<ProjectEntity>>(emptyList())
    val projects: StateFlow<List<ProjectEntity>> = _projects.asStateFlow()

    init {
        loadProjects()
        // Load default mock canvas to make first-time user experience amazing!
        loadSamplePhoto("Landscape")
    }

    private fun loadProjects() {
        viewModelScope.launch {
            projectRepository.getAllProjects().collect { projectEntities ->
                _projects.value = projectEntities
            }
        }
    }

    // --- Dynamic Sample Photo Creator for Premium UX ---
    fun loadSamplePhoto(type: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val bitmap = withContext(Dispatchers.IO) {
                createSampleBitmap(type)
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    originalBitmap = bitmap,
                    displayBitmap = bitmap,
                    beforeBitmap = bitmap,
                    currentParams = EditorParams(),
                    layers = listOf(
                        EditorLayer(
                            id = "bg_layer",
                            name = "Background Image",
                            type = LayerType.IMAGE
                        )
                    ),
                    activeLayerId = "bg_layer",
                    history = emptyList(),
                    historyIndex = -1,
                    projectName = "Sample $type"
                )
            }
            saveHistoryState("Loaded $type sample")
        }
    }

    private fun createSampleBitmap(type: String): Bitmap {
        val width = 1000
        val height = 1000
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Draw a stunning artistic representation based on the requested template type
        when (type) {
            "Landscape" -> {
                // Majestic Sunset Mountain Landscape
                // Sky gradient
                val skyPaint = Paint().apply {
                    isAntiAlias = true
                    shader = android.graphics.LinearGradient(
                        0f, 0f, 0f, 600f,
                        Color.parseColor("#1A0B2E"), Color.parseColor("#E65C00"),
                        android.graphics.Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), skyPaint)

                // Sun
                paint.color = Color.parseColor("#FFFDF0")
                paint.setShadowLayer(50f, 0f, 0f, Color.parseColor("#FF5E36"))
                canvas.drawCircle(500f, 400f, 120f, paint)
                paint.clearShadowLayer()

                // Mountains
                paint.color = Color.parseColor("#130326")
                val path = android.graphics.Path().apply {
                    moveTo(0f, 1000f)
                    lineTo(0f, 700f)
                    lineTo(250f, 450f)
                    lineTo(500f, 650f)
                    lineTo(750f, 380f)
                    lineTo(1000f, 680f)
                    lineTo(1000f, 1000f)
                    close()
                }
                canvas.drawPath(path, paint)

                // Forest Foreground
                paint.color = Color.parseColor("#060012")
                val path2 = android.graphics.Path().apply {
                    moveTo(0f, 1000f)
                    lineTo(0f, 850f)
                    lineTo(300f, 780f)
                    lineTo(600f, 900f)
                    lineTo(1000f, 800f)
                    lineTo(1000f, 1000f)
                    close()
                }
                canvas.drawPath(path2, paint)
            }
            "Portrait" -> {
                // Studio Model Portrait Representation
                // Solid Deep Indigo backdrop
                canvas.drawColor(Color.parseColor("#0F0C20"))
                // Neon glow
                paint.color = Color.parseColor("#00E5FF")
                paint.alpha = 40
                canvas.drawCircle(500f, 500f, 350f, paint)

                // Model Silhouette Outline (Face & Hair representation)
                paint.color = Color.parseColor("#FF007A")
                paint.alpha = 150
                canvas.drawCircle(500f, 420f, 150f, paint) // Face

                paint.color = Color.parseColor("#FFFFFF")
                paint.alpha = 255
                // Hair details
                canvas.drawCircle(450f, 370f, 80f, paint)
                canvas.drawCircle(550f, 370f, 80f, paint)
            }
            "E-commerce" -> {
                // Premium Luxury Product Shoot Backdrop
                canvas.drawColor(Color.parseColor("#121212"))
                // Pedestal Base
                paint.color = Color.parseColor("#2D2D2D")
                canvas.drawRoundRect(200f, 650f, 800f, 720f, 20f, 20f, paint)

                // Luxury Perfume bottle
                paint.color = Color.parseColor("#9E00FF")
                canvas.drawRoundRect(380f, 350f, 620f, 650f, 30f, 30f, paint)
                // Gold nozzle
                paint.color = Color.parseColor("#FFD700")
                canvas.drawRect(470f, 290f, 530f, 350f, paint)
            }
        }

        return bitmap
    }

    // --- Import Photo Feature ---
    fun importPhoto(uri: Uri, context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val bitmap = withContext(Dispatchers.IO) {
                try {
                    val inputStream = context.contentResolver.openInputStream(uri)
                    android.graphics.BitmapFactory.decodeStream(inputStream)
                } catch (e: Exception) {
                    null
                }
            }

            if (bitmap != null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        originalBitmap = bitmap,
                        displayBitmap = bitmap,
                        beforeBitmap = bitmap,
                        currentParams = EditorParams(),
                        layers = listOf(
                            EditorLayer(
                                id = "bg_layer",
                                name = "Imported Image",
                                type = LayerType.IMAGE
                            )
                        ),
                        activeLayerId = "bg_layer",
                        history = emptyList(),
                        historyIndex = -1,
                        projectName = "Studio_${System.currentTimeMillis() % 10000}"
                    )
                }
                saveHistoryState("Imported custom image")
            } else {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Failed to load selected image.") }
            }
        }
    }

    // --- Interactive Editing Parameters Controls ---
    fun updateSlider(update: (EditorParams) -> EditorParams) {
        val newParams = update(_uiState.value.currentParams)
        _uiState.update { it.copy(currentParams = newParams) }
        applyManualAdjustments()
    }

    fun resetSlider(sliderType: String) {
        updateSlider { params ->
            when (sliderType) {
                "brightness" -> params.copy(brightness = 0f)
                "contrast" -> params.copy(contrast = 0f)
                "exposure" -> params.copy(exposure = 0f)
                "highlights" -> params.copy(highlights = 0f)
                "shadows" -> params.copy(shadows = 0f)
                "temperature" -> params.copy(temperature = 0f)
                "tint" -> params.copy(tint = 0f)
                "saturation" -> params.copy(saturation = 0f)
                "vibrance" -> params.copy(vibrance = 0f)
                "vignette" -> params.copy(vignette = 0f)
                "grain" -> params.copy(grain = 0f)
                "fade" -> params.copy(fade = 0f)
                else -> params
            }
        }
    }

    private fun applyManualAdjustments() {
        val original = _uiState.value.originalBitmap ?: return
        val params = _uiState.value.currentParams
        viewModelScope.launch {
            val processed = withContext(Dispatchers.Default) {
                ImageProcessor.applyAdjustments(original, params)
            }
            _uiState.update { it.copy(displayBitmap = processed) }
        }
    }

    // --- Filter Categories Adjustments ---
    fun applyFilter(filter: FilterType, intensity: Float = 1.0f) {
        updateSlider { it.copy(activeFilter = filter, filterIntensity = intensity) }
    }

    // --- Undo / Redo visual History Management ---
    fun saveHistoryState(description: String) {
        val state = _uiState.value
        val historyList = state.history.toMutableList()
        // Slice away forward actions if we did an undo and then a new edit
        val index = state.historyIndex
        if (index >= 0 && index < historyList.size - 1) {
            historyList.subList(index + 1, historyList.size).clear()
        }

        historyList.add(
            HistoryItem(
                id = UUID.randomUUID().toString(),
                description = description,
                params = state.currentParams,
                layers = state.layers
            )
        )

        _uiState.update {
            it.copy(
                history = historyList,
                historyIndex = historyList.size - 1
            )
        }
    }

    fun undo() {
        val state = _uiState.value
        if (state.historyIndex > 0) {
            val nextIndex = state.historyIndex - 1
            val historyItem = state.history[nextIndex]
            _uiState.update {
                it.copy(
                    historyIndex = nextIndex,
                    currentParams = historyItem.params,
                    layers = historyItem.layers
                )
            }
            applyManualAdjustments()
        }
    }

    fun redo() {
        val state = _uiState.value
        if (state.historyIndex < state.history.size - 1) {
            val nextIndex = state.historyIndex + 1
            val historyItem = state.history[nextIndex]
            _uiState.update {
                it.copy(
                    historyIndex = nextIndex,
                    currentParams = historyItem.params,
                    layers = historyItem.layers
                )
            }
            applyManualAdjustments()
        }
    }

    // --- Cloud AI Processing Pipeline (With explicit notice warnings) ---
    fun performAiEnhance(
        upscaleFactor: Int,
        faceRestoration: Boolean,
        noiseRemoval: Boolean,
        blurRemoval: Boolean,
        lowLightEnhance: Boolean
    ) {
        val bitmap = _uiState.value.displayBitmap ?: return
        
        // Upscaling premium warning
        if ((upscaleFactor == 4 || upscaleFactor == 8) && !_uiState.value.isProUser) {
            _uiState.update { it.copy(showProScreen = true) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAiProcessing = true,
                    aiNoticeMessage = "AI Quality Enhancer: Remastering skin structures, repairing high-frequency textures and resolving resolution limits safely..."
                )
            }

            val result = aiService.enhanceImage(
                bitmap = bitmap,
                upscaleFactor = upscaleFactor,
                faceRestoration = faceRestoration,
                noiseRemoval = noiseRemoval,
                blurRemoval = blurRemoval,
                lowLightEnhance = lowLightEnhance
            )

            when (result) {
                is AIResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isAiProcessing = false,
                            aiNoticeMessage = null,
                            originalBitmap = result.data,
                            displayBitmap = result.data,
                            beforeBitmap = bitmap
                        )
                    }
                    saveHistoryState("AI Enhancer Applied (${upscaleFactor}X)")
                }
                is AIResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isAiProcessing = false,
                            aiNoticeMessage = null,
                            errorMessage = result.message
                        )
                    }
                }
                else -> {}
            }
        }
    }

    fun performAiRetouch(
        smoothing: Float,
        eyeBrightening: Float,
        teethWhitening: Float,
        faceIdentityLock: Boolean,
        slimFace: Float
    ) {
        val bitmap = _uiState.value.displayBitmap ?: return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAiProcessing = true,
                    aiNoticeMessage = "AI Face Retouch: Scanning face structure. Face Identity Lock is ${if (faceIdentityLock) "ACTIVE" else "INACTIVE"} to guarantee natural feature lines."
                )
            }

            val result = aiService.retouchFace(
                bitmap = bitmap,
                smoothing = smoothing,
                eyeBrightening = eyeBrightening,
                teethWhitening = teethWhitening,
                faceIdentityLock = faceIdentityLock,
                slimFace = slimFace
            )

            when (result) {
                is AIResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isAiProcessing = false,
                            aiNoticeMessage = null,
                            originalBitmap = result.data,
                            displayBitmap = result.data,
                            beforeBitmap = bitmap
                        )
                    }
                    saveHistoryState("AI Face Retouch Applied")
                }
                is AIResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isAiProcessing = false,
                            aiNoticeMessage = null,
                            errorMessage = result.message
                        )
                    }
                }
                else -> {}
            }
        }
    }

    fun performAiBackground(bgType: BgType, prompt: String = "") {
        val bitmap = _uiState.value.displayBitmap ?: return
        
        // Premium background checks
        if (bgType in listOf(BgType.AI_FASHION, BgType.AI_STUDIO, BgType.AI_WEDDING) && !_uiState.value.isProUser) {
            _uiState.update { it.copy(showProScreen = true) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAiProcessing = true,
                    aiNoticeMessage = "AI Subject Segmentation: Separating portrait hair follicles and performing edge-smoothing matting..."
                )
            }

            val result = aiService.processBackground(
                bitmap = bitmap,
                bgType = bgType,
                prompt = prompt
            )

            when (result) {
                is AIResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isAiProcessing = false,
                            aiNoticeMessage = null,
                            originalBitmap = result.data,
                            displayBitmap = result.data,
                            beforeBitmap = bitmap
                        )
                    }
                    saveHistoryState("AI Background: $bgType")
                }
                is AIResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isAiProcessing = false,
                            aiNoticeMessage = null,
                            errorMessage = result.message
                        )
                    }
                }
                else -> {}
            }
        }
    }

    fun performObjectRemoval(mask: Bitmap) {
        val bitmap = _uiState.value.displayBitmap ?: return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAiProcessing = true,
                    aiNoticeMessage = "AI Object Remover: Evaluating surrounding context pixels and running neural network inpainting textures..."
                )
            }

            val result = aiService.removeObject(bitmap, mask)
            when (result) {
                is AIResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isAiProcessing = false,
                            aiNoticeMessage = null,
                            originalBitmap = result.data,
                            displayBitmap = result.data,
                            beforeBitmap = bitmap
                        )
                    }
                    saveHistoryState("AI Object Removed")
                }
                is AIResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isAiProcessing = false,
                            aiNoticeMessage = null,
                            errorMessage = result.message
                        )
                    }
                }
                else -> {}
            }
        }
    }

    fun performReplaceObject(mask: Bitmap, replacementPrompt: String) {
        val bitmap = _uiState.value.displayBitmap ?: return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAiProcessing = true,
                    aiNoticeMessage = "AI Generative Replacer: Replacing mask content matching your prompt with original shadows and lightning matching composition..."
                )
            }

            val result = aiService.replaceObject(bitmap, mask, replacementPrompt)
            when (result) {
                is AIResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isAiProcessing = false,
                            aiNoticeMessage = null,
                            originalBitmap = result.data,
                            displayBitmap = result.data,
                            beforeBitmap = bitmap
                        )
                    }
                    saveHistoryState("AI Replaced Object")
                }
                is AIResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isAiProcessing = false,
                            aiNoticeMessage = null,
                            errorMessage = result.message
                        )
                    }
                }
                else -> {}
            }
        }
    }

    fun performSkyReplacement(skyType: SkyType) {
        val bitmap = _uiState.value.displayBitmap ?: return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAiProcessing = true,
                    aiNoticeMessage = "AI Sky Replacement: Masking sky boundaries and adjusting foreground luminance to fit ambient light..."
                )
            }

            val result = aiService.replaceSky(bitmap, skyType, 0.8f)
            when (result) {
                is AIResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isAiProcessing = false,
                            aiNoticeMessage = null,
                            originalBitmap = result.data,
                            displayBitmap = result.data,
                            beforeBitmap = bitmap
                        )
                    }
                    saveHistoryState("AI Sky Replaced ($skyType)")
                }
                is AIResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isAiProcessing = false,
                            aiNoticeMessage = null,
                            errorMessage = result.message
                        )
                    }
                }
                else -> {}
            }
        }
    }

    // --- Project Database Auto-Save Pipeline ---
    fun saveProject(context: Context) {
        val state = _uiState.value
        val bitmap = state.displayBitmap ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val savedId = withContext(Dispatchers.IO) {
                try {
                    // Write image file locally to permanent directory
                    val directory = File(context.filesDir, "projects")
                    if (!directory.exists()) directory.mkdirs()

                    val filename = "proj_${System.currentTimeMillis()}.png"
                    val file = File(directory, filename)
                    val out = FileOutputStream(file)
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    out.flush()
                    out.close()

                    val entity = ProjectEntity(
                        id = state.currentProjectId ?: 0,
                        name = state.projectName,
                        originalImagePath = file.absolutePath,
                        currentImagePath = file.absolutePath,
                        editorStateJson = "{}" // Simple empty serialized param for mock stability
                    )
                    
                    if (state.currentProjectId != null) {
                        projectRepository.updateProject(entity)
                        state.currentProjectId.toLong()
                    } else {
                        projectRepository.insertProject(entity)
                    }
                } catch (e: Exception) {
                    null
                }
            }

            if (savedId != null) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        currentProjectId = savedId.toInt(),
                        errorMessage = "Project successfully saved!"
                    )
                }
                loadProjects()
            } else {
                _uiState.update { it.copy(isSaving = false, errorMessage = "Failed to save project.") }
            }
        }
    }

    fun openProject(project: ProjectEntity) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val bitmap = withContext(Dispatchers.IO) {
                try {
                    android.graphics.BitmapFactory.decodeFile(project.currentImagePath)
                } catch (e: Exception) {
                    null
                }
            }

            if (bitmap != null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentProjectId = project.id,
                        projectName = project.name,
                        originalBitmap = bitmap,
                        displayBitmap = bitmap,
                        beforeBitmap = bitmap,
                        currentParams = EditorParams(),
                        layers = listOf(
                            EditorLayer(
                                id = "bg_layer",
                                name = "Background Image",
                                type = LayerType.IMAGE
                            )
                        ),
                        activeLayerId = "bg_layer",
                        history = emptyList(),
                        historyIndex = -1
                    )
                }
                saveHistoryState("Reopened project")
            } else {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Failed to load project file.") }
            }
        }
    }

    fun deleteProject(projectId: Int) {
        viewModelScope.launch {
            projectRepository.deleteProjectById(projectId)
            loadProjects()
        }
    }

    // --- Monetization Actions ---
    fun toggleProUser() {
        _uiState.update { it.copy(isProUser = !it.isProUser) }
    }

    fun hideProScreen() {
        _uiState.update { it.copy(showProScreen = false) }
    }

    fun showProScreen() {
        _uiState.update { it.copy(showProScreen = true) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

// Custom simple provider for MainViewModel injection
class MainViewModelFactory(
    private val application: Application,
    private val projectRepository: ProjectRepository,
    private val aiService: AIService
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(application, projectRepository, aiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
