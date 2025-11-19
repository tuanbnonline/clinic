package vn.vietlife.utils.feign.config

import feign.RequestInterceptor
import feign.RequestTemplate
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import vn.vietlife.utils.RequestUtils

@Configuration
class FeignConfig(
    private val requestUtils: RequestUtils,
) {
    @Bean
    fun requestInterceptor(): RequestInterceptor {

        return RequestInterceptor { template: RequestTemplate ->

            val existingHeaders = template.headers().mapKeys { it.key.lowercase() }

            requestUtils.getHeaders().forEach { (k, v) ->

                if (!existingHeaders.containsKey(k.lowercase())) {
                    // chỉ thêm nếu chưa tồn tại
                    template.header(k, v)
                }
            }
        }
    }
}
