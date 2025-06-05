package com.example.eshop.controller

import com.example.eshop.dto.ImageUploadResponse
import com.example.eshop.dto.ProductDto
import com.example.eshop.dto.ReviewDto
import com.example.eshop.service.ProductService
import com.example.eshop.service.ReviewService
import com.example.eshop.repository.UserRepository
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.User
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/products")
class ProductController(
    private val productService: ProductService,
    private val reviewService: ReviewService,
    private val userRepository: UserRepository
) {

    @GetMapping
    fun listProducts(): ResponseEntity<List<ProductDto>> = ResponseEntity.ok(productService.listProducts())

    @GetMapping("/{id}")
    fun getProduct(@PathVariable id: Long): ResponseEntity<ProductDto> {
        val product = productService.listProducts().firstOrNull { it.id == id } ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(product)
    }

    @GetMapping("/search")
    fun searchProducts(
        @RequestParam(required = false) query: String?,
        @RequestParam(required = false) categories: String?,
        @RequestParam(required = false) minPrice: Double?,
        @RequestParam(required = false) maxPrice: Double?,
        @RequestParam(required = false) minRating: Double?,
        @RequestParam(required = false) userLat: Double?,
        @RequestParam(required = false) userLon: Double?,
        @RequestParam(required = false) maxDistanceKm: Double?,
        @RequestParam(required = false) sortBy: String?,
        @RequestParam(required = false) preferredStoreIds: String?
    ): ResponseEntity<List<ProductDto>> {
        val categoryList = categories
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            ?: emptyList()

        val preferredStores = preferredStoreIds
            ?.split(",")
            ?.mapNotNull { it.toLongOrNull() }
            ?: emptyList()

        val results = productService.searchProducts(
            query = query,
            categories = categoryList,
            minPrice = minPrice,
            maxPrice = maxPrice,
            minRating = minRating,
            userLat = userLat,
            userLon = userLon,
            maxDistanceKm = maxDistanceKm,
            sortBy = sortBy,
            preferredStoreIds = preferredStores
        )
        return ResponseEntity.ok(results)
    }

    @PostMapping("/{id}/reviews")
    fun submitReview(
        @AuthenticationPrincipal principal: User?,
        @PathVariable id: Long,
        @RequestParam rating: Int,
        @RequestParam comment: String
    ): ResponseEntity<ReviewDto> {
        val email = principal?.username ?: return ResponseEntity.status(401).build()
        val user = userRepository.findByEmail(email.lowercase()).orElse(null) ?: return ResponseEntity.status(404).build()
        val storeId = productService.listProducts().firstOrNull { it.id == id }?.storeId ?: return ResponseEntity.notFound().build()
        val review = reviewService.createReview(
            userId = user.id,
            request = com.example.eshop.dto.CreateReviewRequest(storeId = storeId, rating = rating, comment = comment)
        )
        return ResponseEntity.ok(review)
    }

    @PostMapping("/{id}/image")
    fun uploadImage(@PathVariable id: Long, @RequestParam("image") image: MultipartFile): ResponseEntity<ImageUploadResponse> {
        val url = "https://example.com/products/$id/${image.originalFilename ?: "image.jpg"}"
        return ResponseEntity.ok(ImageUploadResponse(imageUrl = url))
    }
}
