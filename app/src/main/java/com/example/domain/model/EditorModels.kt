package com.example.domain.model

import android.graphics.Color
import androidx.compose.ui.geometry.Offset

data class EditorParams(
    // Manual adjustments
    val brightness: Float = 0f,    // -1f to 1f
    val exposure: Float = 0f,      // -1f to 1f
    val contrast: Float = 0f,      // -1f to 1f
    val highlights: Float = 0f,    // -1f to 1f
    val shadows: Float = 0f,       // -1f to 1f
    val whites: Float = 0f,        // -1f to 1f
    val blacks: Float = 0f,        // -1f to 1f
    val temperature: Float = 0f,   // -1f to 1f
    val tint: Float = 0f,          // -1f to 1f
    val saturation: Float = 0f,    // -1f to 1f
    val vibrance: Float = 0f,      // -1f to 1f
    val clarity: Float = 0f,       // -1f to 1f
    val texture: Float = 0f,       // -1f to 1f
    val sharpness: Float = 0f,     // -1f to 1f
    val dehaze: Float = 0f,        // -1f to 1f
    val fade: Float = 0f,          // 0f to 1f
    val grain: Float = 0f,         // 0f to 1f
    val vignette: Float = 0f,      // 0f to 1f
    
    // Curves
    val redCurve: List<Offset> = listOf(Offset(0f, 0f), Offset(1f, 1f)),
    val greenCurve: List<Offset> = listOf(Offset(0f, 0f), Offset(1f, 1f)),
    val blueCurve: List<Offset> = listOf(Offset(0f, 0f), Offset(1f, 1f)),
    val rgbCurve: List<Offset> = listOf(Offset(0f, 0f), Offset(1f, 1f)),

    // Active AI Filter and strength
    val activeFilter: FilterType = FilterType.NONE,
    val filterIntensity: Float = 1.0f,

    // Face options
    val faceSmoothing: Float = 0f,
    val acneRemoval: Boolean = false,
    val teethWhitening: Float = 0f,
    val eyeBrightening: Float = 0f,
    val faceIdentityLock: Boolean = true,
    val faceSlimming: Float = 0f,
    val noseAdjustment: Float = 0f,
    val eyeSize: Float = 0f,

    // Background selection
    val bgType: BgType = BgType.ORIGINAL,
    val customBgColor: Int = Color.BLACK,
    val customBgUri: String? = null,
    val bgGenerationPrompt: String = "",

    // Object Replacement / Generative Fill
    val replacePrompt: String = "",
    val genFillPrompt: String = "",

    // Sky Replacement
    val skyType: SkyType = SkyType.NONE,
    val skyIntensity: Float = 0.8f,

    // Hair Editor
    val hairColorType: HairColor = HairColor.NONE,
    val hairShine: Float = 0f,

    // Virtual Makeup
    val lipstickColor: Int = Color.TRANSPARENT,
    val lipstickIntensity: Float = 0f,
    val blushColor: Int = Color.TRANSPARENT,
    val blushIntensity: Float = 0f,
    val eyeshadowColor: Int = Color.TRANSPARENT,
    val eyeshadowIntensity: Float = 0f,

    // Clothing color changer
    val clothingColor: Int = Color.TRANSPARENT,
    val clothingColorIntensity: Float = 0f
)

enum class FilterType {
    NONE, PORTRAIT, CINEMATIC, FILM, VINTAGE, BW, WEDDING, FASHION,
    BEAUTY, STREET, TRAVEL, FOOD, NIGHT, NATURE, LUXURY, INSTAGRAM, RETRO, CYBERPUNK
}

enum class BgType {
    ORIGINAL, TRANSPARENT, BLUR, BOKEH, COLOR, IMAGE, AI_STUDIO, AI_OFFICE, AI_OUTDOOR, AI_WEDDING, AI_FASHION
}

enum class SkyType {
    NONE, BLUE_SKY, CLOUDY, SUNSET, SUNRISE, NIGHT, STARS, GALAXY, STORM, GOLDEN_HOUR
}

enum class HairColor {
    NONE, BROWN, BLONDE, BLACK, RED, BLUE, SILVER, GREY
}

enum class LayerType {
    IMAGE, TEXT, SHAPE, STICKER, ADJUSTMENT
}

data class EditorLayer(
    val id: String,
    val name: String,
    val type: LayerType,
    val isVisible: Boolean = true,
    val isLocked: Boolean = false,
    val opacity: Float = 1.0f,
    // Transformations
    val xOffset: Float = 0f,
    val yOffset: Float = 0f,
    val scale: Float = 1.0f,
    val rotation: Float = 0f,
    // Content data
    val imagePath: String? = null,
    val text: String = "",
    val textColor: Int = Color.WHITE,
    val fontName: String = "SansSerif",
    val isGradientText: Boolean = false,
    val textGradientColors: List<Int> = listOf(Color.RED, Color.BLUE),
    val strokeColor: Int = Color.TRANSPARENT,
    val strokeWidth: Float = 0f,
    val shadowColor: Int = Color.TRANSPARENT,
    val shadowRadius: Float = 0f,
    val curvedTextRadius: Float = 0f, // 0 means straight
    // Stickers
    val stickerCategory: String = "",
    val stickerName: String = "",
    // Shape properties
    val shapeType: ShapeType = ShapeType.RECTANGLE,
    val shapeFillColor: Int = Color.WHITE
)

enum class ShapeType {
    RECTANGLE, CIRCLE, TRIANGLE, STAR, ARROW
}

data class HistoryItem(
    val id: String,
    val description: String,
    val params: EditorParams,
    val layers: List<EditorLayer>,
    val timestamp: Long = System.currentTimeMillis()
)

data class PassportPreset(
    val name: String,
    val widthMm: Int,
    val heightMm: Int,
    val description: String
)

val PassportPresets = listOf(
    PassportPreset("US Passport (2x2 in)", 51, 51, "Standard United States passport format"),
    PassportPreset("EU Standard (35x45 mm)", 35, 45, "Europe, UK, India, Australia passport format"),
    PassportPreset("Japan Passport (35x45 mm)", 35, 45, "Japanese visa and passport requirements"),
    PassportPreset("China Standard (33x48 mm)", 33, 48, "Chinese official passport format"),
    PassportPreset("Custom ID (2x3 cm)", 20, 30, "Small format for standard ID badges")
)
