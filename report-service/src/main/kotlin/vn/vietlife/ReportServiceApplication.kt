package vn.vietlife

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.cloud.client.discovery.EnableDiscoveryClient
import org.springframework.cloud.openfeign.EnableFeignClients
import org.springframework.data.web.config.EnableSpringDataWebSupport
import org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO


@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(
    basePackages = ["vn.vietlife.utils.feign.common"]
)
@ConfigurationPropertiesScan

class ReportServiceApplication {
//    @Bean
//    fun squigglyRequestFilter(): FilterRegistrationBean<*> {
//        val filter = FilterRegistrationBean<SquigglyRequestFilter>()
//        filter.setFilter(SquigglyRequestFilter())
//        filter.order = Ordered.HIGHEST_PRECEDENCE
//        return filter
//    }

}


fun main(args: Array<String>) {
    val context = runApplication<ReportServiceApplication>(*args)

//    val objectMappers: Iterable<ObjectMapper?> = context.getBeansOfType(ObjectMapper::class.java)
//        .values
//
//    objectMappers.forEach(Consumer { mapper: ObjectMapper? -> mapper!!.registerModule(Hibernate6Module()) })
//
//    Squiggly.init(objectMappers, object : RequestSquigglyContextProvider() {
//        @Throws(Exception::class)
//        public override fun serializeAsIncludedField(
//            pojo: Any?,
//            jgen: JsonGenerator?,
//            provider: SerializerProvider?,
//            writer: PropertyWriter
//        ) {
//            if (isFilteringEnabled()) {
//                val value: Any? = writer.getMember().getValue(pojo)
//
//                if (value is PersistentCollection<*>) {
//                    value.forceInitialization()
//                }
//            }
//
//            super.serializeAsIncludedField(pojo, jgen, provider, writer)
//        }
//
//        override fun customizeFilter(filter: String?, request: HttpServletRequest?, beanClass: Class<*>): String? {
//            if (filter != null && (
//                        Page::class.java.isAssignableFrom(beanClass)
//                                || PagedModel::class.java.isAssignableFrom(beanClass)
//                        )
//            ) {
//               return "**,content[" + filter + "]"
//            }
//
//            return filter
//        }
//    })
//
//
//    val objectMapper: ObjectMapper? = Iterables.getFirst(objectMappers, null)
//
//
//    // Enable Squiggly for Jackson message converter
//    if (objectMapper != null) {
//        for (converter in context.getBeansOfType(MappingJackson2HttpMessageConverter::class.java).values) {
//            converter.setObjectMapper(objectMapper)
//        }
//    }
}
