package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.AspectRatioType
import com.example.model.BackgroundConfig
import com.example.model.BatchThumbnailItem
import com.example.model.BgMode
import com.example.model.ContentAnalysisData
import com.example.model.CustomGeneratedThumbnailData
import com.example.model.ExportResolution
import com.example.model.FontStyleType
import com.example.model.SeoOptimizationData
import com.example.model.StickerOverlay
import com.example.model.StickerType
import com.example.model.TextOverlay
import com.example.model.ThumbnailLanguage
import com.example.model.ThumbnailTemplate
import com.example.model.VideoToPromptData
import com.example.service.AiThumbnailService
import com.example.util.BitmapRenderer
import com.example.util.PresetTemplates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "MainViewModel"

sealed interface AiTaskState<out T> {
    data object Idle : AiTaskState<Nothing>
    data object Loading : AiTaskState<Nothing>
    data class Success<T>(val data: T) : AiTaskState<T>
    data class Error(val message: String) : AiTaskState<Nothing>
}

data class StudioUiState(
    val aspectRatio: AspectRatioType = AspectRatioType.YOUTUBE_16_9,
    val backgroundConfig: BackgroundConfig = BackgroundConfig(),
    val textOverlays: List<TextOverlay> = listOf(
        TextOverlay(
            id = "default_title",
            text = "CRAZY RESULTS!",
            xFraction = 0.5f,
            yFraction = 0.45f,
            fontSizeSp = 40f,
            textColorHex = "#FBBF24",
            outlineColorHex = "#000000",
            outlineWidthDp = 4f,
            backgroundColorHex = "#DC2626",
            backgroundCornerRadiusDp = 10f,
            fontStyle = FontStyleType.IMPACT_BOLD,
            isUppercase = true
        )
    ),
    val stickerOverlays: List<StickerOverlay> = listOf(
        StickerOverlay(
            id = "default_sticker",
            type = StickerType.EMOJI_FIRE,
            xFraction = 0.85f,
            yFraction = 0.25f,
            scale = 1.2f
        )
    ),
    val selectedTextOverlayId: String? = "default_title",
    val selectedStickerId: String? = null,
    val faceOverlay: com.example.model.FaceOverlay? = com.example.model.FaceOverlay(sampleDrawableRes = com.example.R.drawable.ic_creator_shocked),
    val videoEffect: com.example.model.VideoEffectConfig = com.example.model.VideoEffectConfig(),
    val selectedResolution: ExportResolution = ExportResolution.RES_1080P,
    val isExporting: Boolean = false,
    val lastExportedUri: Uri? = null,
    val exportMessage: String? = null
)

