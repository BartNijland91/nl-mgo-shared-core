package nl.rijksoverheid.mgo.sharedcore

import kotlin.test.Test
import kotlin.test.assertEquals

class FormatDateTest {
    @Test
    fun formatDateMatchesTheWebApp() {
        // The results of Intl.DateTimeFormat for nl-NL in the Europe/Amsterdam time zone.
        mapOf(
            "2001" to "2001",
            "2001-03" to "maart 2001",
            "2001-03-05" to "5 maart 2001",
            "2001-03-05T09:05:00" to "5 maart 2001 om 09:05",
            "2023-07-01T22:30:00Z" to "2 juli 2023 om 00:30",
            "2023-07-01T10:07:05.123Z" to "1 juli 2023 om 12:07",
            "2023-07-01T09:05:00+02:00" to "1 juli 2023 om 09:05",
        ).forEach { (value, expected) -> assertEquals(expected, formatDate(value) { 2 * 60 * 60 }) }
    }

    @Test
    fun formatDateReturnsInvalidDatesUnchanged() {
        listOf("", "unknown", "2001-13", "2023-07-01T99:00:00Z").forEach { assertEquals(it, formatDate(it)) }
    }
}
