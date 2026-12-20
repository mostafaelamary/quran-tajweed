package com.mostafaelamary.qurantajweed.data.local

/**
 * يحوّل موضع الآية إلى رقمها العام (١..٦٢٣٦) ثم إلى رقم الجزء والصفحة.
 * منطق خالص قابل للاختبار بلا قاعدة بيانات.
 */
object QuranIndexer {

    /** ترتيب الآية العام (يبدأ من ١) اعتماداً على إزاحة بداية السورة في ملف تنزيل. */
    fun globalIndex(surah: Int, ayah: Int, surahStarts: Map<Int, Int>): Int {
        val start = surahStarts[surah] ?: error("سورة غير معروفة: $surah")
        return start + ayah
    }

    /**
     * رقم الحد (جزء أو صفحة) الذي تنتمي إليه الآية، حيث [boundaryStarts]
     * قائمة تصاعدية بالترتيب العام لأول آية في كل جزء أو صفحة.
     */
    fun boundaryFor(globalIndex: Int, boundaryStarts: List<Int>): Int {
        require(boundaryStarts.isNotEmpty()) { "قائمة الحدود فارغة" }
        var low = 0
        var high = boundaryStarts.lastIndex
        var result = 1
        while (low <= high) {
            val mid = (low + high) / 2
            if (boundaryStarts[mid] <= globalIndex) {
                result = mid + 1
                low = mid + 1
            } else {
                high = mid - 1
            }
        }
        return result
    }
}
