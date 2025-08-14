package vn.vld

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializerProvider
import com.fasterxml.jackson.databind.ser.PropertyWriter
import com.fasterxml.jackson.datatype.hibernate6.Hibernate6Module
import com.google.common.collect.Iterables
import dev.nicklasw.squiggly.Squiggly
import dev.nicklasw.squiggly.web.RequestSquigglyContextProvider
import dev.nicklasw.squiggly.web.SquigglyRequestFilter
import jakarta.servlet.http.HttpServletRequest
import org.hibernate.collection.spi.PersistentCollection
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.boot.web.servlet.FilterRegistrationBean
import org.springframework.context.annotation.Bean
import org.springframework.core.Ordered
import org.springframework.data.domain.Page
import org.springframework.data.web.PagedModel
import org.springframework.data.web.config.EnableSpringDataWebSupport
import org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter
import java.util.function.Consumer


@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
@SpringBootApplication
class ReportApplication {
    @Bean
    fun squigglyRequestFilter(): FilterRegistrationBean<*> {
        val filter = FilterRegistrationBean<SquigglyRequestFilter>()
        filter.setFilter(SquigglyRequestFilter())
        filter.order = Ordered.HIGHEST_PRECEDENCE
        return filter
    }

}


fun main(args: Array<String>) {
    val context = runApplication<ReportApplication>(*args)

    val objectMappers: Iterable<ObjectMapper?> = context.getBeansOfType(ObjectMapper::class.java)
        .values

    objectMappers.forEach(Consumer { mapper: ObjectMapper? -> mapper!!.registerModule(Hibernate6Module()) })

    Squiggly.init(objectMappers, object : RequestSquigglyContextProvider() {
        @Throws(Exception::class)
        public override fun serializeAsIncludedField(
            pojo: Any?,
            jgen: JsonGenerator?,
            provider: SerializerProvider?,
            writer: PropertyWriter
        ) {
            if (isFilteringEnabled()) {
                val value: Any? = writer.getMember().getValue(pojo)

                if (value is PersistentCollection<*>) {
                    value.forceInitialization()
                }
            }

            super.serializeAsIncludedField(pojo, jgen, provider, writer)
        }

        override fun customizeFilter(filter: String?, request: HttpServletRequest?, beanClass: Class<*>): String? {
            if (filter != null && (
                        Page::class.java.isAssignableFrom(beanClass)
                                || PagedModel::class.java.isAssignableFrom(beanClass)
                        )
            ) {
               return "**,content[" + filter + "]"
            }

            return filter
        }
    })


    val objectMapper: ObjectMapper? = Iterables.getFirst(objectMappers, null)


    // Enable Squiggly for Jackson message converter
    if (objectMapper != null) {
        for (converter in context.getBeansOfType(MappingJackson2HttpMessageConverter::class.java).values) {
            converter.setObjectMapper(objectMapper)
        }
    }
}
