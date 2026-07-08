package vn.vietlife.gateway.config

import org.springframework.cloud.gateway.route.RouteLocator
import org.springframework.cloud.gateway.route.builder.PredicateSpec
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration


@Configuration
class GatewayConfig {

    @Bean
    fun customRouteLocator(builder: RouteLocatorBuilder): RouteLocator {
        return builder.routes()
            // P1: auth/file/log đã hợp nhất vào platform-service — giữ nguyên prefix cũ,
            // chỉ đổi đích đến để frontend không phải thay đổi.
            .route(
                "auth-service"
            ) { r: PredicateSpec ->
                r.path("/auth-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://platform-service")
            }
            .route(
                "admin-service"
            ) { r: PredicateSpec ->
                r.path("/admin-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://his-core") // P3
            }
            .route(
                "outpatient-service"
            ) { r: PredicateSpec ->
                // P2: outpatient + payment hợp nhất vào his-core — giữ nguyên prefix cũ
                r.path("/outpatient-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://his-core")
            }
            .route(
                "pharma-service"
            ) { r: PredicateSpec ->
                r.path("/pharma-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://his-core") // P3
            }
            .route(
                "customer-service"
            ) { r: PredicateSpec ->
                r.path("/customer-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://his-core") // P3
            }
            .route(
                "payment-service"
            ) { r: PredicateSpec ->
                r.path("/payment-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://his-core")
            }
            .route(
                "file-service"
            ) { r: PredicateSpec ->
                r.path("/file-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://platform-service")
            }
            .route(
                "lis-service"
            ) { r: PredicateSpec ->
                r.path("/lis-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://lis-service")
            }
            .route(
                "paraclinical-service"
            ) { r: PredicateSpec ->
                r.path("/paraclinical-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://his-core") // P3
            }
            .route(
                "report-service"
            ) { r: PredicateSpec ->
                r.path("/report-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://report-service")
            }
            .route(
                "log-service"
            ) { r: PredicateSpec ->
                r.path("/log-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://platform-service")
            }
            .build()
    }
}