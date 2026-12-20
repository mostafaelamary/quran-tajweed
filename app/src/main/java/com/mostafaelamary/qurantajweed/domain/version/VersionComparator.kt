package com.mostafaelamary.qurantajweed.domain.version

/**
 * مقارنة أرقام الإصدارات (1.1.2 مقابل v1.1.10) بلا مكتبات خارجية.
 * تُستخدم لمعرفة هل الإصدار المنشور أحدث من المثبَّت.
 */
object VersionComparator {

    /** يزيل البادئة v واللاحقات غير الرقمية: "v1.1.2" ← "1.1.2". */
    fun normalize(raw: String): String {
        val trimmed = raw.trim().removePrefix("v").removePrefix("V")
        val numeric = trimmed.takeWhile { it.isDigit() || it == '.' }
        return numeric.trimEnd('.')
    }

    /** يعيد 1 إذا كان [a] أحدث، و-1 إذا كان أقدم، و0 إذا تساويا. */
    fun compare(a: String, b: String): Int {
        val left = parts(a)
        val right = parts(b)
        val size = maxOf(left.size, right.size)
        for (index in 0 until size) {
            val x = left.getOrElse(index) { 0 }
            val y = right.getOrElse(index) { 0 }
            if (x != y) return if (x > y) 1 else -1
        }
        return 0
    }

    fun isNewer(latest: String, current: String): Boolean = compare(latest, current) > 0

    private fun parts(version: String): List<Int> =
        normalize(version).split('.').mapNotNull { it.toIntOrNull() }
}
