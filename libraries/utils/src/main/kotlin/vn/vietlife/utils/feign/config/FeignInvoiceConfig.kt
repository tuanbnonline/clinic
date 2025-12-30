package vn.vietlife.utils.feign.config

import feign.RequestInterceptor
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean

class FeignInvoiceConfig(

    @param:Value("\${invoice.api.token}")
    private val apiToken: String?,
) {

    @Bean
    fun invoiceAuthInterceptor(): RequestInterceptor {
        return RequestInterceptor { template ->
            apiToken?.let {
                template.header("X-Internal-Authorization", it)
            }
        }
    }
}