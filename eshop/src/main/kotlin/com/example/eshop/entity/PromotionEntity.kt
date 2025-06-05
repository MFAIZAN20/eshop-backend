package com.example.eshop.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.OffsetDateTime

@Entity
@Table(name = "promotions")
data class PromotionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false, length = 200)
    val title: String = "",

    @Column(nullable = false, columnDefinition = "text")
    val description: String = "",

    @Column(nullable = false, precision = 10, scale = 2)
    val discount: BigDecimal = BigDecimal.ZERO,

    @Column(length = 80)
    val code: String? = null,

    @Column(name = "starts_at")
    val startsAt: OffsetDateTime? = null,

    @Column(name = "ends_at")
    val endsAt: OffsetDateTime? = null,

    // Comma-separated Spring roles (e.g., ROLE_USER,ROLE_DRIVER) for eligibility
    @Column(name = "target_roles", length = 180)
    val targetRoles: String? = null
)
