package com.example.eshop.entity

import jakarta.persistence.*

@Entity
@Table(name = "notifications")
data class NotificationEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    val user: UserEntity? = null,

    @Column(nullable = false, length = 200)
    val title: String = "",

    @Column(nullable = false, columnDefinition = "text")
    val message: String = "",

    @Column(nullable = false)
    val timestamp: Long = System.currentTimeMillis(),

    @Column(name = "is_read", nullable = false)
    val isRead: Boolean = false,

    @Column(length = 50)
    val type: String? = null,

    @Column(name = "reference_id", length = 120)
    val referenceId: String? = null,

    // Optional expiry for time-bound notifications
    @Column(name = "expires_at")
    val expiresAt: Long? = null,

    // Optional audience targeting by role (e.g., ROLE_DRIVER)
    @Column(name = "target_role", length = 80)
    val targetRole: String? = null
)
