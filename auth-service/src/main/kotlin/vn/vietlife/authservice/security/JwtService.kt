package vn.vietlife.authservice.security

import io.jsonwebtoken.*
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Component
import vn.vietlife.authservice.payload.response.AuthenticatedUserDetails
import java.nio.charset.StandardCharsets
import java.util.*


@Component
class JwtService(
    @Value("\${jwt.secret}") private val jwtSecret: String,
    @Value("\${jwt.expirationMilliseconds}") private val jwtExpirationMs: Long,
    @Value("\${jwt.refreshExpirationMilliseconds}") private val refreshExpirationMs: Long
) {
    private val key = Keys.hmacShaKeyFor(jwtSecret.toByteArray(StandardCharsets.UTF_8))

    fun generateAccessToken(userDetails: AuthenticatedUserDetails): String {
        return Jwts.builder()
            .setSubject(userDetails.userId.toString())
            .claim("username", userDetails.username)
            .claim("roles", userDetails.authorities.map { it.authority })
            .claim("locale", userDetails.locale?.value)
            .claim("siteId", userDetails.siteId)
            .claim("departmentId", userDetails.departmentId)
            .setIssuedAt(Date())
            .setExpiration(Date(System.currentTimeMillis() + jwtExpirationMs))
            .signWith(key, SignatureAlgorithm.HS512)
            .compact()
    }

    fun generateRefreshToken(userDetails: AuthenticatedUserDetails): String {
        return Jwts.builder()
            .setSubject(userDetails.username)
            .setIssuedAt(Date())
            .setExpiration(Date(System.currentTimeMillis() + refreshExpirationMs))
            .signWith(key, SignatureAlgorithm.HS512)
            .compact()
    }

    fun parseToken(token: String): Claims {
        val jwt = if (token.startsWith("Bearer ", ignoreCase = true)) {
            token.substring(7)
        } else {
            token
        }

        return Jwts.parserBuilder()
            .setAllowedClockSkewSeconds(60)
            .setSigningKey(key)
            .build()
            .parseClaimsJws(jwt)
            .body
    }

    fun extractUsername(token: String): String {
        val claims = parseToken(token)
        return claims["username"] as? String ?: ""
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

    fun isTokenValid(token: String, userDetails: UserDetails): Boolean {
        val username = extractUsername(token)
        return username == userDetails.username && validateToken(token)
    }
}
