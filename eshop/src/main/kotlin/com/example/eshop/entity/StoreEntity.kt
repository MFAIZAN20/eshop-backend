package com.example.eshop.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.OffsetDateTime

@Entity
@Table(name = "stores")
data class StoreEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false, length = 200)
    val name: String = "",

    @Column(columnDefinition = "text")
    val description: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    val owner: UserEntity? = null,

    @Column(nullable = false, length = 120)
    val category: String = "",

    @Column(nullable = false, length = 255)
    val address: String = "",

    @Column
    val latitude: Double? = null,

    @Column
    val longitude: Double? = null,

    @Column(length = 50)
    val phone: String? = null,

    @Column(length = 180)
    val email: String? = null,

    @Column(name = "image_url", columnDefinition = "text")
    val imageUrl: String? = null,

    @Column
    val rating: Double? = null,

    @Column(name = "is_active", nullable = false)
    val isActive: Boolean = true,

    @Column(name = "opening_time", length = 50)
    val openingTime: String? = null,

    @Column(name = "closing_time", length = 50)
    val closingTime: String? = null,

    @Column(name = "delivery_fee", precision = 12, scale = 2)
    val deliveryFee: BigDecimal? = null,

    @Column(name = "minimum_order", precision = 12, scale = 2)
    val minimumOrder: BigDecimal? = null,

    @Column(name = "created_at", nullable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now()
)
