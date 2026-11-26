package intranet.newtonhouse.util

import java.time.LocalDate

object EventDateHelper {

    fun getDate(eventDate: String): LocalDate? {
        if (eventDate.length < 10) {
            return null
        }

        return try {
            LocalDate.parse(eventDate.substring(0, 10))
        } catch (e: Exception) {
            null
        }
    }

    fun getTime(eventDate: String): String? {
        if (eventDate.length < 16) {
            return null
        }

        val timePart = eventDate.substring(11, 16)

        if (timePart == "00:00") {
            return null
        }

        return timePart
    }

    fun isUpcoming(eventDate: String, today: LocalDate): Boolean {
        val date = getDate(eventDate)
        if (date == null) {
            return false
        }

        if (date.isBefore(today)) {
            return false
        }

        return true
    }
}
