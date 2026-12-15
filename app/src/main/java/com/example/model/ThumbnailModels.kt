package com.example.model

import android.net.Uri

enum class AspectRatioType(val title: String, val ratio: Float, val widthRatio: Int, val heightRatio: Int) {
    YOUTUBE_16_9("YouTube (16:9)", 16f / 9f, 16, 9),
    SHORTS_9_16("TikTok / Reels / Shorts (9:16)", 9f / 16f, 9, 16),
    FACEBOOK_PORTRAIT_4_5("Facebook / IG Feed (4:5)", 4f / 5f, 4, 5),
    FACEBOOK_POST_191_100("Facebook / X Post (1.91:1)", 1.91f, 191, 100),
    SQUARE_1_1("Instagram / FB Square (1:1)", 1f, 1, 1),
    XIAOHONGSHU_3_4("Xiaohongshu / RedNote (3:4)", 3f / 4f, 3, 4),
    BILIBILI_16_10("Bilibili Cover (16:10)", 1.6f, 16, 10),
    WECHAT_235_1("WeChat Cover (2.35:1)", 2.35f, 235, 100),
    CLASSIC_4_3("4:3 Standard", 4f / 3f, 4, 3)
}

enum class ExportResolution(val label: String, val baseWidth: Int, val baseHeight: Int) {
    RES_4K("4K Ultra HD (3840x2160)", 3840, 2160),
    RES_1080P("1080p Full HD (1920x1080)", 1920, 1080),
    RES_720P("720p HD (1280x720)", 1280, 720)
}

enum class FontStyleType(val displayName: String) {
    IMPACT_BOLD("Impact / Heavy"),
    MODERN_SANS("Modern Clean"),
    NEON_GLOW("Neon Cyber"),
    ELEGANT_SERIF("Elegant Serif"),
    RETRO_BLOCK("Retro Block")
}

data class TextOverlay(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String = "NEW VIDEO",
    val xFraction: Float = 0.5f, // 0.0 to 1.0 (center)
    val yFraction: Float = 0.5f,
    val fontSizeSp: Float = 36f,
    val textColorHex: String = "#FFFFFF",
    val outlineColorHex: String = "#000000",
    val outlineWidthDp: Float = 3f,
    val shadowColorHex: String = "#000000",
    val shadowBlurDp: Float = 6f,
    val shadowOffsetXDp: Float = 3f,
    val shadowOffsetYDp: Float = 4f,
    val backgroundColorHex: String? = "#EF4444", // Pill background
    val backgroundCornerRadiusDp: Float = 8f,
    val backgroundPaddingHorizontalDp: Float = 12f,
    val backgroundPaddingVerticalDp: Float = 6f,
    val isBold: Boolean = true,
    val isUppercase: Boolean = true,
    val rotationDegrees: Float = 0f,
    val fontStyle: FontStyleType = FontStyleType.IMPACT_BOLD
)

enum class StickerType {
    BADGE_SHOCK,
    BADGE_HOT,
    BADGE_NEW,
    BADGE_LIVE,
    BADGE_RATING,
    ARROW_CURVED,
    PLAY_BUTTON,
    EMOJI_FIRE,
    EMOJI_SHOCK,
    EMOJI_MONEY,
    CUSTOM_PNG_IMAGE,
    BROLL_OVERLAY,
    SUBSCRIBE_BELL,
    WARNING_CAUTION_TAPE,
    VERIFIED_BADGE,
    YOUTUBE_TIMELINE_BAR,
    TROPHY_GOLD,
    LIGHTNING_BOLT,
    CROSS_RED,
    CHECKMARK_GREEN,
    THUMBS_UP
}

data class StickerOverlay(
    val id: String = java.util.UUID.randomUUID().toString(),
    val type: StickerType = StickerType.BADGE_HOT,
    val customText: String? = null,
    val customImageUri: Uri? = null,
    val label: String? = null,
    val xFraction: Float = 0.8f,
    val yFraction: Float = 0.25f,
    val scale: Float = 1.0f,
    val rotationDegrees: Float = -12f,
    val primaryColorHex: String = "#EF4444",
    val opacity: Float = 1.0f,
    val zIndex: Int = 0
)

