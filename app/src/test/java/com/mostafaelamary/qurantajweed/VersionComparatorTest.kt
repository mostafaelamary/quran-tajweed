package com.mostafaelamary.qurantajweed

import com.mostafaelamary.qurantajweed.domain.version.VersionComparator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionComparatorTest {

    @Test
    fun stripsPrefixAndSuffixes() {
        assertEquals("1.1.2", VersionComparator.normalize("v1.1.2"))
        assertEquals("1.1.2", VersionComparator.normalize("V1.1.2"))
        assertEquals("1.1.2", VersionComparator.normalize(" 1.1.2 "))
        assertEquals("2.0", VersionComparator.normalize("v2.0-beta1"))
    }

    @Test
    fun comparesNumericallyNotLexically() {
        assertTrue(VersionComparator.compare("1.1.10", "1.1.9") > 0)
        assertTrue(VersionComparator.compare("1.1.9", "1.1.10") < 0)
        assertTrue(VersionComparator.compare("1.10.0", "1.9.0") > 0)
    }

    @Test
    fun treatsMissingPartsAsZero() {
        assertEquals(0, VersionComparator.compare("1.1", "1.1.0"))
        assertEquals(0, VersionComparator.compare("v1.1.2", "1.1.2"))
        assertTrue(VersionComparator.compare("1.2", "1.1.9") > 0)
    }

    @Test
    fun detectsNewerVersions() {
        assertTrue(VersionComparator.isNewer("1.1.2", "1.1.1"))
        assertFalse(VersionComparator.isNewer("1.1.2", "1.1.2"))
        assertFalse(VersionComparator.isNewer("1.1.1", "1.1.2"))
    }

    @Test
    fun handlesEmptyAndGarbageSafely() {
        assertEquals(0, VersionComparator.compare("", ""))
        assertEquals(0, VersionComparator.compare("abc", ""))
        assertTrue(VersionComparator.compare("1.0", "") > 0)
    }
}
