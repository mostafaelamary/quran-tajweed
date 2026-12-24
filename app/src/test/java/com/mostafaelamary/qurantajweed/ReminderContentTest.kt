package com.mostafaelamary.qurantajweed

import com.mostafaelamary.qurantajweed.notifications.ReminderContent
import com.mostafaelamary.qurantajweed.notifications.ReminderKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** دورة التذكير: آية ثم ذكر ثم صلاة على النبي، بلا تكرار متتالٍ. */
class ReminderContentTest {

    @Test
    fun everyKindAppearsInTheRotation() {
        val kinds = ReminderContent.ITEMS.map { it.kind }.toSet()

        assertEquals(ReminderKind.entries.toSet(), kinds)
    }

    @Test
    fun rotationWalksTheWholeListThenWraps() {
        var index = 0
        repeat(ReminderContent.ITEMS.size) { index = ReminderContent.nextIndex(index) }

        assertEquals(0, index)
    }

    @Test
    fun noTextRepeatsBackToBack() {
        ReminderContent.ITEMS.indices.forEach { index ->
            assertNotEquals(
                ReminderContent.itemAt(index).text,
                ReminderContent.itemAt(ReminderContent.nextIndex(index)).text,
            )
        }
    }

    @Test
    fun indexIsSafeForAnyValue() {
        assertTrue(ReminderContent.itemAt(-1).text.isNotEmpty())
        assertTrue(ReminderContent.itemAt(1000).text.isNotEmpty())
    }
}
