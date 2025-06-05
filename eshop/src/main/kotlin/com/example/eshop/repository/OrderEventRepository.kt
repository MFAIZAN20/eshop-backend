package com.example.eshop.repository

import com.example.eshop.entity.OrderEntity
import com.example.eshop.entity.OrderEventEntity
import org.springframework.data.jpa.repository.JpaRepository

interface OrderEventRepository : JpaRepository<OrderEventEntity, Long> {
    fun findByOrderOrderByCreatedAtDesc(order: OrderEntity): List<OrderEventEntity>
}
