package com.repcount.app.ui

import java.text.DateFormat
import java.util.Date
import java.util.Locale

fun formatClock(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    return "%02d:%02d".format(Locale.US, safe / 60, safe % 60)
}

fun formatDuration(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val minutes = safe / 60
    val seconds = safe % 60
    return "%d:%02d".format(Locale.US, minutes, seconds)
}

fun formatDateTime(millis: Long): String {
    return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(millis))
}

fun formatShortDate(millis: Long): String {
    return DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(millis))
}
