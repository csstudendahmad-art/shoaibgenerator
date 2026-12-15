package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.FlipToBack
import androidx.compose.material.icons.filled.FlipToFront
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.SmartButton
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch
import com.example.model.FaceExpressionType
import com.example.model.VideoPresetType
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.AspectRatioType
import com.example.model.BgMode
import com.example.model.ExportResolution
import com.example.model.FontStyleType
import com.example.model.StickerOverlay
import com.example.model.StickerType
import com.example.model.TextOverlay
import com.example.model.ThumbnailLanguage
import com.example.util.BitmapRenderer
import com.example.viewmodel.AiTaskState
import com.example.viewmodel.MainViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioScreen(
    viewModel: MainViewModel,
    onNavigateToSeo: () -> Unit = {}
) {
    val state by viewModel.studioState.collectAsState()
    val customGenState by viewModel.customGenState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Text, 1: Face, 2: B-Roll & Stickers, 3: Video FX, 4: Background
    var showExportDialog by remember { mutableStateOf(false) }
    var showCustomGeneratorDialog by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                viewModel.setBackgroundImage(uri)
            }
        }
    )

    val facePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                viewModel.setOwnFacePhoto(uri)
                selectedTab = 1 // Switch to Face tab immediately
            }
        }
    )

    val brollPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                viewModel.addCustomBrollSticker(uri, "B-Roll Cutout")
                selectedTab = 2 // Switch to B-Roll / Stickers tab
            }
        }
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
                .padding(bottom = 96.dp)
        ) {
            // Top Studio Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Thumbnail Studio",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = state.aspectRatio.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showExportDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("export_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export High-Res", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Aspect Ratio Selector Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AspectRatioType.entries.forEach { ratio ->
                    FilterChip(
                        selected = state.aspectRatio == ratio,
                        onClick = { viewModel.setAspectRatio(ratio) },
                        label = { Text(ratio.title) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.AspectRatio,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- Interactive Thumbnail Canvas Box ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                ThumbnailInteractiveCanvas(
                    state = state,
                    onSelectText = { viewModel.selectTextOverlay(it) },
                    onDragText = { id, x, y -> viewModel.updateTextPosition(id, x, y) },
                    onSelectSticker = { viewModel.selectSticker(it) },
                    onDragSticker = { id, x, y -> viewModel.updateStickerPosition(id, x, y) },
                    onDragFace = { x, y -> viewModel.updateFacePosition(x, y) }
                )
            }

            // Quick Scroll Helper Chip under Canvas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                AssistChip(
                    onClick = {
                        coroutineScope.launch { scrollState.animateScrollTo(680) }
                    },
                    leadingIcon = {
                        Icon(Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    },
                    label = { Text("Scroll Down to Editing Tools ↓", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                )
            }

            // Quick Actions Row (Custom Gen / 中文, Face Photo, B-Roll PNGs, Pick image, SEO shortcut)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        viewModel.resetCustomGenState()
                        showCustomGeneratorDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("open_custom_generator_btn")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Custom Gen / 中文", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        facePickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("upload_face_btn")
                ) {
                    Icon(Icons.Default.Face, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Black)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Face Photo", color = Color.Black, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        brollPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("upload_broll_btn")
                ) {
                    Icon(Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Black)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add B-Roll / PNG", color = Color.Black, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (state.backgroundConfig.imageUri != null) "Change Bg" else "Upload Bg")
                }

                AssistChip(
                    onClick = onNavigateToSeo,
                    label = { Text("AI SEO & Titles") },
                    leadingIcon = {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }

            // Tabs: Text Layers, Face Expression, B-Roll & Stickers, Video Presets & FX, Background
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                edgePadding = 16.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Text (${state.textOverlays.size})") },
                    icon = { Icon(Icons.Default.FormatSize, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Face (${state.faceOverlay?.expression?.emoji ?: "😱"})") },
                    icon = { Icon(Icons.Default.Face, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("B-Roll & PNGs (${state.stickerOverlays.size})") },
                    icon = { Icon(Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("Video FX & Grade") },
                    icon = { Icon(Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    text = { Text("Background") },
                    icon = { Icon(Icons.Default.FormatColorFill, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            // Tab Content Panels
            Box(modifier = Modifier.padding(16.dp)) {
                when (selectedTab) {
                    0 -> TextOverlayControlPanel(viewModel = viewModel, state = state)
                    1 -> FacePhotoControlPanel(
                        viewModel = viewModel,
                        state = state,
                        onPickFace = {
                            facePickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                    2 -> StickersControlPanel(
                        viewModel = viewModel,
                        state = state,
                        onPickBroll = {
                            brollPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                    3 -> VideoPresetsAndFxPanel(viewModel = viewModel, state = state)
                    4 -> BackgroundControlPanel(viewModel = viewModel, state = state, onPickImage = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    })
                }
            }
        }

        // Floating Quick Scroll FAB (Jump down to tools / Jump up to canvas)
        FloatingActionButton(
            onClick = {
                coroutineScope.launch {
                    if (scrollState.value < 350) {
                        scrollState.animateScrollTo(680)
                    } else {
                        scrollState.animateScrollTo(0)
                    }
                }
            },
            containerColor = if (scrollState.value < 350) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary,
            contentColor = if (scrollState.value < 350) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 84.dp)
                .testTag("floating_scroll_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (scrollState.value < 350) {
                    Icon(Icons.Default.ArrowDownward, contentDescription = "Scroll Down", modifier = Modifier.size(18.dp))
                    Text("Tools ↓", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                } else {
                    Icon(Icons.Default.ArrowUpward, contentDescription = "Scroll Up", modifier = Modifier.size(18.dp))
                    Text("Canvas ↑", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }

    // Export High-Resolution Modal
    if (showExportDialog) {
        ExportHighResDialog(
            state = state,
            onDismiss = {
                showExportDialog = false
                viewModel.clearExportMessage()
            },
            onResolutionSelected = { viewModel.setExportResolution(it) },
            onConfirmExport = { viewModel.exportHighResThumbnail() }
        )
    }

    // Custom Thumbnail Generator Modal (Image Upload + Chinese / English + All Social Sizes)
    if (showCustomGeneratorDialog) {
        CustomThumbnailGeneratorDialog(
            currentAspectRatio = state.aspectRatio,
            currentImageUri = state.backgroundConfig.imageUri,
            genState = customGenState,
            onDismiss = { showCustomGeneratorDialog = false },
            onGenerate = { topic, lang, ratio, style, uri ->
                viewModel.generateCustomThumbnail(
                    topic = topic,
                    language = lang,
                    aspectRatio = ratio,
                    styleFocus = style,
                    uploadedImageUri = uri
                )
            }
        )
    }
}

/**
 * Interactive Thumbnail Preview Canvas
 */
@Composable
fun ThumbnailInteractiveCanvas(
    state: com.example.viewmodel.StudioUiState,
    onSelectText: (String) -> Unit,
    onDragText: (String, Float, Float) -> Unit,
    onSelectSticker: (String) -> Unit,
    onDragSticker: (String, Float, Float) -> Unit,
    onDragFace: (Float, Float) -> Unit = { _, _ -> }
) {
    val maxCanvasWidth = if (state.aspectRatio.ratio < 0.85f) 240.dp else 540.dp
    Card(
        modifier = Modifier
            .widthIn(max = maxCanvasWidth)
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Black),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(Color(0xFF3B0764), Color(0xFF0F172A))))
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(state.aspectRatio.ratio)
                .clip(RoundedCornerShape(16.dp))
        ) {
            val canvasWidthPx = constraints.maxWidth.toFloat()
            val canvasHeightPx = canvasWidthPx / state.aspectRatio.ratio

            // 1. Background Layer + Live Video Editing Color Grading Matrix
            val bg = state.backgroundConfig
            val fxForGrade = state.videoEffect
            val liveColorFilter = remember(bg, fxForGrade) {
                val androidMatrix = BitmapRenderer.buildPresetColorMatrix(
                    preset = fxForGrade.preset,
                    contrastMultiplier = bg.contrastMultiplier * fxForGrade.customContrastBoost,
                    brightnessMultiplier = bg.brightnessMultiplier,
                    saturationMultiplier = bg.saturationMultiplier * fxForGrade.customSaturationBoost,
                    clarityEnhance = fxForGrade.clarityEnhance,
                    hdrToneMapping = fxForGrade.hdrToneMapping,
                    colorTemperature = fxForGrade.colorTemperature,
                    exposureBoost = fxForGrade.exposureBoost
                )
                ColorFilter.colorMatrix(ColorMatrix(androidMatrix.array))
            }

            when (bg.mode) {
                BgMode.SOLID -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(parseComposeColor(bg.solidColorHex, Color.DarkGray))
                    )
                }
                BgMode.GRADIENT -> {
                    val start = parseComposeColor(bg.gradientStartHex, Color(0xFF4F46E5))
                    val end = parseComposeColor(bg.gradientEndHex, Color(0xFF0F172A))
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(listOf(start, end)))
                    )
                }
                BgMode.IMAGE, BgMode.AI_CUTOUT -> {
                    if (bg.imageUri != null) {
                        AsyncImage(
                            model = bg.imageUri,
                            contentDescription = "Thumbnail Background",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            colorFilter = liveColorFilter
                        )
                    } else {
                        val start = parseComposeColor(bg.gradientStartHex, Color(0xFF1E1B4B))
                        val end = parseComposeColor(bg.gradientEndHex, Color(0xFF020617))
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.linearGradient(listOf(start, end)))
                        )
                    }
                }
            }

            // Vignette shading
            if (bg.vignetteIntensity > 0.05f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = bg.vignetteIntensity)),
                                radius = canvasWidthPx * 0.7f
                            )
                        )
                )
            }

            // 2. Face / Creator Photo Overlay (Draggable on Canvas)
            val face = state.faceOverlay
            if (face != null) {
                val faceW = (canvasHeightPx * 0.88f * face.scale)
                val faceH = faceW
                val xPx = (canvasWidthPx * face.xFraction).coerceIn(0f, canvasWidthPx)
                val yPx = (canvasHeightPx * face.yFraction).coerceIn(0f, canvasHeightPx)

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (xPx - (faceW / 2f)).roundToInt(),
                                (yPx - (faceH / 2f)).roundToInt()
                            )
                        }
                        .pointerInput(face.id) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val newXFrac = ((xPx + dragAmount.x) / canvasWidthPx).coerceIn(0.1f, 0.95f)
                                val newYFrac = ((yPx + dragAmount.y) / canvasHeightPx).coerceIn(0.1f, 0.95f)
                                onDragFace(newXFrac, newYFrac)
                            }
                        }
                ) {
                    CanvasFaceBadge(face = face, faceWidthPx = faceW, faceHeightPx = faceH)
                }
            }

            // 3. Text Overlays (Draggable on Canvas)
            for (overlay in state.textOverlays) {
                val isSelected = overlay.id == state.selectedTextOverlayId
                val xPx = (canvasWidthPx * overlay.xFraction).coerceIn(0f, canvasWidthPx)
                val yPx = (canvasHeightPx * overlay.yFraction).coerceIn(0f, canvasHeightPx)

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(xPx.roundToInt(), yPx.roundToInt())
                        }
                        .pointerInput(overlay.id) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val newXFrac = ((xPx + dragAmount.x) / canvasWidthPx).coerceIn(0.05f, 0.95f)
                                val newYFrac = ((yPx + dragAmount.y) / canvasHeightPx).coerceIn(0.05f, 0.95f)
                                onDragText(overlay.id, newXFrac, newYFrac)
                            }
                        }
                        .clickable { onSelectText(overlay.id) }
                ) {
                    CanvasTextOverlayBadge(overlay = overlay, isSelected = isSelected)
                }
            }

            // 3. Stickers (Sorted by zIndex, Draggable on Canvas)
            for (sticker in state.stickerOverlays.sortedBy { it.zIndex }) {
                val isSelected = sticker.id == state.selectedStickerId
                val xPx = (canvasWidthPx * sticker.xFraction).coerceIn(0f, canvasWidthPx)
                val yPx = (canvasHeightPx * sticker.yFraction).coerceIn(0f, canvasHeightPx)

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(xPx.roundToInt(), yPx.roundToInt())
                        }
                        .pointerInput(sticker.id) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val newXFrac = ((xPx + dragAmount.x) / canvasWidthPx).coerceIn(0.05f, 0.95f)
                                val newYFrac = ((yPx + dragAmount.y) / canvasHeightPx).coerceIn(0.05f, 0.95f)
                                onDragSticker(sticker.id, newXFrac, newYFrac)
                            }
                        }
                        .clickable { onSelectSticker(sticker.id) }
                ) {
                    CanvasStickerBadge(sticker = sticker, isSelected = isSelected)
                }
            }

            // 4. Video Effects Overlay (Interactive Canvas Preview)
            val fx = state.videoEffect
            val density = androidx.compose.ui.platform.LocalDensity.current

            // 4a. 2.35:1 Cinematic Letterbox Bars
            if (fx.hasCinematicBars) {
                val barHeight = canvasHeightPx * fx.cinematicBarHeightPercent
                val barHeightDp = with(density) { barHeight.toDp() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barHeightDp)
                        .align(Alignment.TopCenter)
                        .background(Color.Black)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barHeightDp)
                        .align(Alignment.BottomCenter)
                        .background(Color.Black)
                )
            }

            // 4b. Lens Flare / Light Leak
            if (fx.hasLightLeak) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFA500).copy(alpha = 0.50f),
                                    Color(0xFFFF4500).copy(alpha = 0.22f),
                                    Color.Transparent
                                ),
                                center = androidx.compose.ui.geometry.Offset(canvasWidthPx * 0.85f, canvasHeightPx * 0.15f),
                                radius = canvasWidthPx * 0.65f
                            )
                        )
                )
            }

            // 4c. CRT Glitch Scanlines
            if (fx.hasGlitchScanlines) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = (0..24).map { if (it % 2 == 0) Color.Black.copy(alpha = 0.22f) else Color.Transparent }
                            )
                        )
                )
            }

            // 4d. VS Split Screen Divider
            if (fx.hasVsSplitScreen) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(4.dp)
                        .align(Alignment.Center)
                        .background(Color.White)
                )
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .align(Alignment.Center)
                        .background(Color(0xFFEF4444), CircleShape)
                        .border(3.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("VS", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun CanvasTextOverlayBadge(overlay: TextOverlay, isSelected: Boolean) {
    val textColor = parseComposeColor(overlay.textColorHex, Color.White)
    val bgColor = overlay.backgroundColorHex?.let { parseComposeColor(it, Color.Transparent) }
    val displayText = if (overlay.isUppercase) overlay.text.uppercase() else overlay.text

    val fontFamily = when (overlay.fontStyle) {
        FontStyleType.IMPACT_BOLD -> FontFamily.SansSerif
        FontStyleType.MODERN_SANS -> FontFamily.SansSerif
        FontStyleType.NEON_GLOW -> FontFamily.Monospace
        FontStyleType.ELEGANT_SERIF -> FontFamily.Serif
        FontStyleType.RETRO_BLOCK -> FontFamily.Monospace
    }

    Box(
        modifier = Modifier
            .rotate(overlay.rotationDegrees)
            .then(
                if (bgColor != null) {
                    Modifier
                        .background(
                            bgColor,
                            shape = RoundedCornerShape(overlay.backgroundCornerRadiusDp.dp)
                        )
                        .padding(
                            horizontal = overlay.backgroundPaddingHorizontalDp.dp,
                            vertical = overlay.backgroundPaddingVerticalDp.dp
                        )
                } else {
                    Modifier.padding(4.dp)
                }
            )
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, Color(0xFF38BDF8), RoundedCornerShape(8.dp))
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = displayText,
            color = textColor,
            fontSize = (overlay.fontSizeSp * 0.55f).sp, // Scaled for preview screen width
            fontWeight = if (overlay.isBold) FontWeight.Black else FontWeight.Normal,
            fontFamily = fontFamily,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun CanvasStickerBadge(sticker: StickerOverlay, isSelected: Boolean) {
    val primaryColor = parseComposeColor(sticker.primaryColorHex, Color(0xFFEF4444))

    Box(
        modifier = Modifier
            .rotate(sticker.rotationDegrees)
            .graphicsLayer { alpha = sticker.opacity }
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, Color(0xFF38BDF8), RoundedCornerShape(8.dp))
                } else Modifier
            )
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        when (sticker.type) {
            StickerType.CUSTOM_PNG_IMAGE, StickerType.BROLL_OVERLAY -> {
                if (sticker.customImageUri != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Transparent,
                        shadowElevation = 8.dp
                    ) {
                        AsyncImage(
                            model = sticker.customImageUri,
                            contentDescription = sticker.label ?: "B-Roll Cutout",
                            modifier = Modifier
                                .size((110 * sticker.scale).dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }
            StickerType.BADGE_HOT, StickerType.BADGE_SHOCK, StickerType.BADGE_NEW, StickerType.BADGE_LIVE -> {
                val label = sticker.customText ?: when (sticker.type) {
                    StickerType.BADGE_HOT -> "HOT!"
                    StickerType.BADGE_SHOCK -> "SHOCKING"
                    StickerType.BADGE_NEW -> "NEW"
                    StickerType.BADGE_LIVE -> "LIVE"
                    else -> "TAG"
                }
                Surface(
                    color = primaryColor,
                    shape = RoundedCornerShape(8.dp),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Text(
                        text = label,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = (11 * sticker.scale).sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            StickerType.SUBSCRIBE_BELL -> {
                Surface(
                    color = Color(0xFFEF4444),
                    shape = RoundedCornerShape(10.dp),
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = "SUBSCRIBE 🔔",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = (12 * sticker.scale).sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            StickerType.WARNING_CAUTION_TAPE -> {
                Surface(
                    color = Color(0xFFFACC15),
                    shape = RoundedCornerShape(6.dp),
                    shadowElevation = 6.dp
                ) {
                    Text(
                        text = "⚠ CAUTION // DO NOT DO THIS ⚠",
                        color = Color.Black,
                        fontWeight = FontWeight.Black,
                        fontSize = (10 * sticker.scale).sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            StickerType.VERIFIED_BADGE -> {
                Surface(
                    color = Color(0xFF0F172A),
                    shape = RoundedCornerShape(8.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF38BDF8))))
                ) {
                    Text(
                        text = "VERIFIED ✔",
                        color = Color(0xFF38BDF8),
                        fontWeight = FontWeight.Bold,
                        fontSize = (11 * sticker.scale).sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            StickerType.YOUTUBE_TIMELINE_BAR -> {
                Box(
                    modifier = Modifier
                        .width((140 * sticker.scale).dp)
                        .height((8 * sticker.scale).dp)
                        .background(Color.White.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .fillMaxHeight()
                            .background(Color.Red, RoundedCornerShape(4.dp))
                    )
                }
            }
            StickerType.ARROW_CURVED -> {
                Text("➜", fontSize = (30 * sticker.scale).sp, color = primaryColor)
            }
            StickerType.PLAY_BUTTON -> {
                Box(
                    modifier = Modifier
                        .size((36 * sticker.scale).dp)
                        .background(Color.Red, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("▶", color = Color.White, fontSize = (16 * sticker.scale).sp)
                }
            }
            StickerType.EMOJI_FIRE -> Text("🔥", fontSize = (32 * sticker.scale).sp)
            StickerType.EMOJI_SHOCK -> Text("😱", fontSize = (32 * sticker.scale).sp)
            StickerType.EMOJI_MONEY -> Text("💰", fontSize = (32 * sticker.scale).sp)
            StickerType.BADGE_RATING -> Text("⭐⭐⭐⭐⭐", fontSize = (16 * sticker.scale).sp)
            StickerType.TROPHY_GOLD -> Text("🏆 #1", fontSize = (28 * sticker.scale).sp)
            StickerType.LIGHTNING_BOLT -> Text("⚡", fontSize = (32 * sticker.scale).sp)
            StickerType.CROSS_RED -> Text("❌", fontSize = (28 * sticker.scale).sp)
            StickerType.CHECKMARK_GREEN -> Text("✅", fontSize = (28 * sticker.scale).sp)
            StickerType.THUMBS_UP -> Text("👍", fontSize = (28 * sticker.scale).sp)
        }
    }
}

/**
 * Text Overlay Controls
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TextOverlayControlPanel(
    viewModel: MainViewModel,
    state: com.example.viewmodel.StudioUiState
) {
    val selectedOverlay = state.textOverlays.find { it.id == state.selectedTextOverlayId }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Overlay Selection & Add
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Active Text Layers",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = { viewModel.addTextOverlay("VIRAL HOOK") },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Text")
            }
        }

        // Layer selection chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            state.textOverlays.forEachIndexed { index, overlay ->
                FilterChip(
                    selected = overlay.id == state.selectedTextOverlayId,
                    onClick = { viewModel.selectTextOverlay(overlay.id) },
                    label = { Text("L${index + 1}: ${overlay.text.take(12)}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        if (selectedOverlay != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Edit Text field
                    OutlinedTextField(
                        value = selectedOverlay.text,
                        onValueChange = { newText ->
                            viewModel.updateSelectedTextOverlay { it.copy(text = newText) }
                        },
                        label = { Text("Overlay Text (English / 中文)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    // Quick Chinese & Viral Preset Words
                    Text("Quick Viral Phrases (中文 / EN)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("千万别买！", "真实测评", "独家揭秘", "必看攻略", "震撼全场", "MUST WATCH", "NO WAY!").forEach { phrase ->
                            AssistChip(
                                onClick = { viewModel.updateSelectedTextOverlay { it.copy(text = phrase, isUppercase = false) } },
                                label = { Text(phrase, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }

                    // Uppercase toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Force ALL CAPS", style = MaterialTheme.typography.bodySmall)
                        Switch(
                            checked = selectedOverlay.isUppercase,
                            onCheckedChange = { checked -> viewModel.updateSelectedTextOverlay { it.copy(isUppercase = checked) } }
                        )
                    }

                    // Font Style Types
                    Text("Typography Style", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FontStyleType.entries.forEach { style ->
                            FilterChip(
                                selected = selectedOverlay.fontStyle == style,
                                onClick = { viewModel.updateSelectedTextOverlay { it.copy(fontStyle = style) } },
                                label = { Text(style.displayName) }
                            )
                        }
                    }

                    // Size Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Font Size: ${selectedOverlay.fontSizeSp.toInt()}sp", style = MaterialTheme.typography.bodyMedium)
                    }
                    Slider(
                        value = selectedOverlay.fontSizeSp,
                        onValueChange = { size -> viewModel.updateSelectedTextOverlay { it.copy(fontSizeSp = size) } },
                        valueRange = 20f..70f,
                        colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary)
                    )

                    // Color Palette Swatches (Text Color)
                    Text("Text Color", style = MaterialTheme.typography.labelMedium)
                    ColorSwatchesRow(
                        selectedHex = selectedOverlay.textColorHex,
                        onSelectHex = { hex -> viewModel.updateSelectedTextOverlay { it.copy(textColorHex = hex) } }
                    )

                    // Background Highlight Pill Color
                    Text("Background Highlight / Pill", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // "No Fill" Chip
                        FilterChip(
                            selected = selectedOverlay.backgroundColorHex == null,
                            onClick = { viewModel.updateSelectedTextOverlay { it.copy(backgroundColorHex = null) } },
                            label = { Text("No Pill") }
                        )

                        listOf("#DC2626", "#EF4444", "#FACC15", "#38BDF8", "#10B981", "#7C3AED", "#000000").forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(parseComposeColor(hex, Color.Red))
                                    .border(
                                        width = if (selectedOverlay.backgroundColorHex == hex) 3.dp else 1.dp,
                                        color = if (selectedOverlay.backgroundColorHex == hex) Color.White else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        viewModel.updateSelectedTextOverlay { it.copy(backgroundColorHex = hex) }
                                    }
                            )
                        }
                    }

                    // Rotation Angle Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tilt / Angle: ${selectedOverlay.rotationDegrees.toInt()}°", style = MaterialTheme.typography.bodyMedium)
                    }
                    Slider(
                        value = selectedOverlay.rotationDegrees,
                        onValueChange = { deg -> viewModel.updateSelectedTextOverlay { it.copy(rotationDegrees = deg) } },
                        valueRange = -30f..30f
                    )

                    // Delete Layer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { viewModel.deleteSelectedTextOverlay() },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete Layer")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ColorSwatchesRow(selectedHex: String, onSelectHex: (String) -> Unit) {
    val swatches = listOf("#FFFFFF", "#FACC15", "#F87171", "#38BDF8", "#4ADE80", "#C084FC", "#000000")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        swatches.forEach { hex ->
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(parseComposeColor(hex, Color.White))
                    .border(
                        width = if (selectedHex.equals(hex, ignoreCase = true)) 3.dp else 1.dp,
                        color = if (selectedHex.equals(hex, ignoreCase = true)) MaterialTheme.colorScheme.primary else Color.Gray,
                        shape = CircleShape
                    )
                    .clickable { onSelectHex(hex) }
            )
        }
    }
}

/**
 * Background Control Panel
 */
@Composable
fun BackgroundControlPanel(
    viewModel: MainViewModel,
    state: com.example.viewmodel.StudioUiState,
    onPickImage: () -> Unit
) {
    val bg = state.backgroundConfig

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Mode Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = bg.mode == BgMode.GRADIENT,
                onClick = { viewModel.setBackgroundMode(BgMode.GRADIENT) },
                label = { Text("Gradient") }
            )
            FilterChip(
                selected = bg.mode == BgMode.SOLID,
                onClick = { viewModel.setBackgroundMode(BgMode.SOLID) },
                label = { Text("Solid") }
            )
            FilterChip(
                selected = bg.mode == BgMode.IMAGE,
                onClick = { viewModel.setBackgroundMode(BgMode.IMAGE) },
                label = { Text("Image") }
            )
        }

        // Image picker
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (bg.imageUri != null) "Custom Image Selected" else "No Image Selected",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Select a photo from your gallery", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(
                    onClick = onPickImage,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Choose Photo")
                }
            }
        }

        // Gradient Presets
        Text("High-CTR Gradients", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        val gradientPairs = listOf(
            Pair("#3B0764", "#030712") to "Cyber Night",
            Pair("#7F1D1D", "#18181B") to "Crimson Danger",
            Pair("#0F172A", "#020617") to "Deep Slate",
            Pair("#064E3B", "#022C22") to "Emerald Wealth",
            Pair("#1E1B4B", "#0B0F19") to "Midnight Blue",
            Pair("#831843", "#18181B") to "Neon Sunset"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            gradientPairs.forEach { (pair, title) ->
                Box(
                    modifier = Modifier
                        .size(width = 110.dp, height = 65.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    parseComposeColor(pair.first, Color.Blue),
                                    parseComposeColor(pair.second, Color.Black)
                                )
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                        .clickable { viewModel.updateBackgroundColors(pair.first, pair.second) }
                        .padding(8.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Text(title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Solid Color Presets
        Text("Solid Backdrop", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        val solids = listOf("#0F172A", "#111827", "#1E1B4B", "#881337", "#14532D", "#000000", "#FFFFFF")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            solids.forEach { hex ->
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(parseComposeColor(hex, Color.Black))
                        .border(1.dp, Color.Gray, CircleShape)
                        .clickable { viewModel.updateSolidColor(hex) }
                )
            }
        }

        // Background Lighting & Vignette Sliders
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Backdrop Lighting & Vignette", fontWeight = FontWeight.Bold)
                Text("Vignette Darkness: ${(bg.vignetteIntensity * 100).toInt()}%", fontSize = 13.sp)
                Slider(
                    value = bg.vignetteIntensity,
                    onValueChange = { viewModel.updateVignette(it) },
                    valueRange = 0f..0.9f
                )
                Text("Image Brightness: ${(bg.brightnessMultiplier * 100).toInt()}%", fontSize = 13.sp)
                Slider(
                    value = bg.brightnessMultiplier,
                    onValueChange = { viewModel.updateBrightness(it) },
                    valueRange = 0.5f..1.5f
                )
                Text("Image Contrast: ${(bg.contrastMultiplier * 100).toInt()}%", fontSize = 13.sp)
                Slider(
                    value = bg.contrastMultiplier,
                    onValueChange = { viewModel.updateContrast(it) },
                    valueRange = 0.6f..1.6f
                )
            }
        }
    }
}

/**
 * B-Roll Overlays & PNG Stickers Layer Stacker Panel
 */
@Composable
fun StickersControlPanel(
    viewModel: MainViewModel,
    state: com.example.viewmodel.StudioUiState,
    onPickBroll: () -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("B-Roll & PNG Stickers Stacker", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        // Upload Custom PNG / B-roll Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Custom B-Roll Images & Transparent PNGs", fontWeight = FontWeight.Bold)
                Text(
                    "Import your own PNG cutouts, product images, meme graphics, or B-roll frames to stack on the thumbnail.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onPickBroll,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Icon(Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Black)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Upload B-Roll / PNG from Device", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Layer Stacker Order Controls (Active Sticker)
        val selectedSticker = state.stickerOverlays.find { it.id == state.selectedStickerId }
        if (selectedSticker != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Layer Controls: ${selectedSticker.label ?: selectedSticker.type.name}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = { viewModel.deleteSelectedSticker() }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }

                    // Bring to front / Send to back / Duplicate
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.bringStickerToFront(selectedSticker.id) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.FlipToFront, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("To Front", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = { viewModel.sendStickerToBack(selectedSticker.id) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.FlipToBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("To Back", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = { viewModel.duplicateSelectedSticker() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Duplicate", fontSize = 11.sp)
                        }
                    }

                    // Opacity Slider
                    Text("Opacity: ${(selectedSticker.opacity * 100).toInt()}%", fontSize = 13.sp)
                    Slider(
                        value = selectedSticker.opacity,
                        onValueChange = { viewModel.updateStickerOpacity(selectedSticker.id, it) },
                        valueRange = 0.1f..1.0f
                    )

                    // Size / Scale Slider
                    Text("Size: ${(selectedSticker.scale * 100).toInt()}%", fontSize = 13.sp)
                    Slider(
                        value = selectedSticker.scale,
                        onValueChange = { viewModel.updateStickerScale(selectedSticker.id, it) },
                        valueRange = 0.3f..2.5f
                    )

                    // Rotation Slider
                    Text("Rotation: ${selectedSticker.rotationDegrees.toInt()}°", fontSize = 13.sp)
                    Slider(
                        value = selectedSticker.rotationDegrees,
                        onValueChange = { viewModel.updateStickerRotation(selectedSticker.id, it) },
                        valueRange = -180f..180f
                    )
                }
            }
        }

        // Creator Callout Badges Catalog
        Text("Viral YouTube Callout Badges", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                StickerType.BADGE_HOT to "🔥 HOT! Badge",
                StickerType.BADGE_SHOCK to "😱 SHOCKING",
                StickerType.BADGE_NEW to "✨ NEW Pill",
                StickerType.BADGE_LIVE to "🔴 LIVE Broadcast",
                StickerType.SUBSCRIBE_BELL to "🔔 SUBSCRIBE",
                StickerType.WARNING_CAUTION_TAPE to "⚠ CAUTION TAPE",
                StickerType.VERIFIED_BADGE to "✔ VERIFIED",
                StickerType.YOUTUBE_TIMELINE_BAR to "⏱ Timeline Bar",
                StickerType.TROPHY_GOLD to "🏆 #1 Winner",
                StickerType.LIGHTNING_BOLT to "⚡ Lightning",
                StickerType.CROSS_RED to "❌ Red Cross",
                StickerType.CHECKMARK_GREEN to "✅ Green Check",
                StickerType.THUMBS_UP to "👍 Thumbs Up",
                StickerType.ARROW_CURVED to "➜ Curved Arrow",
                StickerType.PLAY_BUTTON to "▶ Play Button",
                StickerType.BADGE_RATING to "⭐⭐⭐⭐⭐"
            ).forEach { (type, label) ->
                AssistChip(
                    onClick = { viewModel.addSticker(type) },
                    label = { Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }
    }
}

/**
 * Video Presets & Color Grading FX Panel
 */
@Composable
fun VideoPresetsAndFxPanel(
    viewModel: MainViewModel,
    state: com.example.viewmodel.StudioUiState
) {
    val fx = state.videoEffect

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Video Presets & Cinematic FX", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        // 1. Cinematic LUT Presets Carousel
        Text("Cinematic Color Grading LUTs", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VideoPresetType.entries.forEach { preset ->
                val isSelected = fx.preset == preset
                Card(
                    modifier = Modifier
                        .size(width = 145.dp, height = 95.dp)
                        .clickable { viewModel.setVideoPreset(preset) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = if (isSelected) {
                        CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)))
                    } else CardDefaults.outlinedCardBorder(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(preset.displayName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        Text(preset.description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                    }
                }
            }
        }

        // 2. Video Quality Enhancement
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Video Quality Enhancer", fontWeight = FontWeight.Bold)

                // Clarity Enhance
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Crisp Clarity / Sharpness Boost: ${(fx.clarityEnhance * 100).toInt()}%", fontSize = 13.sp)
                }
                Slider(
                    value = fx.clarityEnhance,
                    onValueChange = { viewModel.setClarityEnhance(it) },
                    valueRange = 0.5f..2.0f
                )

                // HDR Tone Mapping Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("HDR Dynamic Range Tone Mapping", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Lift shadows & boost highlight dynamic range", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = fx.hdrToneMapping,
                        onCheckedChange = { viewModel.toggleHdrToneMapping() }
                    )
                }
            }
        }

        // 3. Video Editing FX
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Video Overlay Special Effects", fontWeight = FontWeight.Bold)

                // 2.35:1 Cinematic Letterbox Bars
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("2.35:1 Anamorphic Letterbox Bars", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Top & bottom cinematic widescreen black bands", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = fx.hasCinematicBars,
                        onCheckedChange = { viewModel.toggleCinematicBars() }
                    )
                }

                // Lens Flare / Light Leak
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Lens Flare / Warm Light Leak", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Warm golden anamorphic glare in corner", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = fx.hasLightLeak,
                        onCheckedChange = { viewModel.toggleLightLeak() }
                    )
                }

                // Glitch & CRT Scanlines
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("CRT Glitch / Analog Scanlines", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("90s monitor retro scanline texture", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = fx.hasGlitchScanlines,
                        onCheckedChange = { viewModel.toggleGlitchScanlines() }
                    )
                }

                // VS Split Screen
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("VS / Split Screen Comparison", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Side-by-side battle line with central VS badge", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = fx.hasVsSplitScreen,
                        onCheckedChange = { viewModel.toggleVsSplitScreen() }
                    )
                }
            }
        }

        // 4. Custom Color Grade & Tuning
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Custom Color Temperature & Grading", fontWeight = FontWeight.Bold)

                // Color Temperature
                val tempLabel = if (fx.colorTemperature > 0) "+${(fx.colorTemperature * 100).toInt()}% Warm Amber" else if (fx.colorTemperature < 0) "${(fx.colorTemperature * 100).toInt()}% Cool Blue" else "Neutral"
                Text("Color Temperature: $tempLabel", fontSize = 13.sp)
                Slider(
                    value = fx.colorTemperature,
                    onValueChange = { viewModel.updateColorTemperature(it) },
                    valueRange = -1.0f..1.0f
                )

                // Exposure Boost
                Text("Exposure Boost: ${(fx.exposureBoost * 100).toInt()}%", fontSize = 13.sp)
                Slider(
                    value = fx.exposureBoost,
                    onValueChange = { viewModel.updateExposureBoost(it) },
                    valueRange = -1.0f..1.0f
                )

                // Saturation Boost
                Text("Saturation Boost: ${(fx.customSaturationBoost * 100).toInt()}%", fontSize = 13.sp)
                Slider(
                    value = fx.customSaturationBoost,
                    onValueChange = { viewModel.updateCustomPreset(it, fx.customContrastBoost) },
                    valueRange = 0.5f..2.0f
                )

                // Contrast Boost
                Text("Contrast Boost: ${(fx.customContrastBoost * 100).toInt()}%", fontSize = 13.sp)
                Slider(
                    value = fx.customContrastBoost,
                    onValueChange = { viewModel.updateCustomPreset(fx.customSaturationBoost, it) },
                    valueRange = 0.7f..1.8f
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { viewModel.resetVideoEffects() }) {
                        Text("Reset All Effects & Presets", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

/**
 * Export Modal
 */
@Composable
fun ExportHighResDialog(
    state: com.example.viewmodel.StudioUiState,
    onDismiss: () -> Unit,
    onResolutionSelected: (ExportResolution) -> Unit,
    onConfirmExport: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Export High-Resolution Thumbnail", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Choose rendering resolution to save directly to your device Gallery (Pictures/ThumbCraft):",
                    style = MaterialTheme.typography.bodyMedium
                )

                ExportResolution.entries.forEach { res ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onResolutionSelected(res) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (state.selectedResolution == res) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            } else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        border = if (state.selectedResolution == res) {
                            CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary)))
                        } else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(res.label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    when (res) {
                                        ExportResolution.RES_4K -> "Maximum crispness for 4K displays & zoom"
                                        ExportResolution.RES_1080P -> "Standard recommended YouTube resolution"
                                        ExportResolution.RES_720P -> "Fast lightweight export"
                                    },
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (state.selectedResolution == res) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                if (state.exportMessage != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.exportMessage,
                            modifier = Modifier.padding(10.dp),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                if (state.isExporting) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmExport,
                enabled = !state.isExporting,
                modifier = Modifier.testTag("confirm_export_btn")
            ) {
                Text(if (state.isExporting) "Rendering..." else "Save to Gallery")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

fun parseComposeColor(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        fallback
    }
}

@Composable
fun CanvasFaceBadge(
    face: com.example.model.FaceOverlay,
    faceWidthPx: Float,
    faceHeightPx: Float
) {
    val outlineColor = parseComposeColor(face.outlineColorHex, Color.White)
    val auraColor = parseComposeColor(face.moodAuraColorHex.ifBlank { face.expression.auraColorHex }, Color(0xFFF43F5E))
    val density = androidx.compose.ui.platform.LocalDensity.current
    val faceWdp = with(density) { faceWidthPx.toDp() }
    val faceHdp = with(density) { faceHeightPx.toDp() }

    Box(
        modifier = Modifier
            .size(faceWdp, faceHdp)
            .rotate(face.rotationDegrees)
            .then(
                if (face.hasWhiteOutline) {
                    Modifier
                        .border(
                            width = face.outlineWidthDp.dp,
                            color = outlineColor,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .shadow(16.dp, RoundedCornerShape(20.dp), spotColor = auraColor)
                } else Modifier
            )
            .clip(RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        val imageModel: Any? = face.imageUri ?: face.sampleDrawableRes ?: face.expression.sampleDrawableRes
        if (imageModel != null) {
            AsyncImage(
                model = imageModel,
                contentDescription = "Creator Face - ${face.expression.title}",
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (face.isFlippedHorizontally) {
                            Modifier.graphicsLayer { scaleX = -1f }
                        } else Modifier
                    ),
                contentScale = ContentScale.Crop
            )
        }

        // Expression Pill Overlay on Top Corner
        Surface(
            color = Color.Black.copy(alpha = 0.75f),
            shape = RoundedCornerShape(6.dp),
            border = CardDefaults.outlinedCardBorder(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
        ) {
            Text(
                text = "${face.expression.emoji} ${face.expression.title.split("/").first().trim()}",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun FacePhotoControlPanel(
    viewModel: MainViewModel,
    state: com.example.viewmodel.StudioUiState,
    onPickFace: () -> Unit
) {
    val face = state.faceOverlay

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "Your Face & Thumbnail Expression",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // 1. Auto-Match Expression to Thumbnail Topic Button
        Button(
            onClick = {
                val contextHint = (state.textOverlays.joinToString(" ") { it.text } + " " + state.aspectRatio.title).trim()
                viewModel.autoMatchExpressionToThumbnail(contextHint)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Black)
            Spacer(modifier = Modifier.width(8.dp))
            Text("✨ Auto-Match Expression to Thumbnail Vibe", color = Color.Black, fontWeight = FontWeight.Bold)
        }

        // 2. Expression Mood Selector Carousel
        Text("Facial Expression Moods", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FaceExpressionType.entries.forEach { expr ->
                val isCurrent = face?.expression == expr
                FilterChip(
                    selected = isCurrent,
                    onClick = { viewModel.setFaceExpression(expr) },
                    label = { Text("${expr.emoji} ${expr.title}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = parseComposeColor(expr.auraColorHex, MaterialTheme.colorScheme.primary).copy(alpha = 0.25f),
                        selectedLabelColor = parseComposeColor(expr.recommendedOutlineHex, Color.White)
                    )
                )
            }
        }

        // 3. Upload Face Photo Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (face?.imageUri != null) "✓ Your Custom Face Photo Active" else "Upload Your Own Photo",
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Upload a selfie, headshot, or reaction expression. ThumbCraft automatically applies the expression rim aura and high-contrast cutouts.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onPickFace,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (face?.imageUri != null) "Change Photo" else "Upload From Device")
                }
            }
        }

        // 4. Realistic Creator Reaction Presets Grid
        Text("Or Choose Creator Face Reaction Assets", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(
                Triple("😱 Shocked", com.example.R.drawable.ic_creator_shocked, FaceExpressionType.SHOCKED),
                Triple("🤩 Ecstatic Hype", com.example.R.drawable.ic_creator_excited, FaceExpressionType.HYPE_EXCITED),
                Triple("🤔 Deep Mystery", com.example.R.drawable.ic_creator_thinking, FaceExpressionType.THINKING_MYSTERY),
                Triple("👉 Urgent Point", com.example.R.drawable.ic_creator_pointing, FaceExpressionType.POINTING_WARNING)
            ).forEach { (label, drawableRes, expr) ->
                val isSelected = face?.sampleDrawableRes == drawableRes
                Card(
                    modifier = Modifier
                        .size(width = 130.dp, height = 110.dp)
                        .clickable {
                            viewModel.setSampleFacePhoto(drawableRes)
                            viewModel.setFaceExpression(expr)
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    border = if (isSelected) {
                        CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)))
                    } else CardDefaults.outlinedCardBorder(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(expr.emoji, fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                }
            }
        }

        if (face != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Face Styling & Cutout Outline", fontWeight = FontWeight.Bold)

                    // Mirror / Flip button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mirror / Flip Direction", style = MaterialTheme.typography.bodyMedium)
                        Button(
                            onClick = { viewModel.toggleFaceFlip() },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Flip, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (face.isFlippedHorizontally) "Flipped (Left)" else "Normal (Right)")
                        }
                    }

                    // White sticker outline toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Sticker Glow / Cutout Outline", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Classic creator high-contrast rim border", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        FilterChip(
                            selected = face.hasWhiteOutline,
                            onClick = { viewModel.toggleFaceOutline(!face.hasWhiteOutline, face.outlineColorHex) },
                            label = { Text(if (face.hasWhiteOutline) "Enabled" else "Off") }
                        )
                    }

                    if (face.hasWhiteOutline) {
                        Text("Outline Color", style = MaterialTheme.typography.labelSmall)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("#FFFFFF", "#38BDF8", "#FACC15", "#F43F5E", "#A855F7", "#10B981", "#22C55E").forEach { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(parseComposeColor(hex, Color.White))
                                        .border(
                                            width = if (face.outlineColorHex == hex) 3.dp else 1.dp,
                                            color = if (face.outlineColorHex == hex) MaterialTheme.colorScheme.primary else Color.Gray,
                                            shape = CircleShape
                                        )
                                        .clickable { viewModel.toggleFaceOutline(true, hex) }
                                )
                            }
                        }
                    }

                    // Scale Slider
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Face Size: ${(face.scale * 100).toInt()}%", fontSize = 13.sp)
                    }
                    Slider(
                        value = face.scale,
                        onValueChange = { viewModel.updateFaceScale(it) },
                        valueRange = 0.6f..1.5f
                    )

                    // Remove button
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(
                            onClick = { viewModel.removeFacePhoto() },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Remove Face Layer")
                        }
                    }
                }
            }
        }
    }
}

