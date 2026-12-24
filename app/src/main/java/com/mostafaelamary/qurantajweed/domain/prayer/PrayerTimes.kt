package com.mostafaelamary.qurantajweed.domain.prayer

import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

/** الصلوات الخمس، ومعها الشروق كعلامة وقت لا كصلاة. */
enum class Prayer(val arabicLabel: String, val isPrayer: Boolean = true) {
    FAJR("الفجر"),
    SUNRISE("الشروق", isPrayer = false),
    DHUHR("الظهر"),
    ASR("العصر"),
    MAGHRIB("المغرب"),
    ISHA("العشاء"),
}

/** وقت صلاة في يوم معيّن بالساعة والدقيقة المحلية. */
data class PrayerMoment(val prayer: Prayer, val hour: Int, val minute: Int) {
    val label: String
        get() = (if (hour < 10) "0$hour" else "$hour") + ":" + (if (minute < 10) "0$minute" else "$minute")
}

data class PrayerSchedule(
    val date: LocalDate,
    val moments: List<PrayerMoment>,
    val latitude: Double,
    val longitude: Double,
    val methodLabel: String,
) {
    fun of(prayer: Prayer): PrayerMoment? = moments.firstOrNull { it.prayer == prayer }
    val prayers: List<PrayerMoment> get() = moments.filter { it.prayer.isPrayer }
}

/**
 * حساب مواقيت الصلاة فلكياً على الجهاز، بلا شبكة ولا خدمة خارجية.
 *
 * موضع الشمس (الميل ومعادلة الزمن) ثم زوايا الفجر والعشاء، بمعاملات
 * الهيئة المصرية العامة للمساحة: الفجر ١٩٫٥°، العشاء ١٧٫٥°، العصر بظل المثل،
 * والمغرب عند غروب الشمس (٠٫٨٣٣° تحت الأفق).
 *
 * مقارنة بمرجع aladhan لطريقة الهيئة المصرية على أسيوط (٢٤ ديسمبر ٢٠٢٦):
 * تطابق في الفجر ٠٥:١٢ والشروق ٠٦:٤٢ والظهر ١١:٥٥ والعصر ١٤:٤٨ والعشاء ١٨:٢٨،
 * وفرق دقيقة واحدة في المغرب (١٧:٠٧ عندنا و١٧:٠٨ عندهم) بسبب التقريب.
 */
object PrayerTimesCalculator {

    const val EGYPT_FAJR_ANGLE = 19.5
    const val EGYPT_ISHA_ANGLE = 17.5
    const val SUNRISE_ANGLE = 0.833
    const val METHOD_EGYPT = "الهيئة المصرية العامة للمساحة"

    const val ASSIUT_LATITUDE = 27.1809
    const val ASSIUT_LONGITUDE = 31.1837
    const val ASSIUT_LABEL = "أسيوط"

    fun forDate(
        date: LocalDate,
        latitude: Double = ASSIUT_LATITUDE,
        longitude: Double = ASSIUT_LONGITUDE,
        tzOffsetHours: Double = 2.0,
        fajrAngle: Double = EGYPT_FAJR_ANGLE,
        ishaAngle: Double = EGYPT_ISHA_ANGLE,
        asrShadowFactor: Int = 1,
        methodLabel: String = METHOD_EGYPT,
    ): PrayerSchedule {
        val julian = julianDay(date.year, date.monthValue, date.dayOfMonth)
        val (declination, equationOfTime) = sunPosition(julian)
        val dhuhr = 12.0 + tzOffsetHours - longitude / 15.0 - equationOfTime

        fun hourAngle(angle: Double): Double {
            val numerator = -sin(Math.toRadians(angle)) -
                sin(Math.toRadians(declination)) * sin(Math.toRadians(latitude))
            val denominator = cos(Math.toRadians(declination)) * cos(Math.toRadians(latitude))
            val ratio = (numerator / denominator).coerceIn(-1.0, 1.0)
            return Math.toDegrees(acos(ratio)) / 15.0
        }

        val asrAngle = -Math.toDegrees(
            atan(1.0 / (asrShadowFactor + tan(Math.toRadians(abs(latitude - declination)))))
        )

        fun moment(prayer: Prayer, hours: Double): PrayerMoment {
            val normalized = ((hours % 24) + 24) % 24
            val hour = floor(normalized).toInt()
            val minute = ((normalized - hour) * 60).roundToInt()
            return if (minute == 60) PrayerMoment(prayer, (hour + 1) % 24, 0) else PrayerMoment(prayer, hour, minute)
        }

        val moments = listOf(
            moment(Prayer.FAJR, dhuhr - hourAngle(fajrAngle)),
            moment(Prayer.SUNRISE, dhuhr - hourAngle(SUNRISE_ANGLE)),
            moment(Prayer.DHUHR, dhuhr),
            moment(Prayer.ASR, dhuhr + hourAngle(asrAngle)),
            moment(Prayer.MAGHRIB, dhuhr + hourAngle(SUNRISE_ANGLE)),
            moment(Prayer.ISHA, dhuhr + hourAngle(ishaAngle)),
        )
        return PrayerSchedule(date, moments, latitude, longitude, methodLabel)
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    /** يعيد (ميل الشمس بالدرجات، معادلة الزمن بالساعات). */
    private fun sunPosition(julian: Double): Pair<Double, Double> {
        val d = julian - 2451545.0
        val g = Math.toRadians(357.529 + 0.98560028 * d)
        val q = 280.459 + 0.98564736 * d
        val l = Math.toRadians(q + 1.915 * sin(g) + 0.020 * sin(2 * g))
        val e = Math.toRadians(23.439 - 0.00000036 * d)
        val rightAscension = Math.toDegrees(Math.atan2(cos(e) * sin(l), cos(l))) / 15.0
        val equationOfTime = ((q / 15.0 - rightAscension + 12) % 24 + 24) % 24 - 12
        val declination = Math.toDegrees(asin(sin(e) * sin(l)))
        return declination to equationOfTime
    }
}
