package com.mostafaelamary.qurantajweed.data.remote

import java.util.Locale

/**
 * قرّاء قسم الاستماع: تلاوات حقيقية لسور كاملة، لا أصوات مُصنَّعة.
 *
 * كل قارئ هنا تحقّقت منه فعلياً: نُزِّل من رابطه جزء من ملف السورة الأولى
 * (audio/mpeg، ترويسة MP3 صحيحة) قبل إضافته. المصدران:
 *  - mp3quran.net: سيرفرات CDN الخاصة به، ملف لكل سورة باسم 001.mp3 … 114.mp3
 *  - way2quran.com: للشيخ السيد سعيد، الذي لا وجود له في mp3quran
 */
data class ListenReciter(
    val id: String,
    val arabicName: String,
    val style: String,
    val serverBase: String,
    val source: String,
) {
    fun surahUrl(surah: Int): String =
        serverBase + String.format(Locale.US, "%03d", surah) + ".mp3"
}

object ListenCatalog {

    const val SOURCE_MP3QURAN = "mp3quran.net"
    const val SOURCE_WAY2QURAN = "way2quran.com"

    val ALL: List<ListenReciter> = listOf(
        ListenReciter("minshawi", "محمد صديق المنشاوي", "مرتل", "https://cdn.mp3quran.net/audio/muhammad-minshawi/r1/", SOURCE_MP3QURAN),
        ListenReciter("abdulbasit", "عبدالباسط عبدالصمد", "مجوّد", "https://cdn.mp3quran.net/audio/abdulbasit-abdulsamad/r1/", SOURCE_MP3QURAN),
        ListenReciter("husary", "محمود خليل الحصري", "مرتل", "https://cdn.mp3quran.net/audio/mahmoud-husary/r1/", SOURCE_MP3QURAN),
        ListenReciter("tablawi", "محمد محمود الطبلاوي", "مجوّد", "https://cdn.mp3quran.net/audio/muhammad-tablawi/r2/", SOURCE_MP3QURAN),
        ListenReciter("sayed-saeed", "السيد سعيد", "مرتل", "https://media.way2quran.com/alsaid-saeed/hafs-an-asim/", SOURCE_WAY2QURAN),
        ListenReciter("muaiqly", "ماهر المعيقلي", "مرتل", "https://cdn.mp3quran.net/audio/maher-muaiqly/r1/", SOURCE_MP3QURAN),
        ListenReciter("sudais", "عبدالرحمن السديس", "مرتل", "https://cdn.mp3quran.net/audio/abdulrahman-sudais/r1/", SOURCE_MP3QURAN),
        ListenReciter("shuraim", "سعود الشريم", "مرتل", "https://cdn.mp3quran.net/audio/saud-shuraim/r1/", SOURCE_MP3QURAN),
        ListenReciter("ghamdi", "سعد الغامدي", "مرتل", "https://cdn.mp3quran.net/audio/saad-ghamdi/r1/", SOURCE_MP3QURAN),
        ListenReciter("dosari", "ياسر الدوسري", "مرتل", "https://cdn.mp3quran.net/audio/yasser-dosari/r1/", SOURCE_MP3QURAN),
        ListenReciter("ajmi", "أحمد بن علي العجمي", "مرتل", "https://cdn.mp3quran.net/audio/ahmad-ajmi/r1/", SOURCE_MP3QURAN),
        ListenReciter("shatri", "أبو بكر الشاطري", "مرتل", "https://cdn.mp3quran.net/audio/abubakr-shatri/r1/", SOURCE_MP3QURAN),
        ListenReciter("hudhaifi", "علي بن عبدالرحمن الحذيفي", "مرتل", "https://cdn.mp3quran.net/audio/ali-hudhaifi/r1/", SOURCE_MP3QURAN),
        ListenReciter("afasy", "مشاري راشد العفاسي", "مرتل", "https://cdn.mp3quran.net/audio/mishary-alafasy/r1/", SOURCE_MP3QURAN),
        ListenReciter("souissi", "علي حجاج السويسي", "مرتل", "https://cdn.mp3quran.net/audio/ali-souissi/r1/", SOURCE_MP3QURAN),
    )

    val DEFAULT: ListenReciter = ALL.first()

    fun byId(id: String?): ListenReciter = ALL.firstOrNull { it.id == id } ?: DEFAULT
}
