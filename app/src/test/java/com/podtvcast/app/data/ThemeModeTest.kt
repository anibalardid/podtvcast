package com.podtvcast.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeModeTest {
    @Test fun darkAndLightAreExplicit() {
        assertTrue(ThemeMode.DARK.resolvesToDark(false))
        assertFalse(ThemeMode.LIGHT.resolvesToDark(true))
    }

    @Test fun systemFollowsPlatform() {
        assertTrue(ThemeMode.SYSTEM.resolvesToDark(true))
        assertFalse(ThemeMode.SYSTEM.resolvesToDark(false))
    }
}
