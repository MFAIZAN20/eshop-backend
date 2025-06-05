package com.example.eshop.service

import com.example.eshop.dto.CreateReviewRequest
import com.example.eshop.dto.ReviewDto
import com.example.eshop.repository.ReviewRepository
import com.example.eshop.repository.StoreRepository
import com.example.eshop.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException

@Service
class ReviewService(
    private val reviewRepository: ReviewRepository,
    private val storeRepository: StoreRepository,
    private val userRepository: UserRepository
) {
    @Transactional
    fun createReview(userId: Long?, request: CreateReviewRequest): ReviewDto {
        if (userId == null) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "User must be authenticated to submit a review")
        }
        if (request.rating !in 1..5) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Rating must be between 1 and 5")
        }
        val blockedWords = listOf("spam", "scam", "fraud")
        if (blockedWords.any { word -> request.comment.contains(word, ignoreCase = true) }) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Inappropriate content detected")
        }
        val store = storeRepository.findById(request.storeId).orElseThrow()
        val user = userRepository.findById(userId).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "User $userId not found")
        }
        val existingReview = reviewRepository.findByStoreAndUser(store, user)
        if (existingReview != null) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "You already reviewed this store")
        }
        val saved = reviewRepository.save(
            com.example.eshop.entity.ReviewEntity(
                store = store,
                user = user,
                rating = request.rating,
                comment = request.comment
            )
        )
        return saved.toDto()
    }

    fun listStoreReviews(storeId: Long): List<ReviewDto> {
        val store = storeRepository.findById(storeId).orElse(null) ?: return emptyList()
        return reviewRepository.findByStore(store).map { it.toDto() }
    }

    private fun com.example.eshop.entity.ReviewEntity.toDto() = ReviewDto(
        id = id,
        storeId = store?.id ?: 0,
        userId = user?.id,
        rating = rating,
        comment = comment
    )
}
