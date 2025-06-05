package com.example.eshop.entity

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(name = "order_claims")
data class OrderClaimEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    val order: OrderEntity? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", nullable = false)
    val driver: UserEntity? = null,

    @Column(nullable = false, length = 40)
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED

    @Column(name = "created_at", nullable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now()
)
