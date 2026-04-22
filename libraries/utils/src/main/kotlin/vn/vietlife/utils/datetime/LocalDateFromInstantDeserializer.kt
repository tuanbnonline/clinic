package vn.vietlife.utils.datetime

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class LocalDateFromInstantDeserializer : JsonDeserializer<LocalDate>() {

    override fun deserialize(p: JsonParser, ctxt: DeserializationContext): LocalDate {
        val value = p.text

        return Instant.parse(value)
            .atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
            .toLocalDate()
    }
}