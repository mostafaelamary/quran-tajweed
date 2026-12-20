package com.mostafaelamary.qurantajweed.core

/** تنسيق مدة التشغيل بالدقائق والثواني. */
object TimeFormat {

    fun duration(milliseconds: Long): String {
        if (milliseconds <= 0L) return "٠:٠٠"
        val totalSeconds = milliseconds / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        val secondsText = if (seconds < 10) "\u0660${ArabicDigits.toArabic(seconds.toInt())}" else ArabicDigits.toArabic(seconds.toInt())
        return "${ArabicDigits.toArabic(minutes.toInt())}:$secondsText"
    }
}
