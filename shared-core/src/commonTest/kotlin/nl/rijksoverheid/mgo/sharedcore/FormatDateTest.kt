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
    fun detailedFormatDateMatchesTheWebApp() {
        // The results of Intl.DateTimeFormat for nl-NL in time zones with these offsets.
        listOf(
            Triple("2001-03", 60, "maart 2001"),
            Triple("2001-03-05T09:05:07", 60, "5 maart 2001 om 09:05:07"),
            Triple("2001-03-05T09:05:07+01:00", 60, "5 maart 2001 om 09:05:07 GMT+1"),
            Triple("2001-03-05T09:05:07+01:00", -300, "5 maart 2001 om 03:05:07 GMT-5"),
            Triple("2023-07-01T22:30:00Z", 0, "1 juli 2023 om 22:30:00 GMT+0"),
            Triple("2023-07-01T10:07:05.1Z", 330, "1 juli 2023 om 15:37:05,100 GMT+5:30"),
            Triple("2023-07-01T10:07:05.123Z", 120, "1 juli 2023 om 12:07:05,123 GMT+2"),
        ).forEach { (value, offsetMinutes, expected) ->
            assertEquals(expected, formatDate(value, detailed = true) { offsetMinutes * 60 })
        }
    }

    @Test
    fun formatDateReturnsInvalidDatesUnchanged() {
        listOf("", "unknown", "2001-13", "2023-07-01T99:00:00Z").forEach { assertEquals(it, formatDate(it)) }
    }
}
