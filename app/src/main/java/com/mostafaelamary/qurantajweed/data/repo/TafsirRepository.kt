package com.mostafaelamary.qurantajweed.data.repo

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** تفسير آية واحدة مع بيان مصدره. */
data class TafsirEntry(
    val surah: Int,
    val ayah: Int,
    val text: String,
    val sourceName: String = TafsirRepository.SOURCE_NAME,
)

/**
 * تفسير الجلالين مضمَّن داخل التطبيق ويعمل بلا إنترنت.
 *
 * الملف `assets/tafsir/jalalayn.txt` سطر لكل آية بصيغة `سورة:آية<TAB>النص`،
 * مأخوذ من بيانات «الموسوعة القرآنية» quranpedia.net (كتاب رقم 272)،
 * ونصّه للمحلي والسيوطي (توفيا ٨٦٤ و٩١١ هـ) فهو من التراث العام.
 * يُحمَّل مرة واحدة عند أول فتح ويبقى في الذاكرة.
 */
@Singleton
class TafsirRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    @Volatile
    private var loaded: Map<String, String>? = null

    suspend fun tafsir(surah: Int, ayah: Int): TafsirEntry? = withContext(Dispatchers.IO) {
        val text = entries()[key(surah, ayah)] ?: return@withContext null
        TafsirEntry(surah = surah, ayah = ayah, text = text)
    }

    /** عدد الآيات التي لها نص تفسير في الملف المضمَّن. */
    suspend fun entryCount(): Int = withContext(Dispatchers.IO) { entries().size }

    private fun key(surah: Int, ayah: Int): String = "$surah:$ayah"

    private fun entries(): Map<String, String> {
        loaded?.let { return it }
        synchronized(this) {
            loaded?.let { return it }
            val map = HashMap<String, String>(7_000)
            context.assets.open(ASSET).bufferedReader(Charsets.UTF_8).useLines { lines ->
                lines.forEach { line ->
                    val tab = line.indexOf('\t')
                    if (tab <= 0) return@forEach
                    val id = line.substring(0, tab).trim()
                    val text = line.substring(tab + 1).trim()
                    if (id.isNotEmpty() && text.isNotEmpty()) map[id] = text
                }
            }
            loaded = map
            return map
        }
    }

    companion object {
        const val ASSET = "tafsir/jalalayn.txt"
        const val SOURCE_NAME = "تفسير الجلالين"
        const val SOURCE_URL = "https://quranpedia.net"
    }
}
