package com.example.eshop.service

import com.example.eshop.dto.*
import com.example.eshop.entity.*
import com.example.eshop.repository.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.OffsetDateTime
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException

@Service
class OrderService(
    private val orderRepository: OrderRepository,
    private val orderItemRepository: OrderItemRepository,
    private val userRepository: UserRepository,
    private val storeRepository: StoreRepository,
    private val productRepository: ProductRepository,
    private val cartService: CartService,
    private val orderClaimRepository: OrderClaimRepository,
    private val orderEventRepository: OrderEventRepository,
    private val notificationService: NotificationService
) {

    @Transactional
    fun createOrder(userId: Long, request: CreateOrderRequest): OrderDto {
        val customer = userRepository.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "User $userId not found") }
        val cartSnapshot = cartService.getCart(userId)
        val itemsToUse = if (request.items.isNotEmpty()) request.items else {
            cartSnapshot.items.map { OrderItemRequest(productId = it.product.id!!, quantity = it.quantity) }
        }
        if (itemsToUse.isEmpty()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "No order items supplied")
        }

        val orderItems = itemsToUse.map { req ->
            val product = productRepository.findById(req.productId)
                .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Product ${req.productId} not found") }
            OrderItemEntity(
                product = product,
                quantity = req.quantity,
                price = product.price
            )
        }

        val store = orderItems.firstOrNull()?.product?.store
            ?: storeRepository.findAll().firstOrNull()
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "No store available for this order")
        val order = OrderEntity(
            customer = customer,
            store = store,
            driver = null,
            totalAmount = orderItems.sumOf { it.price.multiply(BigDecimal(it.quantity)) },
            status = "CREATED",
            fulfillmentStatus = "PENDING_STORE_CONFIRMATION",
            deliveryAddress = request.deliveryAddress,
            createdAt = OffsetDateTime.now()
        )
        val saved = orderRepository.save(order)
        val savedItems = orderItems.map { orderItemRepository.save(it.copy(order = saved)) }
        val cartItemIds = (request.cartItemIds ?: emptyList()) + itemsToUse.mapNotNull { it.cartItemId }
        if (cartItemIds.isNotEmpty()) {
            cartService.removeCartItemsByIds(userId, cartItemIds)
        }
        logEvent(saved, "ORDER_CREATED", "user:$userId")
        notifyStore(saved, "New order", "Order #${saved.id} requires confirmation")
        return saved.copy(items = savedItems).toDto()
    }

    @Transactional
    fun createOrdersSplitByStore(userId: Long, request: CreateOrderRequest): List<OrderDto> {
        val customer = userRepository.findById(userId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "User $userId not found") }
        val cartSnapshot = cartService.getCart(userId)
        val itemsToUse = if (request.items.isNotEmpty()) request.items else {
            cartSnapshot.items.map { OrderItemRequest(productId = it.product.id!!, quantity = it.quantity) }
        }
        if (itemsToUse.isEmpty()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "No order items supplied")
        }

        // Preload products and group by store
        val productMap = itemsToUse.associate { req ->
            val p = productRepository.findById(req.productId)
                .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Product ${req.productId} not found") }
            req.productId to p
        }
        val grouped = itemsToUse.groupBy { req ->
            val storeId = productMap[req.productId]?.store?.id
                ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Product ${req.productId} has no store")
            storeId
        }

        val orders = mutableListOf<OrderDto>()
        grouped.forEach { (_, groupItems) ->
            val orderItems = groupItems.map { req ->
                val product = productMap[req.productId]!!
                OrderItemEntity(
                    product = product,
                    quantity = req.quantity,
                    price = product.price
                )
            }
            val store = orderItems.first().product?.store
                ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Store missing for order group")
            val order = OrderEntity(
                customer = customer,
                store = store,
                driver = null,
                totalAmount = orderItems.sumOf { it.price.multiply(BigDecimal(it.quantity)) },
                status = "CREATED",
                fulfillmentStatus = "PENDING_STORE_CONFIRMATION",
                deliveryAddress = request.deliveryAddress,
                createdAt = OffsetDateTime.now()
            )
            val saved = orderRepository.save(order)
            val savedItems = orderItems.map { orderItemRepository.save(it.copy(order = saved)) }
            val enriched = saved.copy(items = savedItems)
            orders.add(enriched.toDto())
            logEvent(enriched, "ORDER_CREATED_SPLIT", "user:$userId")
        }
        val cartItemIds = (request.cartItemIds ?: emptyList()) + itemsToUse.mapNotNull { it.cartItemId }
        if (cartItemIds.isNotEmpty()) {
            cartService.removeCartItemsByIds(userId, cartItemIds)
        }
        return orders
    }

    fun getOrder(id: Long): OrderDto? = orderRepository.findById(id).orElse(null)?.toDto()

    fun listOrdersForUser(userId: Long): List<OrderDto> {
        val user = userRepository.findById(userId).orElse(null) ?: return emptyList()
        return orderRepository.findByCustomerOrderByIdDesc(user).map { it.toDto() }
    }

    fun listOrdersForDriver(driverId: Long): List<OrderDto> {
        val driver = userRepository.findById(driverId).orElse(null) ?: return emptyList()
        return orderRepository.findByDriverOrderByIdDesc(driver).map { it.toDto() }
    }

    fun listAvailableOrders(): List<OrderDto> =
        orderRepository.findByFulfillmentStatus("READY_FOR_PICKUP").map { it.toDto() }

    @Transactional
    fun acceptOrder(orderId: Long, driverId: Long?): OrderDto? {
        val order = orderRepository.findById(orderId).orElse(null) ?: return null
        val driver = driverId?.let { userRepository.findById(it).orElse(null) }
        val updated = order.copy(status = "ACCEPTED", driver = driver)
        return orderRepository.save(updated).toDto()
    }

    @Transactional
    fun updateStatus(orderId: Long, status: String): OrderDto? {
        val order = orderRepository.findById(orderId).orElse(null) ?: return null
        val deliveredAt = if (status.equals("DELIVERED", true)) OffsetDateTime.now() else order.deliveredAt
        val updated = order.copy(status = status, deliveredAt = deliveredAt)
        logEvent(updated, "STATUS_UPDATED:$status", actor = "system")
        return orderRepository.save(updated).toDto()
    }

    @Transactional
    fun storeAccept(orderId: Long, storeUserId: Long): OrderDto? {
        val order = orderRepository.findById(orderId).orElse(null) ?: return null
        val updated = order.copy(fulfillmentStatus = "PREPARING", status = "CONFIRMED")
        val saved = orderRepository.save(updated)
        logEvent(saved, "STORE_ACCEPTED", "store:$storeUserId")
        notifyCustomer(saved, "Order accepted", "Store confirmed your order #${saved.id}")
        return saved.toDto()
    }

    @Transactional
    fun storeReject(orderId: Long, storeUserId: Long, reason: String): OrderDto? {
        val order = orderRepository.findById(orderId).orElse(null) ?: return null
        val updated = order.copy(fulfillmentStatus = "CANCELLED", status = "CANCELLED", rejectedReason = reason)
        val saved = orderRepository.save(updated)
        logEvent(saved, "STORE_REJECTED", "store:$storeUserId", metadata = reason)
        notifyCustomer(saved, "Order cancelled", reason)
        return saved.toDto()
    }

    @Transactional
    fun markReadyForPickup(orderId: Long, storeUserId: Long): OrderDto? {
        val order = orderRepository.findById(orderId).orElse(null) ?: return null
        val updated = order.copy(
            fulfillmentStatus = "READY_FOR_PICKUP",
            status = "READY",
            pickupReadyAt = OffsetDateTime.now()
        )
        val saved = orderRepository.save(updated)
        logEvent(saved, "READY_FOR_PICKUP", "store:$storeUserId")
        notifyDrivers(saved, "Pickup ready", "Order #${saved.id} is ready for pickup")
        notifyCustomer(saved, "Order ready", "Order #${saved.id} is ready for pickup")
        return saved.toDto()
    }

    @Transactional
    fun driverClaim(orderId: Long, driverId: Long): OrderClaimEntity? {
        val order = orderRepository.findById(orderId).orElse(null) ?: return null
        if (!order.fulfillmentStatus.equals("READY_FOR_PICKUP", true)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Order not ready for pickup")
        }
        if (order.driver != null) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Order already assigned")
        }
        val driver = userRepository.findById(driverId).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Driver $driverId not found")
        }
        val existing = orderClaimRepository.findByOrderAndStatus(order, "PENDING")
            .firstOrNull { it.driver?.id == driverId }
        if (existing != null) return existing
        val claim = orderClaimRepository.save(
            OrderClaimEntity(
                order = order,
                driver = driver,
                status = "PENDING"
            )
        )
        logEvent(order, "DRIVER_CLAIMED", "driver:$driverId")
        notifyStore(order, "Driver claim", "Driver ${driver.name} requested order #${order.id}")
        return claim
    }

    @Transactional
    fun approveDriverClaim(orderId: Long, claimId: Long, storeUserId: Long): OrderDto? {
        val order = orderRepository.findById(orderId).orElse(null) ?: return null
        val claim = orderClaimRepository.findById(claimId).orElse(null) ?: return null
        if (claim.order?.id != order.id) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Claim does not belong to order")
        }
        if (order.driver != null) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Order already assigned")
        }

        // Approve selected claim, reject others
        val approvedClaim = claim.copy(status = "APPROVED")
        orderClaimRepository.save(approvedClaim)
        orderClaimRepository.findByOrder(order)
            .filter { it.id != claimId && it.status == "PENDING" }
            .forEach { orderClaimRepository.save(it.copy(status = "REJECTED")) }

        val updated = order.copy(
            driver = claim.driver,
            fulfillmentStatus = "ASSIGNED",
            status = "ASSIGNED"
        )
        val saved = orderRepository.save(updated)
        logEvent(saved, "DRIVER_ASSIGNED", "store:$storeUserId", metadata = "driver:${claim.driver?.id}")
        notifyDriver(claim.driver, "Claim approved", "You have been assigned order #${order.id}")
        notifyCustomer(saved, "Driver assigned", "Driver accepted your order #${order.id}")
        return saved.toDto()
    }

    private fun OrderEntity.toDto() = OrderDto(
        id = id,
        customerId = customer?.id ?: 0,
        storeId = store?.id ?: 0,
        driverId = driver?.id,
        orderItems = items.map { it.toDto() },
        totalAmount = totalAmount.toDouble(),
        status = status,
        fulfillmentStatus = fulfillmentStatus,
        deliveryAddress = deliveryAddress,
        createdAt = createdAt.toString(),
        deliveredAt = deliveredAt?.toString(),
        pickupReadyAt = pickupReadyAt?.toString(),
        rejectedReason = rejectedReason
    )

    private fun OrderItemEntity.toDto() = OrderItemDto(
        id = id,
        productId = product?.id ?: 0,
        quantity = quantity,
        price = price.toDouble(),
        product = product?.toDto()
    )

    private fun ProductEntity.toDto() = ProductDto(
        id = id,
        name = name,
        description = description,
        price = price.toDouble(),
        imageUrl = imageUrl,
        category = category,
        stockQuantity = stockQuantity,
        storeId = store?.id ?: 0,
        isActive = isActive,
        createdAt = createdAt.toString()
    )

    private fun logEvent(order: OrderEntity, action: String, actor: String?, metadata: String? = null) {
        orderEventRepository.save(
            OrderEventEntity(
                order = order,
                action = action,
                actor = actor,
                metadata = metadata
            )
        )
    }

    private fun notifyStore(order: OrderEntity, title: String, message: String) {
        val storeOwnerId = order.store?.owner?.id ?: return
        notificationService.createNotification(
            userId = storeOwnerId,
            title = title,
            message = message,
            type = "ORDER",
            referenceId = order.id.toString(),
            expiresAt = null,
            targetRole = "ROLE_STORE_OWNER"
        )
    }

    private fun notifyCustomer(order: OrderEntity, title: String, message: String) {
        val customerId = order.customer?.id ?: return
        notificationService.createNotification(
            userId = customerId,
            title = title,
            message = message,
            type = "ORDER",
            referenceId = order.id.toString(),
            expiresAt = null,
            targetRole = "ROLE_USER"
        )
    }

    private fun notifyDriver(driver: UserEntity?, title: String, message: String) {
        val driverId = driver?.id ?: return
        notificationService.createNotification(
            userId = driverId,
            title = title,
            message = message,
            type = "ORDER",
            referenceId = null,
            expiresAt = null,
            targetRole = "ROLE_DRIVER"
        )
    }

    private fun notifyDrivers(order: OrderEntity, title: String, message: String) {
        // Broadcast to drivers via role-targeted notification; drivers will filter client-side
        notificationService.createNotification(
            userId = null,
            title = title,
            message = message,
            type = "ORDER",
            referenceId = order.id.toString(),
            expiresAt = null,
            targetRole = "ROLE_DRIVER"
        )
    }
}
