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

    // Generate Access Token
    fun generateAccessToken(userDetails: AuthenticatedUserDetails): String {
        return Jwts.builder()
            .setSubject(userDetails.username)
            .claim("roles", userDetails.authorities)
            .claim("locale", userDetails.locale?.value)
            .claim("siteId", userDetails.siteId)
            .setIssuedAt(Date())
            .setExpiration(Date(System.currentTimeMillis() + jwtExpirationMs))
            .signWith(key, SignatureAlgorithm.HS512)
            .compact()
    }

    // Generate Refresh Token
    fun generateRefreshToken(userDetails: AuthenticatedUserDetails): String {
        return Jwts.builder()
            .setSubject(userDetails.username)
            .setIssuedAt(Date())
            .setExpiration(Date(System.currentTimeMillis() + refreshExpirationMs))
            .signWith(key, SignatureAlgorithm.HS512)
            .compact()
    }

    // Parse the JWT Token and retrieve claims
    fun parseToken(token: String): Claims {
        val jwt = if (token.startsWith("Bearer ", ignoreCase = true)) {
            token.substring(7)  // Bỏ "Bearer " (dài 7 ký tự)
        } else {
            token
        }

        return Jwts.parserBuilder()  // Use the parserBuilder() method
            .setSigningKey(key)  // Provide the secret key used to sign the JWT
            .build()
            .parseClaimsJws(jwt)  // Parse the token and get the claims
            .body  // Get the claims from the JWT
    }

    // Example of getting a claim (like username) from the parsed token
    fun extractUsername(token: String): String {
        val claims = parseToken(token)
        return claims.subject  // Return the 'subject' claim (the username)
    }

    // Validate JWT token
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
