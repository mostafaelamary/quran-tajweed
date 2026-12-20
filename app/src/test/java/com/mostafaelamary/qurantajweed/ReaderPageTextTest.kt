package com.mostafaelamary.qurantajweed

import com.mostafaelamary.qurantajweed.domain.model.Ayah
import com.mostafaelamary.qurantajweed.ui.home.wordRange
import com.mostafaelamary.qurantajweed.ui.reader.mushafPageString
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * ترتيب نص الصفحة: الآيات تُرسم بترتيبها من الأولى إلى الأخيرة،
 * والبسملة تبقى في أول آية من السورة كما هي في ملف تنزيل،
 * ولا يُقدَّم كلام آية على ما قبله.
 */
class ReaderPageTextTest {

    private val verses: Map<String, String> by lazy {
        File("src/main/assets/quran/tanzil-uthmani.txt").readLines(Charsets.UTF_8)
            .filter { it.isNotBlank() && !it.startsWith("#") && it.count { ch -> ch == '|' } >= 2 }
            .associate { line ->
                val parts = line.split('|')
                "${parts[0]}:${parts[1]}" to parts[2]
            }
    }

    private fun ayah(surah: Int, ayah: Int, page: Int): Ayah = Ayah(
        surah = surah,
        ayah = ayah,
        text = verses.getValue("$surah:$ayah"),
        juz = 1,
        page = page,
        globalIndex = ayah,
    )

    @Test
    fun pageKeepsAyahsInOrder() {
        val page = (1..5).map { ayah(2, it, 2) }
        val text = mushafPageString(page)

        assertTrue("الصفحة تبدأ بأول آية", text.startsWith(verses.getValue("2:1")))
        var previous = -1
        page.forEach { a ->
            val index = text.indexOf(a.text)
            assertTrue("نص الآية ${a.ayah} يجب أن يكون موجوداً", index >= 0)
            assertTrue("الآية ${a.ayah} جاءت قبل سابقتها", index > previous)
            previous = index
        }
    }

    @Test
    fun basmalaComesBeforeTheSecondAyah() {
        val page = (1..5).map { ayah(2, it, 2) }
        val text = mushafPageString(page)
        val first = page.first().text
        val second = page[1].text

        assertTrue("الصفحة تبدأ بالبسملة", text.startsWith("بِسْمِ"))
        assertEquals("الآية الأولى تبدأ من أول الصفحة", 0, text.indexOf(first))
        assertTrue("البسملة داخل الآية الأولى", first.contains("بِسْمِ"))
        val secondIndex = text.indexOf(second)
        assertTrue(
            "الآية الثانية يجب أن تبدأ بعد نهاية الأولى",
            secondIndex >= first.length,
        )
    }

    @Test
    fun everyAyahIsFollowedByItsNumberMarker() {
        val page = (1..3).map { ayah(67, it, 562) }
        val text = mushafPageString(page)
        page.forEach { a ->
            val marker = "\u06DD" + com.mostafaelamary.qurantajweed.core.ArabicDigits.toArabic(a.ayah)
            assertTrue("علامة رقم الآية ${a.ayah} مفقودة", text.contains(marker))
        }
    }

    @Test
    fun homePreviewHighlightsOnlyTheRequestedWord() {
        val text = verses.getValue("2:18")
        val words = text.split(' ')
        val range = wordRange(text, 2)
        assertTrue("يجب أن تُحدَّد كلمة واحدة", range != null)
        assertEquals(words[2], text.substring(range!!.first, range.last + 1))
        assertEquals(null, wordRange(text, null))
        assertEquals(null, wordRange(text, 99))
    }
}
