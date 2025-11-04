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
            .route(
                "auth-service"
            ) { r: PredicateSpec ->
                r.path("/auth-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://auth-service")
            }
            .route(
                "admin-service"
            ) { r: PredicateSpec ->
                r.path("/admin-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://admin-service")
            }
            .route(
                "outpatient-service"
            ) { r: PredicateSpec ->
                r.path("/outpatient-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://outpatient-service")
            }
            .route(
                "pharma-service"
            ) { r: PredicateSpec ->
                r.path("/pharma-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://pharma-service")
            }
            .route(
                "customer-service"
            ) { r: PredicateSpec ->
                r.path("/customer-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://customer-service")
            }
            .route(
                "payment-service"
            ) { r: PredicateSpec ->
                r.path("/payment-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://payment-service")
            }
            .route(
                "file-service"
            ) { r: PredicateSpec ->
                r.path("/file-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://file-service")
            }
            .route(
                "mobile-api-service"
            ) { r: PredicateSpec ->
                r.path("/mobile/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://mobile-api-service")
            }
            .route(
                "lis-service"
            ) { r: PredicateSpec ->
                r.path("/lis-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://lis-service")
            }
            .route(
                "file-service"
            ) { r: PredicateSpec ->
                r.path("/file-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://file-service")
            }
            .route(
                "paraclinical-service"
            ) { r: PredicateSpec ->
                r.path("/paraclinical-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("lb://paraclinical-service")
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
                    .uri("lb://log-service")
            }
            .build()
    }
}