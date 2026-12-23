package nl.rijksoverheid.mgo.sharedcore

import kotlin.math.absoluteValue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private val dateRegex = Regex("""(\d{4})(?:-(\d\d)(?:-(\d\d)(?:T(\d\d:\d\d)(?::(\d\d)(?:\.(\d+))?)?.*)?)?)?""")
private val timeZoneRegex = Regex("""T.*(Z|[+-]\d\d:\d\d)$""")

private val months = listOf(
    "januari", "februari", "maart", "april", "mei", "juni",
    "juli", "augustus", "september", "oktober", "november", "december",
)

/**
 * Formats a possibly partial FHIR date in Dutch, such as `5 maart 2001 om 09:05`, `maart 2001` or `2001`.
 * Times are shown in the time zone of the device. Set [detailed] to add seconds and the UTC offset, if [value] has them:
 * `5 maart 2001 om 09:05:07 GMT+1`. Returns [value] itself if it is not a valid date.
 */
internal fun formatDate(
    value: String,
    detailed: Boolean = false,
    utcOffsetSeconds: (Long) -> Int = ::utcOffsetSeconds,
): String {
    var offset: Int? = null
    val local = if (timeZoneRegex.containsMatchIn(value)) {
        val instant = Instant.parseOrNull(value) ?: return value
        val seconds = utcOffsetSeconds(instant.epochSeconds)
        offset = seconds
        // Shift the instant, so that its UTC notation shows the local time.
        (instant + seconds.seconds).toString()
    } else {
        value
    }
    val (year, month, day, time, seconds, fraction) = dateRegex.matchEntire(local)?.destructured ?: return value
    if (month.isEmpty()) return year
    val monthName = months.getOrNull(month.toInt() - 1) ?: return value
    return buildString {
        if (day.isNotEmpty()) append("${day.toInt()} ")
        append("$monthName $year")
        if (time.isNotEmpty()) append(" om $time")
        if (detailed) {
            if (seconds.isNotEmpty()) append(":$seconds")
            if (fraction.isNotEmpty()) append(",${fraction.take(3).padEnd(3, '0')}")
            offset?.let { append(" ${formatOffset(it)}") }
        }
    }
}

/** Formats an offset from UTC, such as `GMT+1` or `GMT+5:30`. */
private fun formatOffset(offsetSeconds: Int): String {
    val minutes = offsetSeconds.absoluteValue / 60
    val sign = if (offsetSeconds < 0) "-" else "+"
    val remainder = minutes % 60
    return "GMT$sign${minutes / 60}" + if (remainder == 0) "" else ":${remainder.toString().padStart(2, '0')}"
}

/** The offset from UTC of the device's time zone at the given time. */
internal expect fun utcOffsetSeconds(epochSeconds: Long): Int
