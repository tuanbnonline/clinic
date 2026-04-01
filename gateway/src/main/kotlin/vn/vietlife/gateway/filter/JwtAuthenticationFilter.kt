package vn.vietlife.gateway.filter

import org.springframework.cloud.gateway.filter.GatewayFilterChain
import org.springframework.cloud.gateway.filter.GlobalFilter
import org.springframework.core.annotation.Order
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.util.AntPathMatcher
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Mono
import vn.vietlife.gateway.constant.ExcludedPaths
import vn.vietlife.gateway.service.JwtService
import java.util.UUID


@Component
@Order(-1)
class JwtAuthenticationFilter(
    private val jwtService: JwtService
) : GlobalFilter {

    private val excludedPaths =
        listOf(
            "/auth-service/api/v1/auth/**",
            "/**/v1/api-docs",
            "/admin-service/api/v1/public/**",
            "/file-service/api/v1/public/**",
        ) + ExcludedPaths.MobilePath.all()
    private val matcher = AntPathMatcher()

    override fun filter(exchange: ServerWebExchange, chain: GatewayFilterChain): Mono<Void> {
        val request = exchange.request
        val path = request.path.toString()

        if (excludedPaths.any { matcher.match(it, path) }) {
            return chain.filter(exchange)
        }

        val authHeader = request.headers.getFirst("Authorization")

        if (authHeader.isNullOrBlank() || !authHeader.startsWith("Bearer ")) {
            return unauthorized(exchange, "Missing or malformed token")
        }

        val token = authHeader.substring(7)

        return try {
            if (!jwtService.validateToken(token)) {
                return unauthorized(exchange, "Invalid token")
            }

            val claims = jwtService.parseToken(token)
            val userId = claims.subject
            val siteId = claims["siteId"].toString()
            val username = claims["username"].toString()
            val menuId = request.headers.getFirst("X-Menu-Id")
            val mutatedRequest = exchange.request.mutate()
                .header("X-User-Id", userId)
                .header("X-Site-Id", siteId)
                .header("X-Username", username)
                .header("X-Menu-Id", menuId)
                .header("X-Trace-Id", UUID.randomUUID().toString())
                .build()

            val mutatedExchange = exchange.mutate()
                .request(mutatedRequest)
                .build()

            chain.filter(mutatedExchange)

        } catch (e: Exception) {
            unauthorized(exchange, "Token processing error")
        }
    }

    private fun unauthorized(exchange: ServerWebExchange, message: String): Mono<Void> {
        val response = exchange.response
        response.statusCode = HttpStatus.UNAUTHORIZED
        response.headers.contentType = MediaType.APPLICATION_JSON

        val body = response.bufferFactory().wrap(
            """
            {
              "status": 401,
              "code": "UNAUTHORIZED",
              "message": "$message",
              "data": null
            }
            """.trimIndent().toByteArray()
        )

        return response.writeWith(Mono.just(body))
    }
}