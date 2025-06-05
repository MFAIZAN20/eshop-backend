package com.example.eshop.controller

import com.example.eshop.dto.CartDto
import com.example.eshop.dto.RemoveFromCartRequest
import com.example.eshop.dto.UpdateCartRequest
import com.example.eshop.service.CartService
import com.example.eshop.repository.UserRepository
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.User
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/cart")
class CartController(
    private val cartService: CartService,
    private val userRepository: UserRepository
) {

    @GetMapping
    fun getCart(
        @AuthenticationPrincipal principal: Any?,
        @RequestParam("userId", required = false) userId: Long?
    ): ResponseEntity<CartDto> {
        val resolvedUserId = resolveUserId(principal, userId) ?: return ResponseEntity.status(401).build()
        return ResponseEntity.ok(cartService.getCart(resolvedUserId))
    }

    @PostMapping("/add")
    fun addToCart(
        @AuthenticationPrincipal principal: Any?,
        @RequestParam("userId", required = false) userId: Long?,
        @RequestParam("productId") productId: Long,
        @RequestParam("quantity") quantity: Int
    ): ResponseEntity<CartDto> {
        val resolvedUserId = resolveUserId(principal, userId) ?: return ResponseEntity.status(401).build()
        return ResponseEntity.ok(cartService.addToCart(resolvedUserId, productId, quantity))
    }

    @PutMapping("/update")
    fun updateCart(
        @AuthenticationPrincipal principal: Any?,
        @RequestBody request: UpdateCartRequest
    ): ResponseEntity<CartDto> {
        val resolvedUserId = resolveUserId(principal, request.userId) ?: return ResponseEntity.status(401).build()
        return ResponseEntity.ok(cartService.updateCart(resolvedUserId, request))
    }

    @DeleteMapping("/remove")
    fun removeFromCart(
        @AuthenticationPrincipal principal: Any?,
        @RequestBody(required = false) request: RemoveFromCartRequest?,
        @RequestParam(required = false) itemId: Long?,
        @RequestParam(required = false) userId: Long?
    ): ResponseEntity<CartDto> {
        val targetItemId = request?.itemId ?: itemId
        val resolvedUserId = resolveUserId(principal, request?.userId ?: userId) ?: return ResponseEntity.status(401).build()
        if (targetItemId == null) return ResponseEntity.badRequest().build()
        val effectiveRequest = RemoveFromCartRequest(itemId = targetItemId, userId = resolvedUserId)
        return ResponseEntity.ok(cartService.removeFromCart(resolvedUserId, effectiveRequest))
    }

    private fun resolveUserId(principal: Any?, fallback: Long?): Long? {
        val email = when (principal) {
            is User -> principal.username
            is String -> principal
            else -> null
        }
        if (!email.isNullOrBlank()) {
            val user = userRepository.findByEmail(email.lowercase()).orElse(null)
            if (user != null) return user.id
        }
        return fallback
    }
}
