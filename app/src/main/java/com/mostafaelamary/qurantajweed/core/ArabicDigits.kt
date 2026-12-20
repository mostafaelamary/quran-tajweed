package com.mostafaelamary.qurantajweed.core

/** الأرقام العربية الهندية المستخدمة في واجهة المصحف. */
object ArabicDigits {

    private const val WESTERN = "0123456789"
    private const val EASTERN = "\u0660\u0661\u0662\u0663\u0664\u0665\u0666\u0667\u0668\u0669"

    fun toArabic(number: Int): String = toArabic(number.toString())

    fun toArabic(text: String): String = buildString(text.length) {
        for (ch in text) {
            val position = WESTERN.indexOf(ch)
            append(if (position >= 0) EASTERN[position] else ch)
        }
    }
}
