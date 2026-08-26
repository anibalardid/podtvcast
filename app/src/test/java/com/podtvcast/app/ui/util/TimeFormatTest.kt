package com.podtvcast.app.ui.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatTest {

    @Test
    fun `formats durations under one hour as M SS`() {
        assertEquals("0:00", formatDuration(0))
        assertEquals("0:05", formatDuration(5_000))
        assertEquals("7:05", formatDuration(7 * 60_000 + 5_000))
        assertEquals("59:59", formatDuration(59 * 60_000 + 59_000))
    }

    @Test
    fun `formats durations of one hour or more as H MM SS`() {
        assertEquals("1:00:00", formatDuration(3_600_000))
        assertEquals("1:02:03", formatDuration(3_600_000 + 2 * 60_000 + 3_000))
        assertEquals("10:30:00", formatDuration(10 * 3_600_000 + 30 * 60_000))
    }

    @Test
    fun `remaining time is duration minus position`() {
        assertEquals("5:00", remainingTime(15 * 60_000, 10 * 60_000))
        assertEquals("15:00", remainingTime(15 * 60_000, 0))
    }

    @Test
    fun `remaining time clamps at zero when past the end`() {
        assertEquals("0:00", remainingTime(10 * 60_000, 15 * 60_000))
    }

    @Test
    fun `remaining time is empty when duration is unknown`() {
        assertEquals("", remainingTime(null, 5 * 60_000))
    }
}
