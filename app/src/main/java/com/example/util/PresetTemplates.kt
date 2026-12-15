package com.example.util

import com.example.model.AspectRatioType
import com.example.model.BackgroundConfig
import com.example.model.BgMode
import com.example.model.FontStyleType
import com.example.model.StickerOverlay
import com.example.model.StickerType
import com.example.model.TextOverlay
import com.example.model.ThumbnailTemplate

object PresetTemplates {
    val templates = listOf(
        ThumbnailTemplate(
            id = "gaming_victory",
            name = "Gaming Victory",
            category = "Gaming",
            description = "High-energy esports thumbnail with electric neon titles and battle rank tags.",
            aspectRatio = AspectRatioType.YOUTUBE_16_9,
            backgroundConfig = BackgroundConfig(
                mode = BgMode.GRADIENT,
                gradientStartHex = "#3B0764",
                gradientEndHex = "#030712",
                vignetteIntensity = 0.5f,
                contrastMultiplier = 1.2f
            ),
            textOverlays = listOf(
                TextOverlay(
                    id = "g_title",
                    text = "UNREAL CLUTCH!",
                    xFraction = 0.5f,
                    yFraction = 0.42f,
                    fontSizeSp = 44f,
                    textColorHex = "#FACC15",
                    outlineColorHex = "#000000",
                    outlineWidthDp = 4f,
                    shadowColorHex = "#7C3AED",
                    shadowBlurDp = 10f,
                    backgroundColorHex = null,
                    fontStyle = FontStyleType.IMPACT_BOLD,
                    isUppercase = true
                ),
                TextOverlay(
                    id = "g_sub",
                    text = "1 v 5 PRO LOBBY",
                    xFraction = 0.5f,
                    yFraction = 0.72f,
                    fontSizeSp = 24f,
                    textColorHex = "#FFFFFF",
                    backgroundColorHex = "#DC2626",
                    backgroundCornerRadiusDp = 12f,
                    backgroundPaddingHorizontalDp = 16f,
                    backgroundPaddingVerticalDp = 6f,
                    fontStyle = FontStyleType.MODERN_SANS,
                    isUppercase = true
                )
            ),
            stickerOverlays = listOf(
                StickerOverlay(
                    id = "g_sticker",
                    type = StickerType.EMOJI_FIRE,
                    xFraction = 0.88f,
                    yFraction = 0.22f,
                    scale = 1.3f
                )
            )
        ),
        ThumbnailTemplate(
            id = "viral_reaction",
            name = "Viral Shock",
            category = "Reaction",
            description = "Explosive curiosity thumbnail designed for maximum click-through rates.",
            aspectRatio = AspectRatioType.YOUTUBE_16_9,
            backgroundConfig = BackgroundConfig(
                mode = BgMode.GRADIENT,
                gradientStartHex = "#7F1D1D",
                gradientEndHex = "#18181B",
                vignetteIntensity = 0.6f
            ),
            textOverlays = listOf(
                TextOverlay(
                    id = "v_hook",
                    text = "DON'T DO THIS!",
                    xFraction = 0.5f,
                    yFraction = 0.38f,
                    fontSizeSp = 46f,
                    textColorHex = "#FEF08A",
                    outlineColorHex = "#000000",
                    outlineWidthDp = 5f,
                    backgroundColorHex = "#B91C1C",
                    backgroundCornerRadiusDp = 8f,
                    fontStyle = FontStyleType.IMPACT_BOLD,
                    isUppercase = true,
                    rotationDegrees = -2f
                ),
                TextOverlay(
                    id = "v_sub",
                    text = "EVERYONE IS WRONG",
                    xFraction = 0.5f,
                    yFraction = 0.68f,
                    fontSizeSp = 26f,
                    textColorHex = "#FFFFFF",
                    backgroundColorHex = "#000000",
                    backgroundCornerRadiusDp = 8f,
                    fontStyle = FontStyleType.MODERN_SANS,
                    isUppercase = true
                )
            ),
            stickerOverlays = listOf(
                StickerOverlay(
                    id = "v_arrow",
                    type = StickerType.ARROW_CURVED,
                    xFraction = 0.16f,
                    yFraction = 0.65f,
                    scale = 1.2f,
                    primaryColorHex = "#EF4444"
                )
            )
        ),
        ThumbnailTemplate(
            id = "tech_review",
            name = "Tech Flagship",
            category = "Tech",
            description = "Ultra sleek, clean layout with sharp contrasting typography and rating accent.",
            aspectRatio = AspectRatioType.YOUTUBE_16_9,
            backgroundConfig = BackgroundConfig(
                mode = BgMode.GRADIENT,
                gradientStartHex = "#0F172A",
                gradientEndHex = "#020617",
                vignetteIntensity = 0.2f
            ),
            textOverlays = listOf(
                TextOverlay(
                    id = "t_title",
                    text = "THE HONEST TRUTH",
                    xFraction = 0.48f,
                    yFraction = 0.42f,
                    fontSizeSp = 40f,
                    textColorHex = "#FFFFFF",
                    outlineColorHex = "#0F172A",
                    outlineWidthDp = 2f,
                    fontStyle = FontStyleType.MODERN_SANS,
                    isUppercase = true
                ),
                TextOverlay(
                    id = "t_badge",
                    text = "30 DAYS LATER",
                    xFraction = 0.48f,
                    yFraction = 0.70f,
                    fontSizeSp = 22f,
                    textColorHex = "#020617",
                    backgroundColorHex = "#38BDF8",
                    backgroundCornerRadiusDp = 10f,
                    backgroundPaddingHorizontalDp = 16f,
                    fontStyle = FontStyleType.MODERN_SANS,
                    isUppercase = true
                )
            ),
            stickerOverlays = listOf(
                StickerOverlay(
                    id = "t_rating",
                    type = StickerType.BADGE_RATING,
                    xFraction = 0.86f,
                    yFraction = 0.25f,
                    scale = 1.1f
                )
            )
        ),
        ThumbnailTemplate(
            id = "tutorial_pro",
            name = "Masterclass Guide",
            category = "Tutorial",
            description = "Clear, pedagogical design that establishes authority and step-by-step clarity.",
            aspectRatio = AspectRatioType.YOUTUBE_16_9,
            backgroundConfig = BackgroundConfig(
                mode = BgMode.GRADIENT,
                gradientStartHex = "#1E1B4B",
                gradientEndHex = "#0B0F19",
                vignetteIntensity = 0.3f
            ),
            textOverlays = listOf(
                TextOverlay(
                    id = "tut_tag",
                    text = "STEP-BY-STEP",
                    xFraction = 0.5f,
                    yFraction = 0.28f,
                    fontSizeSp = 20f,
                    textColorHex = "#FFFFFF",
                    backgroundColorHex = "#6366F1",
                    backgroundCornerRadiusDp = 6f,
                    fontStyle = FontStyleType.MODERN_SANS,
                    isUppercase = true
                ),
                TextOverlay(
                    id = "tut_title",
                    text = "BUILD LIKE A PRO",
                    xFraction = 0.5f,
                    yFraction = 0.54f,
                    fontSizeSp = 42f,
                    textColorHex = "#FFFFFF",
                    outlineColorHex = "#000000",
                    outlineWidthDp = 3f,
                    fontStyle = FontStyleType.IMPACT_BOLD,
                    isUppercase = true
                ),
                TextOverlay(
                    id = "tut_sub",
                    text = "Zero to Hero in 2026",
                    xFraction = 0.5f,
                    yFraction = 0.78f,
                    fontSizeSp = 22f,
                    textColorHex = "#A5B4FC",
                    backgroundColorHex = null,
                    fontStyle = FontStyleType.MODERN_SANS,
                    isUppercase = false
                )
            )
        ),
        ThumbnailTemplate(
            id = "finance_10x",
            name = "Wealth & Growth",
            category = "Finance",
            description = "High-contrast emerald and gold colors indicating high yield and financial returns.",
            aspectRatio = AspectRatioType.YOUTUBE_16_9,
            backgroundConfig = BackgroundConfig(
                mode = BgMode.GRADIENT,
                gradientStartHex = "#064E3B",
                gradientEndHex = "#022C22",
                vignetteIntensity = 0.4f
            ),
            textOverlays = listOf(
                TextOverlay(
                    id = "f_title",
                    text = "$10,000 / MO",
                    xFraction = 0.5f,
                    yFraction = 0.40f,
                    fontSizeSp = 46f,
                    textColorHex = "#34D399",
                    outlineColorHex = "#022C22",
                    outlineWidthDp = 4f,
                    fontStyle = FontStyleType.IMPACT_BOLD,
                    isUppercase = true
                ),
                TextOverlay(
                    id = "f_sub",
                    text = "PROVEN FORMULA",
                    xFraction = 0.5f,
                    yFraction = 0.70f,
                    fontSizeSp = 22f,
                    textColorHex = "#022C22",
                    backgroundColorHex = "#FBBF24",
                    backgroundCornerRadiusDp = 10f,
                    fontStyle = FontStyleType.MODERN_SANS,
                    isUppercase = true
                )
            ),
            stickerOverlays = listOf(
                StickerOverlay(
                    id = "f_money",
                    type = StickerType.EMOJI_MONEY,
                    xFraction = 0.85f,
                    yFraction = 0.22f,
                    scale = 1.2f
                )
            )
        ),
        ThumbnailTemplate(
            id = "shorts_hook",
            name = "Shorts / Reel Trend",
            category = "Shorts",
            description = "Vertical 9:16 format with high-contrast text placed in the upper reading zone.",
            aspectRatio = AspectRatioType.SHORTS_9_16,
            backgroundConfig = BackgroundConfig(
                mode = BgMode.GRADIENT,
                gradientStartHex = "#831843",
                gradientEndHex = "#18181B",
                vignetteIntensity = 0.4f
            ),
            textOverlays = listOf(
                TextOverlay(
                    id = "s_hook",
                    text = "WAIT FOR IT...",
                    xFraction = 0.5f,
                    yFraction = 0.20f,
                    fontSizeSp = 36f,
                    textColorHex = "#F43F5E",
                    backgroundColorHex = "#FFFFFF",
                    backgroundCornerRadiusDp = 12f,
                    fontStyle = FontStyleType.IMPACT_BOLD,
                    isUppercase = true
                ),
                TextOverlay(
                    id = "s_bot",
                    text = "#1 LIFE HACK",
                    xFraction = 0.5f,
                    yFraction = 0.82f,
                    fontSizeSp = 28f,
                    textColorHex = "#FFFFFF",
                    backgroundColorHex = "#F43F5E",
                    backgroundCornerRadiusDp = 10f,
                    fontStyle = FontStyleType.MODERN_SANS,
                    isUppercase = true
                )
            )
        )
    )
}
