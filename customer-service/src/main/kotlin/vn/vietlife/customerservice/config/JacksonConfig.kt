//package vn.vietlife.customerservice.config
//
//import com.fasterxml.jackson.core.JsonParser
//import com.fasterxml.jackson.databind.DeserializationContext
//import com.fasterxml.jackson.databind.DeserializationFeature
//import com.fasterxml.jackson.databind.JsonDeserializer
//import com.fasterxml.jackson.databind.ObjectMapper
//import com.fasterxml.jackson.databind.module.SimpleModule
//import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
//import org.springframework.context.annotation.Bean
//import org.springframework.context.annotation.Configuration
//import org.springframework.context.annotation.Primary
//
//@Configuration
//class JacksonConfig {
//    @Bean
//    fun objectMapper(): ObjectMapper {
//        val module = SimpleModule().apply {
//            addDeserializer(String::class.java, object : JsonDeserializer<String>() {
//                override fun deserialize(p: JsonParser, ctxt: DeserializationContext): String? {
//                    return p.valueAsString?.trim()
//                }
//            })
//        }
//        return ObjectMapper()
//            .registerModule(module)
//            .registerModule(JavaTimeModule())
//            .findAndRegisterModules()
//            .apply {
//                disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
//                configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
//            }
//    }
//}