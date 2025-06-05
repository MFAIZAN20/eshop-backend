package com.example.eshop.controller

import com.example.eshop.entity.UserEntity
import com.example.eshop.repository.UserRepository
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.User
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/user")
class AccountController(
    private val userRepository: UserRepository
) {

    @GetMapping("/me")
    fun me(@AuthenticationPrincipal principal: User?): ResponseEntity<UserEntity> {
        val email = principal?.username ?: return ResponseEntity.status(401).build()
        val user = userRepository.findByEmail(email.lowercase()).orElse(null) ?: return ResponseEntity.status(404).build()
        return ResponseEntity.ok(user)
    }
}
