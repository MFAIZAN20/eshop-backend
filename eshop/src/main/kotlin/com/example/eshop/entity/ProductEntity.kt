package com.example.eshop.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.OffsetDateTime

@Entity
@Table(name = "products")
data class ProductEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false, length = 200)
    val name: String = "",

    @Column(nullable = false, columnDefinition = "text")
    val description: String = "",

    @Column(nullable = false, precision = 12, scale = 2)
    val price: BigDecimal = BigDecimal.ZERO,

    @Column(name = "image_url", columnDefinition = "text")
    val imageUrl: String? = null,

    @Column(nullable = false, length = 120)
    val category: String = "",

    @Column(name = "stock_quantity", nullable = false)
    val stockQuantity: Int = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    val store: StoreEntity? = null,

    @Column(name = "is_active", nullable = false)
    val isActive: Boolean = true,

    @Column(name = "created_at", nullable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now()
)
