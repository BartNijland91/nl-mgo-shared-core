package nl.rijksoverheid.mgo.sharedcore

import java.time.Instant
import java.time.ZoneId

internal actual fun utcOffsetSeconds(epochSeconds: Long): Int =
    ZoneId.systemDefault().rules.getOffset(Instant.ofEpochSecond(epochSeconds)).totalSeconds
