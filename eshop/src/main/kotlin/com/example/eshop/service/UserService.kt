package com.example.eshop.service

import com.example.eshop.dto.AuthResponse
import com.example.eshop.dto.LoginRequest
import com.example.eshop.dto.RegisterRequest
import com.example.eshop.dto.UserDto
import com.example.eshop.entity.UserEntity
import com.example.eshop.repository.UserRepository
import com.example.eshop.security.JwtUtil
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import org.springframework.http.HttpStatus

@Service
class UserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtil: JwtUtil
) {

    @Transactional
    fun register(request: RegisterRequest): AuthResponse {
        if (userRepository.findByEmail(request.email).isPresent) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Email already registered")
        }
        val hashed = passwordEncoder.encode(request.password)
        // Accept single role string from mobile client; normalize with ROLE_ prefix
        val normalizedRole = if (request.role.startsWith("ROLE_")) request.role else "ROLE_${request.role.uppercase()}"
        val rolesString = normalizedRole
        val saved = userRepository.save(
            UserEntity(
                email = request.email.lowercase(),
                password = hashed,
                name = request.name,
                roles = rolesString
            )
        )
        val token = jwtUtil.generateToken(saved.email, saved.roles)
        return AuthResponse(token, saved.toUserDto())
    }

    fun login(request: LoginRequest): AuthResponse {
        val user = userRepository.findByEmail(request.email.lowercase())
            .orElseThrow { ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password") }
        if (!passwordEncoder.matches(request.password, user.password)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password")
        }
        val token = jwtUtil.generateToken(user.email, user.roles)
        return AuthResponse(token, user.toUserDto())
    }

    fun loadUserByEmail(email: String): UserEntity? = userRepository.findByEmail(email.lowercase()).orElse(null)

    @Transactional
    fun ensureUserFromPrincipal(email: String, roles: String): UserEntity {
        val normalizedEmail = email.lowercase()
        val existing = userRepository.findByEmail(normalizedEmail).orElse(null)
        if (existing != null) return existing

        val normalizedRole = if (roles.startsWith("ROLE_")) roles else "ROLE_${roles.uppercase()}"
        return userRepository.save(
            UserEntity(
                email = normalizedEmail,
                password = passwordEncoder.encode("changeme"),
                name = normalizedEmail.substringBefore("@").ifBlank { "User" },
                roles = normalizedRole
            )
        )
    }

    private fun UserEntity.toUserDto(): UserDto {
        val firstName = name.substringBefore(" ").ifBlank { name }
        val lastName = name.substringAfter(" ", "")
        return UserDto(
            id = id,
            email = email,
            firstName = firstName,
            lastName = lastName,
            phone = null,
            role = roles,
            profileImageUrl = null,
            isActive = true,
            createdAt = createdAt.toString(),
            updatedAt = createdAt.toString()
        )
    }
}
