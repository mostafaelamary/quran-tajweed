package com.mostafaelamary.qurantajweed

import com.mostafaelamary.qurantajweed.data.remote.ReciterCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReciterCatalogTest {

    @Test
    fun exposesEightRecitersWithUniqueIds() {
        assertEquals(8, ReciterCatalog.ALL.size)
        assertEquals(8, ReciterCatalog.ALL.map { it.id }.toSet().size)
    }

    @Test
    fun buildsEveryAyahUrlWithZeroPaddedNumbers() {
        val reciter = ReciterCatalog.byId("alafasy")
        assertEquals(
            "https://everyayah.com/data/Alafasy_128kbps/002255.mp3",
            ReciterCatalog.urlFor(reciter, 2, 255),
        )
        assertEquals(
            "https://everyayah.com/data/Alafasy_128kbps/001001.mp3",
            ReciterCatalog.urlFor(reciter, 1, 1),
        )
        assertEquals(
            "https://everyayah.com/data/Alafasy_128kbps/114006.mp3",
            ReciterCatalog.urlFor(reciter, 114, 6),
        )
    }

    @Test
    fun fallsBackToDefaultForUnknownId() {
        assertEquals(ReciterCatalog.DEFAULT.id, ReciterCatalog.byId("does-not-exist").id)
        assertEquals(ReciterCatalog.DEFAULT.id, ReciterCatalog.byId(null).id)
    }

    @Test
    fun everyReciterHasArabicNameAndFolder() {
        ReciterCatalog.ALL.forEach { reciter ->
            assertTrue(reciter.arabicName.isNotBlank())
            assertTrue(reciter.folder.isNotBlank())
            assertTrue(ReciterCatalog.urlFor(reciter, 1, 1).startsWith("https://everyayah.com/data/"))
        }
    }
}
