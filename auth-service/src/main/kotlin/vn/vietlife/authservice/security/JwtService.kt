package vn.vietlife.authservice.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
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

    fun generateAccessToken(expirationDate: Date, userDetails: AuthenticatedUserDetails): String {
        return Jwts.builder()
            .id(UUID.randomUUID().toString())
            .subject(userDetails.userId.toString())
            .claim("username", userDetails.username)
            .claim("roles", userDetails.authorities.map { it.authority })
            .claim("locale", userDetails.locale?.value)
            .claim("siteId", userDetails.siteId)
            .issuedAt(Date())
            .expiration(expirationDate)
            .signWith(key, Jwts.SIG.HS512)
            .compact()
    }

    fun generateRefreshToken(userDetails: AuthenticatedUserDetails): String {
        return Jwts.builder()
            .id(UUID.randomUUID().toString())
            .subject(userDetails.userId.toString())
            .claim("siteId", userDetails.siteId)
            .issuedAt(Date())
            .expiration(Date(System.currentTimeMillis() + refreshExpirationMs))
            .signWith(key, Jwts.SIG.HS512)
            .compact()
    }

    fun parseToken(token: String): Claims {
        val jwt = if (token.startsWith("Bearer ", ignoreCase = true)) {
            token.substring(7)
        } else {
            token
        }

        return Jwts.parser().clockSkewSeconds(60).verifyWith(key).build().parseSignedClaims(jwt).payload
    }

    fun extractUsername(token: String): String {
        val claims = parseToken(token)
        return claims["username"] as? String ?: ""
    }

    fun extractUserId(token: String): UUID {
        val claims = parseToken(token)
        return UUID.fromString(claims.subject)
    }

    fun extractExpirationAt(token: String): Date {
        val claims = parseToken(token)
        return claims.expiration
    }

    fun getExpirationDate(): Date {
        return Date(System.currentTimeMillis() + jwtExpirationMs)
    }
}
