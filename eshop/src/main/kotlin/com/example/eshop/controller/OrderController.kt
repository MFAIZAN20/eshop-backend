package com.example.eshop.controller

import com.example.eshop.dto.DriverStatsDto
import com.example.eshop.dto.OrderDto
import com.example.eshop.dto.UpdateOrderStatusRequest
import com.example.eshop.dto.OrderBatchResponse
import com.example.eshop.dto.AcceptOrderRequest
import com.example.eshop.dto.CreateOrderRequest
import com.example.eshop.service.OrderService
import com.example.eshop.service.UserService
import com.example.eshop.repository.UserRepository
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.User
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api")
class OrderController(
    private val orderService: OrderService,
    private val userRepository: UserRepository,
    private val userService: UserService
) {

    @PostMapping("/orders")
    fun createOrder(
        @AuthenticationPrincipal principal: Any?,
        @RequestBody request: CreateOrderRequest
    ): ResponseEntity<OrderDto> {
        val email = when (principal) {
            is User -> principal.username
            is String -> principal
            else -> null
        } ?: return ResponseEntity.status(401).build()
        val roles = when (principal) {
            is User -> principal.authorities.joinToString(",") { it.authority }
            else -> "ROLE_USER"
        }
        val user = userRepository.findByEmail(email.lowercase()).orElse(null)
            ?: userService.ensureUserFromPrincipal(email, roles)
        val order = orderService.createOrder(userId = user.id, request = request)
        return ResponseEntity.ok(order)
    }

    @PostMapping("/orders/split")
    fun createSplitOrders(
        @AuthenticationPrincipal principal: Any?,
        @RequestBody request: CreateOrderRequest
    ): ResponseEntity<OrderBatchResponse> {
        val email = when (principal) {
            is User -> principal.username
            is String -> principal
            else -> null
        } ?: return ResponseEntity.status(401).build()
        val roles = when (principal) {
            is User -> principal.authorities.joinToString(",") { it.authority }
            else -> "ROLE_USER"
        }
        val user = userRepository.findByEmail(email.lowercase()).orElse(null)
            ?: userService.ensureUserFromPrincipal(email, roles)
        val orders = orderService.createOrdersSplitByStore(userId = user.id, request = request)
        return ResponseEntity.ok(OrderBatchResponse(orders))
    }

    @GetMapping("/orders/{id}")
    fun getOrder(@PathVariable id: Long): ResponseEntity<OrderDto> {
        val order = orderService.getOrder(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(order)
    }

    @GetMapping("/orders/user/{userId}")
    fun getOrdersForUser(@PathVariable userId: Long): ResponseEntity<List<OrderDto>> =
        ResponseEntity.ok(orderService.listOrdersForUser(userId))

    @GetMapping("/orders/driver/{driverId}")
    fun getOrdersForDriver(@PathVariable driverId: Long): ResponseEntity<List<OrderDto>> =
        ResponseEntity.ok(orderService.listOrdersForDriver(driverId))

    @PutMapping("/orders/{id}/status")
    fun updateStatus(@PathVariable id: Long, @RequestBody request: UpdateOrderStatusRequest): ResponseEntity<OrderDto> {
        val order = orderService.updateStatus(id, request.status) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(order)
    }

    @GetMapping("/orders/available")
    fun availableOrders(): ResponseEntity<List<OrderDto>> = ResponseEntity.ok(orderService.listAvailableOrders())

    @GetMapping("/orders/driver/opportunities")
    fun driverOpportunities(): ResponseEntity<List<OrderDto>> = ResponseEntity.ok(orderService.listAvailableOrders())

    @PutMapping("/orders/{id}/accept")
    fun acceptOrder(@PathVariable id: Long, @RequestBody @Suppress("UNUSED_PARAMETER") request: AcceptOrderRequest): ResponseEntity<OrderDto> {
        val order = orderService.acceptOrder(id, driverId = null) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(order)
    }

    @GetMapping("/driver/stats")
    fun driverStats(): ResponseEntity<DriverStatsDto> =
        ResponseEntity.ok(DriverStatsDto(completedOrders = 5, earnings = 120.5))

    // Store actions
    @PostMapping("/orders/{id}/store/accept")
    fun storeAccept(
        @AuthenticationPrincipal principal: User?,
        @PathVariable id: Long,
        @RequestBody(required = false) request: AcceptOrderRequest?
    ): ResponseEntity<OrderDto> {
        val email = principal?.username ?: return ResponseEntity.status(401).build()
        val user = userRepository.findByEmail(email.lowercase()).orElse(null) ?: return ResponseEntity.status(404).build()
        val accepted = request?.accepted ?: true
        val order = if (accepted) {
            orderService.storeAccept(id, user.id)
        } else {
            orderService.storeReject(id, user.id, reason = "Rejected by store")
        } ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(order)
    }

    @PostMapping("/orders/{id}/store/ready")
    fun markReady(
        @AuthenticationPrincipal principal: User?,
        @PathVariable id: Long
    ): ResponseEntity<OrderDto> {
        val email = principal?.username ?: return ResponseEntity.status(401).build()
        val user = userRepository.findByEmail(email.lowercase()).orElse(null) ?: return ResponseEntity.status(404).build()
        val order = orderService.markReadyForPickup(id, user.id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(order)
    }

    // Driver claims
    @PostMapping("/orders/{id}/driver/claim")
    fun claim(
        @AuthenticationPrincipal principal: User?,
        @PathVariable id: Long
    ): ResponseEntity<Map<String, Any>> {
        val email = principal?.username ?: return ResponseEntity.status(401).build()
        val driver = userRepository.findByEmail(email.lowercase()).orElse(null) ?: return ResponseEntity.status(404).build()
        val claim = orderService.driverClaim(id, driver.id) ?: return ResponseEntity.badRequest().build()
        return ResponseEntity.ok(mapOf("claimId" to claim.id, "status" to claim.status))
    }

    @PostMapping("/orders/{orderId}/claims/{claimId}/approve")
    fun approveClaim(
        @AuthenticationPrincipal principal: User?,
        @PathVariable orderId: Long,
        @PathVariable claimId: Long
    ): ResponseEntity<OrderDto> {
        val email = principal?.username ?: return ResponseEntity.status(401).build()
        val storeUser = userRepository.findByEmail(email.lowercase()).orElse(null) ?: return ResponseEntity.status(404).build()
        val order = orderService.approveDriverClaim(orderId, claimId, storeUser.id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(order)
    }
}
