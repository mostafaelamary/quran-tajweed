package com.mostafaelamary.qurantajweed.core

/**
 * أدوات معالجة النص العربي.
 *
 * تنبيه مهم: هذه الدوال تُستخدم للبحث والمقارنة فقط، ولا يُعاد كتابة النص القرآني بها.
 * النص المعروض على المستخدم يبقى كما ورد في مصدر تنزيل حرفياً.
 */
object ArabicText {

    /** علامات التشكيل وعلامات الضبط القرآنية والعلامات التركيبية. */
    private val TASHKEEL = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u08D3-\\u08FF]")
    private val TATWEEL = Regex("[\\u0640]")
    private val SPACES = Regex("[\\s\\u00A0]+")

    /** يحذف التشكيل والتطويل دون تغيير بقية الحروف. */
    fun stripTashkeel(text: String): String = TATWEEL.replace(TASHKEEL.replace(text, ""), "")

    /**
     * صيغة مطبَّعة تُستخدم في البحث فقط: بلا تشكيل، وبألف/واو/ياء موحّدة،
     * وبمسافات مفردة. النتيجة ليست نصاً قرآنياً ولا تُعرض للمستخدم.
     */
    fun normalizeForSearch(text: String): String {
        val stripped = stripTashkeel(text)
        val builder = StringBuilder(stripped.length)
        for (ch in stripped) {
            builder.append(
                when (ch) {
                    '\u0622', '\u0623', '\u0625', '\u0671' -> '\u0627' // آ أ إ ٱ -> ا
                    '\u0624' -> '\u0648'                                  // ؤ -> و
                    '\u0626' -> '\u064A'                                  // ئ -> ي
                    '\u0649' -> '\u064A'                                  // ى -> ي
                    '\u0629' -> '\u0647'                                  // ة -> ه
                    else -> ch
                }
            )
        }
        return SPACES.replace(builder.toString(), " ").trim()
    }

    /** هل يحتوي النص المطبَّع على كلمة البحث المطبَّعة؟ */
    fun containsNormalized(normalizedHaystack: String, rawNeedle: String): Boolean {
        val needle = normalizeForSearch(rawNeedle)
        return needle.isNotEmpty() && normalizedHaystack.contains(needle)
    }
}
