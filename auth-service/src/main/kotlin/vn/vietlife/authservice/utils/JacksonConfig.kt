package vn.vietlife.authservice.utils

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.module.SimpleModule
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.domain.Page

@Configuration
class JacksonConfig {
    @Bean
    fun objectMapper(): ObjectMapper {
        val module = SimpleModule().apply {
            addSerializer(Page::class.java, SimplePageSerializer())
        }
        return ObjectMapper()
            .registerModule(module)
            .registerModule(JavaTimeModule())
            .findAndRegisterModules()
            .apply {
                disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            }
    }
}
