package com.example.eshop.controller

import com.example.eshop.dto.ReviewDto
import com.example.eshop.dto.StoreDto
import com.example.eshop.service.ReviewService
import com.example.eshop.service.StoreService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/stores")
class StoreController(
    private val storeService: StoreService,
    private val reviewService: ReviewService
) {

    @GetMapping
    fun listStores(): ResponseEntity<List<StoreDto>> = ResponseEntity.ok(storeService.listStores())

    @GetMapping("/{id}/products")
    fun getStoreProducts(@PathVariable id: Long) =
        ResponseEntity.ok(storeService.getProductsForStore(id))

    @GetMapping("/{id}/reviews")
    fun getStoreReviews(@PathVariable id: Long): ResponseEntity<List<ReviewDto>> {
        return ResponseEntity.ok(reviewService.listStoreReviews(id))
    }

    @GetMapping("/nearby")
    fun nearbyStores(
        @RequestParam userLat: Double?,
        @RequestParam userLon: Double?,
        @RequestParam(required = false) maxDistanceKm: Double?,
        @RequestParam(required = false) minRating: Double?
    ): ResponseEntity<List<StoreDto>> {
        if (userLat == null || userLon == null) {
            return ResponseEntity.badRequest().build()
        }
        val stores = storeService.nearbyStores(
            userLat = userLat,
            userLon = userLon,
            maxDistanceKm = maxDistanceKm,
            minRating = minRating
        )
        return ResponseEntity.ok(stores)
    }
}
