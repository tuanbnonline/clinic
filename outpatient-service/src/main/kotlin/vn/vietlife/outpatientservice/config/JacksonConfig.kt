package vn.vietlife.outpatientservice.config

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.*
import com.fasterxml.jackson.databind.module.SimpleModule
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder
import vn.vietlife.utils.datetime.LocalDateFromInstantDeserializer
import java.math.BigDecimal
import java.time.LocalDate

@Configuration
class JacksonConfig {
    @Bean
    fun objectMapper(builder: Jackson2ObjectMapperBuilder): ObjectMapper {
        val module = SimpleModule().apply {
            addDeserializer(String::class.java, object : JsonDeserializer<String>() {
                override fun deserialize(p: JsonParser, ctxt: DeserializationContext): String? {
                    return p.valueAsString?.trim()
                }
            })
            addDeserializer(BigDecimal::class.java, object : JsonDeserializer<BigDecimal>() {
                override fun deserialize(p: JsonParser, ctxt: DeserializationContext): BigDecimal? {
                    return when {
                        p.currentToken?.isNumeric == true -> p.decimalValue
                        p.currentToken?.isScalarValue == true -> {
                            val value = p.valueAsString
                            if (value.isNullOrBlank()) null else BigDecimal(value)
                        }
                        else -> null
                    }
                }
            })
            addDeserializer(LocalDate::class.java, LocalDateFromInstantDeserializer())
        }
        return builder
            .createXmlMapper(false)
            .modulesToInstall(JavaTimeModule::class.java)
            .build<ObjectMapper>()
            .registerModule(module)
            .apply {
                disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                configure(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS, true)
            }
    }
}