/**
 * Custom Thumbnail Generator Modal (Supports Image Upload + Simplified/Traditional Chinese + All Social Sizes)
 */
@Composable
fun CustomThumbnailGeneratorDialog(
    currentAspectRatio: AspectRatioType,
    currentImageUri: Uri?,
    genState: AiTaskState<com.example.model.CustomGeneratedThumbnailData>,
    onDismiss: () -> Unit,
    onGenerate: (String, ThumbnailLanguage, AspectRatioType, String, Uri?) -> Unit
) {
    var topicInput by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf(ThumbnailLanguage.CHINESE_SIMPLIFIED) }
    var selectedRatio by remember { mutableStateOf(currentAspectRatio) }
    var selectedStyle by remember { mutableStateOf("Viral High-CTR") }
    var uploadedImageUri by remember { mutableStateOf(currentImageUri) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) uploadedImageUri = uri
        }
    )

    val styles = listOf("Viral High-CTR", "Tech Review", "Lifestyle Vlog", "Breaking News", "Gaming / Neon")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Custom Thumbnail Generator", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Upload Image
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (uploadedImageUri != null) "✓ Photo Ready" else "Upload Your Photo",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Optional: AI reads your image to design matching copy",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = {
                                imagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("custom_gen_upload_btn")
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (uploadedImageUri != null) "Change" else "Upload", fontSize = 12.sp)
                        }
                    }
                }

                // 2. Language Selector (Chinese / Traditional / Bilingual / English)
                Text("Output Language", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThumbnailLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = selectedLanguage == lang,
                            onClick = { selectedLanguage = lang },
                            label = { Text(lang.label, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("lang_chip_${lang.name}")
                        )
                    }
                }

                // 3. Social Media Platform Size Selector
                Text("Social Media Size (FB / YouTube / TikTok & More)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AspectRatioType.entries.forEach { ratio ->
                        FilterChip(
                            selected = selectedRatio == ratio,
                            onClick = { selectedRatio = ratio },
                            label = { Text(ratio.title, fontSize = 11.sp) }
                        )
                    }
                }

                // 4. Topic / Prompt
                OutlinedTextField(
                    value = topicInput,
                    onValueChange = { topicInput = it },
                    label = { Text("Topic / Prompt (e.g. 2026 手机对比 or AI App)") },
                    placeholder = { Text("Describe your video or leave blank to use photo...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_gen_topic_input"),
                    maxLines = 3
                )

                // 5. Style Focus
                Text("Visual Style", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    styles.forEach { style ->
                        FilterChip(
                            selected = selectedStyle == style,
                            onClick = { selectedStyle = style },
                            label = { Text(style, fontSize = 11.sp) }
                        )
                    }
                }

                when (genState) {
                    is AiTaskState.Loading -> {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Designing ${selectedLanguage.label} thumbnail...", fontSize = 12.sp)
                        }
                    }
                    is AiTaskState.Error -> {
                        Text(
                            text = genState.message,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }
                    is AiTaskState.Success -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("✓ Applied to Studio Canvas!", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Headline: ${genState.data.headline}", fontSize = 12.sp)
                                Text("Subtitle: ${genState.data.subtitle}", fontSize = 12.sp)
                            }
                        }
                    }
                    is AiTaskState.Idle -> {}
                }
            }
        },
        confirmButton = {
            if (genState is AiTaskState.Success) {
                Button(onClick = onDismiss) {
                    Text("Edit on Canvas")
                }
            } else {
                Button(
                    onClick = {
                        onGenerate(topicInput, selectedLanguage, selectedRatio, selectedStyle, uploadedImageUri)
                    },
                    enabled = genState !is AiTaskState.Loading && (topicInput.isNotBlank() || uploadedImageUri != null),
                    modifier = Modifier.testTag("confirm_custom_gen_btn")
                ) {
                    Text("Generate")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
