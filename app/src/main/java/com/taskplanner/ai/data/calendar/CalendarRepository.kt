package com.taskplanner.ai.data.calendar

import android.content.Context
import android.provider.CalendarContract
import com.taskplanner.ai.domain.model.CalendarEvent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalendarRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /**
     * Reads calendar events for the next 24 hours.
     * Returns an empty list gracefully if permission is not granted.
     */
    fun getTodayEvents(): List<CalendarEvent> {
        return try {
            val events = mutableListOf<CalendarEvent>()
            val now = System.currentTimeMillis()
            val tomorrow = now + 24 * 60 * 60 * 1000L

            val projection = arrayOf(
                CalendarContract.Events.TITLE,
                CalendarContract.Events.DTSTART,
                CalendarContract.Events.DTEND,
                CalendarContract.Events.DESCRIPTION
            )

            val selection = "${CalendarContract.Events.DTSTART} >= ? AND ${CalendarContract.Events.DTSTART} <= ?"
            val selectionArgs = arrayOf(now.toString(), tomorrow.toString())

            val cursor = context.contentResolver.query(
                CalendarContract.Events.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                "${CalendarContract.Events.DTSTART} ASC"
            )

            cursor?.use {
                while (it.moveToNext()) {
                    val title = it.getString(0) ?: "Untitled Event"
                    val start = it.getLong(1)
                    val end = it.getLong(2)
                    val desc = it.getString(3) ?: ""
                    events.add(CalendarEvent(title, start, end, desc))
                }
            }
            events
        } catch (e: SecurityException) {
            // Calendar permission not granted — return empty list
            emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
