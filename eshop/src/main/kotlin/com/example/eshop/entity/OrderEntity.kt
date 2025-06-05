package com.example.eshop.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.OffsetDateTime

@Entity
@Table(name = "orders")
data class OrderEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    val customer: UserEntity? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    val store: StoreEntity? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id")
    val driver: UserEntity? = null,

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    val totalAmount: BigDecimal = BigDecimal.ZERO,

    @Column(nullable = false, length = 50)
    val status: String = "CREATED",

    @Column(name = "fulfillment_status", nullable = false, length = 50)
    val fulfillmentStatus: String = "PENDING_STORE_CONFIRMATION",

    @Column(name = "delivery_address", nullable = false, columnDefinition = "text")
    val deliveryAddress: String = "",

    @Column(name = "created_at", nullable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now(),

    @Column(name = "delivered_at")
    val deliveredAt: OffsetDateTime? = null,

    @Column(name = "pickup_ready_at")
    val pickupReadyAt: OffsetDateTime? = null,

    @Column(name = "rejected_reason", length = 255)
    val rejectedReason: String? = null,

    @OneToMany(mappedBy = "order", cascade = [CascadeType.ALL], orphanRemoval = true)
    val items: List<OrderItemEntity> = emptyList()
)
