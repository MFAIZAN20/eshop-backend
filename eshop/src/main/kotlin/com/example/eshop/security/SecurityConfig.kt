package com.example.eshop.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import com.example.eshop.repository.UserRepository

@Configuration
@EnableMethodSecurity
class SecurityConfig {

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun userDetailsService(userRepository: UserRepository): UserDetailsService =
        UserDetailsService { username ->
            val user = userRepository.findByEmail(username.lowercase())
                .orElseThrow { UsernameNotFoundException("User not found") }
            org.springframework.security.core.userdetails.User(
                user.email,
                user.password,
                user.roles.split(',').map { org.springframework.security.core.authority.SimpleGrantedAuthority(it.trim()) }
            )
        }

    @Bean
    fun authenticationManager(config: AuthenticationConfiguration): AuthenticationManager = config.authenticationManager

    @Bean
    fun filterChain(
        http: HttpSecurity,
        jwtAuthenticationFilter: JwtAuthenticationFilter
    ): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests { auth ->
                auth
                    .requestMatchers("/api/auth/**", "/auth/**").permitAll()
                    .requestMatchers("/api/stores/**").permitAll()
                    .requestMatchers("/api/products/**").permitAll()
                    .requestMatchers("/api/promotions/**").permitAll()
                    .requestMatchers("/api/users/register", "/api/users/register-with-role").permitAll()
                    .requestMatchers("/api/orders/{id}/store/**").hasRole("STORE_OWNER")
                    .requestMatchers("/api/orders/{id}/driver/**").hasRole("DRIVER")
                    .requestMatchers("/api/orders/driver/**").hasRole("DRIVER")
                    .requestMatchers("/api/orders/available").hasRole("DRIVER")
                    .requestMatchers("/api/orders/**").authenticated()
                    .requestMatchers("/api/cart/**").authenticated()
                    .requestMatchers("/api/users/**").authenticated()
                    .requestMatchers("/api/reviews/**").authenticated()
                    .requestMatchers("/api/notifications/**").authenticated()
                    .anyRequest().authenticated()
            }
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)

        return http.build()
    }
}
