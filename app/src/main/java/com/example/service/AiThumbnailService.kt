package com.example.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import com.example.model.AspectRatioType
import com.example.model.ContentAnalysisData
import com.example.model.CustomGeneratedThumbnailData
import com.example.model.FaceExpressionType
import com.example.model.SeoOptimizationData
import com.example.model.SeoTitleOption
import com.example.model.ThumbnailLanguage
import com.example.model.VideoPresetType
import com.example.model.VideoToPromptData
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiThumbnailService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class AiThumbnailService(private val context: Context) {

    // 1. Structured JSON schema for SEO optimization
    private val seoSchema = Schema.obj(
        properties = mapOf(
            "titles" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Compelling, high-CTR social or YouTube title"),
                        "angle" to Schema.string(description = "Psychological angle: Curiosity Gap, How-To, High Stakes, or Listicle"),
                        "estimatedCtr" to Schema.string(description = "Estimated CTR percentage, e.g. 9.4%")
                    )
                ),
                description = "5 high-performing title variants"
            ),
            "videoDescription" to Schema.string(description = "SEO-optimized video description with hook, timestamps template, and CTA"),
            "tags" to Schema.array(
                items = Schema.string(),
                description = "High-ranking search tags"
            ),
            "hashtags" to Schema.array(
                items = Schema.string(),
                description = "Recommended hashtags with #"
            ),
            "ctrScore" to Schema.integer(description = "Thumbnail CTR effectiveness score between 0 and 100"),
            "ctrScoreTips" to Schema.array(
                items = Schema.string(),
                description = "Actionable tips to increase viewer clicks and readability on mobile feeds"
            ),
            "visualCritique" to Schema.string(description = "Critique of thumbnail text, contrast, and visual balance")
        )
    )

    // 2. Structured JSON schema for text/audio/video content analysis
    private val contentAnalysisSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Brief 1-2 sentence core topic summary"),
            "emotionalTriggers" to Schema.array(
                items = Schema.string(),
                description = "Psychological viewer emotional triggers identified in the content"
            ),
            "viralThumbnailConcepts" to Schema.array(
                items = Schema.string(),
                description = "Creative visual concepts for high-performing thumbnails"
            ),
            "suggestedOverlayWords" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 high-impact 1-4 word punchy text overlays for the thumbnail canvas"
            )
        )
    )

    // 3. Structured JSON schema for Custom Thumbnail Generator (English / Simplified / Traditional Chinese / Bilingual)
    private val customGenSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "Short ultra-punchy main thumbnail headline in the requested language (2-6 words or 4-10 Chinese characters)"),
            "subtitle" to Schema.string(description = "Supporting secondary callout line in the requested language (3-8 words or 6-14 Chinese characters)"),
            "badgeLabel" to Schema.string(description = "Short 1-3 word corner badge label in the requested language, e.g. 爆款, 必看, HOT, NEW"),
            "textColorHex" to Schema.string(description = "Hex color for headline text, e.g. #FACC15 or #FFFFFF"),
            "pillColorHex" to Schema.string(description = "High-contrast pill background hex color, e.g. #DC2626 or #7C3AED"),
            "gradientStartHex" to Schema.string(description = "Dark moody gradient start hex color, e.g. #3B0764"),
            "gradientEndHex" to Schema.string(description = "Dark gradient end hex color, e.g. #090D16"),
            "recommendedPreset" to Schema.enumeration(
                values = VideoPresetType.entries.map { it.name },
                description = "Best matching color grade LUT preset"
            ),
            "recommendedExpression" to Schema.enumeration(
                values = FaceExpressionType.entries.map { it.name },
                description = "Best matching creator facial expression"
            ),
            "suggestedVideoPrompt" to Schema.string(description = "Short matching B-roll / generative video prompt for this thumbnail concept")
        )
    )

    // 4. Structured JSON schema for Video-to-Prompt
    private val videoToPromptSchema = Schema.obj(
        properties = mapOf(
            "videoPromptSoraVeo" to Schema.string(description = "Detailed cinematic AI video generation prompt (Sora / Veo / Runway style) describing subject, motion, environment, lighting, lens, and pacing"),
            "thumbnailImagePrompt" to Schema.string(description = "High-CTR thumbnail artwork prompt capturing the peak dramatic frame"),
            "cameraAndLighting" to Schema.string(description = "Camera movement, focal length, color palette, and lighting breakdown"),
            "sceneBreakdown" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 key beat/shot descriptions from the video"
            ),
            "suggestedHookTitle" to Schema.string(description = "Short 2-4 word viral hook overlay text for the thumbnail"),
            "styleTags" to Schema.array(
                items = Schema.string(),
                description = "4 to 6 visual style tags (e.g. Anamorphic, Teal & Orange, Handheld, 60fps)"
            )
        )
    )

    private fun jsonModelConfig(schema: Schema, level: ThinkingLevel, temp: Float = 0.7f) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = schema
        temperature = temp
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun textModelConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primarySeoModel by lazy {
        Firebase.ai.generativeModel(PRIMARY_MODEL, generationConfig = jsonModelConfig(seoSchema, ThinkingLevel.LOW))
    }
    private val fallbackSeoModel by lazy {
        Firebase.ai.generativeModel(FALLBACK_MODEL, generationConfig = jsonModelConfig(seoSchema, ThinkingLevel.MINIMAL))
    }

    private val primaryContentModel by lazy {
        Firebase.ai.generativeModel(PRIMARY_MODEL, generationConfig = jsonModelConfig(contentAnalysisSchema, ThinkingLevel.LOW))
    }
    private val fallbackContentModel by lazy {
        Firebase.ai.generativeModel(FALLBACK_MODEL, generationConfig = jsonModelConfig(contentAnalysisSchema, ThinkingLevel.MINIMAL))
    }

    private val primaryCustomGenModel by lazy {
        Firebase.ai.generativeModel(PRIMARY_MODEL, generationConfig = jsonModelConfig(customGenSchema, ThinkingLevel.LOW, temp = 0.8f))
    }
    private val fallbackCustomGenModel by lazy {
        Firebase.ai.generativeModel(FALLBACK_MODEL, generationConfig = jsonModelConfig(customGenSchema, ThinkingLevel.MINIMAL, temp = 0.8f))
    }

    private val primaryVideoPromptModel by lazy {
        Firebase.ai.generativeModel(PRIMARY_MODEL, generationConfig = jsonModelConfig(videoToPromptSchema, ThinkingLevel.LOW))
    }
    private val fallbackVideoPromptModel by lazy {
        Firebase.ai.generativeModel(FALLBACK_MODEL, generationConfig = jsonModelConfig(videoToPromptSchema, ThinkingLevel.MINIMAL))
    }

    private val primaryVisionModel by lazy {
        Firebase.ai.generativeModel(PRIMARY_MODEL, generationConfig = textModelConfig(ThinkingLevel.LOW))
    }
    private val fallbackVisionModel by lazy {
        Firebase.ai.generativeModel(FALLBACK_MODEL, generationConfig = textModelConfig(ThinkingLevel.MINIMAL))
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamText(model: GenerativeModel, prompt: String): String {
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            buffer.append(chunk.text.orEmpty())
        }
        return buffer.toString()
    }

    private suspend fun streamContent(model: GenerativeModel, input: Content): String {
        val buffer = StringBuilder()
        model.generateContentStream(input).collect { chunk ->
            buffer.append(chunk.text.orEmpty())
        }
        return buffer.toString()
    }

    /**
     * Generates SEO title suggestions, video descriptions, tags, and CTR critique
     */
    suspend fun generateSeoOptimization(
        topicOrKeywords: String,
        targetAudience: String,
        thumbnailText: String,
        imageUri: Uri? = null
    ): Result<SeoOptimizationData> = withContext(Dispatchers.IO) {
        try {
            val prompt = buildString {
                appendLine("You are a world-class social video SEO and thumbnail optimization expert.")
                appendLine("Analyze this video topic and thumbnail details to generate high-CTR titles and an SEO description:")
                appendLine("Topic / Keywords: $topicOrKeywords")
                if (targetAudience.isNotBlank()) appendLine("Target Audience: $targetAudience")
                if (thumbnailText.isNotBlank()) appendLine("Current Thumbnail Overlay Text: $thumbnailText")
                appendLine("Provide 5 diverse high-performing titles (curiosity gap, how-to, bold claim, listicle, urgent), a detailed description with timestamps placeholders, top search tags, hashtags, and a 0-100 CTR score with specific mobile readability improvements.")
            }

            val bitmap = imageUri?.let { loadScaledBitmap(it) }
            val rawJson = runWithFallback(primarySeoModel, fallbackSeoModel) { model ->
                if (bitmap != null) {
                    streamContent(model, content {
                        image(bitmap)
                        text(prompt)
                    })
                } else {
                    streamText(model, prompt)
                }
            }

            if (rawJson.isBlank()) throw IllegalStateException("Model returned empty text.")
            Log.d(TAG, "SEO Response: $rawJson")

            val json = JSONObject(rawJson)

            val titlesList = mutableListOf<SeoTitleOption>()
            val titlesArray = json.optJSONArray("titles")
            if (titlesArray != null) {
                for (i in 0 until titlesArray.length()) {
                    val item = titlesArray.getJSONObject(i)
                    titlesList.add(
                        SeoTitleOption(
                            title = item.optString("title", "Compelling Title"),
                            angle = item.optString("angle", "High Stakes"),
                            estimatedCtr = item.optString("estimatedCtr", "8.5%")
                        )
                    )
                }
            }

            val tagsList = mutableListOf<String>()
            val tagsArray = json.optJSONArray("tags")
            if (tagsArray != null) {
                for (i in 0 until tagsArray.length()) {
                    tagsList.add(tagsArray.getString(i))
                }
            }

            val hashtagsList = mutableListOf<String>()
            val hashtagsArray = json.optJSONArray("hashtags")
            if (hashtagsArray != null) {
                for (i in 0 until hashtagsArray.length()) {
                    hashtagsList.add(hashtagsArray.getString(i))
                }
            }

            val tipsList = mutableListOf<String>()
            val tipsArray = json.optJSONArray("ctrScoreTips")
            if (tipsArray != null) {
                for (i in 0 until tipsArray.length()) {
                    tipsList.add(tipsArray.getString(i))
                }
            }

            Result.success(
                SeoOptimizationData(
                    recommendedTitles = titlesList,
                    videoDescription = json.optString("videoDescription", "Engaging video description..."),
                    tags = tagsList,
                    hashtags = hashtagsList,
                    ctrScore = json.optInt("ctrScore", 85),
                    ctrScoreTips = tipsList,
                    visualCritique = json.optString("visualCritique", "Good contrast and clear messaging.")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "SEO optimization timed out", e)
            Result.failure(Exception("SEO optimization timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "SEO optimization failed", e)
            Result.failure(e)
        }
    }

    /**
     * Analyzes video script or audio transcript to extract viral thumbnail hooks
     */
    suspend fun analyzeContent(contentInput: String): Result<ContentAnalysisData> = withContext(Dispatchers.IO) {
        try {
            val prompt = """
                Analyze this video script, speech transcript, or content outline:
                \"\"\"$contentInput\"\"\"
                Extract the central emotional hooks, creative viral thumbnail concepts, and 3 to 5 punchy high-contrast overlay text suggestions (1-4 words each) designed to stop users scrolling.
            """.trimIndent()

            val rawJson = runWithFallback(primaryContentModel, fallbackContentModel) { model ->
                streamText(model, prompt)
            }
            if (rawJson.isBlank()) throw IllegalStateException("Model returned empty text.")
            val json = JSONObject(rawJson)

            val triggers = mutableListOf<String>()
            val triggersArray = json.optJSONArray("emotionalTriggers")
            if (triggersArray != null) {
                for (i in 0 until triggersArray.length()) {
                    triggers.add(triggersArray.getString(i))
                }
            }

            val concepts = mutableListOf<String>()
            val conceptsArray = json.optJSONArray("viralThumbnailConcepts")
            if (conceptsArray != null) {
                for (i in 0 until conceptsArray.length()) {
                    concepts.add(conceptsArray.getString(i))
                }
            }

            val words = mutableListOf<String>()
            val wordsArray = json.optJSONArray("suggestedOverlayWords")
            if (wordsArray != null) {
                for (i in 0 until wordsArray.length()) {
                    words.add(wordsArray.getString(i))
                }
            }

            Result.success(
                ContentAnalysisData(
                    summary = json.optString("summary", "Summary not available"),
                    emotionalTriggers = triggers,
                    viralThumbnailConcepts = concepts,
                    suggestedOverlayWords = words
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Content analysis timed out", e)
            Result.failure(Exception("Content analysis timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Content analysis failed", e)
            Result.failure(e)
        }
    }

    /**
     * Generates a complete custom thumbnail layout (headlines, badge, colors, preset, face mood)
     * in Simplified Chinese, Traditional Chinese, Bilingual, or English for any social platform size.
     */
    suspend fun generateCustomThumbnailDesign(
        topic: String,
        language: ThumbnailLanguage,
        aspectRatio: AspectRatioType,
        styleFocus: String,
        imageUri: Uri? = null
    ): Result<CustomGeneratedThumbnailData> = withContext(Dispatchers.IO) {
        try {
            val languageDirective = when (language) {
                ThumbnailLanguage.CHINESE_SIMPLIFIED ->
                    "ALL visible text (headline, subtitle, badgeLabel) MUST be written in natural, high-CTR Simplified Chinese (简体中文) commonly used on Douyin, Bilibili, Xiaohongshu, and YouTube Chinese channels."
                ThumbnailLanguage.CHINESE_TRADITIONAL ->
                    "ALL visible text (headline, subtitle, badgeLabel) MUST be written in natural, high-CTR Traditional Chinese (繁體中文) commonly used on Taiwan/HK YouTube, IG, and Facebook."
                ThumbnailLanguage.BILINGUAL ->
                    "The headline should combine impactful Simplified Chinese (简体中文) with a punchy English hook, subtitle in Chinese+English, and badgeLabel short bilingual or Chinese."
                ThumbnailLanguage.ENGLISH ->
                    "ALL visible text (headline, subtitle, badgeLabel) MUST be written in punchy, viral creator English."
            }

            val prompt = buildString {
                appendLine("You are an elite viral social media thumbnail art director.")
                appendLine("Platform & Aspect Ratio: ${aspectRatio.title} (${aspectRatio.widthRatio}:${aspectRatio.heightRatio}).")
                appendLine("Visual Style Focus: $styleFocus.")
                if (topic.isNotBlank()) {
                    appendLine("Video Topic / Prompt: $topic")
                } else {
                    appendLine("Video Topic / Prompt: Infer the strongest viral story directly from the uploaded image.")
                }
                appendLine(languageDirective)
                appendLine("Keep headline super punchy so it pops cleanly on mobile feeds (max 10 Chinese chars or 5 English words).")
                appendLine("Pick high-contrast hex colors (e.g. bright #FACC15 or #FFFFFF text on bold #DC2626 / #7C3AED / #0284C7 pill, dark dramatic backdrop gradient), plus best VideoPresetType and FaceExpressionType.")
            }

            val bitmap = imageUri?.let { loadScaledBitmap(it) }
            val rawJson = runWithFallback(primaryCustomGenModel, fallbackCustomGenModel) { model ->
                if (bitmap != null) {
                    streamContent(model, content {
                        image(bitmap)
                        text(prompt)
                    })
                } else {
                    streamText(model, prompt)
                }
            }

            if (rawJson.isBlank()) throw IllegalStateException("Model returned empty text.")
            val json = JSONObject(rawJson)

            val presetName = json.optString("recommendedPreset", VideoPresetType.HYPER_VIBRANT.name)
            val exprName = json.optString("recommendedExpression", FaceExpressionType.SHOCKED.name)

            val preset = VideoPresetType.entries.find { it.name == presetName } ?: VideoPresetType.HYPER_VIBRANT
            val expression = FaceExpressionType.entries.find { it.name == exprName } ?: FaceExpressionType.SHOCKED

            Result.success(
                CustomGeneratedThumbnailData(
                    headline = json.optString("headline", if (language == ThumbnailLanguage.ENGLISH) "MUST WATCH!" else "千万别错过！"),
                    subtitle = json.optString("subtitle", if (language == ThumbnailLanguage.ENGLISH) "Full Breakdown" else "真实测评揭秘"),
                    badgeLabel = json.optString("badgeLabel", language.badgeHint),
                    textColorHex = normalizeHex(json.optString("textColorHex"), "#FACC15"),
                    pillColorHex = normalizeHex(json.optString("pillColorHex"), "#DC2626"),
                    gradientStartHex = normalizeHex(json.optString("gradientStartHex"), "#3B0764"),
                    gradientEndHex = normalizeHex(json.optString("gradientEndHex"), "#090D16"),
                    recommendedPreset = preset,
                    recommendedExpression = expression,
                    suggestedVideoPrompt = json.optString("suggestedVideoPrompt", "")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Custom thumbnail generation timed out", e)
            Result.failure(Exception("Thumbnail generation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Custom thumbnail generation failed", e)
            Result.failure(e)
        }
    }

    /**
     * Video-to-Prompt: Extracts key frames from a selected video URI (if provided) + scene notes
     * and generates production-ready AI video prompts (Sora / Veo / Runway) and matching thumbnail prompts.
     */
    suspend fun generateVideoToPrompt(
        descriptionOrNotes: String,
        videoUri: Uri? = null
    ): Result<VideoToPromptData> = withContext(Dispatchers.IO) {
        try {
            val frames = if (videoUri != null) extractKeyVideoFrames(videoUri) else emptyList()
            val prompt = buildString {
                appendLine("You are an expert AI cinematographer and prompt engineer for Sora, Veo, Runway Gen-3, and viral creator thumbnails.")
                if (frames.isNotEmpty()) {
                    appendLine("Analyze these ${frames.size} sequential key frames extracted from the user's video clip.")
                }
                if (descriptionOrNotes.isNotBlank()) {
                    appendLine("Creator Notes / Context: $descriptionOrNotes")
                } else {
                    appendLine("Infer the action, lighting, subject, mood, and camera movement directly from the video frames.")
                }
                appendLine("Produce:")
                appendLine("1. A rich, copy-ready cinematic video generation prompt (videoPromptSoraVeo) capturing subject, motion, lens, lighting, color grading, and pace.")
                appendLine("2. A crisp thumbnail artwork prompt (thumbnailImagePrompt) based on the peak emotional moment.")
                appendLine("3. Camera & lighting technical notes, 3-5 scene breakdown bullets, a 2-4 word viral hook title, and 4-6 style tags.")
            }

            val rawJson = runWithFallback(primaryVideoPromptModel, fallbackVideoPromptModel) { model ->
                if (frames.isNotEmpty()) {
                    streamContent(model, content {
                        frames.forEach { image(it) }
                        text(prompt)
                    })
                } else {
                    streamText(model, prompt)
                }
            }

            if (rawJson.isBlank()) throw IllegalStateException("Model returned empty text.")
            val json = JSONObject(rawJson)

            val breakdown = mutableListOf<String>()
            val breakdownArray = json.optJSONArray("sceneBreakdown")
            if (breakdownArray != null) {
                for (i in 0 until breakdownArray.length()) {
                    breakdown.add(breakdownArray.getString(i))
                }
            }

            val styleTags = mutableListOf<String>()
            val tagsArray = json.optJSONArray("styleTags")
            if (tagsArray != null) {
                for (i in 0 until tagsArray.length()) {
                    styleTags.add(tagsArray.getString(i))
                }
            }

            Result.success(
                VideoToPromptData(
                    videoPromptSoraVeo = json.optString("videoPromptSoraVeo", ""),
                    thumbnailImagePrompt = json.optString("thumbnailImagePrompt", ""),
                    cameraAndLighting = json.optString("cameraAndLighting", ""),
                    sceneBreakdown = breakdown,
                    suggestedHookTitle = json.optString("suggestedHookTitle", "INSANE SHOT"),
                    styleTags = styleTags
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Video-to-Prompt timed out", e)
            Result.failure(Exception("Video-to-Prompt analysis timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Video-to-Prompt failed", e)
            Result.failure(e)
        }
    }

    /**
     * AI-Driven Background & Subject Isolation Analysis:
     * Analyzes image subjects, detects focal points, and recommends glow effects & background color contrasts.
     */
    suspend fun analyzeSubjectAndBackground(imageUri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val bitmap = loadScaledBitmap(imageUri)
                ?: return@withContext Result.failure(Exception("Unable to decode image"))

            val prompt = """
                Examine this image for a YouTube / social thumbnail subject cutout.
                Identify:
                1. Main focal subject (person/face/object) position and bounds.
                2. Recommended cutout aura glow color (e.g., Electric Cyan #06B6D4, Neon Yellow #FACC15, Flame Red #EF4444) for maximum pop.
                3. Best contrasting background style (Dark Studio gradient vs High-Vibrance punch).
                4. Two high-CTR text overlay phrases specifically matching this subject's emotion or action.
                Keep the breakdown concise, structured, and actionable.
            """.trimIndent()

            val responseText = runWithFallback(primaryVisionModel, fallbackVisionModel) { model ->
                streamContent(model, content {
                    image(bitmap)
                    text(prompt)
                })
            }

            Result.success(responseText.ifBlank { "Subject analysis completed." })
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Subject analysis timed out", e)
            Result.failure(Exception("Subject analysis timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Subject background analysis failed", e)
            Result.failure(e)
        }
    }

    private fun extractKeyVideoFrames(uri: Uri): List<Bitmap> {
        val frames = mutableListOf<Bitmap>()
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 3000L
            val fractions = listOf(0.15, 0.50, 0.85)
            for (frac in fractions) {
                val timeUs = (durationMs * frac * 1000.0).toLong().coerceAtLeast(0L)
                val raw = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                if (raw != null) {
                    frames.add(scaleDownBitmap(raw, 768))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed extracting video frames", e)
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
        return frames
    }

    private fun loadScaledBitmap(uri: Uri): Bitmap? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val options = BitmapFactory.Options().apply {
                    inSampleSize = 2
                }
                BitmapFactory.decodeStream(stream, null, options)?.let { scaleDownBitmap(it, 1024) }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load scaled bitmap", e)
            null
        }
    }

    private fun scaleDownBitmap(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val scale = maxDim.toFloat() / maxOf(w, h).toFloat()
        val newW = (w * scale).toInt().coerceAtLeast(1)
        val newH = (h * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }

    private fun normalizeHex(raw: String?, fallback: String): String {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return fallback
        val candidate = if (trimmed.startsWith("#")) trimmed else "#$trimmed"
        return try {
            android.graphics.Color.parseColor(candidate)
            candidate
        } catch (_: Exception) {
            fallback
        }
    }
}
