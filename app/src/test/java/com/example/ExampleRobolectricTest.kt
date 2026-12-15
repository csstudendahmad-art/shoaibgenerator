package com.example

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.model.AspectRatioType
import com.example.model.BackgroundConfig
import com.example.model.BgMode
import com.example.model.ExportResolution
import com.example.model.FaceExpressionType
import com.example.model.StickerOverlay
import com.example.model.StickerType
import com.example.model.TextOverlay
import com.example.model.ThumbnailLanguage
import com.example.model.VideoEffectConfig
import com.example.model.VideoPresetType
import com.example.util.BitmapRenderer
import com.example.util.PresetTemplates
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ThumbCraft", appName)
    }

    @Test
    fun `verify preset templates loaded`() {
        assertTrue(PresetTemplates.templates.isNotEmpty())
        val gamingTemplate = PresetTemplates.templates.find { it.category == "Gaming" }
        assertNotNull(gamingTemplate)
        assertEquals(AspectRatioType.YOUTUBE_16_9, gamingTemplate?.aspectRatio)
    }

    @Test
    fun `verify export resolutions defined`() {
        assertEquals(3840, ExportResolution.RES_4K.baseWidth)
        assertEquals(2160, ExportResolution.RES_4K.baseHeight)
        assertEquals(1920, ExportResolution.RES_1080P.baseWidth)
        assertEquals(1080, ExportResolution.RES_1080P.baseHeight)
    }

    @Test
    fun `verify all social media aspect ratios render exact dimensions`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bg = BackgroundConfig(mode = BgMode.GRADIENT)

        val ytBitmap = BitmapRenderer.renderThumbnail(
            context = context,
            aspectRatio = AspectRatioType.YOUTUBE_16_9,
            resolution = ExportResolution.RES_720P,
            background = bg,
            textOverlays = emptyList(),
            stickerOverlays = emptyList()
        )
        assertEquals(1280, ytBitmap.width)
        assertEquals(720, ytBitmap.height)

        val tiktokBitmap = BitmapRenderer.renderThumbnail(
            context = context,
            aspectRatio = AspectRatioType.SHORTS_9_16,
            resolution = ExportResolution.RES_720P,
            background = bg,
            textOverlays = emptyList(),
            stickerOverlays = emptyList()
        )
        assertEquals(720, tiktokBitmap.width)
        assertEquals(1280, tiktokBitmap.height)

        val fbPortraitBitmap = BitmapRenderer.renderThumbnail(
            context = context,
            aspectRatio = AspectRatioType.FACEBOOK_PORTRAIT_4_5,
            resolution = ExportResolution.RES_720P,
            background = bg,
            textOverlays = emptyList(),
            stickerOverlays = emptyList()
        )
        assertEquals(1024, fbPortraitBitmap.width)
        assertEquals(1280, fbPortraitBitmap.height)

        val fbPostBitmap = BitmapRenderer.renderThumbnail(
            context = context,
            aspectRatio = AspectRatioType.FACEBOOK_POST_191_100,
            resolution = ExportResolution.RES_720P,
            background = bg,
            textOverlays = emptyList(),
            stickerOverlays = emptyList()
        )
        assertEquals(1280, fbPostBitmap.width)
        assertTrue(fbPostBitmap.height in 669..671)

        val xhsBitmap = BitmapRenderer.renderThumbnail(
            context = context,
            aspectRatio = AspectRatioType.XIAOHONGSHU_3_4,
            resolution = ExportResolution.RES_720P,
            background = bg,
            textOverlays = emptyList(),
            stickerOverlays = emptyList()
        )
        assertEquals(960, xhsBitmap.width)
        assertEquals(1280, xhsBitmap.height)

        val bilibiliBitmap = BitmapRenderer.renderThumbnail(
            context = context,
            aspectRatio = AspectRatioType.BILIBILI_16_10,
            resolution = ExportResolution.RES_720P,
            background = bg,
            textOverlays = emptyList(),
            stickerOverlays = emptyList()
        )
        assertEquals(1280, bilibiliBitmap.width)
        assertEquals(800, bilibiliBitmap.height)

        val squareBitmap = BitmapRenderer.renderThumbnail(
            context = context,
            aspectRatio = AspectRatioType.SQUARE_1_1,
            resolution = ExportResolution.RES_720P,
            background = bg,
            textOverlays = emptyList(),
            stickerOverlays = emptyList()
        )
        assertEquals(720, squareBitmap.width)
        assertEquals(720, squareBitmap.height)
    }

    @Test
    fun `render simplified and traditional chinese overlays with badges and video fx`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val overlays = listOf(
            TextOverlay(
                text = "千万别错过！2026最新测评",
                xFraction = 0.5f,
                yFraction = 0.4f,
                fontSizeSp = 40f,
                isUppercase = false
            ),
            TextOverlay(
                text = "獨家揭秘\n必看攻略",
                xFraction = 0.5f,
                yFraction = 0.65f,
                fontSizeSp = 28f,
                isUppercase = false
            )
        )
        val stickers = listOf(
            StickerOverlay(
                type = StickerType.BADGE_HOT,
                customText = "爆款",
                xFraction = 0.2f,
                yFraction = 0.2f
            ),
            StickerOverlay(
                type = StickerType.VERIFIED_BADGE,
                xFraction = 0.8f,
                yFraction = 0.8f
            )
        )
        val fx = VideoEffectConfig(
            preset = VideoPresetType.CYBERPUNK,
            clarityEnhance = 1.3f,
            hdrToneMapping = true,
            hasCinematicBars = true,
            hasLightLeak = true,
            hasGlitchScanlines = true,
            hasVsSplitScreen = true
        )

        val rendered = BitmapRenderer.renderThumbnail(
            context = context,
            aspectRatio = AspectRatioType.XIAOHONGSHU_3_4,
            resolution = ExportResolution.RES_720P,
            background = BackgroundConfig(mode = BgMode.GRADIENT, vignetteIntensity = 0.4f),
            textOverlays = overlays,
            stickerOverlays = stickers,
            videoEffect = fx
        )

        assertEquals(960, rendered.width)
        assertEquals(1280, rendered.height)
    }

    @Test
    fun `verify color matrix presets and temperature adjustments`() {
        val base = BitmapRenderer.buildPresetColorMatrix(
            preset = VideoPresetType.ORIGINAL,
            contrastMultiplier = 1f,
            brightnessMultiplier = 1f,
            saturationMultiplier = 1f,
            clarityEnhance = 1f,
            hdrToneMapping = false
        )
        val warmCyber = BitmapRenderer.buildPresetColorMatrix(
            preset = VideoPresetType.CYBERPUNK,
            contrastMultiplier = 1.2f,
            brightnessMultiplier = 1.1f,
            saturationMultiplier = 1.3f,
            clarityEnhance = 1.4f,
            hdrToneMapping = true,
            colorTemperature = 0.6f,
            exposureBoost = 0.3f
        )
        assertFalse(base.array.contentEquals(warmCyber.array))
    }

    @Test
    fun `verify viewmodel sticker stacker expression matching and video presets`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = MainViewModel(app)

        // Social ratio switching
        vm.setAspectRatio(AspectRatioType.XIAOHONGSHU_3_4)
        assertEquals(AspectRatioType.XIAOHONGSHU_3_4, vm.studioState.value.aspectRatio)

        // Custom B-roll sticker + layer stacker
        val initialCount = vm.studioState.value.stickerOverlays.size
        vm.addCustomBrollSticker(Uri.parse("content://media/external/images/media/42"), "Demo PNG")
        assertEquals(initialCount + 1, vm.studioState.value.stickerOverlays.size)
        val addedId = vm.studioState.value.selectedStickerId!!

        vm.sendStickerToBack(addedId)
        val minZ = vm.studioState.value.stickerOverlays.minOf { it.zIndex }
        assertEquals(minZ, vm.studioState.value.stickerOverlays.first { it.id == addedId }.zIndex)

        vm.bringStickerToFront(addedId)
        val maxZ = vm.studioState.value.stickerOverlays.maxOf { it.zIndex }
        assertEquals(maxZ, vm.studioState.value.stickerOverlays.first { it.id == addedId }.zIndex)

        vm.duplicateSelectedSticker()
        assertEquals(initialCount + 2, vm.studioState.value.stickerOverlays.size)

        // Expression auto-matching
        vm.autoMatchExpressionToThumbnail("How I Won 100 Gaming Record")
        assertEquals(FaceExpressionType.HYPE_EXCITED, vm.studioState.value.faceOverlay?.expression)

        vm.autoMatchExpressionToThumbnail("Crypto Bitcoin Profit Strategy")
        assertEquals(FaceExpressionType.RICH_MONEY, vm.studioState.value.faceOverlay?.expression)

        // Video preset & reset
        vm.setVideoPreset(VideoPresetType.TEAL_ORANGE)
        vm.updateColorTemperature(0.5f)
        vm.updateExposureBoost(0.25f)
        assertEquals(VideoPresetType.TEAL_ORANGE, vm.studioState.value.videoEffect.preset)
        assertEquals(0.5f, vm.studioState.value.videoEffect.colorTemperature, 0.01f)

        vm.resetVideoEffects()
        assertEquals(VideoPresetType.ORIGINAL, vm.studioState.value.videoEffect.preset)
        assertEquals(0f, vm.studioState.value.videoEffect.colorTemperature, 0.01f)

        // Languages sanity check
        assertTrue(ThumbnailLanguage.entries.contains(ThumbnailLanguage.CHINESE_SIMPLIFIED))
        assertTrue(ThumbnailLanguage.entries.contains(ThumbnailLanguage.CHINESE_TRADITIONAL))
        assertTrue(ThumbnailLanguage.entries.contains(ThumbnailLanguage.BILINGUAL))
    }
}
