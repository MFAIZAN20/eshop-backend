package com.example.eshop.controller

import com.example.eshop.dto.PromoCodeRequest
import com.example.eshop.dto.PromotionDto
import com.example.eshop.service.PromotionService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/promotions")
class PromotionController(
    private val promotionService: PromotionService
) {

    @GetMapping
    fun list(@RequestParam(required = false) role: String?): ResponseEntity<List<PromotionDto>> =
        ResponseEntity.ok(promotionService.listPromotions(userRole = role))

    @GetMapping("/active")
    fun active(@RequestParam(required = false) role: String?): ResponseEntity<List<PromotionDto>> =
        ResponseEntity.ok(promotionService.getActivePromotions(userRole = role))

    @GetMapping("/{id}")
    fun byId(@PathVariable id: Long, @RequestParam(required = false) role: String?): ResponseEntity<PromotionDto> {
        val promo = promotionService.getPromotion(id, userRole = role) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(promo)
    }

    @PostMapping("/apply")
    fun applyCode(
        @RequestBody request: PromoCodeRequest,
        @RequestParam(required = false) role: String?
    ): ResponseEntity<PromotionDto> {
        val promo = promotionService.applyPromo(request, userRole = role) ?: return ResponseEntity.badRequest().build()
        return ResponseEntity.ok(promo)
    }
}