enum class BgMode {
    IMAGE,
    GRADIENT,
    SOLID,
    AI_CUTOUT
}

data class BackgroundConfig(
    val mode: BgMode = BgMode.GRADIENT,
    val imageUri: Uri? = null,
    val solidColorHex: String = "#111827",
    val gradientStartHex: String = "#4F46E5",
    val gradientEndHex: String = "#0F172A",
    val brightnessMultiplier: Float = 1.0f,
    val contrastMultiplier: Float = 1.0f,
    val saturationMultiplier: Float = 1.0f,
    val vignetteIntensity: Float = 0.3f,
    val aiIsolatedSubjectUri: Uri? = null,
    val aiAuraColorHex: String = "#06B6D4" // Neon glow around subject
)

enum class VideoPresetType(val displayName: String, val description: String) {
    ORIGINAL("Original", "Standard natural camera profile"),
    TEAL_ORANGE("Teal & Orange", "Hollywood cinematic contrast with punchy warm skin tones"),
    CYBERPUNK("Cyberpunk Neon", "High-saturation electric shadows and vibrant magenta highlights"),
    GOLDEN_HOUR("Golden Hour", "Warm amber glow with soft cinematic roll-off"),
    VINTAGE_VHS("Retro VHS 90s", "Classic analog film aesthetic with warm nostalgia"),
    HYPER_VIBRANT("Hyper-Vibrant (CTR Boost)", "Extreme +35% saturation & contrast for mobile feed pop"),
    STUDIO_CLEAN("Clean Studio", "Cool white balance, crisp sharpness and spotless clarity"),
    NOIR_DRAMA("Dramatic Noir", "Deep rich black & white with intense shadow drama")
}

data class VideoEffectConfig(
    val preset: VideoPresetType = VideoPresetType.ORIGINAL,
    val clarityEnhance: Float = 1.0f,
    val hdrToneMapping: Boolean = false,
    val hasCinematicBars: Boolean = false,
    val cinematicBarHeightPercent: Float = 0.08f,
    val hasFilmGrain: Boolean = false,
    val hasGlitchScanlines: Boolean = false,
    val hasLightLeak: Boolean = false,
    val hasVsSplitScreen: Boolean = false,
    val splitDividerFraction: Float = 0.5f,
    val customSaturationBoost: Float = 1.0f,
    val customContrastBoost: Float = 1.0f,
    val colorTemperature: Float = 0f, // -1.0 cool to +1.0 warm
    val exposureBoost: Float = 0f // -1.0 dark to +1.0 bright
)

enum class FaceExpressionType(
    val title: String,
    val emoji: String,
    val description: String,
    val recommendedOutlineHex: String,
    val auraColorHex: String,
    val sampleDrawableRes: Int?
) {
    SHOCKED(
        title = "Shocked / Disbelief",
        emoji = "😱",
        description = "Curiosity gap, wild plot twists, extreme reactions",
        recommendedOutlineHex = "#F43F5E",
        auraColorHex = "#E11D48",
        sampleDrawableRes = com.example.R.drawable.ic_creator_shocked
    ),
    HYPE_EXCITED(
        title = "Hype / Ecstatic",
        emoji = "🤩",
        description = "Big wins, insane challenges, celebration",
        recommendedOutlineHex = "#FACC15",
        auraColorHex = "#EAB308",
        sampleDrawableRes = com.example.R.drawable.ic_creator_excited
    ),
    THINKING_MYSTERY(
        title = "Thinking / Mystery",
        emoji = "🤔",
        description = "Deep dive, investigations, secret explanations",
        recommendedOutlineHex = "#A855F7",
        auraColorHex = "#9333EA",
        sampleDrawableRes = com.example.R.drawable.ic_creator_thinking
    ),
    POINTING_WARNING(
        title = "Urgent / Pointing",
        emoji = "👉",
        description = "Direct eye hook, warning, must-see focal point",
        recommendedOutlineHex = "#38BDF8",
        auraColorHex = "#0284C7",
        sampleDrawableRes = com.example.R.drawable.ic_creator_pointing
    ),
    SMIRK_CONFIDENT(
        title = "Confident Guru",
        emoji = "😏",
        description = "Proven systems, authority, secret hacks",
        recommendedOutlineHex = "#10B981",
        auraColorHex = "#059669",
        sampleDrawableRes = null
    ),
    DISASTER_PANIC(
        title = "Disaster / Panic",
        emoji = "😨",
        description = "High stakes danger, survival, critical situation",
        recommendedOutlineHex = "#EF4444",
        auraColorHex = "#DC2626",
        sampleDrawableRes = null
    ),
    RICH_MONEY(
        title = "Wealth & Crypto",
        emoji = "🤑",
        description = "Finance, passive income, market boom",
        recommendedOutlineHex = "#22C55E",
        auraColorHex = "#16A34A",
        sampleDrawableRes = null
    )
}

