//package vn.vietlife.paraclinicalservice.config
//
//import com.fasterxml.jackson.core.JsonParser
//import com.fasterxml.jackson.databind.DeserializationContext
//import com.fasterxml.jackson.databind.DeserializationFeature
//import com.fasterxml.jackson.databind.JsonDeserializer
//import com.fasterxml.jackson.databind.ObjectMapper
//import com.fasterxml.jackson.databind.SerializationFeature
//import com.fasterxml.jackson.databind.module.SimpleModule
//import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
//import org.springframework.context.annotation.Bean
//import org.springframework.context.annotation.Configuration
//import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder
//
//@Configuration
//class JacksonConfig {
//    @Bean
//    fun objectMapper(builder: Jackson2ObjectMapperBuilder): ObjectMapper {
//        val module = SimpleModule().apply {
//            addDeserializer(String::class.java, object : JsonDeserializer<String>() {
//                override fun deserialize(p: JsonParser, ctxt: DeserializationContext): String? {
//                    return p.valueAsString?.trim()
//                }
//            })
//        }
//        return builder
//            .createXmlMapper(false)
//            .modulesToInstall(JavaTimeModule::class.java)
//            .build<ObjectMapper>()
//            .registerModule(module)
//            .apply {
//                disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
//                configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
//            }
//    }
//}