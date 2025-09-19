//package vn.vietlife.utils.feign.config
//
//import feign.RequestInterceptor
//import feign.RequestTemplate
//import org.springframework.context.annotation.Bean
//import org.springframework.context.annotation.Configuration
//import vn.vietlife.utils.RequestUtils
//
//@Configuration
//class FeignConfig(
//    private val requestUtils: RequestUtils
//) {
////    @Bean
////    fun requestInterceptor(): RequestInterceptor {
////        return RequestInterceptor { template: RequestTemplate ->
////            requestUtils.getHeaders().forEach { (k, v) ->
////                template.header(k, v)
////            }
////        }
////    }
//}
