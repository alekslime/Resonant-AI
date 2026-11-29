package com.resonant.app.network

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CloudAiConfigTest {

    @After
    fun reset() {
        CloudAiConfig.applyOverrides(null, null, null)
    }

    @Test
    fun saved_values_win_over_the_build_values() {
        CloudAiConfig.applyOverrides(" key-123 ", "https://example.test/v1/", " some-model ")
        assertEquals("key-123", CloudAiConfig.API_KEY)
        assertEquals("https://example.test/v1", CloudAiConfig.BASE_URL)
        assertEquals("some-model", CloudAiConfig.MODEL)
    }

    @Test
    fun blank_values_fall_back_to_the_build_values() {
        CloudAiConfig.applyOverrides("key-123", "https://example.test/v1", "some-model")
        CloudAiConfig.applyOverrides("", null, "  ")
        assertEquals(CloudAiConfig.DEFAULT_API_KEY, CloudAiConfig.API_KEY)
        assertEquals(CloudAiConfig.DEFAULT_BASE_URL, CloudAiConfig.BASE_URL)
        assertEquals(CloudAiConfig.DEFAULT_MODEL, CloudAiConfig.MODEL)
    }

    @Test
    fun a_new_key_gives_a_switched_off_service_another_chance() {
        CloudAiConfig.disabledReason = "wrong key"
        CloudAiConfig.applyOverrides("new-key", null, null)
        assertNull(CloudAiConfig.disabledReason)
    }
}
