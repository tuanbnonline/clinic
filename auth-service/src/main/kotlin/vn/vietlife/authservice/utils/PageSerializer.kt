package vn.vietlife.authservice.utils

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.SerializerProvider
import com.fasterxml.jackson.databind.ser.std.StdSerializer
import org.springframework.data.domain.Page

class SimplePageSerializer : StdSerializer<Page<*>>(Page::class.java) {
    override fun serialize(value: Page<*>, gen: JsonGenerator, provider: SerializerProvider) {
        gen.writeStartObject()
        gen.writeObjectField("content", value.content)
        gen.writeNumberField("pageNumber", value.number)
        gen.writeNumberField("pageSize", value.size)
        gen.writeNumberField("totalElements", value.totalElements)
        gen.writeNumberField("totalPages", value.totalPages)
        gen.writeEndObject()
    }
}
