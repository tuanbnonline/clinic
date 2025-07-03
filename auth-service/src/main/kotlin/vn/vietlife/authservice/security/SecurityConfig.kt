package vn.vietlife.authservice.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val jwtAuthenticationFilter: JwtAuthenticationFilter
) {
    @Bean
    fun authenticationManager(auth: AuthenticationConfiguration): AuthenticationManager {
        return auth.authenticationManager
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder()  // or any encoder you're using
    }

    @Bean
    fun securityFilterChain(
        httpSecurity: HttpSecurity,
        restAuthenticationProvider: RestAuthenticationProvider
    ): SecurityFilterChain {
        httpSecurity
            .csrf { it.disable() }
//            .authorizeHttpRequests {
//                it
//                    .requestMatchers("/api/public/**").permitAll()
//                    .requestMatchers("/api/auth/**").permitAll()
//                    .anyRequest().authenticated()
//            }
            .authenticationProvider(restAuthenticationProvider)
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter::class.java
            )  // Add JWT filter before UsernamePasswordAuthenticationFilter

        return httpSecurity.build()
    }
}
