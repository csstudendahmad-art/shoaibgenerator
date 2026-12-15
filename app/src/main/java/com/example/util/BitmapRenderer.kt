package com.example.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.model.AspectRatioType
import com.example.model.BackgroundConfig
import com.example.model.BgMode
import com.example.model.ExportResolution
import com.example.model.FontStyleType
import com.example.model.StickerOverlay
import com.example.model.StickerType
import com.example.model.TextOverlay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object BitmapRenderer {

    suspend fun renderThumbnail(
        context: Context,
        aspectRatio: AspectRatioType,
        resolution: ExportResolution,
        background: BackgroundConfig,
        textOverlays: List<TextOverlay>,
        stickerOverlays: List<StickerOverlay>,
        faceOverlay: com.example.model.FaceOverlay? = null,
        videoEffect: com.example.model.VideoEffectConfig = com.example.model.VideoEffectConfig()
    ): Bitmap = withContext(Dispatchers.Default) {
        // Calculate canvas dimensions based on aspect ratio and resolution
        val targetWidth: Int
        val targetHeight: Int

        when (aspectRatio) {
            AspectRatioType.YOUTUBE_16_9 -> {
                targetWidth = resolution.baseWidth
                targetHeight = resolution.baseHeight
            }
            AspectRatioType.SHORTS_9_16 -> {
                targetWidth = resolution.baseHeight // e.g. 1080
                targetHeight = resolution.baseWidth // e.g. 1920
            }
            AspectRatioType.SQUARE_1_1 -> {
                targetWidth = resolution.baseHeight
                targetHeight = resolution.baseHeight
            }
            AspectRatioType.CLASSIC_4_3 -> {
                targetHeight = resolution.baseHeight
                targetWidth = (resolution.baseHeight * (4f / 3f)).toInt()
            }
            else -> {
                if (aspectRatio.ratio >= 1f) {
                    targetWidth = resolution.baseWidth
                    targetHeight = kotlin.math.round(targetWidth / aspectRatio.ratio).toInt().coerceAtLeast(1)
                } else {
                    targetHeight = resolution.baseWidth
                    targetWidth = kotlin.math.round(targetHeight * aspectRatio.ratio).toInt().coerceAtLeast(1)
                }
            }
        }

        val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Draw Background with Video Editing Preset Color Grade
        drawBackground(context, canvas, targetWidth, targetHeight, background, videoEffect)

        // 2. Draw Face / Creator Photo Overlay (Between background and text)
        if (faceOverlay != null) {
            drawFaceOverlay(context, canvas, targetWidth, targetHeight, faceOverlay)
        }

        // 3. Draw Text Overlays
        for (overlay in textOverlays) {
            drawTextOverlay(canvas, targetWidth, targetHeight, overlay)
        }

        // 4. Draw Stickers (sorted by layer zIndex)
        for (sticker in stickerOverlays.sortedBy { it.zIndex }) {
            drawStickerOverlay(context, canvas, targetWidth, targetHeight, sticker)
        }

        // 5. Draw Video Editing Special Effects (Cinematic bars, Light leak, Scanlines, VS Divider)
        drawVideoEffects(canvas, targetWidth, targetHeight, videoEffect)

        bitmap
    }

    private fun drawBackground(
        context: Context,
        canvas: Canvas,
        width: Int,
        height: Int,
        config: BackgroundConfig,
        videoEffect: com.example.model.VideoEffectConfig = com.example.model.VideoEffectConfig()
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        when (config.mode) {
            BgMode.SOLID -> {
                paint.color = parseHexColor(config.solidColorHex, Color.DKGRAY)
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
            }
            BgMode.GRADIENT -> {
                val startColor = parseHexColor(config.gradientStartHex, Color.BLUE)
                val endColor = parseHexColor(config.gradientEndHex, Color.BLACK)
                paint.shader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    startColor, endColor, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
            }
            BgMode.IMAGE, BgMode.AI_CUTOUT -> {
                var loadedBitmap: Bitmap? = null
                if (config.imageUri != null) {
                    try {
                        context.contentResolver.openInputStream(config.imageUri)?.use { stream ->
                            loadedBitmap = BitmapFactory.decodeStream(stream)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                if (loadedBitmap != null) {
                    val colorMatrix = buildPresetColorMatrix(
                        preset = videoEffect.preset,
                        contrastMultiplier = config.contrastMultiplier * videoEffect.customContrastBoost,
                        brightnessMultiplier = config.brightnessMultiplier,
                        saturationMultiplier = config.saturationMultiplier * videoEffect.customSaturationBoost,
                        clarityEnhance = videoEffect.clarityEnhance,
                        hdrToneMapping = videoEffect.hdrToneMapping,
                        colorTemperature = videoEffect.colorTemperature,
                        exposureBoost = videoEffect.exposureBoost
                    )
                    paint.colorFilter = ColorMatrixColorFilter(colorMatrix)

                    // Scale & Center Crop
                    val srcRect = Rect(0, 0, loadedBitmap!!.width, loadedBitmap!!.height)
                    val srcAspect = loadedBitmap!!.width.toFloat() / loadedBitmap!!.height.toFloat()
                    val targetAspect = width.toFloat() / height.toFloat()

                    val destRect = if (srcAspect > targetAspect) {
                        // Image is wider
                        val renderWidth = (height * srcAspect).toInt()
                        val leftOffset = (width - renderWidth) / 2
                        Rect(leftOffset, 0, leftOffset + renderWidth, height)
                    } else {
                        // Image is taller
                        val renderHeight = (width / srcAspect).toInt()
                        val topOffset = (height - renderHeight) / 2
                        Rect(0, topOffset, width, topOffset + renderHeight)
                    }
                    canvas.drawBitmap(loadedBitmap!!, srcRect, destRect, paint)
                } else {
                    // Fallback gradient if no image selected yet
                    val startColor = parseHexColor(config.gradientStartHex, Color.DKGRAY)
                    val endColor = parseHexColor(config.gradientEndHex, Color.BLACK)
                    paint.shader = LinearGradient(
                        0f, 0f, width.toFloat(), height.toFloat(),
                        startColor, endColor, Shader.TileMode.CLAMP
                    )
                    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
                }
            }
        }

        // Vignette Overlay
        if (config.vignetteIntensity > 0.05f) {
            val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val alpha = (config.vignetteIntensity * 200).toInt().coerceIn(0, 255)
            val gradient = android.graphics.RadialGradient(
                width / 2f, height / 2f,
                kotlin.math.max(width, height) / 1.5f,
                Color.TRANSPARENT,
                Color.argb(alpha, 0, 0, 0),
                Shader.TileMode.CLAMP
            )
            vignettePaint.shader = gradient
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), vignettePaint)
        }
    }

    private fun drawTextOverlay(
        canvas: Canvas,
        canvasWidth: Int,
        canvasHeight: Int,
        overlay: TextOverlay
    ) {
        val scaleFactor = canvasWidth / 1000f // Scaling factor relative to 1000px preview
        val rawText = if (overlay.isUppercase) overlay.text.uppercase() else overlay.text
        val lines = rawText.split("\n").filter { it.isNotEmpty() }.ifEmpty { listOf(rawText) }

        val typeface = when (overlay.fontStyle) {
            FontStyleType.IMPACT_BOLD -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            FontStyleType.MODERN_SANS -> Typeface.create(Typeface.SANS_SERIF, if (overlay.isBold) Typeface.BOLD else Typeface.NORMAL)
            FontStyleType.NEON_GLOW -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            FontStyleType.ELEGANT_SERIF -> Typeface.create(Typeface.SERIF, if (overlay.isBold) Typeface.BOLD_ITALIC else Typeface.ITALIC)
            FontStyleType.RETRO_BLOCK -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        var fontSizePx = overlay.fontSizeSp * scaleFactor * 1.8f
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = fontSizePx
            textAlign = Paint.Align.CENTER
        }

        // Clamp text width so long headlines / CJK characters stay inside canvas bounds
        val maxAllowedWidth = canvasWidth * 0.88f
        val widestLine = lines.maxOfOrNull { textPaint.measureText(it) } ?: 0f
        if (widestLine > maxAllowedWidth && widestLine > 0f) {
            fontSizePx *= (maxAllowedWidth / widestLine)
            textPaint.textSize = fontSizePx
        }

        val lineHeight = fontSizePx * 1.18f
        val maxLineWidth = lines.maxOfOrNull { textPaint.measureText(it) } ?: 0f
        val totalTextHeight = lineHeight * lines.size

        val centerX = canvasWidth * overlay.xFraction
        val centerY = canvasHeight * overlay.yFraction

        canvas.save()
        if (overlay.rotationDegrees != 0f) {
            canvas.rotate(overlay.rotationDegrees, centerX, centerY)
        }

        // Draw pill background if defined
        if (!overlay.backgroundColorHex.isNullOrBlank()) {
            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = parseHexColor(overlay.backgroundColorHex, Color.TRANSPARENT)
                style = Paint.Style.FILL
            }
            val padH = overlay.backgroundPaddingHorizontalDp * scaleFactor * 2.2f
            val padV = overlay.backgroundPaddingVerticalDp * scaleFactor * 2.2f
            val cornerRadius = overlay.backgroundCornerRadiusDp * scaleFactor * 2.0f

            val pillRect = RectF(
                centerX - (maxLineWidth / 2f) - padH,
                centerY - (totalTextHeight / 2f) - padV,
                centerX + (maxLineWidth / 2f) + padH,
                centerY + (totalTextHeight / 2f) + padV
            )
            canvas.drawRoundRect(pillRect, cornerRadius, cornerRadius, pillPaint)
        }

        val fm = textPaint.fontMetrics
        val firstLineCenterY = centerY - ((lines.size - 1) * lineHeight / 2f)

        val shadowPaint = if (overlay.shadowBlurDp > 0f) {
            Paint(textPaint).apply {
                color = parseHexColor(overlay.shadowColorHex, Color.BLACK)
                style = Paint.Style.FILL
            }
        } else null
        val offX = overlay.shadowOffsetXDp * scaleFactor * 1.5f
        val offY = overlay.shadowOffsetYDp * scaleFactor * 1.5f

        val strokePaint = if (overlay.outlineWidthDp > 0f) {
            Paint(textPaint).apply {
                color = parseHexColor(overlay.outlineColorHex, Color.BLACK)
                style = Paint.Style.STROKE
                strokeWidth = overlay.outlineWidthDp * scaleFactor * 2.5f
                strokeJoin = Paint.Join.ROUND
                strokeCap = Paint.Cap.ROUND
            }
        } else null

        val fillPaint = Paint(textPaint).apply {
            color = parseHexColor(overlay.textColorHex, Color.WHITE)
            style = Paint.Style.FILL
        }

        lines.forEachIndexed { index, lineText ->
            val lineCy = firstLineCenterY + (index * lineHeight)
            val yBaseline = lineCy - ((fm.ascent + fm.descent) / 2f)
            shadowPaint?.let { canvas.drawText(lineText, centerX + offX, yBaseline + offY, it) }
            strokePaint?.let { canvas.drawText(lineText, centerX, yBaseline, it) }
            canvas.drawText(lineText, centerX, yBaseline, fillPaint)
        }

        canvas.restore()
    }

    private fun drawStickerOverlay(
        context: Context,
        canvas: Canvas,
        canvasWidth: Int,
        canvasHeight: Int,
        sticker: StickerOverlay
    ) {
        val scaleFactor = (canvasWidth / 1000f) * sticker.scale
        val cx = canvasWidth * sticker.xFraction
        val cy = canvasHeight * sticker.yFraction

        canvas.save()
        canvas.rotate(sticker.rotationDegrees, cx, cy)

        when (sticker.type) {
            StickerType.CUSTOM_PNG_IMAGE, StickerType.BROLL_OVERLAY -> {
                if (sticker.customImageUri != null) {
                    var brollBitmap: Bitmap? = null
                    try {
                        context.contentResolver.openInputStream(sticker.customImageUri)?.use { stream ->
                            brollBitmap = BitmapFactory.decodeStream(stream)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    if (brollBitmap != null) {
                        val targetW = (canvasWidth * 0.35f * sticker.scale)
                        val aspect = brollBitmap!!.width.toFloat() / brollBitmap!!.height.toFloat()
                        val targetH = targetW / aspect
                        val brollRect = RectF(
                            cx - (targetW / 2f),
                            cy - (targetH / 2f),
                            cx + (targetW / 2f),
                            cy + (targetH / 2f)
                        )
                        val brollPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            alpha = (sticker.opacity.coerceIn(0f, 1f) * 255).toInt()
                            if (sticker.opacity > 0.8f) {
                                setShadowLayer(14f * scaleFactor, 0f, 6f * scaleFactor, Color.argb(140, 0, 0, 0))
                            }
                        }
                        canvas.drawBitmap(brollBitmap!!, null, brollRect, brollPaint)
                    }
                }
            }
            StickerType.BADGE_HOT, StickerType.BADGE_SHOCK, StickerType.BADGE_NEW, StickerType.BADGE_LIVE -> {
                val badgeText = sticker.customText ?: when (sticker.type) {
                    StickerType.BADGE_HOT -> "HOT!"
                    StickerType.BADGE_SHOCK -> "SHOCKING"
                    StickerType.BADGE_NEW -> "NEW"
                    StickerType.BADGE_LIVE -> "LIVE"
                    else -> "HOT"
                }

                val tPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = 28f * scaleFactor
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                    alpha = (sticker.opacity * 255).toInt()
                }
                val textW = tPaint.measureText(badgeText)
                val padH = 20f * scaleFactor
                val padV = 10f * scaleFactor

                // Outer pill
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = parseHexColor(sticker.primaryColorHex, Color.RED)
                    style = Paint.Style.FILL
                    alpha = (sticker.opacity * 255).toInt()
                    setShadowLayer(10f * scaleFactor, 0f, 4f * scaleFactor, Color.BLACK)
                }
                val rect = RectF(
                    cx - (textW / 2) - padH,
                    cy - padV * 2,
                    cx + (textW / 2) + padH,
                    cy + padV * 2
                )
                canvas.drawRoundRect(rect, 14f * scaleFactor, 14f * scaleFactor, bgPaint)

                // White border
                val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    style = Paint.Style.STROKE
                    strokeWidth = 3f * scaleFactor
                    alpha = (sticker.opacity * 255).toInt()
                }
                canvas.drawRoundRect(rect, 14f * scaleFactor, 14f * scaleFactor, strokePaint)

                canvas.drawText(badgeText, cx, cy + (10f * scaleFactor), tPaint)
            }
            StickerType.SUBSCRIBE_BELL -> {
                val tPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = 26f * scaleFactor
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                    alpha = (sticker.opacity * 255).toInt()
                }
                val text = "SUBSCRIBE 🔔"
                val textW = tPaint.measureText(text)
                val padH = 24f * scaleFactor
                val padV = 12f * scaleFactor
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#EF4444")
                    style = Paint.Style.FILL
                    alpha = (sticker.opacity * 255).toInt()
                    setShadowLayer(14f * scaleFactor, 0f, 6f * scaleFactor, Color.BLACK)
                }
                val rect = RectF(cx - (textW / 2) - padH, cy - padV * 1.8f, cx + (textW / 2) + padH, cy + padV * 1.8f)
                canvas.drawRoundRect(rect, 16f * scaleFactor, 16f * scaleFactor, bgPaint)
                canvas.drawText(text, cx, cy + (9f * scaleFactor), tPaint)
            }
            StickerType.WARNING_CAUTION_TAPE -> {
                val tapeW = 320f * scaleFactor
                val tapeH = 46f * scaleFactor
                val rect = RectF(cx - (tapeW / 2), cy - (tapeH / 2), cx + (tapeW / 2), cy + (tapeH / 2))
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#FACC15")
                    style = Paint.Style.FILL
                    alpha = (sticker.opacity * 255).toInt()
                    setShadowLayer(12f * scaleFactor, 0f, 6f * scaleFactor, Color.BLACK)
                }
                canvas.drawRoundRect(rect, 8f * scaleFactor, 8f * scaleFactor, bgPaint)
                val tPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.BLACK
                    textSize = 21f * scaleFactor
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                    alpha = (sticker.opacity * 255).toInt()
                }
                canvas.drawText("⚠ CAUTION // DO NOT DO THIS ⚠", cx, cy + (7f * scaleFactor), tPaint)
            }
            StickerType.VERIFIED_BADGE -> {
                val badgeText = "VERIFIED ✔"
                val tPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#38BDF8")
                    textSize = 24f * scaleFactor
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                    alpha = (sticker.opacity * 255).toInt()
                }
                val textW = tPaint.measureText(badgeText)
                val padH = 18f * scaleFactor
                val padV = 9f * scaleFactor
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(230, 15, 23, 42)
                    style = Paint.Style.FILL
                    alpha = (sticker.opacity * 255).toInt()
                }
                val rect = RectF(cx - (textW / 2) - padH, cy - padV * 2, cx + (textW / 2) + padH, cy + padV * 2)
                canvas.drawRoundRect(rect, 14f * scaleFactor, 14f * scaleFactor, bgPaint)
                val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#38BDF8")
                    style = Paint.Style.STROKE
                    strokeWidth = 3f * scaleFactor
                    alpha = (sticker.opacity * 255).toInt()
                }
                canvas.drawRoundRect(rect, 14f * scaleFactor, 14f * scaleFactor, stroke)
                canvas.drawText(badgeText, cx, cy + (8f * scaleFactor), tPaint)
            }
            StickerType.YOUTUBE_TIMELINE_BAR -> {
                val barW = 320f * scaleFactor
                val barH = 12f * scaleFactor
                val rect = RectF(cx - (barW / 2), cy - (barH / 2), cx + (barW / 2), cy + (barH / 2))
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb((sticker.opacity * 180).toInt(), 255, 255, 255)
                    style = Paint.Style.FILL
                }
                canvas.drawRoundRect(rect, 6f * scaleFactor, 6f * scaleFactor, bgPaint)
                val progPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.RED
                    style = Paint.Style.FILL
                    alpha = (sticker.opacity * 255).toInt()
                }
                val progRect = RectF(rect.left, rect.top, rect.left + (barW * 0.74f), rect.bottom)
                canvas.drawRoundRect(progRect, 6f * scaleFactor, 6f * scaleFactor, progPaint)
                canvas.drawCircle(progRect.right, cy, 11f * scaleFactor, progPaint)
            }
            StickerType.ARROW_CURVED -> {
                val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = parseHexColor(sticker.primaryColorHex, Color.RED)
                    style = Paint.Style.FILL_AND_STROKE
                    strokeWidth = 6f * scaleFactor
                    strokeCap = Paint.Cap.ROUND
                    alpha = (sticker.opacity * 255).toInt()
                }
                val path = Path().apply {
                    moveTo(cx - 30f * scaleFactor, cy + 30f * scaleFactor)
                    quadTo(cx, cy, cx + 30f * scaleFactor, cy - 20f * scaleFactor)
                }
                arrowPaint.style = Paint.Style.STROKE
                canvas.drawPath(path, arrowPaint)

                val head = Path().apply {
                    moveTo(cx + 30f * scaleFactor, cy - 20f * scaleFactor)
                    lineTo(cx + 10f * scaleFactor, cy - 25f * scaleFactor)
                    lineTo(cx + 25f * scaleFactor, cy - 5f * scaleFactor)
                    close()
                }
                arrowPaint.style = Paint.Style.FILL
                canvas.drawPath(head, arrowPaint)
            }
            StickerType.PLAY_BUTTON -> {
                val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb((sticker.opacity * 230).toInt(), 220, 38, 38)
                    style = Paint.Style.FILL
                }
                val r = 40f * scaleFactor
                canvas.drawCircle(cx, cy, r, circlePaint)

                val triPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    style = Paint.Style.FILL
                    alpha = (sticker.opacity * 255).toInt()
                }
                val tri = Path().apply {
                    moveTo(cx - 12f * scaleFactor, cy - 18f * scaleFactor)
                    lineTo(cx + 18f * scaleFactor, cy)
                    lineTo(cx - 12f * scaleFactor, cy + 18f * scaleFactor)
                    close()
                }
                canvas.drawPath(tri, triPaint)
            }
            StickerType.EMOJI_FIRE -> {
                drawEmojiText(canvas, "🔥", cx, cy, 54f * scaleFactor, sticker.opacity)
            }
            StickerType.EMOJI_SHOCK -> {
                drawEmojiText(canvas, "😱", cx, cy, 54f * scaleFactor, sticker.opacity)
            }
            StickerType.EMOJI_MONEY -> {
                drawEmojiText(canvas, "💰", cx, cy, 54f * scaleFactor, sticker.opacity)
            }
            StickerType.BADGE_RATING -> {
                drawEmojiText(canvas, "⭐⭐⭐⭐⭐", cx, cy, 28f * scaleFactor, sticker.opacity)
            }
            StickerType.TROPHY_GOLD -> {
                drawEmojiText(canvas, "🏆 #1", cx, cy, 48f * scaleFactor, sticker.opacity)
            }
            StickerType.LIGHTNING_BOLT -> {
                drawEmojiText(canvas, "⚡", cx, cy, 56f * scaleFactor, sticker.opacity)
            }
            StickerType.CROSS_RED -> {
                drawEmojiText(canvas, "❌", cx, cy, 52f * scaleFactor, sticker.opacity)
            }
            StickerType.CHECKMARK_GREEN -> {
                drawEmojiText(canvas, "✅", cx, cy, 52f * scaleFactor, sticker.opacity)
            }
            StickerType.THUMBS_UP -> {
                drawEmojiText(canvas, "👍", cx, cy, 52f * scaleFactor, sticker.opacity)
            }
        }

        canvas.restore()
    }

    private fun drawEmojiText(canvas: Canvas, emoji: String, cx: Float, cy: Float, size: Float, opacity: Float = 1.0f) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            textAlign = Paint.Align.CENTER
            alpha = (opacity.coerceIn(0f, 1f) * 255).toInt()
        }
        canvas.drawText(emoji, cx, cy + (size / 3f), paint)
    }

    private fun drawFaceOverlay(
        context: Context,
        canvas: Canvas,
        canvasWidth: Int,
        canvasHeight: Int,
        face: com.example.model.FaceOverlay
    ) {
        var rawBitmap: Bitmap? = null
        if (face.imageUri != null) {
            try {
                context.contentResolver.openInputStream(face.imageUri)?.use { stream ->
                    rawBitmap = BitmapFactory.decodeStream(stream)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else if (face.sampleDrawableRes != null) {
            try {
                rawBitmap = BitmapFactory.decodeResource(context.resources, face.sampleDrawableRes)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else if (face.expression.sampleDrawableRes != null) {
            try {
                rawBitmap = BitmapFactory.decodeResource(context.resources, face.expression.sampleDrawableRes)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (rawBitmap == null) return

        var processedBitmap = rawBitmap!!
        if (face.isFlippedHorizontally) {
            val matrix = android.graphics.Matrix().apply { postScale(-1f, 1f) }
            processedBitmap = Bitmap.createBitmap(
                processedBitmap, 0, 0, processedBitmap.width, processedBitmap.height, matrix, true
            )
        }

        val baseFaceSize = canvasHeight * 0.90f * face.scale
        val aspect = processedBitmap.width.toFloat() / processedBitmap.height.toFloat()
        val renderW = baseFaceSize * aspect
        val renderH = baseFaceSize

        val cx = canvasWidth * face.xFraction
        val cy = canvasHeight * face.yFraction

        val left = cx - (renderW / 2f)
        val top = cy - (renderH / 2f)
        val rectF = RectF(left, top, left + renderW, top + renderH)

        canvas.save()
        if (face.rotationDegrees != 0f) {
            canvas.rotate(face.rotationDegrees, cx, cy)
        }

        // Draw mood aura glow behind face according to expression
        val auraColor = parseHexColor(face.moodAuraColorHex.ifBlank { face.expression.auraColorHex }, Color.MAGENTA)
        val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = auraColor
            alpha = 110
            maskFilter = android.graphics.BlurMaskFilter(45f * (canvasWidth / 1000f), android.graphics.BlurMaskFilter.Blur.NORMAL)
        }
        val auraPad = 25f * (canvasWidth / 1000f)
        canvas.drawRoundRect(
            RectF(rectF.left - auraPad, rectF.top - auraPad, rectF.right + auraPad, rectF.bottom + auraPad),
            40f, 40f, auraPaint
        )

        // Draw creator outline sticker rim effect if enabled
        if (face.hasWhiteOutline) {
            val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = parseHexColor(face.outlineColorHex, Color.WHITE)
                style = Paint.Style.STROKE
                strokeWidth = (face.outlineWidthDp * (canvasWidth / 1000f) * 3f)
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                setShadowLayer(18f, 0f, 0f, parseHexColor(face.outlineColorHex, Color.WHITE))
            }
            val glowPad = 12f * (canvasWidth / 1000f)
            canvas.drawRoundRect(
                RectF(rectF.left - glowPad, rectF.top - glowPad, rectF.right + glowPad, rectF.bottom + glowPad),
                28f, 28f, glowPaint
            )
        }

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.drawBitmap(processedBitmap, null, rectF, paint)
        canvas.restore()
    }

    suspend fun saveBitmapToGallery(
        context: Context,
        bitmap: Bitmap,
        titlePrefix: String = "ThumbCraft"
    ): Result<Uri> = withContext(Dispatchers.IO) {
        try {
            val filename = "${titlePrefix}_${System.currentTimeMillis()}.png"
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ThumbCraft")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }

            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                ?: return@withContext Result.failure(Exception("Failed to create MediaStore entry"))

            context.contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                context.contentResolver.update(uri, contentValues, null, null)
            }

            Result.success(uri)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun buildPresetColorMatrix(
        preset: com.example.model.VideoPresetType,
        contrastMultiplier: Float,
        brightnessMultiplier: Float,
        saturationMultiplier: Float,
        clarityEnhance: Float,
        hdrToneMapping: Boolean,
        colorTemperature: Float = 0f,
        exposureBoost: Float = 0f
    ): ColorMatrix {
        val cm = ColorMatrix()

        // 1. Contrast & Clarity adjustment & Exposure
        val c = contrastMultiplier * (1f + (clarityEnhance - 1f) * 0.35f)
        val b = (brightnessMultiplier - 1.0f) * 255f + (if (hdrToneMapping) 15f else 0f) + (exposureBoost * 55f)
        cm.postConcat(ColorMatrix(floatArrayOf(
            c, 0f, 0f, 0f, b,
            0f, c, 0f, 0f, b,
            0f, 0f, c, 0f, b,
            0f, 0f, 0f, 1f, 0f
        )))

        // 2. Base Saturation
        val satMatrix = ColorMatrix()
        satMatrix.setSaturation(saturationMultiplier * if (hdrToneMapping) 1.15f else 1.0f)
        cm.postConcat(satMatrix)

        // 3. Color Temperature (-1.0 Cool Blue to +1.0 Warm Amber)
        if (colorTemperature != 0f) {
            val rTemp = if (colorTemperature > 0f) colorTemperature * 30f else 0f
            val gTemp = if (colorTemperature > 0f) colorTemperature * 12f else 0f
            val bTemp = if (colorTemperature < 0f) (-colorTemperature) * 35f else -colorTemperature * 12f
            val tempMatrix = ColorMatrix(floatArrayOf(
                1f, 0f, 0f, 0f, rTemp,
                0f, 1f, 0f, 0f, gTemp,
                0f, 0f, 1f, 0f, bTemp,
                0f, 0f, 0f, 1f, 0f
            ))
            cm.postConcat(tempMatrix)
        }

        // 4. Preset-specific Color Transformations
        when (preset) {
            com.example.model.VideoPresetType.ORIGINAL -> {}
            com.example.model.VideoPresetType.TEAL_ORANGE -> {
                val tealOrange = ColorMatrix(floatArrayOf(
                    1.20f, 0.0f, 0.0f, 0f, 20f,
                    0.0f, 1.05f, 0.05f, 0f, 0f,
                    -0.10f, 0.05f, 1.30f, 0f, 15f,
                    0.0f, 0.0f, 0.0f, 1f, 0f
                ))
                cm.postConcat(tealOrange)
            }
            com.example.model.VideoPresetType.CYBERPUNK -> {
                val cyberpunk = ColorMatrix(floatArrayOf(
                    1.30f, 0.0f, 0.15f, 0f, 25f,
                    0.0f, 0.90f, 0.0f, 0f, -10f,
                    0.10f, 0.15f, 1.40f, 0f, 30f,
                    0.0f, 0.0f, 0.0f, 1f, 0f
                ))
                cm.postConcat(cyberpunk)
            }
            com.example.model.VideoPresetType.GOLDEN_HOUR -> {
                val golden = ColorMatrix(floatArrayOf(
                    1.25f, 0.10f, 0.0f, 0f, 35f,
                    0.05f, 1.10f, 0.0f, 0f, 15f,
                    0.0f, 0.0f, 0.85f, 0f, -20f,
                    0.0f, 0.0f, 0.0f, 1f, 0f
                ))
                cm.postConcat(golden)
            }
            com.example.model.VideoPresetType.VINTAGE_VHS -> {
                val vhs = ColorMatrix(floatArrayOf(
                    1.05f, 0.10f, 0.0f, 0f, 18f,
                    0.0f, 0.95f, 0.10f, 0f, 10f,
                    0.10f, 0.0f, 0.90f, 0f, 22f,
                    0.0f, 0.0f, 0.0f, 1f, 0f
                ))
                cm.postConcat(vhs)
            }
            com.example.model.VideoPresetType.HYPER_VIBRANT -> {
                val hyperSat = ColorMatrix()
                hyperSat.setSaturation(1.45f)
                val punch = ColorMatrix(floatArrayOf(
                    1.25f, 0f, 0f, 0f, 8f,
                    0f, 1.25f, 0f, 0f, 8f,
                    0f, 0f, 1.25f, 0f, 8f,
                    0f, 0f, 0f, 1f, 0f
                ))
                cm.postConcat(hyperSat)
                cm.postConcat(punch)
            }
            com.example.model.VideoPresetType.STUDIO_CLEAN -> {
                val clean = ColorMatrix(floatArrayOf(
                    1.05f, 0f, 0f, 0f, 5f,
                    0f, 1.05f, 0f, 0f, 5f,
                    0f, 0f, 1.15f, 0f, 12f,
                    0f, 0f, 0f, 1f, 0f
                ))
                cm.postConcat(clean)
            }
            com.example.model.VideoPresetType.NOIR_DRAMA -> {
                val noir = ColorMatrix()
                noir.setSaturation(0f)
                val highContrast = ColorMatrix(floatArrayOf(
                    1.45f, 0f, 0f, 0f, -25f,
                    0f, 1.45f, 0f, 0f, -25f,
                    0f, 0f, 1.45f, 0f, -25f,
                    0f, 0f, 0f, 1f, 0f
                ))
                cm.postConcat(noir)
                cm.postConcat(highContrast)
            }
        }
        return cm
    }

    private fun drawVideoEffects(
        canvas: Canvas,
        width: Int,
        height: Int,
        effect: com.example.model.VideoEffectConfig
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // 1. Cinematic 2.35:1 Letterbox Bars (Anamorphic top & bottom bands)
        if (effect.hasCinematicBars) {
            paint.color = Color.BLACK
            paint.style = Paint.Style.FILL
            val barH = height * effect.cinematicBarHeightPercent
            canvas.drawRect(0f, 0f, width.toFloat(), barH, paint)
            canvas.drawRect(0f, height - barH, width.toFloat(), height.toFloat(), paint)
        }

        // 2. Light Leak / Lens Flare
        if (effect.hasLightLeak) {
            val flarePaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val flareGradient = android.graphics.RadialGradient(
                width * 0.85f, height * 0.15f,
                width * 0.55f,
                intArrayOf(
                    Color.argb(160, 255, 180, 50),
                    Color.argb(80, 255, 100, 30),
                    Color.TRANSPARENT
                ),
                null,
                Shader.TileMode.CLAMP
            )
            flarePaint.shader = flareGradient
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), flarePaint)
        }

        // 3. Glitch / CRT Scanlines Effect
        if (effect.hasGlitchScanlines) {
            val scanlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(45, 0, 0, 0)
                strokeWidth = (width / 500f) * 1.5f
            }
            var y = 0f
            val step = (width / 200f) * 4f
            while (y < height) {
                canvas.drawLine(0f, y, width.toFloat(), y, scanlinePaint)
                y += step
            }
        }

        // 4. VS / Split Screen Divider
        if (effect.hasVsSplitScreen) {
            val divX = width * effect.splitDividerFraction

            // Vertical divider line
            val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                strokeWidth = 10f * (width / 1000f)
                setShadowLayer(14f, 0f, 0f, Color.BLACK)
            }
            canvas.drawLine(divX, 0f, divX, height.toFloat(), linePaint)

            // Central "VS" badge
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#EF4444")
                style = Paint.Style.FILL
            }
            val cy = height / 2f
            val radius = 45f * (width / 1000f)
            canvas.drawCircle(divX, cy, radius, badgePaint)

            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                style = Paint.Style.STROKE
                strokeWidth = 5f * (width / 1000f)
            }
            canvas.drawCircle(divX, cy, radius, borderPaint)

            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 34f * (width / 1000f)
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("VS", divX, cy + (12f * (width / 1000f)), textPaint)
        }
    }

    private fun parseHexColor(hex: String?, fallback: Int): Int {
        if (hex.isNullOrBlank()) return fallback
        return try {
            Color.parseColor(hex)
        } catch (e: Exception) {
            fallback
        }
    }
}
