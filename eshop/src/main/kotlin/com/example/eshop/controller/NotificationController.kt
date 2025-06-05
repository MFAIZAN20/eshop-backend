package com.example.eshop.controller

import com.example.eshop.dto.NotificationCreateRequest
import com.example.eshop.dto.NotificationPayload
import com.example.eshop.service.NotificationService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/notifications")
class NotificationController(
    private val notificationService: NotificationService
) {

    @GetMapping
    fun list(
        @RequestParam("page", required = false, defaultValue = "0") page: Int,
        @RequestParam("size", required = false, defaultValue = "20") size: Int,
        @RequestParam("userId", required = false) userId: Long?
    ): ResponseEntity<List<NotificationPayload>> {
        val notifications = notificationService.list(userId = userId).drop(page * size).take(size)
        return ResponseEntity.ok(notifications)
    }

    @PutMapping("/{id}/read")
    fun markAsRead(@PathVariable id: String): ResponseEntity<Unit> {
        val updated = notificationService.markRead(id.toLong())
        return if (updated) ResponseEntity.ok().build() else ResponseEntity.notFound().build()
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: String): ResponseEntity<Unit> {
        val deleted = notificationService.delete(id.toLong())
        return if (deleted) ResponseEntity.ok().build() else ResponseEntity.notFound().build()
    }

    @PutMapping("/mark-all-read")
    fun markAll(@RequestParam("userId", required = false) userId: Long?): ResponseEntity<Unit> {
        val updated = notificationService.markAllRead(userId = userId)
        return if (updated) ResponseEntity.ok().build() else ResponseEntity.notFound().build()
    }

    @GetMapping("/unread-count")
    fun unreadCount(@RequestParam("userId", required = false) userId: Long?): ResponseEntity<Int> =
        ResponseEntity.ok(notificationService.unreadCount(userId = userId))

    @PostMapping
    fun create(@RequestBody request: NotificationCreateRequest): ResponseEntity<NotificationPayload> {
        val payload = notificationService.createNotification(
            userId = request.userId,
            title = request.title,
            message = request.message,
            type = request.type,
            referenceId = request.referenceId,
            expiresAt = request.expiresAt,
            targetRole = request.targetRole
        )
        return ResponseEntity.ok(payload)
    }
}
