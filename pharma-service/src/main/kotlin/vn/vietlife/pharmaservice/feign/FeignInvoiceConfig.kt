package vn.vietlife.pharmaservice.feign

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration

@Configuration
class FeignInvoiceConfig {

    @Value("\${invoice.api.token}")
    private lateinit var apiToken: String

//    @Bean
//    fun requestInterceptor(): RequestInterceptor {
//        return RequestInterceptor { template ->
//            template.header("X-Internal-Authorization", apiToken)
//        }
//    }
}
