package com.example.eshop.security

import com.example.eshop.service.UserService
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val jwtUtil: JwtUtil,
    private val userService: UserService
) : OncePerRequestFilter() {

    override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, filterChain: FilterChain) {
        val authHeader = request.getHeader(HttpHeaders.AUTHORIZATION)
        val token = authHeader?.takeIf { it.startsWith("Bearer ") }?.substringAfter("Bearer ")

        if (token != null && SecurityContextHolder.getContext().authentication == null) {
            try {
                if (jwtUtil.validateToken(token)) {
                    val username = jwtUtil.extractUsername(token)
                    val roles = jwtUtil.extractRoles(token)
                    val authorities = roles.split(',').filter { it.isNotBlank() }.map { SimpleGrantedAuthority(it.trim()) }
                    val auth = UsernamePasswordAuthenticationToken(username, null, authorities)
                    auth.details = WebAuthenticationDetailsSource().buildDetails(request)
                    SecurityContextHolder.getContext().authentication = auth
                }
            } catch (_: Exception) {
                // Ignore and continue filter chain; request will be unauthenticated
            }
        }

        filterChain.doFilter(request, response)
    }
}
