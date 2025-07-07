package vn.vietlife.gateway.service

import io.jsonwebtoken.Claims
import io.jsonwebtoken.ExpiredJwtException
import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets
import java.util.*

@Component
class JwtService(
    @Value("\${jwt.secret}") private val jwtSecret: String,
) {
    private val key = Keys.hmacShaKeyFor(jwtSecret.toByteArray(StandardCharsets.UTF_8))

    fun parseToken(token: String): Claims {
        val jwt = if (token.startsWith("Bearer ", ignoreCase = true)) {
            token.substring(7)
        } else {
            token
        }

        return Jwts.parserBuilder()
            .setSigningKey(key)
            .build()
            .parseClaimsJws(jwt)
            .body
    }

    fun extractUsername(token: String): String {
        val claims = parseToken(token)
        return claims.subject
    }

    fun validateToken(token: String): Boolean {
        return try {
            val claims = parseToken(token)
            !claims.expiration.before(Date())
        } catch (e: ExpiredJwtException) {
            println("Token expired: ${e.message}")
            false
        } catch (e: JwtException) {
            println("Invalid token: ${e.message}")
            false
        } catch (e: Exception) {
            println("Unexpected error validating token: ${e.message}")
            false
        }
    }

}
