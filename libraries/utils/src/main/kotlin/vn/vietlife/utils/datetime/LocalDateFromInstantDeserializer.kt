package vn.vietlife.utils.datetime

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class LocalDateFromInstantDeserializer : JsonDeserializer<LocalDate>() {

    override fun deserialize(p: JsonParser, ctxt: DeserializationContext): LocalDate? {
        val value = p.text?.trim()

        if (value.isNullOrEmpty()) return null

        return try {
            // 👉 Case 1: ISO datetime (Instant)
            Instant.parse(value)
                .atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
                .toLocalDate()
        } catch (e: Exception) {
            try {
                // 👉 Case 2: yyyy-MM-dd
                LocalDate.parse(value)
            } catch (ex: Exception) {
                throw RuntimeException("Invalid date format: $value")
            }
        }
    }
}