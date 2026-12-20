package com.mostafaelamary.qurantajweed.data.local

/** آية كما وردت في ملف تنزيل، دون أي تعديل على الرسم. */
data class TanzilVerse(val surah: Int, val ayah: Int, val text: String)

/**
 * قارئ ملف نص تنزيل بصيغة `سورة|آية|النص`.
 * الملف الأصلي يحتوي أسطر تعليقات تبدأ بـ # وشروط الترخيص، وهي تُتجاهل هنا
 * لكنها تبقى في الملف المضمَّن كما هي.
 */
object TanzilTextParser {

    private val VERSE_LINE = Regex("^(\\d{1,3})\\|(\\d{1,3})\\|(.+)$")

    fun parseLine(line: String): TanzilVerse? {
        val trimmed = line.trim('\uFEFF', ' ', '\t')
        if (trimmed.isEmpty() || trimmed.startsWith("#")) return null
        val match = VERSE_LINE.matchEntire(trimmed) ?: return null
        val surah = match.groupValues[1].toIntOrNull() ?: return null
        val ayah = match.groupValues[2].toIntOrNull() ?: return null
        val text = match.groupValues[3]
        if (surah !in 1..114 || ayah < 1 || text.isBlank()) return null
        return TanzilVerse(surah = surah, ayah = ayah, text = text)
    }

    fun parse(lines: Sequence<String>): List<TanzilVerse> = lines.mapNotNull { parseLine(it) }.toList()
}
