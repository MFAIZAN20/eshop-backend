package com.example.eshop.service

import com.example.eshop.dto.NotificationPayload
import com.example.eshop.entity.NotificationEntity
import com.example.eshop.repository.NotificationRepository
import com.example.eshop.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class NotificationService(
    private val notificationRepository: NotificationRepository,
    private val userRepository: UserRepository
) {

    fun list(userId: Long?): List<NotificationPayload> {
        val now = System.currentTimeMillis()
        val user = userId?.let { userRepository.findById(it).orElse(null) }
        val notifications = when (user) {
            null -> notificationRepository.findAll()
            else -> notificationRepository.findForUserOrBroadcast(user)
        }
        return notifications
            .filter { notif ->
                val expires = notif.expiresAt
                expires == null || expires > now
            }
            .filter { notif ->
                // If targetRole is set, ensure the user matches
                if (notif.targetRole.isNullOrBlank()) return@filter true
                if (user == null) return@filter false
                val roles = user.roles.split(',').map { it.trim() }
                roles.any { it.equals(notif.targetRole, ignoreCase = true) }
            }
            .sortedByDescending { it.timestamp }
            .map { it.toPayload() }
    }

    @Transactional
    fun markRead(id: Long): Boolean {
        val notif = notificationRepository.findById(id).orElse(null) ?: return false
        notificationRepository.save(notif.copy(isRead = true))
        return true
    }

    @Transactional
    fun delete(id: Long): Boolean {
        if (!notificationRepository.existsById(id)) return false
        notificationRepository.deleteById(id)
        return true
    }

    @Transactional
    fun markAllRead(userId: Long?): Boolean {
        val user = userId?.let { userRepository.findById(it).orElse(null) }
        val notifications = when (user) {
            null -> notificationRepository.findAll()
            else -> notificationRepository.findForUserOrBroadcast(user)
        }
        notifications.forEach { notificationRepository.save(it.copy(isRead = true)) }
        return notifications.isNotEmpty()
    }

    fun unreadCount(userId: Long?): Int {
        val now = System.currentTimeMillis()
        val user = userId?.let { userRepository.findById(it).orElse(null) }
        val notifications = when (user) {
            null -> notificationRepository.findAll()
            else -> notificationRepository.findForUserOrBroadcast(user)
        }
        return notifications.count { notif ->
            val expires = notif.expiresAt
            !notif.isRead && (expires == null || expires > now)
        }
    }

    @Transactional
    fun createNotification(
        userId: Long?,
        title: String,
        message: String,
        type: String?,
        referenceId: String?,
        expiresAt: Long?,
        targetRole: String?
    ): NotificationPayload {
        val user = userId?.let { userRepository.findById(it).orElse(null) }
        if (expiresAt != null && expiresAt <= System.currentTimeMillis()) {
            throw IllegalArgumentException("Expiration must be in the future")
        }
        val saved = notificationRepository.save(
            NotificationEntity(
                user = user,
                title = title,
                message = message,
                timestamp = System.currentTimeMillis(),
                isRead = false,
                type = type,
                referenceId = referenceId,
                expiresAt = expiresAt,
                targetRole = targetRole
            )
        )
        return saved.toPayload()
    }

    private fun NotificationEntity.toPayload() = NotificationPayload(
        id = id.toString(),
        title = title,
        message = message,
        timestamp = timestamp,
        isRead = isRead,
        type = type ?: "INFO",
        referenceId = referenceId,
        expiresAt = expiresAt
    )
}
