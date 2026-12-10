package com.example.ringapp

import java.util.Calendar

fun formatTime(minutes: Int): String {
    val hour = minutes / 60
    val minute = minutes % 60
    val hour12 = if (hour % 12 == 0) 12 else hour % 12
    val suffix = if (hour < 12) "AM" else "PM"
    return "$hour12:${minute.toString().padStart(2, '0')} $suffix"
}

fun silenceEndNow(list: List<Cronogram>): Int? {
    val cal = Calendar.getInstance()
    val today = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1
    val yesterday = if (today == 1) 7 else today - 1
    val now = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

    return list.filter { it.active }.firstOrNull { c ->
        if (c.startMinutes < c.endMinutes) {
            today in c.days && now >= c.startMinutes && now < c.endMinutes
        } else {
            (today in c.days && now >= c.startMinutes) ||
                    (yesterday in c.days && now < c.endMinutes)
        }
    }?.endMinutes
}