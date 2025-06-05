package com.example.eshop.entity

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(name = "reviews")
data class ReviewEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    val store: StoreEntity? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    val user: UserEntity? = null,

    @Column(nullable = false)
    val rating: Int = 0,

    @Column(nullable = false, columnDefinition = "text")
    val comment: String = "",

    @Column(name = "created_at", nullable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now()
)
