package com.mostafaelamary.qurantajweed

import com.mostafaelamary.qurantajweed.core.VerseKey
import java.io.File
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * اختبار على ملف التفسير المضمَّن: عدد الآيات، سلامة المفاتيح، خلوّه من وسوم HTML،
 * وأن نص الآية الأولى موجود فعلاً.
 */
class TafsirAssetTest {

    private val file = File("src/main/assets/tafsir/jalalayn.txt")

    private val lines: List<String> by lazy {
        file.readLines(Charsets.UTF_8).filter { it.isNotBlank() }
    }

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
    fun assetIsBundledAndStable() {
        assertTrue("ملف التفسير يجب أن يكون مضمَّناً", file.isFile)
        assertEquals(
            "تغيّر ملف التفسير المضمَّن عن النسخة المتحقَّق منها",
            "523b95d265bc76ef1d049f686764e76f02f650b7161f722a067dab5cc2c54153",
            sha256(file),
        )
    }

    @Test
    fun everyAyahKeyIsValidAndTextIsNotEmpty() {
        var count = 0
        lines.forEach { line ->
            val tab = line.indexOf('\t')
            assertTrue("سطر بلا فاصل: ${line.take(20)}", tab > 0)
            val key = VerseKey.parse(line.substring(0, tab))
            assertNotNull("مفتاح غير صالح: ${line.take(12)}", key)
            assertTrue("نص فارغ عند $key", line.substring(tab + 1).isNotBlank())
            count++
        }
        assertEquals(6224, count)
    }

    @Test
    fun containsNoHtmlMarkup() {
        val joined = lines.joinToString("\n")
        assertFalse("بقيت وسوم HTML في النص", Regex("<[a-zA-Z/]").containsMatchIn(joined))
        assertFalse("بقيت كيانات HTML", joined.contains("&amp;") || joined.contains("&lt;"))
    }

    /** يزيل التشكيل لمقارنة النص دون حساسية للحركات. */
    private fun stripDiacritics(text: String): String =
        text.replace(Regex("[\\u064B-\\u0652\\u0670\\u06D6-\\u06ED]"), "")

    @Test
    fun knownAyahHasExpectedTafsir() {
        val entry = lines.first { it.startsWith("2:255\t") }.substringAfter('\t')
        val plain = stripDiacritics(entry)
        assertTrue("تفسير آية الكرسي يجب أن يفسّر الحي القيوم", plain.contains("الحي"))
        assertTrue("تفسير آية الكرسي يجب أن يفسّر القيوم", plain.contains("القيوم"))
        assertTrue(entry.length > 200)
    }

    @Test
    fun keysAreUnique() {
        val keys = lines.map { it.substringBefore('\t') }
        assertEquals("لا تكرار في مفاتيح الآيات", keys.size, keys.toSet().size)
    }
}
