package nl.rijksoverheid.mgo.sharedcore

import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private val dateRegex = Regex("""(\d{4})(?:-(\d\d)(?:-(\d\d)(?:T(\d\d:\d\d).*)?)?)?""")
private val timeZoneRegex = Regex("""T.*(Z|[+-]\d\d:\d\d)$""")

private val months = listOf(
    "januari", "februari", "maart", "april", "mei", "juni",
    "juli", "augustus", "september", "oktober", "november", "december",
)

/**
 * Formats a possibly partial FHIR date in Dutch, such as `5 maart 2001 om 09:05`, `maart 2001` or `2001`.
 * Times are shown in the time zone of the device. Returns [value] itself if it is not a valid date.
 */
internal fun formatDate(value: String, utcOffsetSeconds: (Long) -> Int = ::utcOffsetSeconds): String {
    val local = if (timeZoneRegex.containsMatchIn(value)) {
        val instant = Instant.parseOrNull(value) ?: return value
        // Shift the instant, so that its UTC notation shows the local time.
        (instant + utcOffsetSeconds(instant.epochSeconds).seconds).toString()
    } else {
        value
    }
    val (year, month, day, time) = dateRegex.matchEntire(local)?.destructured ?: return value
    if (month.isEmpty()) return year
    val monthName = months.getOrNull(month.toInt() - 1) ?: return value
    return buildString {
        if (day.isNotEmpty()) append("${day.toInt()} ")
        append("$monthName $year")
        if (time.isNotEmpty()) append(" om $time")
    }
}

/** The offset from UTC of the device's time zone at the given time. */
internal expect fun utcOffsetSeconds(epochSeconds: Long): Int
