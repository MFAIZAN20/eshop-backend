package com.example.eshop.entity

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(name = "order_events")
data class OrderEventEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    val order: OrderEntity? = null,

    @Column(nullable = false, length = 80)
    val action: String = "",

    @Column(length = 120)
    val actor: String? = null, // email or role

    @Column(length = 255)
    val metadata: String? = null,

    @Column(name = "created_at", nullable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now()
)
