package com.mostafaelamary.qurantajweed.domain.playback

/** عنصر واحد في قائمة التشغيل: آية وتكرارها الحالي داخل المقطع. */
data class PlaybackItem(
    val ayah: Int,
    val repeatIndex: Int,
    val repeatCount: Int,
)

/**
 * خطة تشغيل مبنية مسبقاً: قائمة مسطّحة من الآيات مع تكراراتها.
 * بناء التكرار داخل القائمة نفسها يبسّط المشغّل ولا يحتاج أي منطق خاص للتكرار.
 */
data class PlaybackPlan(
    val surah: Int,
    val fromAyah: Int,
    val toAyah: Int,
    val items: List<PlaybackItem>,
    val loopRange: Boolean,
) {
    val size: Int get() = items.size
    val isEmpty: Boolean get() = items.isEmpty()

    fun ayahAt(index: Int): Int? = items.getOrNull(index)?.ayah

    fun indexOfAyah(ayah: Int): Int = items.indexOfFirst { it.ayah == ayah }
}

object PlaybackPlanBuilder {

    const val MAX_REPEAT = 10

    /**
     * يبني خطة تشغيل لمقطع من آية إلى آية مع تكرار كل آية [repeatPerAyah] مرات.
     * تُقصّ الأرقام إلى نطاق السورة بدل الفشل، حتى لا يتعطّل التشغيل بمدخل غير صالح.
     */
    fun build(
        surah: Int,
        fromAyah: Int,
        toAyah: Int,
        repeatPerAyah: Int = 1,
        loopRange: Boolean = false,
        ayahCountInSurah: Int,
    ): PlaybackPlan {
        require(surah in 1..114) { "رقم السورة خارج النطاق: $surah" }
        require(ayahCountInSurah > 0) { "عدد آيات السورة يجب أن يكون موجباً" }

        val start = fromAyah.coerceIn(1, ayahCountInSurah)
        val end = toAyah.coerceIn(start, ayahCountInSurah)
        val repeats = repeatPerAyah.coerceIn(1, MAX_REPEAT)

        val items = buildList {
            for (ayah in start..end) {
                for (repeat in 0 until repeats) {
                    add(PlaybackItem(ayah = ayah, repeatIndex = repeat, repeatCount = repeats))
                }
            }
        }
        return PlaybackPlan(
            surah = surah,
            fromAyah = start,
            toAyah = end,
            items = items,
            loopRange = loopRange,
        )
    }
}
