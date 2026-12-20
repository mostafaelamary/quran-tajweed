package com.mostafaelamary.qurantajweed.core

/** مفتاح آية: رقم السورة ورقم الآية. */
data class VerseKey(val surah: Int, val ayah: Int) {

    init {
        require(surah in 1..114) { "رقم السورة خارج النطاق: $surah" }
        require(ayah >= 1) { "رقم الآية يجب أن يكون موجباً: $ayah" }
    }

    override fun toString(): String = "$surah:$ayah"

    /** صيغة العرض العربية مثل ٢:٢٥٥ */
    fun arabicLabel(): String = "${ArabicDigits.toArabic(surah)}:${ArabicDigits.toArabic(ayah)}"

    companion object {
        fun parse(raw: String): VerseKey? {
            val parts = raw.trim().split(":")
            if (parts.size != 2) return null
            val surah = parts[0].trim().toIntOrNull() ?: return null
            val ayah = parts[1].trim().toIntOrNull() ?: return null
            if (surah !in 1..114 || ayah < 1) return null
            return VerseKey(surah, ayah)
        }
    }
}
