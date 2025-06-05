package com.example.eshop.repository

import com.example.eshop.entity.NotificationEntity
import com.example.eshop.entity.UserEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface NotificationRepository : JpaRepository<NotificationEntity, Long> {
    fun findByUserOrderByTimestampDesc(user: UserEntity): List<NotificationEntity>

    @Query(
        """
        SELECT n FROM NotificationEntity n
        WHERE (n.user = :user OR n.user IS NULL)
        ORDER BY n.timestamp DESC
        """
    )
    fun findForUserOrBroadcast(user: UserEntity): List<NotificationEntity>
}
