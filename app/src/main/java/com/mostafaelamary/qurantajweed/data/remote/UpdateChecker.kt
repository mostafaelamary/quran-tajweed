package com.mostafaelamary.qurantajweed.data.remote

import com.mostafaelamary.qurantajweed.domain.version.VersionComparator
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** معلومات أحدث إصدار منشور. */
data class UpdateInfo(
    val latestVersion: String,
    val apkUrl: String?,
    val releaseUrl: String?,
)

sealed interface UpdateResult {
    data class Success(val info: UpdateInfo, val hasUpdate: Boolean) : UpdateResult
    data object Failure : UpdateResult
}

/**
 * فحص وجود تحديث عبر واجهة GitHub العامة لآخر إصدار في المستودع.
 * لا يرسل أي بيانات عن المستخدم، ولا ينزّل شيئاً من تلقاء نفسه: يعيد رابط التنزيل فقط.
 */
@Singleton
class UpdateChecker @Inject constructor() {

    suspend fun check(currentVersion: String): UpdateResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "quran-tajweed-android")
            }
            if (connection.responseCode !in 200..299) return@withContext UpdateResult.Failure

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name")
            if (tag.isBlank()) return@withContext UpdateResult.Failure

            val assets = json.optJSONArray("assets")
            var apkUrl: String? = null
            if (assets != null) {
                for (index in 0 until assets.length()) {
                    val asset = assets.optJSONObject(index) ?: continue
                    if (asset.optString("name").endsWith(".apk")) {
                        apkUrl = asset.optString("browser_download_url").ifBlank { null }
                        break
                    }
                }
            }

            val latest = VersionComparator.normalize(tag)
            UpdateResult.Success(
                info = UpdateInfo(
                    latestVersion = latest,
                    apkUrl = apkUrl,
                    releaseUrl = json.optString("html_url").ifBlank { null },
                ),
                hasUpdate = VersionComparator.isNewer(latest, currentVersion),
            )
        } catch (error: Exception) {
            UpdateResult.Failure
        } finally {
            connection?.disconnect()
        }
    }

    companion object {
        const val LATEST_RELEASE_URL =
            "https://api.github.com/repos/mostafaelamary/quran-tajweed/releases/latest"
        const val TIMEOUT_MS = 8_000
    }
}
