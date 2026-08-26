package com.podtvcast.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GenreCatalogTest {

    @Test
    fun `catalog keeps expected Apple podcast genre ordering`() {
        assertEquals(
            listOf("1318", "1303", "1488", "1304", "1487", "1305", "1489", "1309"),
            GenreCatalog.all.map { it.id }
        )
    }

    @Test
    fun `catalog ids are unique and nonblank`() {
        val ids = GenreCatalog.all.map { it.id }

        assertTrue(ids.all { it.isNotBlank() })
        assertEquals(ids.size, ids.toSet().size)
    }
}
