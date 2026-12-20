package com.mostafaelamary.qurantajweed

import com.mostafaelamary.qurantajweed.core.ArabicText
import com.mostafaelamary.qurantajweed.data.local.QuranIndexer
import com.mostafaelamary.qurantajweed.data.local.QuranMetadataParser
import com.mostafaelamary.qurantajweed.data.local.TanzilTextParser
import java.io.File
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * اختبارات على ملفات المصحف المضمَّنة نفسها: تتحقق من أن النص هو إصدار تنزيل
 * نفسه حرفياً (بصمة SHA-256) وأن التحليل يعطي الأعداد الصحيحة.
 */
class QuranAssetsIntegrityTest {

    private val textFile = File("src/main/assets/quran/tanzil-uthmani.txt")
    private val metadataFile = File("src/main/assets/quran/quran-metadata.xml")

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    @Test
    fun textAssetIsTheUnmodifiedTanzilRelease() {
        assertTrue("ملف النص غير موجود", textFile.exists())
        assertEquals(
            "تغيّر ملف النص عن إصدار تنزيل الأصلي",
            "bf4f57b968d03f4131c070b1e285da9be0e0a108a21c910e872801ca273312c8",
            sha256(textFile),
        )
    }

    @Test
    fun metadataAssetIsTheUnmodifiedTanzilRelease() {
        assertTrue("ملف البيانات الوصفية غير موجود", metadataFile.exists())
        assertEquals(
            "تغيّر ملف البيانات الوصفية عن إصدار تنزيل الأصلي",
            "8867c1d88191472adec9db694b3cd9f135b1a2ef580574d32cf888dcb22c5c7a",
            sha256(metadataFile),
        )
    }

    @Test
    fun parsesAll6236Verses() {
        val verses = TanzilTextParser.parse(textFile.readLines(Charsets.UTF_8).asSequence())
        assertEquals(6236, verses.size)
        assertEquals(1, verses.first().surah)
        assertEquals(1, verses.first().ayah)
        assertEquals(114, verses.last().surah)
        assertEquals(6, verses.last().ayah)
    }

    @Test
    fun parses114SurasAnd30JuzAnd604Pages() {
        val metadata = QuranMetadataParser.parse(metadataFile.readText(Charsets.UTF_8))
        assertEquals(114, metadata.suras.size)
        assertEquals(30, metadata.juzs.size)
        assertEquals(604, metadata.pages.size)
        assertEquals(7, metadata.suras.first().ayahCount)
        assertEquals(286, metadata.suras[1].ayahCount)
    }

    @Test
    fun everySurahHasExactlyItsDeclaredVerseCount() {
        val verses = TanzilTextParser.parse(textFile.readLines(Charsets.UTF_8).asSequence())
        val metadata = QuranMetadataParser.parse(metadataFile.readText(Charsets.UTF_8))
        val counts = verses.groupingBy { it.surah }.eachCount()
        metadata.suras.forEach { sura ->
            assertEquals("عدد آيات السورة ${sura.index}", sura.ayahCount, counts[sura.index])
        }
    }

    @Test
    fun resolvesJuzAndPageForKnownVerses() {
        val metadata = QuranMetadataParser.parse(metadataFile.readText(Charsets.UTF_8))
        val surahStarts = metadata.suras.associate { it.index to it.start }
        val juzStarts = metadata.juzs.map { QuranIndexer.globalIndex(it.surah, it.ayah, surahStarts) }
        val pageStarts = metadata.pages.map { QuranIndexer.globalIndex(it.surah, it.ayah, surahStarts) }

        assertEquals(1, QuranIndexer.boundaryFor(QuranIndexer.globalIndex(1, 1, surahStarts), pageStarts))
        assertEquals(3, QuranIndexer.boundaryFor(QuranIndexer.globalIndex(2, 255, surahStarts), juzStarts))
        assertEquals(30, QuranIndexer.boundaryFor(QuranIndexer.globalIndex(114, 6, surahStarts), juzStarts))
        assertEquals(604, QuranIndexer.boundaryFor(QuranIndexer.globalIndex(114, 6, surahStarts), pageStarts))
    }

    @Test
    fun verseTextKeepsUthmaniDiacritics() {
        val verses = TanzilTextParser.parse(textFile.readLines(Charsets.UTF_8).asSequence())
        val ayah = verses.first { it.surah == 2 && it.ayah == 255 }
        // نقارن بعد إزالة التشكيل فقط، حتى لا يعتمد الاختبار على ترتيب علامات الضبط.
        val stripped = ArabicText.stripTashkeel(ayah.text)
        assertTrue(
            "النص العثماني للآية الكرسي غير متوقع",
            stripped.contains("\u0644\u0627 \u0625\u0644\u0647"),
        )
        assertTrue("علامات الضبط مفقودة", ayah.text.any { it.code in 0x064B..0x065F })
        // نص تنزيل يضمّ البسملة في أول آية من كل سورة عدا التوبة، ويجب أن يبقى ذلك كما هو.
        val first = verses.first { it.surah == 2 && it.ayah == 1 }
        val firstStripped = ArabicText.stripTashkeel(first.text)
        assertTrue(firstStripped.startsWith("\u0628\u0633\u0645"))
        assertTrue(firstStripped.endsWith("\u0627\u0644\u0645"))
        val tawbah = verses.first { it.surah == 9 && it.ayah == 1 }
        assertTrue(
            "سورة التوبة لا تبدأ بالبسملة",
            !ArabicText.stripTashkeel(tawbah.text).startsWith("\u0628\u0633\u0645"),
        )
    }

    @Test
    fun searchNormalizationFindsRealVerses() {
        val verses = TanzilTextParser.parse(textFile.readLines(Charsets.UTF_8).asSequence())
        val fatiha = verses.first { it.surah == 1 && it.ayah == 3 }
        val normalized = ArabicText.normalizeForSearch(fatiha.text)
        assertTrue(ArabicText.containsNormalized(normalized, "\u0627\u0644\u0631\u062d\u0645\u0646"))
    }
}
