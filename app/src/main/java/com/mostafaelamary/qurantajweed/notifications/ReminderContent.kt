package com.mostafaelamary.qurantajweed.notifications

/** نوع التذكير الذي يظهر في الإشعار. */
enum class ReminderKind(val arabicLabel: String) {
    AYAH("آية"),
    DHIKR("ذكر"),
    SALAWAT("صلاة على النبي ﷺ"),
}

data class ReminderItem(val kind: ReminderKind, val text: String, val reference: String = "")

/**
 * محتوى تذكير كل نصف ساعة: يتناوب بين آية وذكر وصلاة على النبي ﷺ.
 * المحتوى ثابت ومحلي، فلا شبكة ولا حساب.
 */
object ReminderContent {

    val ITEMS: List<ReminderItem> = listOf(
        ReminderItem(ReminderKind.AYAH, "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ", "الرعد ٢٨"),
        ReminderItem(ReminderKind.SALAWAT, "اللهم صلِّ وسلِّم على نبينا محمد", ""),
        ReminderItem(ReminderKind.DHIKR, "سبحان الله وبحمده، سبحان الله العظيم", ""),
        ReminderItem(ReminderKind.AYAH, "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ", "الطلاق ٣"),
        ReminderItem(ReminderKind.DHIKR, "لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير", ""),
        ReminderItem(ReminderKind.SALAWAT, "اللهم صلِّ على محمد وعلى آل محمد، كما صليت على إبراهيم وعلى آل إبراهيم", ""),
        ReminderItem(ReminderKind.AYAH, "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ", "البقرة ١٥٢"),
        ReminderItem(ReminderKind.DHIKR, "أستغفر الله العظيم وأتوب إليه", ""),
        ReminderItem(ReminderKind.SALAWAT, "صلِّ على النبي ﷺ عشراً، فمن صلّى عليه صلاة صلّى الله عليه بها عشراً", ""),
        ReminderItem(ReminderKind.AYAH, "وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ", "البقرة ١٨٦"),
        ReminderItem(ReminderKind.DHIKR, "حسبي الله ونعم الوكيل", ""),
        ReminderItem(ReminderKind.AYAH, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "الشرح ٦"),
    )

    fun itemAt(index: Int): ReminderItem = ITEMS[((index % ITEMS.size) + ITEMS.size) % ITEMS.size]

    fun nextIndex(index: Int): Int = (index + 1) % ITEMS.size
}
