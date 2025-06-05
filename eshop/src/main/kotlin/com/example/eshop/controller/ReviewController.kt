package com.example.eshop.controller

import com.example.eshop.dto.CreateReviewRequest
import com.example.eshop.dto.ReviewDto
import com.example.eshop.service.ReviewService
import com.example.eshop.repository.UserRepository
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.User
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/reviews")
class ReviewController(
    private val reviewService: ReviewService,
    private val userRepository: UserRepository
) {

    @PostMapping
    fun createReview(
        @AuthenticationPrincipal principal: User?,
        @RequestBody request: CreateReviewRequest
    ): ResponseEntity<ReviewDto> {
        val email = principal?.username ?: return ResponseEntity.status(401).build()
        val user = userRepository.findByEmail(email.lowercase()).orElse(null) ?: return ResponseEntity.status(404).build()
        val review = reviewService.createReview(userId = user.id, request = request)
        return ResponseEntity.ok(review)
    }
}