data class BatchUiState(
    val seriesPrefix: String = "Tutorial Ep #",
    val defaultSubtitle: String = "Masterclass 2026",
    val items: List<BatchThumbnailItem> = listOf(
        BatchThumbnailItem(episodeNumber = 1, title = "Setup & Getting Started"),
        BatchThumbnailItem(episodeNumber = 2, title = "Building The Core UI"),
        BatchThumbnailItem(episodeNumber = 3, title = "Advanced Features & AI"),
        BatchThumbnailItem(episodeNumber = 4, title = "Publishing to App Store")
    ),
    val isProcessing: Boolean = false,
    val processedCount: Int = 0,
    val completionMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val aiService = AiThumbnailService(application.applicationContext)

    // 1. Studio Canvas State
    private val _studioState = MutableStateFlow(StudioUiState())
    val studioState: StateFlow<StudioUiState> = _studioState.asStateFlow()

    // 2. SEO AI State
    private val _seoState = MutableStateFlow<AiTaskState<SeoOptimizationData>>(AiTaskState.Idle)
    val seoState: StateFlow<AiTaskState<SeoOptimizationData>> = _seoState.asStateFlow()

    // 3. Content Analysis AI State
    private val _contentState = MutableStateFlow<AiTaskState<ContentAnalysisData>>(AiTaskState.Idle)
    val contentState: StateFlow<AiTaskState<ContentAnalysisData>> = _contentState.asStateFlow()

    // 4. Background Isolation AI State
    private val _bgRemovalState = MutableStateFlow<AiTaskState<String>>(AiTaskState.Idle)
    val bgRemovalState: StateFlow<AiTaskState<String>> = _bgRemovalState.asStateFlow()

    // 5. Batch Processing State
    private val _batchState = MutableStateFlow(BatchUiState())
    val batchState: StateFlow<BatchUiState> = _batchState.asStateFlow()

    // 6. Custom Thumbnail Generator State (English / Chinese / Bilingual)
    private val _customGenState = MutableStateFlow<AiTaskState<CustomGeneratedThumbnailData>>(AiTaskState.Idle)
    val customGenState: StateFlow<AiTaskState<CustomGeneratedThumbnailData>> = _customGenState.asStateFlow()

    // 7. Video-to-Prompt AI State
    private val _videoPromptState = MutableStateFlow<AiTaskState<VideoToPromptData>>(AiTaskState.Idle)
    val videoPromptState: StateFlow<AiTaskState<VideoToPromptData>> = _videoPromptState.asStateFlow()

    // --- Studio Actions ---

    fun setAspectRatio(ratio: AspectRatioType) {
        _studioState.update { it.copy(aspectRatio = ratio) }
    }

    fun setBackgroundImage(uri: Uri?) {
        _studioState.update {
            it.copy(
                backgroundConfig = it.backgroundConfig.copy(
                    mode = if (uri != null) BgMode.IMAGE else BgMode.GRADIENT,
                    imageUri = uri
                )
            )
        }
    }

    fun setBackgroundMode(mode: BgMode) {
        _studioState.update {
            it.copy(backgroundConfig = it.backgroundConfig.copy(mode = mode))
        }
    }

    fun updateBackgroundColors(startHex: String, endHex: String) {
        _studioState.update {
            it.copy(
                backgroundConfig = it.backgroundConfig.copy(
                    mode = BgMode.GRADIENT,
                    gradientStartHex = startHex,
                    gradientEndHex = endHex
                )
            )
        }
    }

    fun updateSolidColor(colorHex: String) {
        _studioState.update {
            it.copy(
                backgroundConfig = it.backgroundConfig.copy(
                    mode = BgMode.SOLID,
                    solidColorHex = colorHex
                )
            )
        }
    }

    fun updateVignette(intensity: Float) {
        _studioState.update {
            it.copy(backgroundConfig = it.backgroundConfig.copy(vignetteIntensity = intensity))
        }
    }

    fun updateBrightness(brightness: Float) {
        _studioState.update {
            it.copy(backgroundConfig = it.backgroundConfig.copy(brightnessMultiplier = brightness))
        }
    }

    fun updateContrast(contrast: Float) {
        _studioState.update {
            it.copy(backgroundConfig = it.backgroundConfig.copy(contrastMultiplier = contrast))
        }
    }

    // Text Overlays
    fun addTextOverlay(initialText: String = "NEW TEXT") {
        val newOverlay = TextOverlay(
            text = initialText,
            xFraction = 0.5f,
            yFraction = 0.5f,
            fontSizeSp = 36f,
            textColorHex = "#FFFFFF",
            outlineColorHex = "#000000",
            backgroundColorHex = "#6366F1",
            fontStyle = FontStyleType.IMPACT_BOLD
        )
        _studioState.update {
            it.copy(
                textOverlays = it.textOverlays + newOverlay,
                selectedTextOverlayId = newOverlay.id,
                selectedStickerId = null
            )
        }
    }

    fun selectTextOverlay(id: String?) {
        _studioState.update {
            it.copy(selectedTextOverlayId = id, selectedStickerId = null)
        }
    }

    fun updateSelectedTextOverlay(transform: (TextOverlay) -> TextOverlay) {
        val id = _studioState.value.selectedTextOverlayId ?: return
        _studioState.update { state ->
            state.copy(
                textOverlays = state.textOverlays.map { overlay ->
                    if (overlay.id == id) transform(overlay) else overlay
                }
            )
        }
    }

    fun deleteSelectedTextOverlay() {
        val id = _studioState.value.selectedTextOverlayId ?: return
        _studioState.update { state ->
            val remaining = state.textOverlays.filterNot { it.id == id }
            state.copy(
                textOverlays = remaining,
                selectedTextOverlayId = remaining.firstOrNull()?.id
            )
        }
    }

    fun updateTextPosition(id: String, x: Float, y: Float) {
        _studioState.update { state ->
            state.copy(
                textOverlays = state.textOverlays.map {
                    if (it.id == id) it.copy(
                        xFraction = x.coerceIn(0.05f, 0.95f),
                        yFraction = y.coerceIn(0.05f, 0.95f)
                    ) else it
                }
            )
        }
    }

    // Stickers & PNG Layer Stacker
    fun addSticker(type: StickerType) {
        val maxZ = _studioState.value.stickerOverlays.maxOfOrNull { it.zIndex } ?: 0
        val sticker = StickerOverlay(
            type = type,
            xFraction = 0.5f,
            yFraction = 0.5f,
            scale = 1.0f,
            zIndex = maxZ + 1
        )
        _studioState.update {
            it.copy(
                stickerOverlays = it.stickerOverlays + sticker,
                selectedStickerId = sticker.id,
                selectedTextOverlayId = null
            )
        }
    }

    fun addCustomBrollSticker(uri: Uri, label: String = "B-Roll Cutout") {
        val maxZ = _studioState.value.stickerOverlays.maxOfOrNull { it.zIndex } ?: 0
        val sticker = StickerOverlay(
            type = com.example.model.StickerType.CUSTOM_PNG_IMAGE,
            customImageUri = uri,
            label = label,
            xFraction = 0.5f,
            yFraction = 0.5f,
            scale = 1.0f,
            opacity = 1.0f,
            zIndex = maxZ + 1
        )
        _studioState.update {
            it.copy(
                stickerOverlays = it.stickerOverlays + sticker,
                selectedStickerId = sticker.id,
                selectedTextOverlayId = null
            )
        }
    }

    fun selectSticker(id: String?) {
        _studioState.update {
            it.copy(selectedStickerId = id, selectedTextOverlayId = null)
        }
    }

    fun updateStickerPosition(id: String, x: Float, y: Float) {
        _studioState.update { state ->
            state.copy(
                stickerOverlays = state.stickerOverlays.map {
                    if (it.id == id) it.copy(
                        xFraction = x.coerceIn(0.05f, 0.95f),
                        yFraction = y.coerceIn(0.05f, 0.95f)
                    ) else it
                }
            )
        }
    }

    fun updateStickerScale(id: String, scale: Float) {
        _studioState.update { state ->
            state.copy(
                stickerOverlays = state.stickerOverlays.map {
                    if (it.id == id) it.copy(scale = scale.coerceIn(0.3f, 2.5f)) else it
                }
            )
        }
    }

    fun updateStickerRotation(id: String, degrees: Float) {
        _studioState.update { state ->
            state.copy(
                stickerOverlays = state.stickerOverlays.map {
                    if (it.id == id) it.copy(rotationDegrees = degrees) else it
                }
            )
        }
    }

    fun updateStickerOpacity(id: String, opacity: Float) {
        _studioState.update { state ->
            state.copy(
                stickerOverlays = state.stickerOverlays.map {
                    if (it.id == id) it.copy(opacity = opacity.coerceIn(0.1f, 1.0f)) else it
                }
            )
        }
    }

    fun bringStickerToFront(id: String) {
        _studioState.update { state ->
            val maxZ = state.stickerOverlays.maxOfOrNull { it.zIndex } ?: 0
            state.copy(
                stickerOverlays = state.stickerOverlays.map {
                    if (it.id == id) it.copy(zIndex = maxZ + 1) else it
                }
            )
        }
    }

    fun sendStickerToBack(id: String) {
        _studioState.update { state ->
            val minZ = state.stickerOverlays.minOfOrNull { it.zIndex } ?: 0
            state.copy(
                stickerOverlays = state.stickerOverlays.map {
                    if (it.id == id) it.copy(zIndex = minZ - 1) else it
                }
            )
        }
    }

    fun duplicateSelectedSticker() {
        val current = _studioState.value.stickerOverlays.find { it.id == _studioState.value.selectedStickerId } ?: return
        val duplicated = current.copy(
            id = java.util.UUID.randomUUID().toString(),
            xFraction = (current.xFraction + 0.05f).coerceAtMost(0.9f),
            yFraction = (current.yFraction + 0.05f).coerceAtMost(0.9f),
            zIndex = current.zIndex + 1
        )
        _studioState.update {
            it.copy(
                stickerOverlays = it.stickerOverlays + duplicated,
                selectedStickerId = duplicated.id
            )
        }
    }

    fun deleteSelectedSticker() {
        val id = _studioState.value.selectedStickerId ?: return
        _studioState.update { state ->
            state.copy(
                stickerOverlays = state.stickerOverlays.filterNot { it.id == id },
                selectedStickerId = null
            )
        }
    }

    // Face / Creator Photo Controls & Expression Auto-Match
    fun setOwnFacePhoto(uri: Uri) {
        _studioState.update {
            val existing = it.faceOverlay
            it.copy(
                faceOverlay = com.example.model.FaceOverlay(
                    imageUri = uri,
                    sampleDrawableRes = null,
                    expression = existing?.expression ?: com.example.model.FaceExpressionType.SHOCKED,
                    xFraction = 0.75f,
                    yFraction = 0.50f,
                    scale = 1.0f,
                    hasWhiteOutline = true,
                    outlineColorHex = existing?.outlineColorHex ?: "#FFFFFF"
                )
            )
        }
    }

    fun setSampleFacePhoto(drawableRes: Int) {
        _studioState.update {
            val existing = it.faceOverlay
            it.copy(
                faceOverlay = com.example.model.FaceOverlay(
                    sampleDrawableRes = drawableRes,
                    imageUri = null,
                    expression = existing?.expression ?: com.example.model.FaceExpressionType.SHOCKED,
                    xFraction = 0.75f,
                    yFraction = 0.50f,
                    scale = 1.0f,
                    hasWhiteOutline = true
                )
            )
        }
    }

    fun setFaceExpression(expression: com.example.model.FaceExpressionType) {
        _studioState.update { state ->
            val cur = state.faceOverlay
            if (cur != null) {
                state.copy(
                    faceOverlay = cur.copy(
                        expression = expression,
                        sampleDrawableRes = if (cur.imageUri == null) expression.sampleDrawableRes ?: cur.sampleDrawableRes else null,
                        outlineColorHex = expression.recommendedOutlineHex,
                        moodAuraColorHex = expression.auraColorHex
                    )
                )
            } else {
                // Initialize face overlay with this expression
                state.copy(
                    faceOverlay = com.example.model.FaceOverlay(
                        sampleDrawableRes = expression.sampleDrawableRes,
                        expression = expression,
                        xFraction = 0.75f,
                        yFraction = 0.50f,
                        scale = 1.0f,
                        hasWhiteOutline = true,
                        outlineColorHex = expression.recommendedOutlineHex,
                        moodAuraColorHex = expression.auraColorHex
                    )
                )
            }
        }
    }

    fun autoMatchExpressionToThumbnail(contextHint: String) {
        val lower = contextHint.lowercase()
        val matched = when {
            lower.contains("win") || lower.contains("won") || lower.contains("record") ||
            lower.contains("hype") || lower.contains("gaming") || lower.contains("insane") ||
            lower.contains("100") -> com.example.model.FaceExpressionType.HYPE_EXCITED

            lower.contains("truth") || lower.contains("secret") || lower.contains("exposed") ||
            lower.contains("mystery") || lower.contains("why") || lower.contains("tech") ||
            lower.contains("deep dive") -> com.example.model.FaceExpressionType.THINKING_MYSTERY

            lower.contains("stop") || lower.contains("warning") || lower.contains("never") ||
            lower.contains("mistake") || lower.contains("don't") || lower.contains("top 10") ->
                com.example.model.FaceExpressionType.POINTING_WARNING

            lower.contains("money") || lower.contains("crypto") || lower.contains("bitcoin") ||
            lower.contains("cash") || lower.contains("dollar") || lower.contains("rich") ||
            lower.contains("profit") -> com.example.model.FaceExpressionType.RICH_MONEY

            lower.contains("danger") || lower.contains("panic") || lower.contains("scary") ||
            lower.contains("survival") || lower.contains("caught") ->
                com.example.model.FaceExpressionType.DISASTER_PANIC

            lower.contains("guru") || lower.contains("strategy") || lower.contains("how to") ||
            lower.contains("algorithm") -> com.example.model.FaceExpressionType.SMIRK_CONFIDENT

            else -> com.example.model.FaceExpressionType.SHOCKED
        }
        setFaceExpression(matched)
    }

    fun updateFacePosition(x: Float, y: Float) {
        _studioState.update { state ->
            state.copy(
                faceOverlay = state.faceOverlay?.copy(
                    xFraction = x.coerceIn(0.1f, 0.95f),
                    yFraction = y.coerceIn(0.1f, 0.95f)
                )
            )
        }
    }

    fun updateFaceScale(scale: Float) {
        _studioState.update { state ->
            state.copy(faceOverlay = state.faceOverlay?.copy(scale = scale))
        }
    }

    fun toggleFaceFlip() {
        _studioState.update { state ->
            val cur = state.faceOverlay ?: return@update state
            state.copy(faceOverlay = cur.copy(isFlippedHorizontally = !cur.isFlippedHorizontally))
        }
    }

    fun toggleFaceOutline(enabled: Boolean, outlineColorHex: String = "#FFFFFF") {
        _studioState.update { state ->
            val cur = state.faceOverlay ?: return@update state
            state.copy(faceOverlay = cur.copy(hasWhiteOutline = enabled, outlineColorHex = outlineColorHex))
        }
    }

    fun removeFacePhoto() {
        _studioState.update { it.copy(faceOverlay = null) }
    }

    // Video Editing Presets & Quality Enhancement
    fun setVideoPreset(preset: com.example.model.VideoPresetType) {
        _studioState.update { state ->
            state.copy(videoEffect = state.videoEffect.copy(preset = preset))
        }
    }

    fun setClarityEnhance(clarity: Float) {
        _studioState.update { state ->
            state.copy(videoEffect = state.videoEffect.copy(clarityEnhance = clarity))
        }
    }

    fun toggleHdrToneMapping() {
        _studioState.update { state ->
            state.copy(videoEffect = state.videoEffect.copy(hdrToneMapping = !state.videoEffect.hdrToneMapping))
        }
    }

    fun toggleCinematicBars() {
        _studioState.update { state ->
            state.copy(videoEffect = state.videoEffect.copy(hasCinematicBars = !state.videoEffect.hasCinematicBars))
        }
    }

    fun toggleFilmGrain() {
        _studioState.update { state ->
            state.copy(videoEffect = state.videoEffect.copy(hasFilmGrain = !state.videoEffect.hasFilmGrain))
        }
    }

    fun toggleGlitchScanlines() {
        _studioState.update { state ->
            state.copy(videoEffect = state.videoEffect.copy(hasGlitchScanlines = !state.videoEffect.hasGlitchScanlines))
        }
    }

    fun toggleLightLeak() {
        _studioState.update { state ->
            state.copy(videoEffect = state.videoEffect.copy(hasLightLeak = !state.videoEffect.hasLightLeak))
        }
    }

    fun toggleVsSplitScreen() {
        _studioState.update { state ->
            state.copy(videoEffect = state.videoEffect.copy(hasVsSplitScreen = !state.videoEffect.hasVsSplitScreen))
        }
    }

    fun updateCustomPreset(saturation: Float, contrast: Float) {
        _studioState.update { state ->
            state.copy(
                videoEffect = state.videoEffect.copy(
                    customSaturationBoost = saturation,
                    customContrastBoost = contrast
                )
            )
        }
    }

    fun updateColorTemperature(temp: Float) {
        _studioState.update { state ->
            state.copy(videoEffect = state.videoEffect.copy(colorTemperature = temp.coerceIn(-1.0f, 1.0f)))
        }
    }

    fun updateExposureBoost(exposure: Float) {
        _studioState.update { state ->
            state.copy(videoEffect = state.videoEffect.copy(exposureBoost = exposure.coerceIn(-1.0f, 1.0f)))
        }
    }

    fun resetVideoEffects() {
        _studioState.update { state ->
            state.copy(videoEffect = com.example.model.VideoEffectConfig())
        }
    }

    fun applyTemplate(template: ThumbnailTemplate) {
        _studioState.update {
            it.copy(
                aspectRatio = template.aspectRatio,
                backgroundConfig = template.backgroundConfig.copy(
                    // Preserve existing user image if already uploaded
                    imageUri = it.backgroundConfig.imageUri ?: template.backgroundConfig.imageUri
                ),
                textOverlays = template.textOverlays,
                stickerOverlays = template.stickerOverlays,
                faceOverlay = template.faceOverlay ?: it.faceOverlay,
                videoEffect = template.videoEffect,
                selectedTextOverlayId = template.textOverlays.firstOrNull()?.id,
                selectedStickerId = null
            )
        }
        autoMatchExpressionToThumbnail(template.category + " " + template.name)
    }

    fun setExportResolution(resolution: ExportResolution) {
        _studioState.update { it.copy(selectedResolution = resolution) }
    }

    fun exportHighResThumbnail() {
        viewModelScope.launch {
            _studioState.update { it.copy(isExporting = true, exportMessage = "Rendering high-resolution bitmap...") }
            try {
                val state = _studioState.value
                val bitmap = BitmapRenderer.renderThumbnail(
                    context = getApplication(),
                    aspectRatio = state.aspectRatio,
                    resolution = state.selectedResolution,
                    background = state.backgroundConfig,
                    textOverlays = state.textOverlays,
                    stickerOverlays = state.stickerOverlays,
                    faceOverlay = state.faceOverlay,
                    videoEffect = state.videoEffect
                )

                val saveResult = BitmapRenderer.saveBitmapToGallery(
                    context = getApplication(),
                    bitmap = bitmap,
                    titlePrefix = "ThumbCraft_${state.selectedResolution.name}"
                )

                saveResult.fold(
                    onSuccess = { uri ->
                        _studioState.update {
                            it.copy(
                                isExporting = false,
                                lastExportedUri = uri,
                                exportMessage = "Saved in ${state.selectedResolution.label} to Gallery!"
                            )
                        }
                    },
                    onFailure = { err ->
                        _studioState.update {
                            it.copy(
                                isExporting = false,
                                exportMessage = "Export failed: ${err.localizedMessage}"
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Render failed", e)
                _studioState.update {
                    it.copy(isExporting = false, exportMessage = "Export failed: ${e.localizedMessage}")
                }
            }
        }
    }

    fun clearExportMessage() {
        _studioState.update { it.copy(exportMessage = null) }
    }

    // --- AI SEO & Title Suggestions ---

    fun runSeoOptimization(keywords: String, audience: String) {
        viewModelScope.launch {
            _seoState.value = AiTaskState.Loading
            val textSummary = _studioState.value.textOverlays.joinToString { it.text }
            val imageUri = _studioState.value.backgroundConfig.imageUri

            val result = aiService.generateSeoOptimization(
                topicOrKeywords = keywords,
                targetAudience = audience,
                thumbnailText = textSummary,
                imageUri = imageUri
            )

            result.fold(
                onSuccess = { data ->
                    _seoState.value = AiTaskState.Success(data)
                },
                onFailure = { err ->
                    _seoState.value = AiTaskState.Error(err.localizedMessage ?: "Failed to generate SEO suggestions.")
                }
            )
        }
    }

    // --- AI Content Analysis ---

    fun runContentAnalysis(contentInput: String) {
        viewModelScope.launch {
            _contentState.value = AiTaskState.Loading
            val result = aiService.analyzeContent(contentInput)
            result.fold(
                onSuccess = { data ->
                    _contentState.value = AiTaskState.Success(data)
                },
                onFailure = { err ->
                    _contentState.value = AiTaskState.Error(err.localizedMessage ?: "Content analysis failed.")
                }
            )
        }
    }

    fun applySuggestedWordToThumbnail(word: String) {
        addTextOverlay(word)
    }

    // --- AI Background & Subject Isolation Analysis ---

    fun runSubjectAndBgAnalysis() {
        val uri = _studioState.value.backgroundConfig.imageUri
        if (uri == null) {
            _bgRemovalState.value = AiTaskState.Error("Please upload or select an image first.")
            return
        }

        viewModelScope.launch {
            _bgRemovalState.value = AiTaskState.Loading
            val result = aiService.analyzeSubjectAndBackground(uri)
            result.fold(
                onSuccess = { text ->
                    _bgRemovalState.value = AiTaskState.Success(text)
                },
                onFailure = { err ->
                    _bgRemovalState.value = AiTaskState.Error(err.localizedMessage ?: "Subject analysis failed.")
                }
            )
        }
    }

    // --- Custom Thumbnail Generator (Image Upload + Chinese / English + All Social Sizes) ---

    fun generateCustomThumbnail(
        topic: String,
        language: ThumbnailLanguage,
        aspectRatio: AspectRatioType,
        styleFocus: String,
        uploadedImageUri: Uri?
    ) {
        viewModelScope.launch {
            _customGenState.value = AiTaskState.Loading
            val effectiveImage = uploadedImageUri ?: _studioState.value.backgroundConfig.imageUri
            val result = aiService.generateCustomThumbnailDesign(
                topic = topic,
                language = language,
                aspectRatio = aspectRatio,
                styleFocus = styleFocus,
                imageUri = effectiveImage
            )
            result.fold(
                onSuccess = { data ->
                    val headlineOverlay = TextOverlay(
                        text = data.headline,
                        xFraction = if (aspectRatio.ratio < 1f) 0.5f else 0.38f,
                        yFraction = if (aspectRatio.ratio < 1f) 0.34f else 0.40f,
                        fontSizeSp = if (aspectRatio.ratio < 1f) 34f else 42f,
                        textColorHex = data.textColorHex,
                        outlineColorHex = "#000000",
                        outlineWidthDp = 4f,
                        backgroundColorHex = data.pillColorHex,
                        backgroundCornerRadiusDp = 10f,
                        isBold = true,
                        isUppercase = (language == ThumbnailLanguage.ENGLISH),
                        fontStyle = FontStyleType.IMPACT_BOLD
                    )
                    val subtitleOverlay = TextOverlay(
                        text = data.subtitle,
                        xFraction = if (aspectRatio.ratio < 1f) 0.5f else 0.38f,
                        yFraction = if (aspectRatio.ratio < 1f) 0.54f else 0.64f,
                        fontSizeSp = 24f,
                        textColorHex = "#FFFFFF",
                        outlineColorHex = "#000000",
                        outlineWidthDp = 3f,
                        backgroundColorHex = "#0F172A",
                        backgroundCornerRadiusDp = 8f,
                        isBold = true,
                        isUppercase = false,
                        fontStyle = FontStyleType.MODERN_SANS
                    )
                    val badgeSticker = StickerOverlay(
                        type = StickerType.BADGE_HOT,
                        customText = data.badgeLabel,
                        xFraction = 0.18f,
                        yFraction = 0.16f,
                        scale = 1.15f,
                        rotationDegrees = -8f,
                        primaryColorHex = data.pillColorHex,
                        zIndex = 1
                    )
                    _studioState.update { state ->
                        val updatedBg = if (effectiveImage != null) {
                            state.backgroundConfig.copy(
                                mode = BgMode.IMAGE,
                                imageUri = effectiveImage,
                                gradientStartHex = data.gradientStartHex,
                                gradientEndHex = data.gradientEndHex
                            )
                        } else {
                            state.backgroundConfig.copy(
                                mode = BgMode.GRADIENT,
                                gradientStartHex = data.gradientStartHex,
                                gradientEndHex = data.gradientEndHex
                            )
                        }
                        state.copy(
                            aspectRatio = aspectRatio,
                            backgroundConfig = updatedBg,
                            textOverlays = listOf(headlineOverlay, subtitleOverlay),
                            stickerOverlays = listOf(badgeSticker),
                            selectedTextOverlayId = headlineOverlay.id,
                            selectedStickerId = null,
                            videoEffect = state.videoEffect.copy(preset = data.recommendedPreset)
                        )
                    }
                    setFaceExpression(data.recommendedExpression)
                    _customGenState.value = AiTaskState.Success(data)
                },
                onFailure = { err ->
                    _customGenState.value = AiTaskState.Error(err.localizedMessage ?: "Custom thumbnail generation failed.")
                }
            )
        }
    }

    fun resetCustomGenState() {
        _customGenState.value = AiTaskState.Idle
    }

    // --- Video-to-Prompt AI ---

    fun runVideoToPrompt(descriptionOrNotes: String, videoUri: Uri?) {
        if (videoUri == null && descriptionOrNotes.isBlank()) {
            _videoPromptState.value = AiTaskState.Error("Please select a video clip or describe the video scene first.")
            return
        }
        viewModelScope.launch {
            _videoPromptState.value = AiTaskState.Loading
            val result = aiService.generateVideoToPrompt(descriptionOrNotes, videoUri)
            result.fold(
                onSuccess = { data ->
                    _videoPromptState.value = AiTaskState.Success(data)
                },
                onFailure = { err ->
                    _videoPromptState.value = AiTaskState.Error(err.localizedMessage ?: "Video-to-Prompt failed.")
                }
            )
        }
    }

    // --- Batch Processing ---

    fun addBatchItem(title: String, subtitle: String = "") {
        _batchState.update { state ->
            val nextNumber = state.items.size + 1
            state.copy(
                items = state.items + BatchThumbnailItem(
                    episodeNumber = nextNumber,
                    title = title,
                    subtitle = subtitle
                )
            )
        }
    }

    fun removeBatchItem(id: String) {
        _batchState.update { state ->
            state.copy(items = state.items.filterNot { it.id == id })
        }
    }

    fun updateBatchPrefix(prefix: String) {
        _batchState.update { it.copy(seriesPrefix = prefix) }
    }

    fun executeBatchRendering() {
        viewModelScope.launch {
            _batchState.update { it.copy(isProcessing = true, processedCount = 0, completionMessage = null) }
            val currentStudio = _studioState.value
            val items = _batchState.value.items
            var successCount = 0

            for ((index, item) in items.withIndex()) {
                try {
                    // Create tailored overlays for this batch item
                    val batchOverlays = currentStudio.textOverlays.map { overlay ->
                        if (overlay.id == currentStudio.selectedTextOverlayId || overlay.text.contains("EP", ignoreCase = true)) {
                            overlay.copy(text = "${_batchState.value.seriesPrefix}${item.episodeNumber}: ${item.title}")
                        } else {
                            overlay
                        }
                    }

                    val bitmap = BitmapRenderer.renderThumbnail(
                        context = getApplication(),
                        aspectRatio = currentStudio.aspectRatio,
                        resolution = currentStudio.selectedResolution,
                        background = currentStudio.backgroundConfig,
                        textOverlays = batchOverlays,
                        stickerOverlays = currentStudio.stickerOverlays,
                        faceOverlay = currentStudio.faceOverlay,
                        videoEffect = currentStudio.videoEffect
                    )

                    BitmapRenderer.saveBitmapToGallery(
                        context = getApplication(),
                        bitmap = bitmap,
                        titlePrefix = "Batch_Ep${item.episodeNumber}"
                    )
                    successCount++
                    _batchState.update { it.copy(processedCount = index + 1) }
                } catch (e: Exception) {
                    Log.e(TAG, "Batch item ${item.episodeNumber} failed", e)
                }
            }

            _batchState.update {
                it.copy(
                    isProcessing = false,
                    completionMessage = "Successfully exported $successCount thumbnails in high resolution to Pictures/ThumbCraft!"
                )
            }
        }
    }
}
