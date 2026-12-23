package nl.rijksoverheid.mgo.sharedcore

import kotlin.js.Date

internal actual fun utcOffsetSeconds(epochSeconds: Long): Int =
    -Date(epochSeconds * 1000.0).getTimezoneOffset() * 60
