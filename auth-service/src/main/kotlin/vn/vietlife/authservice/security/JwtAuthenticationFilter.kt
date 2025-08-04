//package vn.vietlife.authservice.security
//
//import com.fasterxml.jackson.databind.ObjectMapper
//import jakarta.servlet.FilterChain
//import jakarta.servlet.http.HttpServletRequest
//import jakarta.servlet.http.HttpServletResponse
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
//import org.springframework.security.core.context.SecurityContextHolder
//import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
//import org.springframework.stereotype.Component
//import org.springframework.util.AntPathMatcher
//import org.springframework.web.filter.OncePerRequestFilter
//import vn.vietlife.authservice.service.UserService
//import vn.vietlife.utils.exception.ResponseCode
//import vn.vietlife.utils.payload.BaseResponse
//
//
//@Component
//class JwtAuthenticationFilter(
//    private val jwtService: JwtService,
//    private val userService: UserService
//) : OncePerRequestFilter() {
//    val matcher = AntPathMatcher()
//    val excludedPaths = listOf("/api/v1/auth/**", "/api/public/**")
//
//    override fun doFilterInternal(
//        request: HttpServletRequest,
//        response: HttpServletResponse,
//        filterChain: FilterChain
//    ) {
////        filterChain.doFilter(request, response)
//        val path = request.servletPath
//        if (excludedPaths.any { matcher.match(it, path) }) {
//            filterChain.doFilter(request, response)
//            return
//        }
//
//        val header = request.getHeader("Authorization")
//
//        // Check if the Authorization header exists and starts with "Bearer"
//        if (header != null && header.startsWith("Bearer ")) {
//            val token = header.substring(7) // Extract token from "Bearer <token>"
//
//            if (jwtService.validateToken(token)) {
//                // Get username from the token
//                val username = jwtService.extractUsername(token)
//
//                // Prevent re-authentication if already authenticated
//                if (SecurityContextHolder.getContext().authentication == null) {
//                    // Load user from DB (should implement UserDetailsService)
//                    val user = userService.loadUserByUsername(username)
//
//                    // Optional: validate token against user details
//                    if (jwtService.isTokenValid(token, user)) {
//                        val authentication = UsernamePasswordAuthenticationToken(
//                            user,
//                            null,
//                            user.authorities
//                        )
//                        authentication.details = WebAuthenticationDetailsSource().buildDetails(request)
//
//                        SecurityContextHolder.getContext().authentication = authentication
//                    }
//                }
//            }
//        } else {
//            val mapper = ObjectMapper()
//            response.writer.write(
//                mapper.writeValueAsString(
//                    BaseResponse(
//                        HttpServletResponse.SC_UNAUTHORIZED,
//                        ResponseCode.UNAUTHORIZED.code,
//                        "",
//                        null
//                    )
//                )
//            )
//            return
//        }
//
//        // Continue with the filter chain
//        filterChain.doFilter(request, response)
//    }
//}
