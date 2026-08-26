package com.podtvcast.app.ui.home

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeHeroCarouselTest {

    @Test
    fun `hero uses at most five items`() {
        val items = (1..8).toList()

        assertEquals(listOf(1, 2, 3, 4, 5), homeHeroItems(items))
    }

    @Test
    fun `right navigation advances to next hero item`() {
        assertEquals(1, nextHomeHeroIndex(currentIndex = 0, itemCount = 5))
        assertEquals(4, nextHomeHeroIndex(currentIndex = 3, itemCount = 5))
    }

    @Test
    fun `right navigation wraps from last hero item to first`() {
        assertEquals(0, nextHomeHeroIndex(currentIndex = 4, itemCount = 5))
    }

    @Test
    fun `empty hero list resolves to first index`() {
        assertEquals(0, nextHomeHeroIndex(currentIndex = 3, itemCount = 0))
    }
}
