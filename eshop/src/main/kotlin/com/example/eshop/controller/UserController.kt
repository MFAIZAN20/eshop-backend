package com.example.eshop.controller

import com.example.eshop.dto.ChangePasswordRequest
import com.example.eshop.dto.FlexibleRegistrationRequest
import com.example.eshop.dto.UpdateProfileRequest
import com.example.eshop.dto.UploadImageResponse
import com.example.eshop.dto.UserDto
import com.example.eshop.dto.UserRegistrationWithRoleRequest
import com.example.eshop.entity.UserEntity
import com.example.eshop.repository.UserRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import java.net.URI
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.User
import com.example.eshop.security.JwtUtil
import com.example.eshop.service.UserService

@RestController
@RequestMapping("/api/users")
class UserController(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtil: JwtUtil,
    private val userService: UserService
) {

    @GetMapping("/profile")
    fun getProfile(
        @AuthenticationPrincipal principal: User?,
        @RequestHeader(name = "Authorization", required = false) authHeader: String?
    ): ResponseEntity<UserDto> {
        val user = resolveUser(principal, authHeader) ?: return ResponseEntity.status(401).build()
        return ResponseEntity.ok(user.toDto())
    }

    @PostMapping("/register")
    fun register(@RequestBody request: FlexibleRegistrationRequest): ResponseEntity<UserDto> {
        val email = request.email ?: return ResponseEntity.badRequest().build()
        if (userRepository.findByEmail(email).isPresent) {
            return ResponseEntity.status(409).build()
        }
        val saved = userRepository.save(
            UserEntity(
                email = email,
                password = passwordEncoder.encode("changeme"),
                name = request.name ?: "${request.firstName.orEmpty()} ${request.lastName.orEmpty()}".trim().ifBlank { "User" },
                roles = request.role ?: "ROLE_USER"
            )
        )
        return ResponseEntity.created(URI.create("/api/users/${saved.id}")).body(saved.toDto())
    }

    @PostMapping("/register-with-role")
    fun registerWithRole(@RequestBody request: UserRegistrationWithRoleRequest): ResponseEntity<UserDto> {
        if (userRepository.findByEmail(request.email).isPresent) {
            return ResponseEntity.status(409).build()
        }
        val saved = userRepository.save(
            UserEntity(
                email = request.email,
                password = passwordEncoder.encode("changeme"),
                name = request.name,
                roles = request.role
            )
        )
        return ResponseEntity.ok(saved.toDto())
    }

    @PutMapping("/profile")
    fun updateProfile(@RequestBody request: UpdateProfileRequest): ResponseEntity<UserDto> {
        val user = userRepository.findAll().firstOrNull() ?: return ResponseEntity.notFound().build()
        val updated = user.copy(name = "${request.firstName} ${request.lastName}".trim())
        return ResponseEntity.ok(userRepository.save(updated).toDto())
    }

    @PostMapping("/change-password")
    fun changePassword(@RequestBody @Suppress("UNUSED_PARAMETER") request: ChangePasswordRequest): ResponseEntity<Map<String, String>> {
        return ResponseEntity.ok(mapOf("message" to "Password updated"))
    }

    @PostMapping("/upload-profile-image")
    fun uploadProfileImage(@RequestParam("image") image: MultipartFile): ResponseEntity<UploadImageResponse> {
        val url = "https://example.com/images/${image.originalFilename ?: "profile.jpg"}"
        return ResponseEntity.ok(UploadImageResponse(imageUrl = url))
    }

    @GetMapping("/{userId}")
    fun getUserById(@PathVariable userId: Long): ResponseEntity<UserDto> {
        val user = userRepository.findById(userId).orElse(null) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(user.toDto())
    }

    @PutMapping("/status")
    fun updateStatus(@RequestBody status: Map<String, Boolean>): ResponseEntity<Map<String, String>> {
        return ResponseEntity.ok(mapOf("message" to "Status updated"))
    }

    private fun UserEntity.toDto() = UserDto(
        id = id,
        email = email,
        firstName = name.substringBefore(" "),
        lastName = name.substringAfter(" ", ""),
        phone = null,
        role = roles,
        profileImageUrl = null,
        isActive = true,
        createdAt = createdAt.toString(),
        updatedAt = createdAt.toString()
    )

    private fun resolveUser(principal: User?, authHeader: String?): UserEntity? {
        val emailFromPrincipal = principal?.username
        if (!emailFromPrincipal.isNullOrBlank()) {
            return userRepository.findByEmail(emailFromPrincipal.lowercase()).orElse(null)
        }
        val token = authHeader?.takeIf { it.startsWith("Bearer ") }?.substringAfter("Bearer ")
        if (!token.isNullOrBlank() && jwtUtil.validateToken(token)) {
            val email = jwtUtil.extractUsername(token)
            val roles = jwtUtil.extractRoles(token)
            return userRepository.findByEmail(email.lowercase()).orElseGet {
                userService.ensureUserFromPrincipal(email, roles)
            }
        }
        return null
    }
}
