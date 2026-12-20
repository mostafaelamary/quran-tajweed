package com.mostafaelamary.qurantajweed.data.local

data class SuraMetadata(
    val index: Int,
    val ayahCount: Int,
    val start: Int,
    val name: String,
    val englishName: String,
    val revelationType: String,
    val revelationOrder: Int,
)

/** بداية جزء أو صفحة: السورة والآية. */
data class BoundaryRef(val index: Int, val surah: Int, val ayah: Int)

data class QuranMetadata(
    val suras: List<SuraMetadata>,
    val juzs: List<BoundaryRef>,
    val pages: List<BoundaryRef>,
)

/**
 * قارئ ملف البيانات الوصفية `quran-data.xml` من تنزيل: أسماء السور وعدد الآيات
 * وبدايات الأجزاء والصفحات. الملف مضمَّن كما هو.
 */
object QuranMetadataParser {

    private val SURA = Regex(
        "<sura\\s+index=\"(\\d+)\"\\s+ayas=\"(\\d+)\"\\s+start=\"(\\d+)\"\\s+name=\"([^\"]*)\"\\s+" +
            "tname=\"([^\"]*)\"\\s+ename=\"([^\"]*)\"\\s+type=\"(\\w+)\"\\s+order=\"(\\d+)\""
    )
    private val JUZ = Regex("<juz\\s+index=\"(\\d+)\"\\s+sura=\"(\\d+)\"\\s+aya=\"(\\d+)\"")
    private val PAGE = Regex("<page\\s+index=\"(\\d+)\"\\s+sura=\"(\\d+)\"\\s+aya=\"(\\d+)\"")

    fun parse(xml: String): QuranMetadata {
        val suras = SURA.findAll(xml).map { match ->
            SuraMetadata(
                index = match.groupValues[1].toInt(),
                ayahCount = match.groupValues[2].toInt(),
                start = match.groupValues[3].toInt(),
                name = match.groupValues[4],
                englishName = match.groupValues[6],
                revelationType = match.groupValues[7],
                revelationOrder = match.groupValues[8].toInt(),
            )
        }.toList()

        val juzs = JUZ.findAll(xml).map { match ->
            BoundaryRef(
                index = match.groupValues[1].toInt(),
                surah = match.groupValues[2].toInt(),
                ayah = match.groupValues[3].toInt(),
            )
        }.toList()

        val pages = PAGE.findAll(xml).map { match ->
            BoundaryRef(
                index = match.groupValues[1].toInt(),
                surah = match.groupValues[2].toInt(),
                ayah = match.groupValues[3].toInt(),
            )
        }.toList()

        return QuranMetadata(suras = suras, juzs = juzs, pages = pages)
    }
}
