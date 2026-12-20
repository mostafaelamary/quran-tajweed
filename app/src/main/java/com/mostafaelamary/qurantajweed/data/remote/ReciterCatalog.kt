package com.mostafaelamary.qurantajweed.data.remote

import java.util.Locale

/**
 * قائمة القرّاء المتاحين من EveryAyah.
 * الرابط لكل آية: https://everyayah.com/data/<المجلد>/<سورة><آية>.mp3
 */
data class Reciter(
    val id: String,
    val arabicName: String,
    val folder: String,
    val bitrate: String,
    val style: String,
)

object ReciterCatalog {

    const val BASE_URL = "https://everyayah.com/data/"

    val ALL: List<Reciter> = listOf(
        Reciter("alafasy", "مشاري راشد العفاسي", "Alafasy_128kbps", "128kbps", "مرتل"),
        Reciter("husary", "محمود خليل الحصري", "Husary_128kbps", "128kbps", "مرتل"),
        Reciter("abdulbasit", "عبد الباسط عبد الصمد", "Abdul_Basit_Murattal_192kbps", "192kbps", "مرتل"),
        Reciter("sudais", "عبد الرحمن السديس", "Abdurrahmaan_As-Sudais_192kbps", "192kbps", "مرتل"),
        Reciter("maher", "ماهر المعيقلي", "Maher_AlMuaiqly_64kbps", "64kbps", "مرتل"),
        Reciter("minshawi", "محمد صديق المنشاوي", "Minshawy_Murattal_128kbps", "128kbps", "مرتل"),
        Reciter("shuraym", "سعود الشريم", "Saood_ash-Shuraym_128kbps", "128kbps", "مرتل"),
        Reciter("ayyoub", "محمد أيوب", "Muhammad_Ayyoub_64kbps", "64kbps", "مرتل"),
    )

    val DEFAULT: Reciter = ALL.first()

    fun byId(id: String?): Reciter = ALL.firstOrNull { it.id == id } ?: DEFAULT

    fun urlFor(reciter: Reciter, surah: Int, ayah: Int): String =
        BASE_URL + reciter.folder + "/" + String.format(Locale.US, "%03d%03d", surah, ayah) + ".mp3"
}
