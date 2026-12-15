package com.example

import com.example.domain.model.AppLanguage
import com.example.domain.model.CreditPricing
import com.example.domain.model.VideoDurationOption
import com.example.domain.model.VideoProviderType
import com.example.domain.model.VideoQuality
import com.example.localization.stringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `default video duration is 30 seconds and all expected durations exist`() {
        assertEquals(30, VideoDurationOption.DEFAULT.seconds)
        assertEquals(listOf(15, 30, 45, 60, 75, 90), VideoDurationOption.entries.map { it.seconds })
    }

    @Test
    fun `provider capabilities enforce duration and scene count boundaries`() {
        val unified = VideoProviderType.UNIFIED_CINEMA_GATEWAY.defaultCapabilities
        assertTrue(unified.isDurationExecutable(90))
        assertEquals(3, unified.sceneCountForDuration(30))
        assertEquals(9, unified.sceneCountForDuration(90))

        val singleClipOnly = VideoProviderType.FAST_DRAFT_SINGLE_CLIP.defaultCapabilities
        assertTrue(singleClipOnly.isDurationExecutable(15))
        assertFalse(singleClipOnly.isDurationExecutable(30))
        assertFalse(singleClipOnly.isDurationExecutable(90))
        assertFalse(VideoQuality.P1080 in singleClipOnly.supportedQualities)
    }

    @Test
    fun `credit pricing scales with duration and 1080p quality`() {
        assertEquals(10, CreditPricing.calculateCredits(15, VideoQuality.P720))
        assertEquals(20, CreditPricing.calculateCredits(30, VideoQuality.P720))
        assertEquals(25, CreditPricing.calculateCredits(30, VideoQuality.P1080))
        assertEquals(65, CreditPricing.calculateCredits(90, VideoQuality.P1080))
    }

    @Test
    fun `localization supports Arabic RTL, French LTR, and English LTR`() {
        assertTrue(AppLanguage.AR.isRtl)
        assertFalse(AppLanguage.FR.isRtl)
        assertFalse(AppLanguage.EN.isRtl)
        assertEquals("AI Image to Video Pro", stringsFor(AppLanguage.AR).appTitle)
        assertEquals("AI Image to Video Pro", stringsFor(AppLanguage.FR).appTitle)
        assertEquals("AI Image to Video Pro", stringsFor(AppLanguage.EN).appTitle)
    }
}