data class FaceOverlay(
    val id: String = java.util.UUID.randomUUID().toString(),
    val imageUri: Uri? = null,
    val sampleDrawableRes: Int? = null,
    val expression: FaceExpressionType = FaceExpressionType.SHOCKED,
    val xFraction: Float = 0.76f,
    val yFraction: Float = 0.50f,
    val scale: Float = 1.0f,
    val rotationDegrees: Float = 0f,
    val isFlippedHorizontally: Boolean = false,
    val hasWhiteOutline: Boolean = true,
    val outlineColorHex: String = "#FFFFFF",
    val outlineWidthDp: Float = 4f,
    val moodAuraColorHex: String = "#F43F5E"
)

data class ThumbnailTemplate(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val aspectRatio: AspectRatioType = AspectRatioType.YOUTUBE_16_9,
    val backgroundConfig: BackgroundConfig,
    val textOverlays: List<TextOverlay>,
    val stickerOverlays: List<StickerOverlay> = emptyList(),
    val faceOverlay: FaceOverlay? = null,
    val videoEffect: VideoEffectConfig = VideoEffectConfig()
)

data class BatchThumbnailItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val episodeNumber: Int,
    val title: String,
    val subtitle: String = "",
    val imageUri: Uri? = null,
    val isRendered: Boolean = false,
    val savedPath: String? = null
)

data class SeoTitleOption(
    val title: String,
    val angle: String, // e.g., "Curiosity Gap", "How-To", "High Stakes", "Listicle"
    val estimatedCtr: String // e.g. "9.4%", "8.8%"
)

data class SeoOptimizationData(
    val recommendedTitles: List<SeoTitleOption> = emptyList(),
    val videoDescription: String = "",
    val tags: List<String> = emptyList(),
    val hashtags: List<String> = emptyList(),
    val ctrScore: Int = 85, // 0-100
    val ctrScoreTips: List<String> = emptyList(),
    val visualCritique: String = ""
)

data class ContentAnalysisData(
    val summary: String = "",
    val emotionalTriggers: List<String> = emptyList(),
    val viralThumbnailConcepts: List<String> = emptyList(),
    val suggestedOverlayWords: List<String> = emptyList()
)

enum class ThumbnailLanguage(val label: String, val badgeHint: String) {
    ENGLISH("English", "HOT"),
    CHINESE_SIMPLIFIED("简体中文", "爆款"),
    CHINESE_TRADITIONAL("繁體中文", "必看"),
    BILINGUAL("中英双语", "TOP")
}

data class CustomGeneratedThumbnailData(
    val headline: String,
    val subtitle: String,
    val badgeLabel: String,
    val textColorHex: String,
    val pillColorHex: String,
    val gradientStartHex: String,
    val gradientEndHex: String,
    val recommendedPreset: VideoPresetType = VideoPresetType.HYPER_VIBRANT,
    val recommendedExpression: FaceExpressionType = FaceExpressionType.SHOCKED,
    val suggestedVideoPrompt: String = ""
)

data class VideoToPromptData(
    val videoPromptSoraVeo: String,
    val thumbnailImagePrompt: String,
    val cameraAndLighting: String,
    val sceneBreakdown: List<String> = emptyList(),
    val suggestedHookTitle: String = "",
    val styleTags: List<String> = emptyList()
)
