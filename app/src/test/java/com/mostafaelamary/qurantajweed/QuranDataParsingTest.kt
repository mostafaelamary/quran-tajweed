package com.mostafaelamary.qurantajweed

import com.mostafaelamary.qurantajweed.data.local.QuranIndexer
import com.mostafaelamary.qurantajweed.data.local.QuranMetadataParser
import com.mostafaelamary.qurantajweed.data.local.TanzilTextParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class TanzilTextParserTest {

    @Test
    fun parsesVerseLine() {
        val verse = TanzilTextParser.parseLine("2|255|اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ")
        assertNotNull(verse)
        assertEquals(2, verse!!.surah)
        assertEquals(255, verse.ayah)
        assertEquals("اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ", verse.text)
    }

    @Test
    fun ignoresCommentAndLicenceLines() {
        val lines = listOf(
            "# Tanzil Quran Text",
            "#====================================================================",
            "",
            "1|1|بِسْمِ ٱللَّهِ",
        )
        val verses = TanzilTextParser.parse(lines.asSequence())
        assertEquals(1, verses.size)
        assertEquals(1, verses.first().surah)
    }

    @Test
    fun rejectsMalformedLines() {
        assertNull(TanzilTextParser.parseLine("1|"))
        assertNull(TanzilTextParser.parseLine("0|1|text"))
        assertNull(TanzilTextParser.parseLine("115|1|text"))
        assertNull(TanzilTextParser.parseLine("1|1|   "))
        assertNull(TanzilTextParser.parseLine("garbage"))
    }

    @Test
    fun keepsTextVerbatimIncludingDiacritics() {
        val raw = "18|10|إِذْ أَوَى ٱلْفِتْيَةُ إِلَى ٱلْكَهْفِ"
        assertEquals(raw.substringAfter("|").substringAfter("|"), TanzilTextParser.parseLine(raw)?.text)
    }
}

class QuranMetadataParserTest {

    private val xml = """
        <?xml version="1.0" encoding="utf-8" ?>
        <quran type="metadata" version="1.0">
          <suras alias="chapters">
            <sura index="1" ayas="7" start="0" name="الفاتحة" tname="Al-Faatiha" ename="The Opening" type="Meccan" order="5" rukus="1" />
            <sura index="2" ayas="286" start="7" name="البقرة" tname="Al-Baqara" ename="The Cow" type="Medinan" order="87" rukus="40" />
          </suras>
          <juzs alias="parts">
            <juz index="1" sura="1" aya="1" />
            <juz index="2" sura="2" aya="142" />
          </juzs>
          <pages>
            <page index="1" sura="1" aya="1" />
            <page index="2" sura="2" aya="1" />
          </pages>
        </quran>
    """.trimIndent()

    @Test
    fun parsesSurasWithArabicNames() {
        val metadata = QuranMetadataParser.parse(xml)
        assertEquals(2, metadata.suras.size)
        assertEquals("الفاتحة", metadata.suras[0].name)
        assertEquals(7, metadata.suras[0].ayahCount)
        assertEquals(286, metadata.suras[1].ayahCount)
        assertEquals("Medinan", metadata.suras[1].revelationType)
        assertEquals(87, metadata.suras[1].revelationOrder)
    }

    @Test
    fun parsesJuzAndPageBoundaries() {
        val metadata = QuranMetadataParser.parse(xml)
        assertEquals(2, metadata.juzs.size)
        assertEquals(2, metadata.juzs[1].surah)
        assertEquals(142, metadata.juzs[1].ayah)
        assertEquals(2, metadata.pages.size)
        assertEquals(2, metadata.pages[1].index)
    }
}

class QuranIndexerTest {

    private val surahStarts = mapOf(1 to 0, 2 to 7, 3 to 293, 114 to 6231)
    private val juzStarts = listOf(1, 149, 260)
    private val pageStarts = listOf(1, 8, 15)

    @Test
    fun computesGlobalIndex() {
        assertEquals(1, QuranIndexer.globalIndex(1, 1, surahStarts))
        assertEquals(262, QuranIndexer.globalIndex(2, 255, surahStarts))
    }

    @Test
    fun resolvesJuzForVerse() {
        assertEquals(1, QuranIndexer.boundaryFor(1, juzStarts))
        assertEquals(2, QuranIndexer.boundaryFor(149, juzStarts))
        assertEquals(2, QuranIndexer.boundaryFor(259, juzStarts))
        assertEquals(3, QuranIndexer.boundaryFor(262, juzStarts))
    }

    @Test
    fun resolvesPageForVerse() {
        assertEquals(1, QuranIndexer.boundaryFor(1, pageStarts))
        assertEquals(2, QuranIndexer.boundaryFor(8, pageStarts))
        assertEquals(3, QuranIndexer.boundaryFor(100, pageStarts))
    }
}
