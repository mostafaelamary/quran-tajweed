package com.mostafaelamary.qurantajweed

import com.mostafaelamary.qurantajweed.data.remote.ListenCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** كل قارئ في قسم الاستماع تحقّقت تلاوته فعلياً من مصدره قبل إضافته. */
class ListenCatalogTest {

    @Test
    fun everyReciterHasASecureUniqueServer() {
        val ids = ListenCatalog.ALL.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ListenCatalog.ALL.size >= 10)
        ListenCatalog.ALL.forEach { reciter ->
            assertTrue("${reciter.arabicName} ليس https", reciter.serverBase.startsWith("https://"))
            assertTrue(reciter.serverBase.endsWith("/"))
        }
    }

    @Test
    fun surahUrlIsPaddedThreeDigits() {
        val reciter = ListenCatalog.ALL.first()

        assertEquals(reciter.serverBase + "001.mp3", reciter.surahUrl(1))
        assertEquals(reciter.serverBase + "114.mp3", reciter.surahUrl(114))
        assertEquals(reciter.serverBase + "036.mp3", reciter.surahUrl(36))
    }

    @Test
    fun theTwoSheikhsHeNamedAreBothThere() {
        val names = ListenCatalog.ALL.map { it.arabicName }

        assertTrue("الطبلاوي غير موجود", names.any { it.contains("الطبلاوي") })
        assertTrue("السيد سعيد غير موجود", names.any { it.contains("السيد سعيد") })
    }

    @Test
    fun sayedSaeedComesFromTheSourceThatActuallyHasHim() {
        val sayed = ListenCatalog.ALL.first { it.id == "sayed-saeed" }

        assertEquals(ListenCatalog.SOURCE_WAY2QURAN, sayed.source)
        assertEquals("https://media.way2quran.com/alsaid-saeed/hafs-an-asim/001.mp3", sayed.surahUrl(1))
    }

    @Test
    fun unknownIdFallsBackToTheDefault() {
        assertEquals(ListenCatalog.DEFAULT, ListenCatalog.byId("لا-يوجد"))
        assertEquals(ListenCatalog.DEFAULT, ListenCatalog.byId(null))
    }
}
