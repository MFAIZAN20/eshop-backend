package com.example.eshop.controller

import com.example.eshop.dto.AuthResponse
import com.example.eshop.dto.LoginRequest
import com.example.eshop.dto.RegisterRequest
import com.example.eshop.service.UserService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.User
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val userService: UserService
) {

    @PostMapping("/register")
    fun register(@RequestBody request: RegisterRequest): ResponseEntity<Any> {
        return try {
            val response = userService.register(request)
            ResponseEntity.ok(response)
        } catch (ex: ResponseStatusException) {
            ResponseEntity.status(ex.statusCode).body(mapOf("message" to (ex.reason ?: "Registration failed")))
        }
    }

    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): ResponseEntity<Any> {
        return try {
            val response = userService.login(request)
            ResponseEntity.ok(response)
        } catch (ex: ResponseStatusException) {
            ResponseEntity.status(ex.statusCode).body(mapOf("message" to (ex.reason ?: "Invalid email or password")))
        }
    }

    @GetMapping("/me")
    fun me(@AuthenticationPrincipal principal: User?): ResponseEntity<Map<String, Any>> {
        return if (principal != null) {
            ResponseEntity.ok(
                mapOf(
                    "email" to principal.username,
                    "roles" to principal.authorities.map { it.authority }
                )
            )
        } else {
            ResponseEntity.status(401).build()
        }
    }
}
